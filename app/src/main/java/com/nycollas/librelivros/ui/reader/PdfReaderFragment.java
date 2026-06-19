package com.nycollas.librelivros.ui.reader;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.pdf.PdfRenderer;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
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

    private TextView textPageCounter;
    private EditText editPage;
    private ImageButton btnJump, btnBack;
    private int totalPages = 0;
    private SharedPreferences sharedPreferences;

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
        textPageCounter = view.findViewById(R.id.textPageCounter);
        editPage = view.findViewById(R.id.editPage);
        btnJump = view.findViewById(R.id.btnJump);
        btnBack = view.findViewById(R.id.btnBack);

        adapter = new PdfAdapter();
        pager.setAdapter(adapter);

        loading.setVisibility(View.VISIBLE);
        pager.setVisibility(View.INVISIBLE);

        filePath = getArguments() != null ? getArguments().getString("filePath") : null;
        sharedPreferences = requireActivity().getSharedPreferences("ReaderProgress", Context.MODE_PRIVATE);

        pager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                updatePageCounter(position + 1);
                saveProgress(position);
            }
        });

        btnJump.setOnClickListener(v -> jumpToPage());
        
        btnBack.setOnClickListener(v -> {
            Navigation.findNavController(v).popBackStack();
        });

        new OpenPdfTask().execute();

        return view;
    }

    private void updatePageCounter(int currentPage) {
        if (textPageCounter != null) {
            textPageCounter.setText(currentPage + " / " + totalPages);
        }
    }

    private void saveProgress(int pageIndex) {
        if (filePath != null) {
            sharedPreferences.edit().putInt(filePath, pageIndex).apply();
        }
    }

    private int getSavedProgress() {
        if (filePath != null) {
            return sharedPreferences.getInt(filePath, 0);
        }
        return 0;
    }

    private void jumpToPage() {
        String input = editPage.getText().toString().trim();
        if (input.isEmpty()) return;

        try {
            int targetPage = Integer.parseInt(input);
            if (targetPage >= 1 && targetPage <= totalPages) {
                pager.setCurrentItem(targetPage - 1, false);
                editPage.setText("");
                editPage.clearFocus();
                hideKeyboard();
            } else {
                Toast.makeText(getContext(), "Página inválida (1 - " + totalPages + ")", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Digite um número válido", Toast.LENGTH_SHORT).show();
        }
    }

    private void hideKeyboard() {
        View view = getActivity().getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager) getActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }

    private class OpenPdfTask extends AsyncTask<Void, Void, PdfRenderer> {

        @Override
        protected PdfRenderer doInBackground(Void... voids) {
            try {
                if (filePath == null) return null;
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
                totalPages = renderer.getPageCount();
                adapter.setRenderer(renderer);
                
                int lastPage = getSavedProgress();
                if (lastPage < totalPages) {
                    pager.setCurrentItem(lastPage, false);
                    updatePageCounter(lastPage + 1);
                } else {
                    updatePageCounter(1);
                }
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
        exitImmersiveMode();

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

    private void exitImmersiveMode() {
        AppCompatActivity activity = (AppCompatActivity) requireActivity();

        if (activity.getSupportActionBar() != null) {
            activity.getSupportActionBar().show();
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            activity.getWindow().setDecorFitsSystemWindows(true);
            activity.getWindow().getInsetsController().show(
                    android.view.WindowInsets.Type.statusBars()
                            | android.view.WindowInsets.Type.navigationBars()
            );
        } else {
            activity.getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_VISIBLE
            );
        }
    }
}
