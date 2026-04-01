package com.fruitshop.user.controller;

import com.fruitshop.common.api.ApiResponse;
import com.fruitshop.common.api.PageResponse;
import com.fruitshop.user.dto.AdminUserDTO;
import com.fruitshop.user.service.AdminUserService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    /**
     * 管理员查询用户列表
     */
    @GetMapping
    public ApiResponse<PageResponse<AdminUserDTO>> searchUsers(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "status", required = false) Boolean status,
            @RequestParam(name = "role", required = false) String role
    ) {
        PageResponse<AdminUserDTO> result = adminUserService.searchUsers(page, size, status, role);
        return ApiResponse.success(result);
    }

    /**
     * 启用用户
     */
    @PostMapping("/{userId}/enable")
    public ApiResponse<Void> enable(@PathVariable("userId") Long userId) {
        adminUserService.enableUser(userId);
        return ApiResponse.success(null);
    }

    /**
     * 禁用用户
     */
    @PostMapping("/{userId}/disable")
    public ApiResponse<Void> disable(@PathVariable("userId") Long userId) {
        adminUserService.disableUser(userId);
        return ApiResponse.success(null);
    }
}