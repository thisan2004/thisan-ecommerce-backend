package com.thisanecommerce.service;

import com.thisanecommerce.dto.CreateOrderRequest;
import com.thisanecommerce.dto.OrderItemResponse;
import com.thisanecommerce.dto.OrderResponse;
import com.thisanecommerce.entity.Address;
import com.thisanecommerce.entity.Cart;
import com.thisanecommerce.entity.CartItem;
import com.thisanecommerce.entity.Order;
import com.thisanecommerce.entity.OrderItem;
import com.thisanecommerce.entity.Product;
import com.thisanecommerce.entity.User;
import com.thisanecommerce.exception.BadRequestException;
import com.thisanecommerce.exception.ResourceNotFoundException;
import com.thisanecommerce.repository.AddressRepository;
import com.thisanecommerce.repository.CartItemRepository;
import com.thisanecommerce.repository.CartRepository;
import com.thisanecommerce.repository.OrderItemRepository;
import com.thisanecommerce.repository.OrderRepository;
import com.thisanecommerce.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final AddressRepository addressRepository;

    public OrderService(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            UserRepository userRepository,
            AddressRepository addressRepository
    ) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
        this.addressRepository = addressRepository;
    }

    @Transactional
    public OrderResponse placeOrder(String email, CreateOrderRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));

        Address address = addressRepository.findById(request.getAddressId())
                .orElseThrow(() -> new ResourceNotFoundException("Address not found with id: " + request.getAddressId()));

        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new BadRequestException("Cart is empty"));

        List<CartItem> cartItems = cartItemRepository.findByCartId(cart.getId());
        if (cartItems.isEmpty()) {
            throw new BadRequestException("Cannot place order with an empty cart");
        }

        BigDecimal originalSubtotal = BigDecimal.ZERO;
        BigDecimal sellingSubtotal = BigDecimal.ZERO;
        List<OrderItem> pendingOrderItems = new ArrayList<>();

        for (CartItem cartItem : cartItems) {
            Product product = cartItem.getProduct();
            BigDecimal originalPrice = resolveOriginalPrice(product);
            BigDecimal sellingPrice = resolveSellingPrice(product);
            int qty = cartItem.getQuantity() != null ? cartItem.getQuantity() : 1;
            BigDecimal lineTotal = sellingPrice.multiply(BigDecimal.valueOf(qty));

            originalSubtotal = originalSubtotal.add(originalPrice.multiply(BigDecimal.valueOf(qty)));
            sellingSubtotal = sellingSubtotal.add(lineTotal);

            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setProductNameSnapshot(product != null && product.getName() != null ? product.getName() : "Product");
            orderItem.setBrandSnapshot(product != null && product.getBrand() != null ? product.getBrand() : "Generic");
            orderItem.setQuantity(qty);
            orderItem.setUnitOriginalPrice(originalPrice);
            orderItem.setUnitSellingPrice(sellingPrice);
            orderItem.setLineTotal(lineTotal);
            pendingOrderItems.add(orderItem);
        }

        BigDecimal productDiscount = originalSubtotal.subtract(sellingSubtotal).max(BigDecimal.ZERO);
        BigDecimal couponDiscount = BigDecimal.ZERO;
        BigDecimal deliveryCharge = BigDecimal.ZERO;
        BigDecimal totalAmount = sellingSubtotal.subtract(couponDiscount).add(deliveryCharge);

        Order order = new Order();
        order.setOrderNumber("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        order.setUser(user);
        order.setAddress(address);
        order.setSubtotalAmount(sellingSubtotal);
        order.setProductDiscountAmount(productDiscount);
        order.setCouponDiscountAmount(couponDiscount);
        order.setDeliveryCharge(deliveryCharge);
        order.setTotalAmount(totalAmount);
        order.setStatus("PLACED");
        Order savedOrder = orderRepository.save(order);

        List<OrderItemResponse> itemResponses = new ArrayList<>();
        for (OrderItem oi : pendingOrderItems) {
            oi.setOrder(s   avedOrder);
            OrderItem savedItem = orderItemRepository.save(oi);

            OrderItemResponse itemRes = new OrderItemResponse();
            itemRes.setId(savedItem.getId());
            if (savedItem.getProduct() != null) {
                itemRes.setProductId(savedItem.getProduct().getId());
                itemRes.setProductName(savedItem.getProductNameSnapshot());
            }
            itemRes.setUnitPrice(savedItem.getUnitSellingPrice());
            itemRes.setQuantity(savedItem.getQuantity());
            itemRes.setLineTotal(savedItem.getLineTotal());
            itemResponses.add(itemRes);
        }

        cartItemRepository.deleteAll(cartItems);

        OrderResponse response = new OrderResponse();
        response.setId(savedOrder.getId());
        response.setOrderNumber(savedOrder.getOrderNumber());
        response.setUserId(user.getId());
        response.setStatus(savedOrder.getStatus());
        response.setSubtotalAmount(savedOrder.getSubtotalAmount());
        response.setDiscountAmount(productDiscount.add(couponDiscount));
        response.setShippingAmount(savedOrder.getDeliveryCharge());
        response.setTotalAmount(savedOrder.getTotalAmount());
        response.setPaymentMethod(request.getPaymentMethod());
        response.setPaymentStatus("PENDING");
        response.setCreatedAt(Instant.now());
        response.setItems(itemResponses);
        return response;
    }

    public List<OrderResponse> getOrdersByUserEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));

        return orderRepository.findByUserId(user.getId()).stream()
                .map(order -> {
                    BigDecimal totalDiscount = safe(order.getProductDiscountAmount()).add(safe(order.getCouponDiscountAmount()));
                    OrderResponse res = new OrderResponse();
                    res.setId(order.getId());
                    res.setOrderNumber(order.getOrderNumber());
                    res.setUserId(user.getId());
                    res.setStatus(order.getStatus());
                    res.setSubtotalAmount(order.getSubtotalAmount());
                    res.setDiscountAmount(totalDiscount);
                    res.setShippingAmount(safe(order.getDeliveryCharge()));
                    res.setTotalAmount(order.getTotalAmount());
                    res.setItems(new ArrayList<>());
                    return res;
                })
                .toList();
    }

    private BigDecimal safe(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    private BigDecimal resolveOriginalPrice(Product product) {
        if (product == null || product.getOriginalPrice() == null) {
            return BigDecimal.ZERO;
        }
        return product.getOriginalPrice();
    }

    private BigDecimal resolveSellingPrice(Product product) {
        if (product == null) {
            return BigDecimal.ZERO;
        }
        if (product.getSellingPrice() != null && product.getSellingPrice().compareTo(BigDecimal.ZERO) > 0) {
            return product.getSellingPrice();
        }
        return resolveOriginalPrice(product);
    }
}