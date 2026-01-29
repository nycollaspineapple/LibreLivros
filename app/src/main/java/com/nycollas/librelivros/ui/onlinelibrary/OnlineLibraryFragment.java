package com.nycollas.librelivros.ui.onlinelibrary;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.nycollas.librelivros.model.Book;
import com.nycollas.librelivros.adapter.BookAdapter;
import com.nycollas.librelivros.databinding.FragmentOnlinelibraryBinding;
import java.util.ArrayList;
import java.util.List;

import com.nycollas.librelivros.R;

public class OnlineLibraryFragment extends Fragment {

    private FragmentOnlinelibraryBinding binding;

    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        binding = FragmentOnlinelibraryBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView recycler = view.findViewById(R.id.recyclerScroll);
        List<Book> onlineBooks = loadOnlineBooks();

        BookAdapter adapter = new BookAdapter(getContext(), onlineBooks);

        recycler.setLayoutManager(new LinearLayoutManager(getContext()));
        recycler.setAdapter(adapter);

        adapter.setOnBookClickListener(book -> {
            Bundle bundle = new Bundle();
            bundle.putString("title", book.getTitle());
            bundle.putString("author", book.getAuthor());
            bundle.putString("synopsis", book.getSynopsis());
            bundle.putString("cover", book.getCoverUrl());
            bundle.putString("pages", book.getPages());
            bundle.putString("releaseYear", book.getReleaseYear());

            bundle.putString("source", "online");

            // Navega usando o Navigation Component corretamente
            Navigation.findNavController(requireView()).navigate(R.id.BookDetailsFragment, bundle);
        });

    }


    private List<Book> loadOnlineBooks() {
        List<Book> books = new ArrayList<>();
        books.add(new Book(
                "Titulo 1 Servidor",
                "Autor 1 Servidor",
                "",
                "",
                "10",
                "2000"
        ));
        books.add(new Book(
                "Titulo 2 Servidor",
                "Autor 2 Servidor",
                "",
                "",
                "16",
                "1999"
        ));
        books.add(new Book(
                "Titulo 3 Servidor",
                "Autor 3 Servidor",
                "",
                "",
                "786",
                "1120"
        ));
        books.add(new Book(
                "Titulo 4 Servidor",
                "Autor 4 Servidor",
                "",
                "",
                "238",
                "1970"
        ));

        return books;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}