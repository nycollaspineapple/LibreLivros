package com.nycollas.librelivros.ui.reader;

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

        loading.setVisibility(View.VISIBLE);
        pager.setVisibility(View.INVISIBLE);

        filePath = getArguments().getString("filePath");

        new OpenPdfTask().execute();

        return view;
    }

    private class OpenPdfTask extends AsyncTask<Void, Void, PdfRenderer> {

        @Override
        protected PdfRenderer doInBackground(Void... voids) {
            try {
                File pdfFile = new File(filePath);
                if (!pdfFile.exists()) return null;

                fileDescriptor = ParcelFileDescriptor.open(
                        pdfFile,
                        ParcelFileDescriptor.MODE_READ_ONLY
                );

                pdfRenderer = new PdfRenderer(fileDescriptor);
                return pdfRenderer;

            } catch (Exception e) {
                e.printStackTrace();
            }
            return null;
        }

        @Override
        protected void onPostExecute(PdfRenderer renderer) {
            if (renderer != null) {
                adapter.setRenderer(renderer);
            }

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
