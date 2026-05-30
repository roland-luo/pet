package com.petplatform.backend.community;

import com.petplatform.backend.common.*;
import com.petplatform.backend.entity.*;
import com.petplatform.backend.repository.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class CommunityService {
    private final PostRepository posts;
    private final PostImageRepository postImages;
    private final PostCommentRepository comments;
    private final PostLikeRepository postLikes;
    private final FavoritePostRepository favoritePosts;
    private final CommentLikeRepository commentLikes;
    private final UserRepository users;

    public CommunityService(
            PostRepository posts,
            PostImageRepository postImages,
            PostCommentRepository comments,
            PostLikeRepository postLikes,
            FavoritePostRepository favoritePosts,
            CommentLikeRepository commentLikes,
            UserRepository users
    ) {
        this.posts = posts;
        this.postImages = postImages;
        this.comments = comments;
        this.postLikes = postLikes;
        this.favoritePosts = favoritePosts;
        this.commentLikes = commentLikes;
        this.users = users;
    }

    public PageResponse<Dtos.PostResponse> list(PostCategory category, String keyword, int page, int size) {
        var pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), Sort.by(Sort.Direction.DESC, "createdAt"));
        var result = posts.search(category, normalizeKeyword(keyword), pageable);
        return new PageResponse<>(result.getContent().stream().map(this::toPostResponse).toList(), page, size, result.getTotalElements());
    }

    @Transactional
    public Dtos.PostResponse detail(Long id) {
        var post = requirePost(id);
        post.views += 1;
        return toPostResponse(post);
    }

    @Transactional
    public Dtos.PostResponse create(Dtos.PostRequest request) {
        var now = LocalDateTime.now();
        var post = new PostEntity();
        post.userId = Defaults.DEFAULT_USER_ID;
        post.title = request.title();
        post.content = request.content();
        post.category = request.category();
        post.likes = 0;
        post.views = 0;
        post.createdAt = now;
        post.updatedAt = now;
        posts.save(post);
        replaceImages(post.id, request.images());
        return toPostResponse(post);
    }

    @Transactional
    public Dtos.PostResponse update(Long id, Dtos.PostRequest request) {
        var post = requirePost(id);
        requireMine(post.userId);
        post.title = request.title();
        post.content = request.content();
        post.category = request.category();
        post.updatedAt = LocalDateTime.now();
        replaceImages(post.id, request.images());
        return toPostResponse(post);
    }

    @Transactional
    public void delete(Long id) {
        var post = requirePost(id);
        requireMine(post.userId);
        postImages.deleteByPostId(id);
        comments.deleteByPostId(id);
        favoritePosts.deleteByPostId(id);
        postLikes.deleteByPostId(id);
        posts.delete(post);
    }

    @Transactional
    public Dtos.PostResponse toggleLike(Long id) {
        var post = requirePost(id);
        var existing = postLikes.findByUserIdAndPostId(Defaults.DEFAULT_USER_ID, id);
        if (existing.isPresent()) {
            postLikes.delete(existing.get());
            post.likes = Math.max(0, post.likes - 1);
        } else {
            var like = new PostLikeEntity();
            like.userId = Defaults.DEFAULT_USER_ID;
            like.postId = id;
            like.createdAt = LocalDateTime.now();
            postLikes.save(like);
            post.likes += 1;
        }
        return toPostResponse(post);
    }

    @Transactional
    public Dtos.PostResponse toggleFavorite(Long id) {
        var post = requirePost(id);
        var existing = favoritePosts.findByUserIdAndPostId(Defaults.DEFAULT_USER_ID, id);
        if (existing.isPresent()) {
            favoritePosts.delete(existing.get());
        } else {
            var favorite = new FavoritePostEntity();
            favorite.userId = Defaults.DEFAULT_USER_ID;
            favorite.postId = id;
            favorite.createdAt = LocalDateTime.now();
            favoritePosts.save(favorite);
        }
        return toPostResponse(post);
    }

    public List<Dtos.PostCommentResponse> comments(Long postId) {
        requirePost(postId);
        return comments.findByPostIdOrderByCreatedAtDesc(postId).stream().map(this::toCommentResponse).toList();
    }

    public List<Dtos.PostCommentResponse> hotComments(Long postId) {
        requirePost(postId);
        return comments.findTop2ByPostIdOrderByLikesDescCreatedAtDesc(postId).stream()
                .filter(comment -> comment.likes > 0)
                .map(this::toCommentResponse)
                .toList();
    }

    @Transactional
    public Dtos.PostCommentResponse createComment(Long postId, Dtos.CommentRequest request) {
        requirePost(postId);
        var comment = new PostCommentEntity();
        comment.postId = postId;
        comment.userId = Defaults.DEFAULT_USER_ID;
        comment.content = request.content();
        comment.likes = 0;
        comment.createdAt = LocalDateTime.now();
        comments.save(comment);
        return toCommentResponse(comment);
    }

    @Transactional
    public void deleteComment(Long id) {
        var comment = comments.findById(id).orElseThrow(() -> BusinessException.notFound("评论不存在"));
        requireMine(comment.userId);
        comments.delete(comment);
    }

    @Transactional
    public Dtos.PostCommentResponse toggleCommentLike(Long id) {
        var comment = comments.findById(id).orElseThrow(() -> BusinessException.notFound("评论不存在"));
        var existing = commentLikes.findByUserIdAndCommentId(Defaults.DEFAULT_USER_ID, id);
        if (existing.isPresent()) {
            commentLikes.delete(existing.get());
            comment.likes = Math.max(0, comment.likes - 1);
        } else {
            var like = new CommentLikeEntity();
            like.userId = Defaults.DEFAULT_USER_ID;
            like.commentId = id;
            like.createdAt = LocalDateTime.now();
            commentLikes.save(like);
            comment.likes += 1;
        }
        return toCommentResponse(comment);
    }

    public List<Dtos.PostResponse> mine() {
        return posts.findByUserIdOrderByCreatedAtDesc(Defaults.DEFAULT_USER_ID).stream().map(this::toPostResponse).toList();
    }

    public List<Dtos.PostResponse> favoritePostList() {
        return favoritePosts.findByUserIdOrderByCreatedAtDesc(Defaults.DEFAULT_USER_ID).stream()
                .map(item -> posts.findById(item.postId).orElse(null))
                .filter(post -> post != null)
                .map(this::toPostResponse)
                .toList();
    }

    private void replaceImages(Long postId, List<String> imageUrls) {
        postImages.deleteByPostId(postId);
        var safeImages = imageUrls == null ? List.<String>of() : imageUrls;
        var entities = new ArrayList<PostImageEntity>();
        for (int i = 0; i < safeImages.size(); i++) {
            var image = new PostImageEntity();
            image.postId = postId;
            image.sortOrder = i;
            image.url = safeImages.get(i);
            entities.add(image);
        }
        postImages.saveAll(entities);
    }

    private Dtos.PostResponse toPostResponse(PostEntity post) {
        var user = users.findById(post.userId).orElseGet(this::defaultUser);
        var images = postImages.findByPostIdOrderBySortOrderAsc(post.id).stream().map(image -> image.url).toList();
        return new Dtos.PostResponse(
                String.valueOf(post.id),
                post.title,
                post.content,
                post.category,
                images,
                user.nickname,
                user.avatar,
                post.createdAt.toString(),
                post.likes,
                postLikes.existsByUserIdAndPostId(Defaults.DEFAULT_USER_ID, post.id),
                favoritePosts.existsByUserIdAndPostId(Defaults.DEFAULT_USER_ID, post.id),
                post.views,
                post.userId.equals(Defaults.DEFAULT_USER_ID)
        );
    }

    private Dtos.PostCommentResponse toCommentResponse(PostCommentEntity comment) {
        var user = users.findById(comment.userId).orElseGet(this::defaultUser);
        return new Dtos.PostCommentResponse(
                String.valueOf(comment.id),
                String.valueOf(comment.postId),
                comment.content,
                user.nickname,
                user.avatar,
                comment.createdAt.toString(),
                comment.likes,
                commentLikes.existsByUserIdAndCommentId(Defaults.DEFAULT_USER_ID, comment.id),
                comment.userId.equals(Defaults.DEFAULT_USER_ID)
        );
    }

    private PostEntity requirePost(Long id) {
        return posts.findById(id).orElseThrow(() -> BusinessException.notFound("帖子不存在"));
    }

    private void requireMine(Long userId) {
        if (!Defaults.DEFAULT_USER_ID.equals(userId)) {
            throw BusinessException.badRequest("只能操作自己的内容");
        }
    }

    private UserEntity defaultUser() {
        return users.findById(Defaults.DEFAULT_USER_ID).orElseThrow(() -> BusinessException.notFound("默认用户不存在"));
    }

    private String normalizeKeyword(String keyword) {
        return keyword == null || keyword.isBlank() ? null : keyword.trim();
    }
}
