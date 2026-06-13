package com.nycollas.librelivros.network;

import com.nycollas.librelivros.model.Book;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;

public interface ApiService {
    // Added select=* which is required by Supabase to return all columns
    @GET("livros?select=*")
    Call<List<Book>> getBooks();
}
