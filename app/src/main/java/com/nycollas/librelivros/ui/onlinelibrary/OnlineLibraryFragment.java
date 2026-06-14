package com.nycollas.librelivros.ui.onlinelibrary;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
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

    private void fetchBooksFromApi() {
        if (binding == null) return;
        
        // Show centered green loading bar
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
                    onlineBooks.clear();
                    onlineBooks.addAll(books);
                    adapter.notifyDataSetChanged();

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