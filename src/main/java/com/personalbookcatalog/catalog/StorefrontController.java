package com.personalbookcatalog.catalog;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller for customer storefront operations (browsing, cart, checkout).
 */
@Controller
@RequestMapping
public class StorefrontController {

    private final BookService bookService;
    private final CartService cartService;
    private final OrderService orderService;

    public StorefrontController(BookService bookService, CartService cartService, OrderService orderService) {
        this.bookService = bookService;
        this.cartService = cartService;
        this.orderService = orderService;
    }

    /**
     * Storefront home - lists books for sale.
     */
    @GetMapping({"/", "/shop"})
    public String getStorefrontPage(
            @RequestParam(name = "query", required = false) String query,
            Model model) {
        model.addAttribute("books", bookService.findAll());
        model.addAttribute("cart", cartService.getCart());
        model.addAttribute("query", query);
        return "storefront";
    }

    /**
     * Shopping cart page.
     */
    @GetMapping("/shop/cart")
    public String getCartPage(Model model) {
        model.addAttribute("cart", cartService.getCart());
        return "cart";
    }

    /**
     * Add item to shopping cart.
     */
    @PostMapping("/shop/cart/add")
    public String addToCart(
            @RequestParam("bookId") Long bookId,
            @RequestParam(name = "quantity", defaultValue = "1") int quantity,
            RedirectAttributes redirectAttributes) {
        try {
            cartService.addToCart(bookId, quantity);
            redirectAttributes.addFlashAttribute("successMessage", "Item added to cart.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/shop/cart";
    }

    /**
     * Update item quantity in shopping cart.
     */
    @PostMapping("/shop/cart/update")
    public String updateQuantity(
            @RequestParam("bookId") Long bookId,
            @RequestParam("quantity") int quantity,
            RedirectAttributes redirectAttributes) {
        try {
            cartService.updateQuantity(bookId, quantity);
            redirectAttributes.addFlashAttribute("successMessage", "Cart updated.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/shop/cart";
    }

    /**
     * Remove item from shopping cart.
     */
    @PostMapping("/shop/cart/remove")
    public String removeFromCart(
            @RequestParam("bookId") Long bookId,
            RedirectAttributes redirectAttributes) {
        cartService.removeFromCart(bookId);
        redirectAttributes.addFlashAttribute("successMessage", "Item removed from cart.");
        return "redirect:/shop/cart";
    }

    /**
     * Checkout page.
     */
    @GetMapping("/shop/checkout")
    public String getCheckoutPage(Model model, RedirectAttributes redirectAttributes) {
        Cart cart = cartService.getCart();
        if (cart.getItems().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Your cart is empty. Add some books first.");
            return "redirect:/";
        }
        model.addAttribute("cart", cart);
        return "checkout";
    }

    /**
     * Process checkout form.
     */
    @PostMapping("/shop/checkout")
    public String processCheckout(
            @RequestParam("customerName") String customerName,
            @RequestParam("customerEmail") String customerEmail,
            @RequestParam("shippingAddress") String shippingAddress,
            @RequestParam("phoneNumber") String phoneNumber,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            Order order = orderService.placeOrder(customerName, customerEmail, shippingAddress, phoneNumber);
            redirectAttributes.addFlashAttribute("successMessage", "Order placed successfully!");
            return "redirect:/shop/checkout/success?orderId=" + order.getId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/shop/checkout";
        }
    }

    /**
     * Checkout success page.
     */
    @GetMapping("/shop/checkout/success")
    public String getSuccessPage(@RequestParam("orderId") Long orderId, Model model) {
        model.addAttribute("orderId", orderId);
        return "success";
    }

    /**
     * Display recent orders.
     */
    @GetMapping("/shop/orders")
    public String getOrdersPage(Model model) {
        model.addAttribute("orders", orderService.findAllOrders());
        return "orders";
    }
}
