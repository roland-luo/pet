package com.petplatform.backend.community;

import com.petplatform.backend.common.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CommunityController {
    private final CommunityService community;

    public CommunityController(CommunityService community) {
        this.community = community;
    }

    @GetMapping("/posts")
    public ApiResponse<PageResponse<Dtos.PostResponse>> posts(
            @RequestParam(required = false) PostCategory category,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ApiResponse.ok(community.list(category, keyword, page, size));
    }

    @GetMapping("/posts/{id}")
    public ApiResponse<Dtos.PostResponse> post(@PathVariable Long id) {
        return ApiResponse.ok(community.detail(id));
    }

    @PostMapping("/posts")
    public ApiResponse<Dtos.PostResponse> createPost(@Valid @RequestBody Dtos.PostRequest request) {
        return ApiResponse.ok(community.create(request));
    }

    @PutMapping("/posts/{id}")
    public ApiResponse<Dtos.PostResponse> updatePost(@PathVariable Long id, @Valid @RequestBody Dtos.PostRequest request) {
        return ApiResponse.ok(community.update(id, request));
    }

    @DeleteMapping("/posts/{id}")
    public ApiResponse<Void> deletePost(@PathVariable Long id) {
        community.delete(id);
        return ApiResponse.ok();
    }

    @PostMapping("/posts/{id}/like")
    public ApiResponse<Dtos.PostResponse> likePost(@PathVariable Long id) {
        return ApiResponse.ok(community.toggleLike(id));
    }

    @PostMapping("/posts/{id}/favorite")
    public ApiResponse<Dtos.PostResponse> favoritePost(@PathVariable Long id) {
        return ApiResponse.ok(community.toggleFavorite(id));
    }

    @GetMapping("/posts/{id}/comments")
    public ApiResponse<List<Dtos.PostCommentResponse>> comments(@PathVariable Long id) {
        return ApiResponse.ok(community.comments(id));
    }

    @GetMapping("/posts/{id}/comments/hot")
    public ApiResponse<List<Dtos.PostCommentResponse>> hotComments(@PathVariable Long id) {
        return ApiResponse.ok(community.hotComments(id));
    }

    @PostMapping("/posts/{id}/comments")
    public ApiResponse<Dtos.PostCommentResponse> createComment(@PathVariable Long id, @Valid @RequestBody Dtos.CommentRequest request) {
        return ApiResponse.ok(community.createComment(id, request));
    }

    @DeleteMapping("/comments/{id}")
    public ApiResponse<Void> deleteComment(@PathVariable Long id) {
        community.deleteComment(id);
        return ApiResponse.ok();
    }

    @PostMapping("/comments/{id}/like")
    public ApiResponse<Dtos.PostCommentResponse> likeComment(@PathVariable Long id) {
        return ApiResponse.ok(community.toggleCommentLike(id));
    }
}
