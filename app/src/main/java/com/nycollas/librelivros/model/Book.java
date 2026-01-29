package com.nycollas.librelivros.model;

import androidx.annotation.Nullable;

public class Book {
    String title, author, synopsis, cover, pages, releaseYear;

    public Book(String title, String author, @Nullable String synopsis, String cover, String pages, String releaseYear) {
        this.title = title;
        this.author = author;
        this.releaseYear = releaseYear;
        this.synopsis = synopsis;
        this.cover = cover;
        this.pages = pages;
    }

    public String getTitle() {
        return title;
    }
    public String getAuthor() {
        return author;
    }
    public String getSynopsis() {
        return synopsis;
    }
    public String getCoverUrl() {
        return cover;
    }
    public String getPages() {
        return pages;
    }
    public String getReleaseYear() {
        return releaseYear;
    }
}
