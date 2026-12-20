package com.personalbookcatalog.catalog;

import org.springframework.stereotype.Service;
import jakarta.servlet.http.HttpSession;

/**
 * Session-based implementation of CartService.
 */
@Service
public class SessionCartService implements CartService {

    private static final String CART_SESSION_KEY = "shopping_cart";
    private final HttpSession session;
    private final BookRepository bookRepository;

    public SessionCartService(HttpSession session, BookRepository bookRepository) {
        this.session = session;
        this.bookRepository = bookRepository;
    }

    @Override
    public Cart getCart() {
        Cart cart = (Cart) session.getAttribute(CART_SESSION_KEY);
        if (cart == null) {
            cart = new Cart();
            session.setAttribute(CART_SESSION_KEY, cart);
        }
        return cart;
    }

    @Override
    public void addToCart(Long bookId, int quantity) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found for id: " + bookId));
        Cart cart = getCart();
        cart.addItem(book, quantity);
        session.setAttribute(CART_SESSION_KEY, cart);
    }

    @Override
    public void updateQuantity(Long bookId, int quantity) {
        Cart cart = getCart();
        cart.updateQuantity(bookId, quantity);
        session.setAttribute(CART_SESSION_KEY, cart);
    }

    @Override
    public void removeFromCart(Long bookId) {
        Cart cart = getCart();
        cart.removeItem(bookId);
        session.setAttribute(CART_SESSION_KEY, cart);
    }

    @Override
    public void clearCart() {
        Cart cart = getCart();
        cart.clear();
        session.setAttribute(CART_SESSION_KEY, cart);
    }
}
