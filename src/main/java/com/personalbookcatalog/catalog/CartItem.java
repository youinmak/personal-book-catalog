package com.personalbookcatalog.catalog;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Represents a single line item in the shopping cart.
 */
public class CartItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long bookId;
    private String bookNameEn;
    private String authorNameEn;
    private BigDecimal price;
    private int quantity;
    private String imageUrl;

    public CartItem() {}

    public CartItem(Long bookId, String bookNameEn, String authorNameEn, BigDecimal price, int quantity, String imageUrl) {
        this.bookId = bookId;
        this.bookNameEn = bookNameEn;
        this.authorNameEn = authorNameEn;
        this.price = price;
        this.quantity = quantity;
        this.imageUrl = imageUrl;
    }

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public String getBookNameEn() {
        return bookNameEn;
    }

    public void setBookNameEn(String bookNameEn) {
        this.bookNameEn = bookNameEn;
    }

    public String getAuthorNameEn() {
        return authorNameEn;
    }

    public void setAuthorNameEn(String authorNameEn) {
        this.authorNameEn = authorNameEn;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public BigDecimal getSubtotal() {
        return price != null ? price.multiply(BigDecimal.valueOf(quantity)) : BigDecimal.ZERO;
    }
}
