package com.nycollas.librelivros.model;

import com.google.gson.annotations.SerializedName;

public class Book {

    @SerializedName("id")
    private String id;
    
    @SerializedName(value = "titulo")
    private String title;
    
    @SerializedName(value = "autor")
    private String author;
    
    @SerializedName(value = "url-da-capa")
    private String cover;
    
    @SerializedName(value = "paginas")
    private String pages;
    
    @SerializedName(value = "url-do-livro")
    private String pdfUrl;
    
    private String filePath;

    public Book() {}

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
