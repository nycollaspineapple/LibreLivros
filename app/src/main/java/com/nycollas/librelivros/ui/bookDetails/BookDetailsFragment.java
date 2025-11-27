package com.nycollas.librelivros.ui.bookDetails;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.nycollas.librelivros.R;

public class BookDetailsFragment extends Fragment {

    public BookDetailsFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_book_details, container, false);

        // Bind views
        TextView title = view.findViewById(R.id.title);
        TextView author = view.findViewById(R.id.author);
        TextView synopsis = view.findViewById(R.id.synopsis);
        TextView pages = view.findViewById(R.id.pages);
        TextView year = view.findViewById(R.id.releaseYear);
        ImageView cover = view.findViewById(R.id.bookCover);

        // Get navigation arguments
        Bundle args = getArguments();
        if (args != null) {
            title.setText(args.getString("title"));
            author.setText(args.getString("author"));
            synopsis.setText(args.getString("synopsis"));
            pages.setText(args.getString("pages") + " páginas");
            year.setText(String.valueOf(args.getString("releaseYear")));

            Glide.with(requireContext())
                    .load(args.getString("cover"))
                    .into(cover);
        }

        return view;
    }
}