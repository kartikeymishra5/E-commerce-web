package com.example.demo.controller;

import com.example.demo.dto.cart.AddToCartRequest;
import com.example.demo.dto.cart.CartResponse;
import com.example.demo.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@Tag(name = "Cart", description = "Cart management")
public class CartController {

    private final CartService cartService;

    @PostMapping("/items")
    @Operation(summary = "Add a product to the cart")
    public ResponseEntity<CartResponse> addItem(Authentication authentication, @Valid @RequestBody AddToCartRequest request) {
        return ResponseEntity.ok(cartService.addItem(authentication.getName(), request));
    }

    @DeleteMapping("/items/{productId}")
    @Operation(summary = "Remove a product from the cart")
    public ResponseEntity<CartResponse> removeItem(Authentication authentication, @PathVariable Long productId) {
        return ResponseEntity.ok(cartService.removeItem(authentication.getName(), productId));
    }

    @GetMapping
    @Operation(summary = "View cart items")
    public ResponseEntity<CartResponse> getCart(Authentication authentication) {
        return ResponseEntity.ok(cartService.getCart(authentication.getName()));
    }
}
