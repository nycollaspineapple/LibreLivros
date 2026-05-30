package com.nycollas.librelivros.ui.bookDetails;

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
import com.nycollas.librelivros.R;
import com.nycollas.librelivros.storage.LocalBookStorage;

import java.io.File;

public class BookDetailsFragment extends Fragment {

    public BookDetailsFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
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

        // Get navigation arguments
        Bundle args = getArguments();
        if (args != null) {
            String title = args.getString("title");
            String author = args.getString("author");
            String pages = args.getString("pages");
            String cover = args.getString("cover");

            String titleHtml = "<b>Título:</b> " + (title != null ? title : "Indisponível");
            String authorHtml = "<b>Autor:</b> " + (author != null ? author : "Desconhecido");
            String pagesHtml = "<b>Páginas:</b> " + (pages != null ? pages : "0");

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
            // livro local → ler + deletar
            readBtn.setVisibility(View.VISIBLE);
            deleteBtn.setVisibility(View.VISIBLE);
            downloadBtn.setVisibility(View.GONE);
        } else {
            // livro online → download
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

                        // apagar o PDF físico
                        File file = new File(filePath);
                        if (file.exists()) {
                            file.delete();
                        }

                        // remover do armazenamento persistente
                        LocalBookStorage.delete(requireContext(), filePath);

                        // voltar para a lista
                        NavController navController = Navigation.findNavController(v);
                        navController.popBackStack();
                    })
                    .setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss())
                    .show();
        });

        readBtn.setOnClickListener(v -> {
            if (args == null) return;
            Bundle bundle = new Bundle();
            bundle.putString("filePath", args.getString("filePath"));
            NavController navController = Navigation.findNavController(v);
            navController.navigate(R.id.PdfReaderFragment, bundle);
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();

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
            activity.getWindow().getDecorView()
                    .setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);
        }
    }
}