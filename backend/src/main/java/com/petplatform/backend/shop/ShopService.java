package com.petplatform.backend.shop;

import com.petplatform.backend.common.*;
import com.petplatform.backend.entity.*;
import com.petplatform.backend.repository.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ShopService {
    private final ProductRepository products;
    private final ProductTagRepository productTags;
    private final ProductParamRepository productParams;
    private final FavoriteProductRepository favoriteProducts;
    private final CartItemRepository cartItems;
    private final OrderRepository orders;
    private final OrderItemRepository orderItems;

    public ShopService(
            ProductRepository products,
            ProductTagRepository productTags,
            ProductParamRepository productParams,
            FavoriteProductRepository favoriteProducts,
            CartItemRepository cartItems,
            OrderRepository orders,
            OrderItemRepository orderItems
    ) {
        this.products = products;
        this.productTags = productTags;
        this.productParams = productParams;
        this.favoriteProducts = favoriteProducts;
        this.cartItems = cartItems;
        this.orders = orders;
        this.orderItems = orderItems;
    }

    public PageResponse<Dtos.ProductResponse> list(ProductCategory category, String keyword, int page, int size) {
        var pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), Sort.by(Sort.Direction.DESC, "sales"));
        var result = products.search(category, normalizeKeyword(keyword), pageable);
        return new PageResponse<>(result.getContent().stream().map(this::toProductResponse).toList(), page, size, result.getTotalElements());
    }

    public Dtos.ProductResponse detail(Long id) {
        return toProductResponse(requireProduct(id));
    }

    @Transactional
    public Dtos.ProductResponse toggleFavorite(Long id) {
        var product = requireProduct(id);
        var existing = favoriteProducts.findByUserIdAndProductId(Defaults.DEFAULT_USER_ID, id);
        if (existing.isPresent()) {
            favoriteProducts.delete(existing.get());
        } else {
            var favorite = new FavoriteProductEntity();
            favorite.userId = Defaults.DEFAULT_USER_ID;
            favorite.productId = id;
            favorite.createdAt = LocalDateTime.now();
            favoriteProducts.save(favorite);
        }
        return toProductResponse(product);
    }

    public List<Dtos.ProductResponse> favoriteProductList() {
        return favoriteProducts.findByUserIdOrderByCreatedAtDesc(Defaults.DEFAULT_USER_ID).stream()
                .map(item -> products.findById(item.productId).orElse(null))
                .filter(product -> product != null)
                .map(this::toProductResponse)
                .toList();
    }

    public List<Dtos.CartLineResponse> cart() {
        return cartItems.findByUserIdOrderByIdAsc(Defaults.DEFAULT_USER_ID).stream()
                .map(this::toCartLineResponse)
                .toList();
    }

    @Transactional
    public List<Dtos.CartLineResponse> addToCart(Dtos.CartItemRequest request) {
        var product = requireProduct(request.productId());
        var item = cartItems.findByUserIdAndProductId(Defaults.DEFAULT_USER_ID, product.id).orElseGet(() -> {
            var created = new CartItemEntity();
            created.userId = Defaults.DEFAULT_USER_ID;
            created.productId = product.id;
            created.quantity = 0;
            created.selected = true;
            return created;
        });
        item.quantity = validateQuantity(product, item.quantity + request.quantity());
        item.selected = true;
        cartItems.save(item);
        return cart();
    }

    @Transactional
    public List<Dtos.CartLineResponse> updateCart(Long productId, Dtos.CartUpdateRequest request) {
        var item = cartItems.findByUserIdAndProductId(Defaults.DEFAULT_USER_ID, productId)
                .orElseThrow(() -> BusinessException.notFound("购物车商品不存在"));
        if (request.quantity() != null) {
            item.quantity = validateQuantity(requireProduct(productId), request.quantity());
        }
        if (request.selected() != null) {
            item.selected = request.selected();
        }
        return cart();
    }

    @Transactional
    public List<Dtos.CartLineResponse> selectAll(boolean selected) {
        var items = cartItems.findByUserIdOrderByIdAsc(Defaults.DEFAULT_USER_ID);
        items.forEach(item -> item.selected = selected);
        return cart();
    }

    @Transactional
    public List<Dtos.CartLineResponse> removeCartItems(Dtos.CartDeleteRequest request) {
        var productIds = request.productIds() == null ? List.<Long>of() : request.productIds();
        if (!productIds.isEmpty()) {
            cartItems.deleteByUserIdAndProductIdIn(Defaults.DEFAULT_USER_ID, productIds);
        }
        return cart();
    }

    @Transactional
    public Dtos.OrderResponse checkoutSelected() {
        var selectedLines = cartItems.findByUserIdOrderByIdAsc(Defaults.DEFAULT_USER_ID).stream()
                .filter(item -> item.selected)
                .toList();
        if (selectedLines.isEmpty()) {
            throw BusinessException.badRequest("请选择要结算的商品");
        }
        var order = createOrder(selectedLines.stream().map(this::toOrderItemDraft).toList());
        cartItems.deleteByUserIdAndProductIdIn(
                Defaults.DEFAULT_USER_ID,
                selectedLines.stream().map(item -> item.productId).toList()
        );
        return toOrderResponse(order);
    }

    @Transactional
    public Dtos.OrderResponse buyNow(Dtos.BuyNowRequest request) {
        var product = requireProduct(request.productId());
        var quantity = validateQuantity(product, request.quantity());
        return toOrderResponse(createOrder(List.of(new OrderItemDraft(product, quantity))));
    }

    public List<Dtos.OrderResponse> orders() {
        return orders.findByUserIdOrderByCreatedAtDesc(Defaults.DEFAULT_USER_ID).stream()
                .map(this::toOrderResponse)
                .toList();
    }

    @Transactional
    public Dtos.OrderResponse completeOrder(Long id) {
        var order = requireOrder(id);
        order.status = OrderStatus.completed;
        return toOrderResponse(order);
    }

    @Transactional
    public void deleteOrder(Long id) {
        var order = requireOrder(id);
        orderItems.deleteByOrderId(order.id);
        orders.delete(order);
    }

    Dtos.ProductResponse toProductResponse(ProductEntity product) {
        var tags = productTags.findByProductIdOrderBySortOrderAsc(product.id).stream().map(tag -> tag.tag).toList();
        var params = productParams.findByProductIdOrderBySortOrderAsc(product.id).stream()
                .map(param -> new Dtos.ProductParamResponse(param.label, param.value))
                .toList();
        return new Dtos.ProductResponse(
                String.valueOf(product.id),
                product.name,
                product.category,
                product.image,
                product.price,
                product.sales,
                product.stock,
                product.desc,
                tags,
                params,
                favoriteProducts.existsByUserIdAndProductId(Defaults.DEFAULT_USER_ID, product.id)
        );
    }

    private Dtos.CartLineResponse toCartLineResponse(CartItemEntity item) {
        var product = requireProduct(item.productId);
        return new Dtos.CartLineResponse(
                String.valueOf(item.productId),
                item.quantity,
                item.selected,
                toProductResponse(product),
                product.price.multiply(BigDecimal.valueOf(item.quantity))
        );
    }

    private Dtos.OrderResponse toOrderResponse(OrderEntity order) {
        var lines = orderItems.findByOrderIdOrderByIdAsc(order.id).stream()
                .map(item -> new Dtos.OrderLineResponse(
                        String.valueOf(item.productId),
                        item.name,
                        item.image,
                        item.price,
                        item.quantity
                ))
                .toList();
        return new Dtos.OrderResponse(String.valueOf(order.id), lines, order.total, order.status, order.createdAt.toString());
    }

    private OrderEntity createOrder(List<OrderItemDraft> drafts) {
        var order = new OrderEntity();
        order.userId = Defaults.DEFAULT_USER_ID;
        order.status = OrderStatus.pending;
        order.createdAt = LocalDateTime.now();
        order.total = drafts.stream()
                .map(item -> item.product.price.multiply(BigDecimal.valueOf(item.quantity)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        orders.save(order);

        var items = drafts.stream().map(draft -> {
            var item = new OrderItemEntity();
            item.orderId = order.id;
            item.productId = draft.product.id;
            item.name = draft.product.name;
            item.image = draft.product.image;
            item.price = draft.product.price;
            item.quantity = draft.quantity;
            return item;
        }).toList();
        orderItems.saveAll(items);
        return order;
    }

    private OrderItemDraft toOrderItemDraft(CartItemEntity item) {
        var product = requireProduct(item.productId);
        validateQuantity(product, item.quantity);
        return new OrderItemDraft(product, item.quantity);
    }

    private ProductEntity requireProduct(Long id) {
        return products.findById(id).orElseThrow(() -> BusinessException.notFound("商品不存在"));
    }

    private OrderEntity requireOrder(Long id) {
        var order = orders.findById(id).orElseThrow(() -> BusinessException.notFound("订单不存在"));
        if (!Defaults.DEFAULT_USER_ID.equals(order.userId)) {
            throw BusinessException.badRequest("只能操作自己的订单");
        }
        return order;
    }

    private int validateQuantity(ProductEntity product, int quantity) {
        if (quantity < 1) {
            throw BusinessException.badRequest("商品数量不能小于 1");
        }
        if (quantity > product.stock) {
            throw BusinessException.badRequest("商品库存不足");
        }
        return Math.min(quantity, 99);
    }

    private String normalizeKeyword(String keyword) {
        return keyword == null || keyword.isBlank() ? null : keyword.trim();
    }

    private record OrderItemDraft(ProductEntity product, int quantity) {
    }
}
