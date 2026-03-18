package com.klu.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;
import com.klu.model.Book;

@RestController
public class LibraryController {

    private final List<Book> bookList = new CopyOnWriteArrayList<>();

    public LibraryController() {
        bookList.add(new Book(101, "Pragmatic Java", "Asha Nair", 545.50));
        bookList.add(new Book(102, "Spring MVC in Action", "Nikhil Rao", 620.00));
        bookList.add(new Book(103, "Algorithms for Builders", "Maya Iyer", 710.75));
    }

    @GetMapping("/welcome")
    public String welcome(){
        return "Welcome to KLU Library API";
    }

    @GetMapping("/count")
    public int countBooks(){
        return bookList.size();
    }

    @GetMapping("/price")
    public double bookPrice(){
        if (bookList.isEmpty()) {
            return 0.0;
        }

        double total = 0.0;
        for (Book book : bookList) {
            total += book.getPrice();
        }
        return Math.round((total / bookList.size()) * 100.0) / 100.0;
    }

    @GetMapping("/books")
    public List<String> getBooks(){
        return bookList.stream()
                .map(book -> book.getId() + " - " + book.getTitle())
                .collect(Collectors.toList());
    }

    @GetMapping("/books/{id}")
    public ResponseEntity<?> getBookById(@PathVariable int id){
        for (Book book : bookList) {
            if (book.getId() == id) {
                return ResponseEntity.ok(book);
            }
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Book with ID " + id + " was not found");
    }

    @GetMapping("/search")
    public List<Book> searchBook(@RequestParam String title){
        String query = title == null ? "" : title.trim().toLowerCase(Locale.ROOT);
        return bookList.stream()
                .filter(book -> book.getTitle().toLowerCase(Locale.ROOT).contains(query))
                .collect(Collectors.toList());
    }

    @GetMapping("/author/{name}")
    public List<Book> getAuthor(@PathVariable String name){
        String authorName = name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
        return bookList.stream()
                .filter(book -> book.getAuthor().toLowerCase(Locale.ROOT).contains(authorName))
                .collect(Collectors.toList());
    }

    @PostMapping("/addbook")
    public ResponseEntity<String> addBook(@RequestBody Book book){
        if (book.getId() <= 0) {
            return ResponseEntity.badRequest().body("Book ID must be greater than zero");
        }
        if (book.getTitle() == null || book.getTitle().isBlank()) {
            return ResponseEntity.badRequest().body("Book title is required");
        }
        if (book.getAuthor() == null || book.getAuthor().isBlank()) {
            return ResponseEntity.badRequest().body("Author name is required");
        }
        if (book.getPrice() < 0) {
            return ResponseEntity.badRequest().body("Price cannot be negative");
        }

        boolean duplicate = bookList.stream().anyMatch(existing -> existing.getId() == book.getId());
        if (duplicate) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Book with ID " + book.getId() + " already exists");
        }

        bookList.add(book);
        return ResponseEntity.status(HttpStatus.CREATED).body("Book added successfully");
    }

    @GetMapping("/viewbooks")
    public List<Book> viewBooks(){
        return bookList.stream()
                .sorted(Comparator.comparingInt(Book::getId))
                .collect(Collectors.toList());
    }
}