package com.nycollas.librelivros.ui.mybooks;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.pdf.PdfRenderer;
import android.net.Uri;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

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
import java.util.List;

public class MyBooksFragment extends Fragment {

    private FragmentMybooksBinding binding;
    private BookAdapter adapter;
    private final List<Book> localBooks = new ArrayList<>();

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

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = FragmentMybooksBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView recycler = binding.recyclerScroll;

        localBooks.clear();
        localBooks.addAll(LocalBookStorage.load(requireContext()));

        adapter = new BookAdapter(getContext(), localBooks);
        recycler.setLayoutManager(new LinearLayoutManager(getContext()));
        recycler.setAdapter(adapter);

        adapter.setOnBookClickListener(book -> {
            Bundle bundle = new Bundle();
            bundle.putString("title", book.getTitle());
            bundle.putString("author", book.getAuthor());
            bundle.putString("synopsis", book.getSynopsis());
            bundle.putString("cover", book.getCover());
            bundle.putString("pages", book.getPages());
            bundle.putString("releaseYear", book.getReleaseYear());
            bundle.putString("source", "local");
            bundle.putString("filePath", book.getFilePath());

            NavHostFragment.findNavController(this)
                    .navigate(R.id.BookDetailsFragment, bundle);
        });

        localBooks.clear();
        localBooks.addAll(LocalBookStorage.load(requireContext()));
        adapter.notifyDataSetChanged();

        binding.btnImportPdf.setOnClickListener(v -> openPdfPicker());
    }

    private void openPdfPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("application/pdf");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        pickPdfLauncher.launch(intent);
    }

    private void importPdf(Uri uri) {
        try {
            String fileName = getFileName(uri);

            File outFile = new File(requireContext().getFilesDir(), fileName);

            InputStream in = requireContext().getContentResolver().openInputStream(uri);
            FileOutputStream out = new FileOutputStream(outFile);

            byte[] buffer = new byte[1024];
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

            Bitmap bitmap = Bitmap.createBitmap(
                    page.getWidth(),
                    page.getHeight(),
                    Bitmap.Config.ARGB_8888
            );

            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
            page.close();
            renderer.close();

            File coverFile = new File(
                    requireContext().getFilesDir(),
                    fileName.replace(".pdf", ".png")
            );

            FileOutputStream fos = new FileOutputStream(coverFile);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
            fos.close();

            String coverPath = coverFile.getAbsolutePath();

            Book book = new Book(
                    fileName.replace(".pdf", ""),
                    "Arquivo local",
                    "",
                    coverPath,
                    String.valueOf(pageCount),
                    "",
                    outFile.getAbsolutePath()
            );

            localBooks.add(book);
            adapter.notifyItemInserted(localBooks.size() - 1);

            LocalBookStorage.save(requireContext(), localBooks);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String generatePdfCover(File pdfFile) {
        try {
            ParcelFileDescriptor fd =
                    ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY);

            PdfRenderer renderer = new PdfRenderer(fd);
            PdfRenderer.Page page = renderer.openPage(0);

            Bitmap bitmap = Bitmap.createBitmap(
                    page.getWidth(),
                    page.getHeight(),
                    Bitmap.Config.ARGB_8888
            );

            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);

            File coverFile = new File(
                    requireContext().getFilesDir(),
                    pdfFile.getName() + "_cover.png"
            );

            FileOutputStream out = new FileOutputStream(coverFile);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);

            out.close();
            page.close();
            renderer.close();
            fd.close();

            return coverFile.getAbsolutePath();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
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
