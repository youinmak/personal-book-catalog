package com.personalbookcatalog.catalog;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

/**
 * Service handling order placement and validation.
 */
@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final BookRepository bookRepository;
    private final CartService cartService;

    public OrderService(OrderRepository orderRepository, BookRepository bookRepository, CartService cartService) {
        this.orderRepository = orderRepository;
        this.bookRepository = bookRepository;
        this.cartService = cartService;
    }

    /**
     * Places an order from the user's current shopping cart.
     */
    @Transactional
    public Order placeOrder(String name, String email, String address, String phone) {
        Cart cart = cartService.getCart();
        if (cart.getItems().isEmpty()) {
            throw new IllegalStateException("Cannot place an order with an empty cart.");
        }

        Order order = new Order();
        order.setCustomerName(name);
        order.setCustomerEmail(email);
        order.setShippingAddress(address);
        order.setPhoneNumber(phone);
        order.setTotalAmount(cart.getTotalPrice());

        for (CartItem item : cart.getItems()) {
            Book book = bookRepository.findById(item.getBookId())
                    .orElseThrow(() -> new IllegalArgumentException("Book not found: " + item.getBookNameEn()));

            if (book.getStockQuantity() < item.getQuantity()) {
                throw new IllegalStateException("Insufficient stock for book: " + book.getBookNameEn() 
                        + ". Available: " + book.getStockQuantity());
            }

            // Decrement inventory
            book.setStockQuantity(book.getStockQuantity() - item.getQuantity());
            bookRepository.save(book);

            OrderItem orderItem = new OrderItem();
            orderItem.setBookId(book.getId());
            orderItem.setBookNameEn(book.getBookNameEn());
            orderItem.setPrice(book.getPrice());
            orderItem.setQuantity(item.getQuantity());

            order.addItem(orderItem);
        }

        Order savedOrder = orderRepository.save(order);
        cartService.clearCart();
        return savedOrder;
    }

    /**
     * Lists all orders (for storefront summary or admin purposes).
     */
    @Transactional(readOnly = true)
    public List<Order> findAllOrders() {
        return orderRepository.findAll();
    }
}
