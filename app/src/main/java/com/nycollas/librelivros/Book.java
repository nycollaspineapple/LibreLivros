package com.nycollas.librelivros;

public class Book {
    String title, author, synopsis, coverUrl;
    int pages, releaseYear;

    public Book(String title, String author, String synopsis, String coverUrl, int pages, int releaseYear) {
        this.title = title;
        this.author = author;
        this.releaseYear = releaseYear;
        this.synopsis = synopsis;
        this.coverUrl = coverUrl;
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
        return coverUrl;
    }
    public int getPages() {
        return pages;
    }
    public int getReleaseYear() {
        return releaseYear;
    }
}
