package com.fruitshop.user.controller;

import com.fruitshop.common.api.ApiResponse;
import com.fruitshop.user.dto.ChangePasswordRequest;
import com.fruitshop.user.dto.UpdateProfileRequest;
import com.fruitshop.user.service.UserProfileService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users/me")
public class UserProfileController {

    private final UserProfileService userProfileService;

    public UserProfileController(UserProfileService userProfileService) {
        this.userProfileService = userProfileService;
    }

    /**
     * 修改个人基本信息（用户名）
     * PUT /api/users/me/profile
     */
    @PutMapping("/profile")
    public ApiResponse<Void> updateProfile(@Valid @RequestBody UpdateProfileRequest req) {
        userProfileService.updateProfile(req);
        return ApiResponse.success(null);
    }

    /**
     * 修改密码
     * PUT /api/users/me/password
     */
    @PutMapping("/password")
    public ApiResponse<Void> changePassword(@Valid @RequestBody ChangePasswordRequest req) {
        userProfileService.changePassword(req);
        return ApiResponse.success(null);
    }
}