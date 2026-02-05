package com.nycollas.librelivros.ui.bookDetails;

import android.os.Build;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import java.io.File;
import com.nycollas.librelivros.storage.LocalBookStorage;

import com.bumptech.glide.Glide;
import com.nycollas.librelivros.R;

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
        TextView title = view.findViewById(R.id.title);
        TextView author = view.findViewById(R.id.author);
        TextView synopsis = view.findViewById(R.id.synopsis);
        TextView pages = view.findViewById(R.id.pages);
        TextView year = view.findViewById(R.id.releaseYear);
        ImageView cover = view.findViewById(R.id.bookCover);

        // Get navigation arguments
        Bundle args = getArguments();
        if (args != null) {
            title.setText(args.getString("title"));
            author.setText(args.getString("author"));
            synopsis.setText(args.getString("synopsis"));
            pages.setText(args.getString("pages") + " páginas");
            year.setText(String.valueOf(args.getString("releaseYear")));

            Glide.with(requireContext())
                    .load(args.getString("cover"))
                    .into(cover);
        }

        String source = getArguments().getString("source", "online"); // padrão é online

        ImageButton readBtn = view.findViewById(R.id.readButton);
        ImageButton downloadBtn = view.findViewById(R.id.downloadButton);
        ImageButton deleteBtn = view.findViewById(R.id.deleteButton);

        if (source.equals("local")) {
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

        ImageButton startReadingBtn = view.findViewById(R.id.readButton);

        startReadingBtn.setOnClickListener(v -> {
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