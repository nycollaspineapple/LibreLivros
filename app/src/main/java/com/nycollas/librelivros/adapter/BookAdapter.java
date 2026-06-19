package com.nycollas.librelivros.adapter;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import com.bumptech.glide.Glide;
import com.nycollas.librelivros.R;
import com.nycollas.librelivros.model.Book;

import androidx.annotation.NonNull;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class BookAdapter extends RecyclerView.Adapter<BookAdapter.BookViewHolder> {

    private List<Book> books;
    private List<Book> booksFull; // Copy for filtering
    private Context context;
    private OnBookClickListener listener;

    public BookAdapter(Context context, List<Book> books) {
        this.context = context;
        this.books = books;
        this.booksFull = new ArrayList<>(books);
    }

    public void updateList(List<Book> newList) {
        this.books = newList;
        this.booksFull = new ArrayList<>(newList);
        notifyDataSetChanged();
    }

    public void filter(String text) {
        List<Book> filteredList = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            filteredList.addAll(booksFull);
        } else {
            String filterPattern = text.toLowerCase().trim();
            for (Book item : booksFull) {
                if (item.getTitle() != null && item.getTitle().toLowerCase().contains(filterPattern) ||
                    item.getAuthor() != null && item.getAuthor().toLowerCase().contains(filterPattern)) {
                    filteredList.add(item);
                }
            }
        }
        this.books = filteredList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.book, parent, false);
        return new BookViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        Book book = books.get(position);

        holder.title.setText(book.getTitle());
        holder.author.setText(book.getAuthor());
        holder.pages.setText((book.getPages() != null ? book.getPages() : "0") + " páginas");

        Glide.with(context)
                .load(book.getCover())
                .placeholder(R.drawable.ic_book1_24)
                .into(holder.cover);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onBookClick(book);
            } else {
                Bundle bundle = new Bundle();
                bundle.putString("id", book.getId());
                bundle.putString("title", book.getTitle());
                bundle.putString("author", book.getAuthor());
                bundle.putString("cover", book.getCover());
                bundle.putString("pages", book.getPages());
                bundle.putString("pdfUrl", book.getPdfUrl());
                bundle.putString("filePath", book.getFilePath());

                Navigation.findNavController(v).navigate(R.id.BookDetailsFragment, bundle);
            }
        });
    }

    @Override
    public int getItemCount() {
        return books.size();
    }

    public static class BookViewHolder extends RecyclerView.ViewHolder {
        ImageView cover;
        TextView title, author, pages;

        public BookViewHolder(@NonNull View itemView) {
            super(itemView);

            cover = itemView.findViewById(R.id.bookCover);
            title = itemView.findViewById(R.id.title);
            author = itemView.findViewById(R.id.author);
            pages = itemView.findViewById(R.id.pages);
        }
    }

    public interface OnBookClickListener {
        void onBookClick(Book book);
    }

    public void setOnBookClickListener(OnBookClickListener listener) {
        this.listener = listener;
    }
}