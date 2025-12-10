package com.nycollas.librelivros.ui.mybooks;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.nycollas.librelivros.Book;
import com.nycollas.librelivros.BookAdapter;
import com.nycollas.librelivros.R;
import com.nycollas.librelivros.databinding.FragmentMybooksBinding;
import com.nycollas.librelivros.ui.bookDetails.BookDetailsFragment;

import java.util.ArrayList;
import java.util.List;

public class MyBooksFragment extends Fragment {

    private FragmentMybooksBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        binding = FragmentMybooksBinding.inflate(inflater, container, false);

        View root = binding.getRoot();
        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView recycler = view.findViewById(R.id.recyclerScroll);

        List<Book> localBooks = loadLocalBooks(); // vamos implementar depois
        BookAdapter adapter = new BookAdapter(getContext(), localBooks);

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

            bundle.putString("source", "local");

            NavHostFragment.findNavController(MyBooksFragment.this).navigate(R.id.BookDetailsFragment, bundle);

        });

    }

    private List<Book> loadLocalBooks() {
        List<Book> books = new ArrayList<>();

        books.add(new Book(
                "Titulo 1",
                "Autor 1",
                "",
                "",
                "150",
                "2018"
        ));
        books.add(new Book(
                "Titulo 2",
                "Autor 2",
                "",
                "",
                "98",
                "2002"
        ));
        books.add(new Book(
                "Titulo 3",
                "Autor 3",
                "",
                "",
                "23",
                "1998"
        ));
        books.add(new Book(
                "Titulo 4",
                "Autor 4",
                "",
                "",
                "59",
                "2012"
        ));

        return books;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
