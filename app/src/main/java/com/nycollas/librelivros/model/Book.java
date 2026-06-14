package com.nycollas.librelivros.model;

import com.google.gson.annotations.SerializedName;

public class Book {

    @SerializedName("id")
    private String id;
    
    @SerializedName(value = "title", alternate = {"titulo", "nome", "name"})
    private String title;
    
    @SerializedName(value = "author", alternate = {"autor"})
    private String author;
    
    @SerializedName(value = "cover", alternate = {"cover_url", "url-da-capa", "capa_url", "capa"})
    private String cover;
    
    @SerializedName(value = "pages", alternate = {"paginas", "qtd_paginas"})
    private String pages;
    
    @SerializedName(value = "pdfUrl", alternate = {"pdf_url", "url-do-livro", "url_pdf"})
    private String pdfUrl;
    
    private String filePath;

    public Book() {}

    // Local constructor
    public Book(String title, String author, String cover, String pages, String filePath) {
        this.title = title;
        this.author = author;
        this.cover = cover;
        this.pages = pages;
        this.filePath = filePath;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getCover() { return cover; }
    public String getPages() { return pages; }
    public String getPdfUrl() { return pdfUrl; }
    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }
}
