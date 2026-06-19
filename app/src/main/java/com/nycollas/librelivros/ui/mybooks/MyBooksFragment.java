package com.nycollas.librelivros.ui.mybooks;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.pdf.PdfRenderer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.nycollas.librelivros.R;
import com.nycollas.librelivros.adapter.BookAdapter;
import com.nycollas.librelivros.databinding.FragmentMybooksBinding;
import com.nycollas.librelivros.model.Book;
import com.nycollas.librelivros.storage.LocalBookStorage;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MyBooksFragment extends Fragment {

    private FragmentMybooksBinding binding;
    private BookAdapter adapter;
    private final List<Book> localBooks = new ArrayList<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private final ActivityResultLauncher<Intent> pickPdfLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                            Uri uri = result.getData().getData();
                            if (uri != null) {
                                importPdf(uri);
                            }
                        }
                    }
            );

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        binding = FragmentMybooksBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        adapter = new BookAdapter(getContext(), localBooks);
        binding.recyclerScroll.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerScroll.setAdapter(adapter);

        adapter.setOnBookClickListener(book -> {
            Bundle bundle = new Bundle();
            bundle.putString("id", book.getId());
            bundle.putString("title", book.getTitle());
            bundle.putString("author", book.getAuthor());
            bundle.putString("cover", book.getCover());
            bundle.putString("pages", book.getPages());
            bundle.putString("source", "local");
            bundle.putString("filePath", book.getFilePath());

            NavHostFragment.findNavController(this)
                    .navigate(R.id.BookDetailsFragment, bundle);
        });

        binding.btnImportPdf.setOnClickListener(v -> openPdfPicker());
        
        loadLocalBooks();
    }

    private void loadLocalBooks() {
        if (binding == null) return;
        
        List<Book> loaded = LocalBookStorage.load(requireContext());
        
        // Ordenar alfabeticamente por título
        Collections.sort(loaded, (b1, b2) -> {
            if (b1.getTitle() == null) return 1;
            if (b2.getTitle() == null) return -1;
            return b1.getTitle().compareToIgnoreCase(b2.getTitle());
        });
        
        localBooks.clear();
        localBooks.addAll(loaded);
        
        if (localBooks.isEmpty()) {
            binding.textEmpty.setVisibility(View.VISIBLE);
            binding.recyclerScroll.setVisibility(View.GONE);
        } else {
            binding.textEmpty.setVisibility(View.GONE);
            binding.recyclerScroll.setVisibility(View.VISIBLE);
        }
        
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        loadLocalBooks();
    }

    private void openPdfPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("application/pdf");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        pickPdfLauncher.launch(intent);
    }

    private void importPdf(Uri uri) {
        binding.loadingImport.setVisibility(View.VISIBLE);
        binding.btnImportPdf.setEnabled(false);

        executor.execute(() -> {
            try {
                String fileName = getFileName(uri);
                File outFile = new File(requireContext().getFilesDir(), fileName);

                InputStream in = requireContext().getContentResolver().openInputStream(uri);
                FileOutputStream out = new FileOutputStream(outFile);

                byte[] buffer = new byte[4096];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    out.write(buffer, 0, read);
                }
                in.close();
                out.close();

                PdfRenderer renderer = new PdfRenderer(
                        ParcelFileDescriptor.open(outFile, ParcelFileDescriptor.MODE_READ_ONLY)
                );

                int pageCount = renderer.getPageCount();
                PdfRenderer.Page page = renderer.openPage(0);
                
                // Alta resolução para a capa (2.0f scale)
                float scale = 2.0f;
                Bitmap bitmap = Bitmap.createBitmap((int)(page.getWidth() * scale), (int)(page.getHeight() * scale), Bitmap.Config.ARGB_8888);
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
                page.close();
                renderer.close();

                File coverFile = new File(requireContext().getFilesDir(), fileName.replace(".pdf", ".png"));
                FileOutputStream fos = new FileOutputStream(coverFile);
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
                fos.close();

                Book book = new Book(
                        fileName.replace(".pdf", ""),
                        "Arquivo local",
                        coverFile.getAbsolutePath(),
                        String.valueOf(pageCount),
                        outFile.getAbsolutePath()
                );

                List<Book> currentList = LocalBookStorage.load(requireContext());
                currentList.add(book);
                LocalBookStorage.save(requireContext(), currentList);
                
                mainHandler.post(() -> {
                    binding.loadingImport.setVisibility(View.GONE);
                    binding.btnImportPdf.setEnabled(true);
                    loadLocalBooks();
                    Toast.makeText(getContext(), "Livro importado com sucesso!", Toast.LENGTH_SHORT).show();
                });

            } catch (Exception e) {
                e.printStackTrace();
                mainHandler.post(() -> {
                    binding.loadingImport.setVisibility(View.GONE);
                    binding.btnImportPdf.setEnabled(true);
                    Toast.makeText(getContext(), "Erro ao importar livro", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private String getFileName(Uri uri) {
        String result = "arquivo.pdf";
        Cursor cursor = requireContext()
                .getContentResolver()
                .query(uri, null, null, null, null);

        if (cursor != null) {
            int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
            if (cursor.moveToFirst()) {
                result = cursor.getString(nameIndex);
            }
            cursor.close();
        }
        return result;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
