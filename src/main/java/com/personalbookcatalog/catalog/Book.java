package com.personalbookcatalog.catalog;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Persistent book entity for the personal catalog.
 */
@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 300)
    private String bookNameEn;

    @Column(length = 300)
    private String bookNameMr;

    @Column(nullable = false, length = 300)
    private String authorNameEn;

    @Column(length = 300)
    private String authorNameMr;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private ReadingStatus readingStatus;

    @Column(nullable = false, length = 120)
    private String bookLanguage;

    @Column(length = 120)
    private String location;

    @Column(nullable = false, precision = 10, scale = 2)
    private java.math.BigDecimal price = java.math.BigDecimal.ZERO;

    @Column(nullable = false)
    private Integer stockQuantity = 1;

    @Column(length = 500)
    private String imageUrl;

    @Column(columnDefinition = "TEXT")
    private String description;

    /**
     * Returns generated identifier of the book.
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets generated identifier of the book.
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Returns book title in English.
     */
    public String getBookNameEn() {
        return bookNameEn;
    }

    /**
     * Sets book title in English.
     */
    public void setBookNameEn(String bookNameEn) {
        this.bookNameEn = bookNameEn;
    }

    /**
     * Returns book title in Marathi.
     */
    public String getBookNameMr() {
        return bookNameMr;
    }

    /**
     * Sets book title in Marathi.
     */
    public void setBookNameMr(String bookNameMr) {
        this.bookNameMr = bookNameMr;
    }

    /**
     * Returns author name in English.
     */
    public String getAuthorNameEn() {
        return authorNameEn;
    }

    /**
     * Sets author name in English.
     */
    public void setAuthorNameEn(String authorNameEn) {
        this.authorNameEn = authorNameEn;
    }

    /**
     * Returns author name in Marathi.
     */
    public String getAuthorNameMr() {
        return authorNameMr;
    }

    /**
     * Sets author name in Marathi.
     */
    public void setAuthorNameMr(String authorNameMr) {
        this.authorNameMr = authorNameMr;
    }

    /**
     * Returns current reading status.
     */
    public ReadingStatus getReadingStatus() {
        return readingStatus;
    }

    /**
     * Sets current reading status.
     */
    public void setReadingStatus(ReadingStatus readingStatus) {
        this.readingStatus = readingStatus;
    }

    /**
     * Returns primary book language label.
     */
    public String getBookLanguage() {
        return bookLanguage;
    }

    /**
     * Sets primary book language label.
     */
    public void setBookLanguage(String bookLanguage) {
        this.bookLanguage = bookLanguage;
    }

    /**
     * Returns shelf/location label for the book.
     */
    public String getLocation() {
        return location;
    }

    /**
     * Sets shelf/location label for the book.
     */
    public void setLocation(String location) {
        this.location = location;
    }

    /**
     * Returns the price of the book.
     */
    public java.math.BigDecimal getPrice() {
        return price;
    }

    /**
     * Sets the price of the book.
     */
    public void setPrice(java.math.BigDecimal price) {
        this.price = price;
    }

    /**
     * Returns the available stock quantity.
     */
    public Integer getStockQuantity() {
        return stockQuantity;
    }

    /**
     * Sets the available stock quantity.
     */
    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    /**
     * Returns the image URL of the book cover.
     */
    public String getImageUrl() {
        return imageUrl;
    }

    /**
     * Sets the image URL of the book cover.
     */
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    /**
     * Returns the description/synopsis of the book.
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the description/synopsis of the book.
     */
    public void setDescription(String description) {
        this.description = description;
    }

}

