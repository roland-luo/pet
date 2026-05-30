package com.petplatform.backend.shop;

import com.petplatform.backend.common.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ShopController {
    private final ShopService shop;

    public ShopController(ShopService shop) {
        this.shop = shop;
    }

    @GetMapping("/products")
    public ApiResponse<PageResponse<Dtos.ProductResponse>> products(
            @RequestParam(required = false) ProductCategory category,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ApiResponse.ok(shop.list(category, keyword, page, size));
    }

    @GetMapping("/products/{id}")
    public ApiResponse<Dtos.ProductResponse> product(@PathVariable Long id) {
        return ApiResponse.ok(shop.detail(id));
    }

    @PostMapping("/products/{id}/favorite")
    public ApiResponse<Dtos.ProductResponse> favoriteProduct(@PathVariable Long id) {
        return ApiResponse.ok(shop.toggleFavorite(id));
    }

    @GetMapping("/cart")
    public ApiResponse<List<Dtos.CartLineResponse>> cart() {
        return ApiResponse.ok(shop.cart());
    }

    @PostMapping("/cart/items")
    public ApiResponse<List<Dtos.CartLineResponse>> addToCart(@Valid @RequestBody Dtos.CartItemRequest request) {
        return ApiResponse.ok(shop.addToCart(request));
    }

    @PutMapping("/cart/items/{productId}")
    public ApiResponse<List<Dtos.CartLineResponse>> updateCart(@PathVariable Long productId, @Valid @RequestBody Dtos.CartUpdateRequest request) {
        return ApiResponse.ok(shop.updateCart(productId, request));
    }

    @PutMapping("/cart/select-all")
    public ApiResponse<List<Dtos.CartLineResponse>> selectAll(@RequestParam boolean selected) {
        return ApiResponse.ok(shop.selectAll(selected));
    }

    @DeleteMapping("/cart/items")
    public ApiResponse<List<Dtos.CartLineResponse>> removeCartItems(@RequestBody Dtos.CartDeleteRequest request) {
        return ApiResponse.ok(shop.removeCartItems(request));
    }

    @PostMapping("/orders/checkout")
    public ApiResponse<Dtos.OrderResponse> checkoutSelected() {
        return ApiResponse.ok(shop.checkoutSelected());
    }

    @PostMapping("/orders/buy-now")
    public ApiResponse<Dtos.OrderResponse> buyNow(@Valid @RequestBody Dtos.BuyNowRequest request) {
        return ApiResponse.ok(shop.buyNow(request));
    }

    @GetMapping("/orders")
    public ApiResponse<List<Dtos.OrderResponse>> orders() {
        return ApiResponse.ok(shop.orders());
    }

    @PostMapping("/orders/{id}/complete")
    public ApiResponse<Dtos.OrderResponse> completeOrder(@PathVariable Long id) {
        return ApiResponse.ok(shop.completeOrder(id));
    }

    @DeleteMapping("/orders/{id}")
    public ApiResponse<Void> deleteOrder(@PathVariable Long id) {
        shop.deleteOrder(id);
        return ApiResponse.ok();
    }
}
