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
        fetchBooksFromApi();
    }

    private void setupRecyclerView() {
        adapter = new BookAdapter(getContext(), onlineBooks);
        binding.recyclerScroll.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerScroll.setAdapter(adapter);

        adapter.setOnBookClickListener(book -> {
            Bundle bundle = new Bundle();
            bundle.putString("id", book.getId());
            bundle.putString("title", book.getTitle());
            bundle.putString("author", book.getAuthor());
            bundle.putString("cover", book.getCover());
            bundle.putString("pages", book.getPages());
            bundle.putString("pdfUrl", book.getPdfUrl());
            bundle.putString("source", "online");

            Navigation.findNavController(requireView()).navigate(R.id.BookDetailsFragment, bundle);
        });
    }

    private void fetchBooksFromApi() {
        if (binding == null) return;
        
        binding.loadingApi.setVisibility(View.VISIBLE);
        binding.textEmpty.setVisibility(View.GONE);

        RetrofitClient.getApiService().getBooks().enqueue(new Callback<List<Book>>() {
            @Override
            public void onResponse(Call<List<Book>> call, Response<List<Book>> response) {
                if (!isAdded() || binding == null) return;

                binding.loadingApi.setVisibility(View.GONE);
                Log.d(TAG, "Resposta: " + response.code());

                if (response.isSuccessful()) {
                    List<Book> books = response.body();
                    
                    if (books != null) {
                        Log.d(TAG, "Conectado! Itens encontrados: " + books.size());
                        
                        // Mostra um toast para você saber o que está acontecendo
                        Toast.makeText(getContext(), "Livros carregados: " + books.size(), Toast.LENGTH_SHORT).show();
                        
                        onlineBooks.clear();
                        onlineBooks.addAll(books);
                        adapter.notifyDataSetChanged();

                        if (onlineBooks.isEmpty()) {
                            binding.textEmpty.setVisibility(View.VISIBLE);
                            binding.textEmpty.setText("Lista vazia. Verifique se há dados na tabela 'livros' do Supabase.");
                        }
                    }
                } else {
                    String errorLog = "Erro: " + response.code();
                    Log.e(TAG, errorLog);
                    Toast.makeText(getContext(), "Erro de servidor: " + response.code(), Toast.LENGTH_LONG).show();
                    binding.textEmpty.setVisibility(View.VISIBLE);
                    binding.textEmpty.setText("Erro de autorização (401/403). Verifique sua chave no local.properties.");
                    Log.d(TAG, "Resposta: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<List<Book>> call, Throwable t) {
                if (!isAdded() || binding == null) return;
                
                binding.loadingApi.setVisibility(View.GONE);
                Log.e(TAG, "Falha: " + t.getMessage());
                Toast.makeText(getContext(), "Erro de rede: " + t.getMessage(), Toast.LENGTH_LONG).show();
                binding.textEmpty.setVisibility(View.VISIBLE);
                binding.textEmpty.setText("Não foi possível conectar ao servidor.");
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}