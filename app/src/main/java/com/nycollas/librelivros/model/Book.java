package com.nycollas.librelivros.model;

public class Book {

    private String title;
    private String author;
    private String cover;
    private String pages;
    private String filePath;

    // Livro local
    public Book(String title, String author, String cover, String pages, String filePath) {
        this.title = title;
        this.author = author;
        this.cover = cover;
        this.pages = pages;
        this.filePath = filePath;
    }

    // Livro online
    public Book(String title, String author, String cover, String pages) {
        this(title, author, cover, pages, null);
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

    public String getCover() {
        return cover;
    }

    public String getPages() {
        return pages;
    }
}
