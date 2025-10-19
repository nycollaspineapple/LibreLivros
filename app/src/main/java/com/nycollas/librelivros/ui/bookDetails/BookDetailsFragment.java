package com.nycollas.librelivros.ui.bookDetails;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.nycollas.librelivros.R;

public class BookDetailsFragment extends Fragment {
    ImageView bookCover;
    TextView bookTitle, bookAuthor, bookYear, bookSynopsis;

    public BookDetailsFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_book_details, container, false);
    }

    // getters and setters
    public TextView getBookAuthor() {
        return bookAuthor;
    }
    public void setBookAuthor(TextView bookAuthor) {
        this.bookAuthor = bookAuthor;
    }
    public ImageView getBookCover() {
        return bookCover;
    }
    public void setBookCover(ImageView bookCover) {
        this.bookCover = bookCover;
    }
    public TextView getBookSynopsis() {
        return bookSynopsis;
    }
    public void setBookSynopsis(TextView bookSynopsis) {
        this.bookSynopsis = bookSynopsis;
    }
    public TextView getBookTitle() {
        return bookTitle;
    }
    public void setBookTitle(TextView bookTitle) {
        this.bookTitle = bookTitle;
    }
    public TextView getBookYear() {
        return bookYear;
    }
    public void setBookYear(TextView bookYear) {
        this.bookYear = bookYear;
    }
}