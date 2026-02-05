package com.nycollas.librelivros.model;

public class Book {

    private String title;
    private String author;
    private String synopsis;
    private String cover;
    private String pages;
    private String releaseYear;
    private String filePath;

    // Livro local
    public Book(String title, String author, String synopsis,
                String cover, String pages, String releaseYear,
                String filePath) {

        this.title = title;
        this.author = author;
        this.synopsis = synopsis;
        this.cover = cover;
        this.pages = pages;
        this.releaseYear = releaseYear;
        this.filePath = filePath;
    }

    // Livro online
    public Book(String title, String author, String synopsis,
                String cover, String pages, String releaseYear) {

        this(title, author, synopsis, cover, pages, releaseYear, null);
    }

    public String getFilePath() {
        return filePath;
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

    public String getCover() {
        return cover;
    }

    public String getPages() {
        return pages;
    }

    public String getReleaseYear() {
        return releaseYear;
    }
}