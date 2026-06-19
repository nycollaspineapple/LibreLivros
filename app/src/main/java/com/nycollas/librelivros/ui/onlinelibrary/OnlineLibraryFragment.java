package com.nycollas.librelivros.ui.onlinelibrary;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.nycollas.librelivros.R;
import com.nycollas.librelivros.adapter.BookAdapter;
import com.nycollas.librelivros.databinding.FragmentOnlinelibraryBinding;
import com.nycollas.librelivros.model.Book;
import com.nycollas.librelivros.network.RetrofitClient;
import com.nycollas.librelivros.storage.LocalBookStorage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OnlineLibraryFragment extends Fragment {

    private FragmentOnlinelibraryBinding binding;
    private BookAdapter adapter;
    private final List<Book> onlineBooks = new ArrayList<>();
    private static final String TAG = "SUPABASE_DEBUG";

    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentOnlinelibraryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupRecyclerView();
        setupSearchView();
        
        // Setup Swipe to Refresh color
        binding.swipeRefresh.setColorSchemeResources(R.color.primaryGreen);
        binding.swipeRefresh.setOnRefreshListener(this::fetchBooksFromApi);
        
        // Initial fetch
        if (onlineBooks.isEmpty()) {
            fetchBooksFromApi();
        }
    }

    private void setupRecyclerView() {
        adapter = new BookAdapter(getContext(), onlineBooks);
        binding.recyclerScroll.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerScroll.setAdapter(adapter);

        adapter.setOnBookClickListener(book -> {
            // DUPLICATE DETECTION: Check if book exists locally
            List<Book> localBooks = LocalBookStorage.load(requireContext());
            String localPath = null;
            for (Book lb : localBooks) {
                if (lb.getTitle().equalsIgnoreCase(book.getTitle())) {
                    localPath = lb.getFilePath();
                    break;
                }
            }

            Bundle bundle = new Bundle();
            bundle.putString("id", book.getId());
            bundle.putString("title", book.getTitle());
            bundle.putString("author", book.getAuthor());
            bundle.putString("cover", book.getCover());
            bundle.putString("pages", book.getPages());
            bundle.putString("pdfUrl", book.getPdfUrl());
            
            if (localPath != null) {
                bundle.putString("source", "local");
                bundle.putString("filePath", localPath);
            } else {
                bundle.putString("source", "online");
            }

            Navigation.findNavController(requireView()).navigate(R.id.BookDetailsFragment, bundle);
        });
    }

    private void setupSearchView() {
        binding.searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                adapter.filter(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.filter(newText);
                return false;
            }
        });
    }

    private void fetchBooksFromApi() {
        if (binding == null) return;
        
        // Show indicators
        binding.swipeRefresh.setRefreshing(true);
        binding.loadingApi.setVisibility(View.VISIBLE);
        binding.textEmpty.setVisibility(View.GONE);

        RetrofitClient.getApiService().getBooks().enqueue(new Callback<List<Book>>() {
            @Override
            public void onResponse(Call<List<Book>> call, Response<List<Book>> response) {
                if (!isAdded() || binding == null) return;

                binding.swipeRefresh.setRefreshing(false);
                binding.loadingApi.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    List<Book> books = response.body();
                    
                    // Alphabetical sorting by title
                    Collections.sort(books, (b1, b2) -> {
                        if (b1.getTitle() == null) return 1;
                        if (b2.getTitle() == null) return -1;
                        return b1.getTitle().compareToIgnoreCase(b2.getTitle());
                    });

                    onlineBooks.clear();
                    onlineBooks.addAll(books);
                    adapter.updateList(onlineBooks); // Important to update the filter base

                    if (onlineBooks.isEmpty()) {
                        binding.textEmpty.setVisibility(View.VISIBLE);
                        binding.textEmpty.setText("Nenhum livro disponível no momento.");
                    }
                } else {
                    binding.textEmpty.setVisibility(View.VISIBLE);
                    binding.textEmpty.setText("Erro ao carregar livros: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<Book>> call, Throwable t) {
                if (!isAdded() || binding == null) return;
                
                binding.swipeRefresh.setRefreshing(false);
                binding.loadingApi.setVisibility(View.GONE);
                Log.e(TAG, "Connection Failure: " + t.getMessage());
                binding.textEmpty.setVisibility(View.VISIBLE);
                binding.textEmpty.setText("Falha na conexão. Verifique sua internet.");
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}