package com.nycollas.librelivros.ui.onlinelibrary;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.nycollas.librelivros.databinding.FragmentOnlinelibraryBinding;

public class OnlineLibraryFragment extends Fragment {

    private FragmentOnlinelibraryBinding binding;

    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        OnlineLibraryViewModel onlineLibraryViewModel = new ViewModelProvider(this).get(OnlineLibraryViewModel.class);

        binding = FragmentOnlinelibraryBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        final TextView textView = binding.textDashboard;
        onlineLibraryViewModel.getText().observe(getViewLifecycleOwner(), textView::setText);
        return root;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}