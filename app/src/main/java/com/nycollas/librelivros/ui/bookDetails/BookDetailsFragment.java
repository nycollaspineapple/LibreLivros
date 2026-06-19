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
import androidx.appcompat.app.AlertDialog;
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
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BookDetailsFragment extends Fragment {

    private View progressContainer;
    private View downloadContainer;
    private TextView textProgress;
    private TextView textPageStats;
    private TextView textDownloadSize;
    private LinearProgressIndicator readingProgress;
    private LinearProgressIndicator downloadProgress;
    private ImageButton readBtn, downloadBtn, deleteBtn, btnCancelDownload;
    
    private String currentFilePath;
    private String currentSource;
    private volatile boolean isDownloadCancelled = false;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public BookDetailsFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_book_details, container, false);

        // Bind Views
        TextView titleView = view.findViewById(R.id.title);
        TextView authorView = view.findViewById(R.id.author);
        TextView pagesView = view.findViewById(R.id.pages);
        ImageView coverView = view.findViewById(R.id.bookCover);
        
        progressContainer = view.findViewById(R.id.progressContainer);
        downloadContainer = view.findViewById(R.id.downloadContainer);
        textProgress = view.findViewById(R.id.textProgress);
        textPageStats = view.findViewById(R.id.textPageStats);
        textDownloadSize = view.findViewById(R.id.textDownloadSize);
        readingProgress = view.findViewById(R.id.readingProgress);
        downloadProgress = view.findViewById(R.id.downloadProgress);
        btnCancelDownload = view.findViewById(R.id.btnCancelDownload);

        readBtn = view.findViewById(R.id.readButton);
        downloadBtn = view.findViewById(R.id.downloadButton);
        deleteBtn = view.findViewById(R.id.deleteButton);

        final Bundle bundle = getArguments();
        if (bundle != null) {
            String title = bundle.getString("title");
            String author = bundle.getString("author");
            String pagesStr = bundle.getString("pages");
            String cover = bundle.getString("cover");
            currentFilePath = bundle.getString("filePath");
            currentSource = bundle.getString("source", "online");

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
            
            updateActionButtons("local".equals(currentSource));
        }

        downloadBtn.setOnClickListener(v -> {
            if (bundle != null) downloadBook(bundle);
        });

        deleteBtn.setOnClickListener(v -> deleteBook());

        btnCancelDownload.setOnClickListener(v -> {
            isDownloadCancelled = true;
            Toast.makeText(getContext(), "Download cancelado", Toast.LENGTH_SHORT).show();
        });
        
        readBtn.setOnClickListener(v -> {
            if (currentFilePath != null) {
                Bundle readBundle = new Bundle();
                readBundle.putString("filePath", currentFilePath);
                Navigation.findNavController(v).navigate(R.id.PdfReaderFragment, readBundle);
            }
        });

        return view;
    }

    private void updateActionButtons(boolean isLocal) {
        if (isLocal) {
            readBtn.setVisibility(View.VISIBLE);
            deleteBtn.setVisibility(View.VISIBLE);
            downloadBtn.setVisibility(View.GONE);
        } else {
            downloadBtn.setVisibility(View.VISIBLE);
            readBtn.setVisibility(View.GONE);
            deleteBtn.setVisibility(View.GONE);
        }
    }

    private void downloadBook(final Bundle args) {
        if (args == null) return;
        final String pdfUrl = args.getString("pdfUrl");
        final String title = args.getString("title");
        final String author = args.getString("author");
        final String cover = args.getString("cover");
        final String pages = args.getString("pages");

        if (pdfUrl == null || pdfUrl.isEmpty() || title == null) {
            Toast.makeText(getContext(), "Dados de download inválidos", Toast.LENGTH_SHORT).show();
            return;
        }

        final Context context = getContext();
        if (context == null) return;

        isDownloadCancelled = false;
        downloadContainer.setVisibility(View.VISIBLE);
        downloadProgress.setProgress(0);
        textDownloadSize.setText("Calculando...");

        final File file = new File(context.getFilesDir(), title.replaceAll("[^a-zA-Z0-9.-]", "_") + ".pdf");

        executor.execute(() -> {
            try {
                URL url = new URL(pdfUrl);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.connect();

                final int fileLength = connection.getContentLength();
                final double totalMb = fileLength / (1024.0 * 1024.0);
                
                InputStream input = connection.getInputStream();
                FileOutputStream output = new FileOutputStream(file);

                byte[] data = new byte[4096];
                long total = 0;
                int count;
                
                while ((count = input.read(data)) != -1) {
                    if (isDownloadCancelled) {
                        output.close();
                        input.close();
                        if (file.exists()) file.delete(); 
                        mainHandler.post(() -> {
                            if (isAdded()) downloadContainer.setVisibility(View.GONE);
                        });
                        return;
                    }

                    total += count;
                    final long currentTotal = total;
                    final double currentMb = currentTotal / (1024.0 * 1024.0);
                    
                    if (fileLength > 0) {
                        final int progress = (int) (currentTotal * 100 / fileLength);
                        final String progressText = String.format(Locale.US, "%.1f MB / %.1f MB", currentMb, totalMb);
                        mainHandler.post(() -> {
                            if (isAdded()) {
                                downloadProgress.setProgress(progress);
                                textDownloadSize.setText(progressText);
                            }
                        });
                    }
                    output.write(data, 0, count);
                }

                output.close();
                input.close();

                mainHandler.post(() -> {
                    if (!isAdded()) return;
                    
                    downloadContainer.setVisibility(View.GONE);
                    currentFilePath = file.getAbsolutePath();
                    currentSource = "local";
                    
                    List<Book> localBooks = LocalBookStorage.load(context);
                    localBooks.add(new Book(title, author, cover, pages, currentFilePath));
                    LocalBookStorage.save(context, localBooks);
                    
                    updateActionButtons(true);
                    updateReadingProgress();
                    showDownloadFinishedPopup();
                });

            } catch (Exception e) {
                if (file.exists()) file.delete();
                final String errorMsg = e.getMessage() != null ? e.getMessage() : "Erro desconhecido";
                mainHandler.post(() -> {
                    if (isAdded()) {
                        downloadContainer.setVisibility(View.GONE);
                        Toast.makeText(context, "Erro no download: " + errorMsg, Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    private void showDownloadFinishedPopup() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Download Concluído")
                .setMessage("Seu livro já foi baixado e pode ser acessado pela tela Meus Livros")
                .setPositiveButton("OK", (dialog, which) -> {
                    Navigation.findNavController(requireView()).navigate(R.id.navigation_onlinelibrary);
                })
                .setCancelable(false)
                .show();
    }

    private void deleteBook() {
        if (currentFilePath == null) return;
        new AlertDialog.Builder(requireContext())
                .setTitle("Excluir livro")
                .setMessage("Deseja realmente excluir este livro?")
                .setPositiveButton("Excluir", (dialog, which) -> {
                    File file = new File(currentFilePath);
                    if (file.exists()) file.delete();
                    LocalBookStorage.delete(requireContext(), currentFilePath);
                    requireActivity().getSharedPreferences("ReaderProgress", Context.MODE_PRIVATE).edit().remove(currentFilePath).apply();
                    
                    Toast.makeText(getContext(), "Livro excluído", Toast.LENGTH_SHORT).show();
                    Navigation.findNavController(requireView()).navigate(R.id.navigation_mybooks);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void updateReadingProgress() {
        if (progressContainer == null) return;
        
        Bundle args = getArguments();
        if (args == null || currentFilePath == null) {
            progressContainer.setVisibility(View.GONE);
            return;
        }

        String pagesStr = args.getString("pages");

        if ("local".equals(currentSource) && pagesStr != null) {
            try {
                int totalPages = Integer.parseInt(pagesStr);
                if (totalPages > 0) {
                    SharedPreferences prefs = requireActivity().getSharedPreferences("ReaderProgress", Context.MODE_PRIVATE);
                    int lastPageIndex = prefs.getInt(currentFilePath, -1);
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