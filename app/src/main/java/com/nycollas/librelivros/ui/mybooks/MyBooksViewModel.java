package com.nycollas.librelivros.ui.mybooks;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class MyBooksViewModel extends ViewModel {

    private final MutableLiveData<String> mText;

    public MyBooksViewModel() {
        mText = new MutableLiveData<>();
        mText.setValue("Meus livros");
    }

    public LiveData<String> getText() {
        return mText;
    }
}