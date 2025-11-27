package com.nycollas.librelivros;

import android.os.Bundle;
import android.widget.ImageButton;

import androidx.appcompat.widget.Toolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.NavigationUI;

import com.nycollas.librelivros.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private NavController navController;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Toolbar
        Toolbar mytoolbar = findViewById(R.id.toolbar);
        setSupportActionBar(mytoolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);

        ImageButton backBtn = mytoolbar.findViewById(R.id.return_button);

        // NavController
        navController = Navigation.findNavController(this, R.id.nav_host_fragment_activity_main);

        // Conecta o BottomNavigationView ao Navigation
        NavigationUI.setupWithNavController(binding.navView, navController);

        // Botão voltar
        backBtn.setOnClickListener(v -> {
            if (!navController.popBackStack()) {
                finish();
            }
        });
    }
}
