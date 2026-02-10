package com.nycollas.librelivros.ui.reader;

import android.graphics.Bitmap;
import android.graphics.pdf.PdfRenderer;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.nycollas.librelivros.R;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class PdfReaderFragment extends Fragment {

    private PdfRenderer pdfRenderer;
    private ProgressBar loading;
    private ViewPager2 pager;
    private ParcelFileDescriptor fileDescriptor;
    private PdfAdapter adapter;
    private String filePath;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {

        View view = inflater.inflate(R.layout.fragment_pdf_reader, container, false);

        pager = view.findViewById(R.id.pdfPager);
        loading = view.findViewById(R.id.loading);

        adapter = new PdfAdapter();
        pager.setAdapter(adapter);

        // loading visível enquanto carrega
        loading.setVisibility(View.VISIBLE);
        pager.setVisibility(View.INVISIBLE);

        filePath = getArguments().getString("filePath");

        new LoadPdfTask().execute();

        return view;

    }

    private class LoadPdfTask extends AsyncTask<Void, Void, List<Bitmap>> {

        @Override
        protected List<Bitmap> doInBackground(Void... voids) {
            List<Bitmap> pages = new ArrayList<>();

            try {
                File pdfFile = new File(filePath);
                if (!pdfFile.exists()) return pages;

                fileDescriptor = ParcelFileDescriptor.open(
                        pdfFile,
                        ParcelFileDescriptor.MODE_READ_ONLY
                );

                pdfRenderer = new PdfRenderer(fileDescriptor);

                for (int i = 0; i < pdfRenderer.getPageCount(); i++) {
                    PdfRenderer.Page page = pdfRenderer.openPage(i);

                    Bitmap bitmap = Bitmap.createBitmap(
                            page.getWidth(),
                            page.getHeight(),
                            Bitmap.Config.ARGB_8888
                    );

                    page.render(bitmap, null, null,
                            PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);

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
            adapter.setPages(pages);

            loading.animate()
                    .alpha(0f)
                    .setDuration(200)
                    .withEndAction(() -> {
                        loading.setVisibility(View.GONE);
                        pager.setAlpha(0f);
                        pager.setVisibility(View.VISIBLE);
                        pager.animate()
                                .alpha(1f)
                                .setDuration(200)
                                .start();
                    })
                    .start();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        applyImmersiveMode();

        View bottomNav = requireActivity().findViewById(R.id.nav_view);
        if (bottomNav != null) bottomNav.setVisibility(View.GONE);
    }

    @Override
    public void onPause() {
        super.onPause();

        View bottomNav = requireActivity().findViewById(R.id.nav_view);
        if (bottomNav != null) bottomNav.setVisibility(View.VISIBLE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        try {
            if (pdfRenderer != null) pdfRenderer.close();
            if (fileDescriptor != null) fileDescriptor.close();
        } catch (Exception ignored) {}
    }

    private void applyImmersiveMode() {
        AppCompatActivity activity = (AppCompatActivity) requireActivity();

        if (activity.getSupportActionBar() != null) {
            activity.getSupportActionBar().hide();
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            activity.getWindow().setDecorFitsSystemWindows(false);
            activity.getWindow().getInsetsController().hide(
                    android.view.WindowInsets.Type.statusBars()
                            | android.view.WindowInsets.Type.navigationBars()
            );
            activity.getWindow().getInsetsController().setSystemBarsBehavior(
                    android.view.WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            );
        } else {
            activity.getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                            | View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            );
        }
    }
}
