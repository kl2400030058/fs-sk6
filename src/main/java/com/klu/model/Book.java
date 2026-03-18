package com.klu.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Book {

    private int id;
    private String title;
    private String author;
    private double price;

    public Book(){}

    public Book(int id,String title,String author,double price){
        this.id=id;
        this.title=normalize(title);
        this.author=normalize(author);
        this.price=roundToTwo(price);
    }

    public int getId(){ return id; }
    public void setId(int id){ this.id=id; }

    public String getTitle(){ return title; }
    public void setTitle(String title){ this.title=normalize(title); }

    public String getAuthor(){ return author; }
    public void setAuthor(String author){ this.author=normalize(author); }

    public double getPrice(){ return price; }
    public void setPrice(double price){ this.price=roundToTwo(price); }

    private static String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    private static double roundToTwo(double value) {
        return BigDecimal.valueOf(value)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }
}