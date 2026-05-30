package com.petplatform.backend.profile;

import com.petplatform.backend.common.*;
import com.petplatform.backend.community.CommunityService;
import com.petplatform.backend.entity.UserEntity;
import com.petplatform.backend.repository.UserRepository;
import com.petplatform.backend.shop.ShopService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProfileService {
    private final UserRepository users;
    private final CommunityService community;
    private final ShopService shop;

    public ProfileService(UserRepository users, CommunityService community, ShopService shop) {
        this.users = users;
        this.community = community;
        this.shop = shop;
    }

    public Dtos.UserProfileResponse profile() {
        var user = requireDefaultUser();
        return new Dtos.UserProfileResponse(user.nickname, user.avatar, user.bio);
    }

    @Transactional
    public Dtos.UserProfileResponse updateProfile(Dtos.UserProfileRequest request) {
        var user = users.findById(Defaults.DEFAULT_USER_ID).orElseGet(() -> {
            var created = new UserEntity();
            created.id = Defaults.DEFAULT_USER_ID;
            created.createdAt = LocalDateTime.now();
            return created;
        });
        user.nickname = request.nickname();
        user.avatar = request.avatar();
        user.bio = request.bio();
        users.save(user);
        return new Dtos.UserProfileResponse(user.nickname, user.avatar, user.bio);
    }

    public List<Dtos.PostResponse> myPosts() {
        return community.mine();
    }

    public Dtos.FavoriteResponse favorites() {
        return new Dtos.FavoriteResponse(community.favoritePostList(), shop.favoriteProductList());
    }

    private UserEntity requireDefaultUser() {
        return users.findById(Defaults.DEFAULT_USER_ID)
                .orElseThrow(() -> BusinessException.notFound("默认用户不存在"));
    }
}
