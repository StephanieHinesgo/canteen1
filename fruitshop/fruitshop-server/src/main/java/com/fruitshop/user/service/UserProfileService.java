package com.fruitshop.user.service;

import com.fruitshop.common.exception.BusinessException;
import com.fruitshop.common.util.SecurityUtil;
import com.fruitshop.user.dto.ChangePasswordRequest;
import com.fruitshop.user.dto.UpdateProfileRequest;
import com.fruitshop.user.entity.AppUser;
import com.fruitshop.user.repository.AppUserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserProfileService {

    private final AppUserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UserProfileService(AppUserRepository userRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    /**
     * 修改用户名
     */
    @Transactional
    public void updateProfile(UpdateProfileRequest req) {
        Long userId = SecurityUtil.getCurrentUserId();
        if (userId == null) {
            throw new BusinessException("未登录");
        }

        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        String newUsername = req.getUsername();
        if (newUsername == null || newUsername.isBlank()) {
            throw new BusinessException("用户名不能为空");
        }

        // 如果新用户名和原来不同，检查是否重名
        if (!newUsername.equals(user.getUsername())
                && userRepository.existsByUsername(newUsername)) {
            throw new BusinessException("用户名已存在");
        }

        user.setUsername(newUsername);
        userRepository.save(user);
    }

    /**
     * 修改密码
     */
    @Transactional
    public void changePassword(ChangePasswordRequest req) {
        Long userId = SecurityUtil.getCurrentUserId();
        if (userId == null) {
            throw new BusinessException("未登录");
        }

        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        if (Boolean.FALSE.equals(user.getStatus())) {
            throw new BusinessException("账号已禁用");
        }

        String oldPassword = req.getOldPassword();
        String newPassword = req.getNewPassword();

        if (!passwordEncoder.matches(oldPassword, user.getPasswordHash())) {
            throw new BusinessException("原密码错误");
        }

        String encodedNew = passwordEncoder.encode(newPassword);
        user.setPasswordHash(encodedNew);
        userRepository.save(user);
    }
}