package com.nycollas.librelivros.ui.reader;

import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.nycollas.librelivros.R;

import java.util.ArrayList;
import java.util.List;

public class PdfAdapter extends RecyclerView.Adapter<PdfAdapter.ViewHolder> {

    private final List<Bitmap> pages = new ArrayList<>();

    public PdfAdapter() {
        // Lista começa vazia, evita NullPointerException
    }

    // Permite atualizar a lista de páginas depois que o PDF for carregado
    public void setPages(List<Bitmap> newPages) {
        pages.clear();
        if (newPages != null) {
            pages.addAll(newPages);
        }
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;

        ViewHolder(View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.pageImage);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_pdf_page, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Bitmap page = pages.get(position);
        holder.imageView.setImageBitmap(page);

        // Clique na página vai pra próxima
        holder.imageView.setOnClickListener(v -> {
            ViewPager2 pager = (ViewPager2) holder.itemView.getParent();
            int next = holder.getAdapterPosition() + 1;
            if (next < getItemCount()) {
                pager.setCurrentItem(next, true);
            }
        });
    }

    @Override
    public int getItemCount() {
        return pages.size();
    }
}
