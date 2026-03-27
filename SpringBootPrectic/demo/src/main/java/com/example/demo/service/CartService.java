package com.example.demo.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.example.demo.dto.cart.AddToCartRequest;
import com.example.demo.dto.cart.CartItemResponse;
import com.example.demo.dto.cart.CartResponse;
import com.example.demo.entity.AppUser;
import com.example.demo.entity.CartItem;
import com.example.demo.entity.Product;
import com.example.demo.exception.BadRequestException;
import com.example.demo.exception.InsufficientStockException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.AppUserRepository;
import com.example.demo.repository.CartItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final AppUserRepository userRepository;
    private final ProductService productService;

    @Transactional
    public CartResponse addItem(String email, AddToCartRequest request) {
        AppUser user = findUser(email);
        Product product = productService.findProduct(request.productId());
        int requestedQuantity = request.quantity();

        CartItem cartItem = cartItemRepository.findByUser_IdAndProduct_Id(user.getId(), product.getId())
                .orElseGet(() -> CartItem.builder()
                        .user(user)
                        .product(product)
                        .quantity(0)
                        .createdAt(LocalDateTime.now())
                        .build());

        int newQuantity = cartItem.getQuantity() + requestedQuantity;
        if (newQuantity > product.getQuantity()) {
            throw new InsufficientStockException("Only " + product.getQuantity() + " units available for product id " + product.getId());
        }

        cartItem.setQuantity(newQuantity);
        cartItem.setUpdatedAt(LocalDateTime.now());
        cartItemRepository.save(cartItem);

        return getCart(email);
    }

    @Transactional
    public CartResponse removeItem(String email, Long productId) {
        AppUser user = findUser(email);
        CartItem cartItem = cartItemRepository.findByUser_IdAndProduct_Id(user.getId(), productId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found for product id: " + productId));
        cartItemRepository.delete(cartItem);
        return getCart(email);
    }

    @Transactional(readOnly = true)
    public CartResponse getCart(String email) {
        AppUser user = findUser(email);
        List<CartItemResponse> items = cartItemRepository.findAllByUser_IdOrderByUpdatedAtDesc(user.getId()).stream()
                .map(this::toResponse)
                .toList();

        BigDecimal total = items.stream()
                .map(CartItemResponse::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponse(user.getId(), items, total);
    }

    @Transactional
    public void clearCart(Long userId) {
        cartItemRepository.deleteAllByUser_Id(userId);
    }

    public List<CartItem> getCartEntities(Long userId) {
        return cartItemRepository.findAllByUser_IdOrderByUpdatedAtDesc(userId);
    }

    public AppUser findUser(String email) {
        return userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    private CartItemResponse toResponse(CartItem item) {
        BigDecimal lineTotal = item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
        return new CartItemResponse(
                item.getProduct().getId(),
                item.getProduct().getName(),
                item.getProduct().getPrice(),
                item.getQuantity(),
                lineTotal);
    }
}
