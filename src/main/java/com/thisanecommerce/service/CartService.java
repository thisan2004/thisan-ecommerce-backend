package com.thisanecommerce.service;

import com.thisanecommerce.dto.AddToCartRequest;
import com.thisanecommerce.dto.CartItemResponse;
import com.thisanecommerce.dto.CartResponse;
import com.thisanecommerce.entity.Cart;
import com.thisanecommerce.entity.CartItem;
import com.thisanecommerce.entity.Product;
import com.thisanecommerce.entity.User;
import com.thisanecommerce.exception.ResourceNotFoundException;
import com.thisanecommerce.repository.CartItemRepository;
import com.thisanecommerce.repository.CartRepository;
import com.thisanecommerce.repository.ProductRepository;
import com.thisanecommerce.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public CartService(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            ProductRepository productRepository,
            UserRepository userRepository
    ) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public CartResponse getCartByUserEmail(String email) {
        User user = findUserByEmail(email);
        Cart cart = getOrCreateCart(user);
        return buildCartResponse(cart, user.getId());
    }

    @Transactional
    public CartResponse addItem(String email, AddToCartRequest request) {
        User user = findUserByEmail(email);
        Cart cart = getOrCreateCart(user);

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + request.getProductId()));

        CartItem item = cartItemRepository.findByCartIdAndProductId(cart.getId(), product.getId())
                .orElseGet(() -> {
                    CartItem newItem = new CartItem();
                    newItem.setCart(cart);
                    newItem.setProduct(product);
                    newItem.setQuantity(0);
                    return newItem;
                });

        item.setQuantity(item.getQuantity() + request.getQuantity());
        cartItemRepository.save(item);

        return buildCartResponse(cart, user.getId());
    }

    @Transactional
    public CartResponse removeItem(String email, Long cartItemId) {
        User user = findUserByEmail(email);
        Cart cart = getOrCreateCart(user);

        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found with id: " + cartItemId));

        if (item.getCart() != null && !item.getCart().getId().equals(cart.getId())) {
            throw new ResourceNotFoundException("Cart item not found in user's cart");
        }

        cartItemRepository.delete(item);
        return buildCartResponse(cart, user.getId());
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    private Cart getOrCreateCart(User user) {
        return cartRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    Cart newCart = new Cart();
                    newCart.setUser(user);
                    return cartRepository.save(newCart);
                });
    }

    private BigDecimal resolveUnitPrice(Product product) {
        if (product == null) {
            return BigDecimal.ZERO;
        }
        if (product.getSellingPrice() != null && product.getSellingPrice().compareTo(BigDecimal.ZERO) > 0) {
            return product.getSellingPrice();
        }
        return product.getOriginalPrice() != null ? product.getOriginalPrice() : BigDecimal.ZERO;
    }

    private CartResponse buildCartResponse(Cart cart, Long userId) {
        List<CartItem> items = cartItemRepository.findByCartId(cart.getId());
        List<CartItemResponse> itemResponses = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        int totalItems = 0;

        for (CartItem item : items) {
            Product p = item.getProduct();
            BigDecimal price = resolveUnitPrice(p);
            BigDecimal lineTotal = price.multiply(BigDecimal.valueOf(item.getQuantity()));

            CartItemResponse itemRes = new CartItemResponse();
            itemRes.setId(item.getId());
            if (p != null) {
                itemRes.setProductId(p.getId());
                itemRes.setProductName(p.getName());
                itemRes.setProductSlug(p.getSlug());
            }
            itemRes.setUnitPrice(price);
            itemRes.setQuantity(item.getQuantity());
            itemRes.setLineTotal(lineTotal);

            itemResponses.add(itemRes);
            subtotal = subtotal.add(lineTotal);
            totalItems += item.getQuantity();
        }

        CartResponse response = new CartResponse();
        response.setCartId(cart.getId());
        response.setUserId(userId);
        response.setItems(itemResponses);
        response.setTotalItems(totalItems);
        response.setSubtotal(subtotal);
        return response;
    }
}