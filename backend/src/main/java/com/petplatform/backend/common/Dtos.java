package com.petplatform.backend.common;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

public final class Dtos {
    private Dtos() {
    }

    public record UserProfileResponse(String nickname, String avatar, String bio) {
    }

    public record UserProfileRequest(
            @NotBlank @Size(max = 40) String nickname,
            @NotBlank @Size(max = 800) String avatar,
            @NotBlank @Size(max = 120) String bio
    ) {
    }

    public record PostResponse(
            String id,
            String title,
            String content,
            PostCategory category,
            List<String> images,
            String authorName,
            String authorAvatar,
            String createdAt,
            int likes,
            boolean liked,
            boolean favorite,
            int views,
            boolean isMine
    ) {
    }

    public record PostRequest(
            @NotBlank @Size(max = 80) String title,
            @NotBlank @Size(max = 2000) String content,
            @NotNull PostCategory category,
            List<@NotBlank @Size(max = 800) String> images
    ) {
    }

    public record PostCommentResponse(
            String id,
            String postId,
            String content,
            String authorName,
            String authorAvatar,
            String createdAt,
            int likes,
            boolean liked,
            boolean isMine
    ) {
    }

    public record CommentRequest(@NotBlank @Size(max = 500) String content) {
    }

    public record ProductParamResponse(String label, String value) {
    }

    public record ProductResponse(
            String id,
            String name,
            ProductCategory category,
            String image,
            BigDecimal price,
            int sales,
            int stock,
            String desc,
            List<String> tags,
            List<ProductParamResponse> params,
            boolean favorite
    ) {
    }

    public record CartItemRequest(
            @NotNull Long productId,
            @Min(1) int quantity
    ) {
    }

    public record CartUpdateRequest(
            @Min(1) Integer quantity,
            Boolean selected
    ) {
    }

    public record CartDeleteRequest(List<@NotNull Long> productIds) {
    }

    public record CartLineResponse(
            String productId,
            int quantity,
            boolean selected,
            ProductResponse product,
            BigDecimal subtotal
    ) {
    }

    public record OrderLineResponse(
            String productId,
            String name,
            String image,
            BigDecimal price,
            int quantity
    ) {
    }

    public record OrderResponse(
            String id,
            List<OrderLineResponse> items,
            BigDecimal total,
            OrderStatus status,
            String createdAt
    ) {
    }

    public record BuyNowRequest(
            @NotNull Long productId,
            @Min(1) int quantity
    ) {
    }

    public record FavoriteResponse(List<PostResponse> posts, List<ProductResponse> products) {
    }

    public record PetProfileResponse(
            String id,
            String name,
            String species,
            String breed,
            String birthday,
            String weight,
            String vaccine,
            String deworm,
            String allergies,
            String avatar,
            String createdAt
    ) {
    }

    public record PetProfileRequest(
            @NotBlank @Size(max = 40) String name,
            @NotBlank @Size(max = 30) String species,
            @Size(max = 50) String breed,
            String birthday,
            @Size(max = 20) String weight,
            @Size(max = 200) String vaccine,
            @Size(max = 200) String deworm,
            @Size(max = 200) String allergies,
            @NotBlank @Size(max = 800) String avatar
    ) {
    }

    public record PetReminderResponse(
            String id,
            String petId,
            ReminderType type,
            String title,
            String date,
            String note,
            boolean done,
            String createdAt
    ) {
    }

    public record PetReminderRequest(
            @NotNull Long petId,
            @NotNull ReminderType type,
            @NotBlank @Size(max = 80) String title,
            @NotBlank String date,
            @Size(max = 200) String note,
            Boolean done
    ) {
    }
}
