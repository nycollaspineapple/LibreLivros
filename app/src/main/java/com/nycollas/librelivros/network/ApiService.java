package com.nycollas.librelivros.network;

import com.nycollas.librelivros.model.Book;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;

public interface ApiService {
    // retornar todas as colunas da tabela Livros
    @GET("livros?select=*")
    Call<List<Book>> getBooks();
}
