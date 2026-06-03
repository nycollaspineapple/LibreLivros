package com.nycollas.librelivros.ui.bookDetails;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.bumptech.glide.Glide;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.nycollas.librelivros.R;
import com.nycollas.librelivros.storage.LocalBookStorage;

import java.io.File;

public class BookDetailsFragment extends Fragment {

    private View progressContainer;
    private TextView textProgress;
    private TextView textPageStats;
    private LinearProgressIndicator readingProgress;

    public BookDetailsFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_book_details, container, false);

        // Bind views
        TextView titleView = view.findViewById(R.id.title);
        TextView authorView = view.findViewById(R.id.author);
        TextView pagesView = view.findViewById(R.id.pages);
        ImageView coverView = view.findViewById(R.id.bookCover);
        
        progressContainer = view.findViewById(R.id.progressContainer);
        textProgress = view.findViewById(R.id.textProgress);
        textPageStats = view.findViewById(R.id.textPageStats);
        readingProgress = view.findViewById(R.id.readingProgress);

        // Get navigation arguments
        Bundle args = getArguments();
        if (args != null) {
            String title = args.getString("title");
            String author = args.getString("author");
            String pagesStr = args.getString("pages");
            String cover = args.getString("cover");

            String titleHtml = "<b>Título:</b> " + (title != null ? title : "Indisponível");
            String authorHtml = "<b>Autor:</b> " + (author != null ? author : "Desconhecido");
            String pagesHtml = "<b>Páginas:</b> " + (pagesStr != null ? pagesStr : "0");

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                titleView.setText(Html.fromHtml(titleHtml, Html.FROM_HTML_MODE_LEGACY));
                authorView.setText(Html.fromHtml(authorHtml, Html.FROM_HTML_MODE_LEGACY));
                pagesView.setText(Html.fromHtml(pagesHtml, Html.FROM_HTML_MODE_LEGACY));
            } else {
                titleView.setText(Html.fromHtml(titleHtml));
                authorView.setText(Html.fromHtml(authorHtml));
                pagesView.setText(Html.fromHtml(pagesHtml));
            }

            Glide.with(requireContext())
                    .load(cover)
                    .placeholder(R.drawable.ic_book1_24)
                    .into(coverView);
        }

        String source = getArguments() != null ? getArguments().getString("source", "online") : "online";

        ImageButton readBtn = view.findViewById(R.id.readButton);
        ImageButton downloadBtn = view.findViewById(R.id.downloadButton);
        ImageButton deleteBtn = view.findViewById(R.id.deleteButton);

        if ("local".equals(source)) {
            readBtn.setVisibility(View.VISIBLE);
            deleteBtn.setVisibility(View.VISIBLE);
            downloadBtn.setVisibility(View.GONE);
        } else {
            downloadBtn.setVisibility(View.VISIBLE);
            readBtn.setVisibility(View.GONE);
            deleteBtn.setVisibility(View.GONE);
        }

        deleteBtn.setOnClickListener(v -> {
            if (args == null) return;

            String filePath = args.getString("filePath");
            if (filePath == null) return;

            new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                    .setTitle("Excluir livro")
                    .setMessage("Deseja realmente excluir este livro?")
                    .setPositiveButton("Excluir", (dialog, which) -> {
                        File file = new File(filePath);
                        if (file.exists()) {
                            file.delete();
                        }
                        LocalBookStorage.delete(requireContext(), filePath);
                        
                        // Limpar progresso ao deletar
                        requireActivity().getSharedPreferences("ReaderProgress", Context.MODE_PRIVATE)
                                .edit().remove(filePath).apply();

                        Navigation.findNavController(v).popBackStack();
                    })
                    .setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss())
                    .show();
        });

        readBtn.setOnClickListener(v -> {
            if (args == null) return;
            Bundle bundle = new Bundle();
            bundle.putString("filePath", args.getString("filePath"));
            Navigation.findNavController(v).navigate(R.id.PdfReaderFragment, bundle);
        });

        return view;
    }

    private void updateReadingProgress() {
        Bundle args = getArguments();
        if (args == null) return;

        String source = args.getString("source", "online");
        String filePath = args.getString("filePath");
        String pagesStr = args.getString("pages");

        if ("local".equals(source) && filePath != null && pagesStr != null) {
            try {
                int totalPages = Integer.parseInt(pagesStr);
                SharedPreferences prefs = requireActivity().getSharedPreferences("ReaderProgress", Context.MODE_PRIVATE);
                int lastPageIndex = prefs.getInt(filePath, -1);

                progressContainer.setVisibility(View.VISIBLE);
                
                int displayPage = (lastPageIndex == -1) ? 0 : (lastPageIndex + 1);
                int percent = (int) (((float) displayPage / totalPages) * 100);
                
                textProgress.setText("Sua leitura: " + percent + "%");
                textPageStats.setText(displayPage + " / " + totalPages);
                readingProgress.setProgress(percent);
                
            } catch (Exception ignored) {}
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        AppCompatActivity activity = (AppCompatActivity) requireActivity();
        if (activity.getSupportActionBar() != null) {
            activity.getSupportActionBar().show();
        }
        
        // Atualiza a barra de progresso sempre que voltar para esta tela
        updateReadingProgress();
    }
}