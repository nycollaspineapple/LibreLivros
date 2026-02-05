package com.nycollas.librelivros.storage;

import android.content.Context;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.nycollas.librelivros.model.Book;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class LocalBookStorage {

    private static final String FILE_NAME = "local_books.json";
    private static final Gson gson = new Gson();

    public static void save(Context context, List<Book> books) {
        try {
            File file = new File(context.getFilesDir(), FILE_NAME);
            FileWriter writer = new FileWriter(file);
            gson.toJson(books, writer);
            writer.flush();
            writer.close();
        } catch (Exception ignored) {}
    }

    public static List<Book> load(Context context) {
        try {
            File file = new File(context.getFilesDir(), FILE_NAME);
            if (!file.exists()) return new ArrayList<>();

            FileReader reader = new FileReader(file);
            Type type = new TypeToken<List<Book>>(){}.getType();
            List<Book> books = gson.fromJson(reader, type);
            reader.close();

            return books != null ? books : new ArrayList<>();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    public static void delete(Context context, String filePath) {
        List<Book> books = load(context);

        Iterator<Book> iterator = books.iterator();
        while (iterator.hasNext()) {
            Book book = iterator.next();
            if (filePath.equals(book.getFilePath())) {
                iterator.remove();
                break;
            }
        }

        save(context, books);
    }
}