package com.nycollas.librelivros.ui.reader;

import android.graphics.Bitmap;
import android.graphics.pdf.PdfRenderer;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.github.chrisbanes.photoview.PhotoView;
import com.nycollas.librelivros.R;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PdfAdapter extends RecyclerView.Adapter<PdfAdapter.ViewHolder> {

    private PdfRenderer pdfRenderer;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private static final float RENDER_SCALE = 2.5f; // Aumenta a qualidade para o zoom

    public PdfAdapter() {}

    public void setRenderer(PdfRenderer renderer) {
        this.pdfRenderer = renderer;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_pdf_page, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (pdfRenderer == null) return;

        // Limpa a imagem anterior enquanto carrega a nova
        holder.photoView.setImageBitmap(null);

        // Renderiza a página em uma thread de fundo
        executor.execute(() -> {
            try {
                PdfRenderer.Page page = pdfRenderer.openPage(position);

                int width = (int) (page.getWidth() * RENDER_SCALE);
                int height = (int) (page.getHeight() * RENDER_SCALE);

                Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
                page.close();

                mainHandler.post(() -> holder.photoView.setImageBitmap(bitmap));
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    @Override
    public int getItemCount() {
        return pdfRenderer != null ? pdfRenderer.getPageCount() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        PhotoView photoView;

        ViewHolder(View itemView) {
            super(itemView);
            photoView = itemView.findViewById(R.id.pageImage);
        }
    }
}
