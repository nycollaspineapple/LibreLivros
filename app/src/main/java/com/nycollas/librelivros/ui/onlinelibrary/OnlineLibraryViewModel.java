package com.nycollas.librelivros.ui.onlinelibrary;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class OnlineLibraryViewModel extends ViewModel {

    private final MutableLiveData<String> mText;

    public OnlineLibraryViewModel() {
        mText = new MutableLiveData<>();
        mText.setValue("Biblioteca Online");
    }

    public LiveData<String> getText() {
        return mText;
    }
}