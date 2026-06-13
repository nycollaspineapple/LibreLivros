package com.nycollas.librelivros.ui.bookDetails;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.bumptech.glide.Glide;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.nycollas.librelivros.R;
import com.nycollas.librelivros.model.Book;
import com.nycollas.librelivros.storage.LocalBookStorage;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BookDetailsFragment extends Fragment {

    private View progressContainer;
    private TextView textProgress;
    private TextView textPageStats;
    private LinearProgressIndicator readingProgress;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public BookDetailsFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_book_details, container, false);

        TextView titleView = view.findViewById(R.id.title);
        TextView authorView = view.findViewById(R.id.author);
        TextView pagesView = view.findViewById(R.id.pages);
        ImageView coverView = view.findViewById(R.id.bookCover);
        
        progressContainer = view.findViewById(R.id.progressContainer);
        textProgress = view.findViewById(R.id.textProgress);
        textPageStats = view.findViewById(R.id.textPageStats);
        readingProgress = view.findViewById(R.id.readingProgress);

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

            Glide.with(requireContext()).load(cover).placeholder(R.drawable.ic_book1_24).into(coverView);
        }

        String source = args != null ? args.getString("source", "online") : "online";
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

        downloadBtn.setOnClickListener(v -> downloadBook(args));
        deleteBtn.setOnClickListener(v -> deleteBook(args, v));
        readBtn.setOnClickListener(v -> {
            if (args != null && args.getString("filePath") != null) {
                Bundle bundle = new Bundle();
                bundle.putString("filePath", args.getString("filePath"));
                Navigation.findNavController(v).navigate(R.id.PdfReaderFragment, bundle);
            }
        });

        return view;
    }

    private void downloadBook(Bundle args) {
        if (args == null) return;
        String pdfUrl = args.getString("pdfUrl");
        String title = args.getString("title");

        if (pdfUrl == null || pdfUrl.isEmpty() || title == null) {
            Toast.makeText(getContext(), "Dados de download inválidos", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(getContext(), "Iniciando download: " + title, Toast.LENGTH_SHORT).show();

        executor.execute(() -> {
            try {
                URL url = new URL(pdfUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.connect();

                File file = new File(requireContext().getFilesDir(), title.replaceAll("[^a-zA-Z0-9.-]", "_") + ".pdf");
                InputStream input = connection.getInputStream();
                FileOutputStream output = new FileOutputStream(file);

                byte[] data = new byte[4096];
                int count;
                while ((count = input.read(data)) != -1) {
                    output.write(data, 0, count);
                }

                output.close();
                input.close();

                mainHandler.post(() -> {
                    List<Book> localBooks = LocalBookStorage.load(requireContext());
                    localBooks.add(new Book(
                            title,
                            args.getString("author"),
                            args.getString("cover"),
                            args.getString("pages"),
                            file.getAbsolutePath()
                    ));
                    LocalBookStorage.save(requireContext(), localBooks);
                    Toast.makeText(getContext(), "Download concluído!", Toast.LENGTH_LONG).show();
                    Navigation.findNavController(requireView()).popBackStack();
                });

            } catch (Exception e) {
                mainHandler.post(() -> Toast.makeText(getContext(), "Erro no download: " + e.getMessage(), Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void deleteBook(Bundle args, View v) {
        if (args == null) return;
        String filePath = args.getString("filePath");
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Excluir livro")
                .setMessage("Deseja realmente excluir este livro?")
                .setPositiveButton("Excluir", (dialog, which) -> {
                    if (filePath != null) {
                        File file = new File(filePath);
                        if (file.exists()) file.delete();
                        LocalBookStorage.delete(requireContext(), filePath);
                        requireActivity().getSharedPreferences("ReaderProgress", Context.MODE_PRIVATE).edit().remove(filePath).apply();
                    }
                    Navigation.findNavController(v).popBackStack();
                })
                .setNegativeButton("Cancelar", null)
                .show();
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
                // SAFETY: Prevent division by zero crash
                if (totalPages > 0) {
                    SharedPreferences prefs = requireActivity().getSharedPreferences("ReaderProgress", Context.MODE_PRIVATE);
                    int lastPageIndex = prefs.getInt(filePath, -1);
                    progressContainer.setVisibility(View.VISIBLE);
                    int displayPage = (lastPageIndex == -1) ? 0 : (lastPageIndex + 1);
                    int percent = (int) (((float) displayPage / totalPages) * 100);
                    textProgress.setText("Sua leitura: " + percent + "%");
                    textPageStats.setText(displayPage + " / " + totalPages);
                    readingProgress.setProgress(percent);
                } else {
                    progressContainer.setVisibility(View.GONE);
                }
            } catch (Exception ignored) {
                progressContainer.setVisibility(View.GONE);
            }
        } else {
            progressContainer.setVisibility(View.GONE);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        AppCompatActivity activity = (AppCompatActivity) requireActivity();
        if (activity.getSupportActionBar() != null) activity.getSupportActionBar().show();
        updateReadingProgress();
    }
}