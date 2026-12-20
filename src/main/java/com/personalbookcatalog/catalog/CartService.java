package com.personalbookcatalog.catalog;

/**
 * Service interface for managing the shopping cart.
 */
public interface CartService {

    /**
     * Retrieves the current cart.
     */
    Cart getCart();

    /**
     * Adds a book with the specified quantity to the cart.
     */
    void addToCart(Long bookId, int quantity);

    /**
     * Updates the quantity of a book in the cart.
     */
    void updateQuantity(Long bookId, int quantity);

    /**
     * Removes a book from the cart.
     */
    void removeFromCart(Long bookId);

    /**
     * Clears all items in the cart.
     */
    void clearCart();
}
