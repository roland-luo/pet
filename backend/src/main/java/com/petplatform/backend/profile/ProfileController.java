package com.petplatform.backend.profile;

import com.petplatform.backend.common.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {
    private final ProfileService profile;

    public ProfileController(ProfileService profile) {
        this.profile = profile;
    }

    @GetMapping
    public ApiResponse<Dtos.UserProfileResponse> profile() {
        return ApiResponse.ok(profile.profile());
    }

    @PutMapping
    public ApiResponse<Dtos.UserProfileResponse> updateProfile(@Valid @RequestBody Dtos.UserProfileRequest request) {
        return ApiResponse.ok(profile.updateProfile(request));
    }

    @GetMapping("/posts")
    public ApiResponse<List<Dtos.PostResponse>> myPosts() {
        return ApiResponse.ok(profile.myPosts());
    }

    @GetMapping("/favorites")
    public ApiResponse<Dtos.FavoriteResponse> favorites() {
        return ApiResponse.ok(profile.favorites());
    }
}
