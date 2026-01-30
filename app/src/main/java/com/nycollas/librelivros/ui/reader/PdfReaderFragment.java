package com.nycollas.librelivros.ui.reader;

import android.graphics.Bitmap;
import android.graphics.pdf.PdfRenderer;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.content.res.AssetManager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.nycollas.librelivros.R;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

public class PdfReaderFragment extends Fragment {

    private PdfRenderer pdfRenderer;
    private ParcelFileDescriptor fileDescriptor;
    private PdfAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_pdf_reader, container, false);

        ViewPager2 pager = view.findViewById(R.id.pdfPager);

        // Inicializa adapter com lista vazia
        adapter = new PdfAdapter();
        pager.setAdapter(adapter);

        // Carrega PDF de forma assíncrona
        new LoadPdfTask().execute();

        return view;
    }

    private class LoadPdfTask extends AsyncTask<Void, Void, List<Bitmap>> {

        @Override
        protected List<Bitmap> doInBackground(Void... voids) {
            List<Bitmap> pages = new ArrayList<>();

            try {
                copyPdfFromAssets();

                File pdfFile = new File(requireContext().getFilesDir(), "teste.pdf");
                fileDescriptor = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY);
                pdfRenderer = new PdfRenderer(fileDescriptor);

                for (int i = 0; i < pdfRenderer.getPageCount(); i++) {
                    PdfRenderer.Page page = pdfRenderer.openPage(i);

                    Bitmap bitmap = Bitmap.createBitmap(
                            page.getWidth(),
                            page.getHeight(),
                            Bitmap.Config.ARGB_8888
                    );

                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
                    pages.add(bitmap);
                    page.close();
                }

            } catch (Exception e) {
                e.printStackTrace();
            }

            return pages;
        }

        @Override
        protected void onPostExecute(List<Bitmap> pages) {
            super.onPostExecute(pages);
            // Atualiza adapter com as páginas carregadas
            adapter.setPages(pages);
        }
    }

    private void copyPdfFromAssets() throws Exception {
        File outFile = new File(requireContext().getFilesDir(), "teste.pdf");
        if (outFile.exists()) return;

        AssetManager assetManager = requireContext().getAssets();
        InputStream in = assetManager.open("teste.pdf");
        OutputStream out = new FileOutputStream(outFile);

        byte[] buffer = new byte[1024];
        int read;
        while ((read = in.read(buffer)) != -1) {
            out.write(buffer, 0, read);
        }

        in.close();
        out.close();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        try {
            if (pdfRenderer != null) pdfRenderer.close();
            if (fileDescriptor != null) fileDescriptor.close();
        } catch (Exception ignored) {}
    }
}
