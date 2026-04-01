package com.fruitshop.user.service;

import com.fruitshop.common.api.PageResponse;
import com.fruitshop.common.exception.BusinessException;
import com.fruitshop.user.dto.AdminUserDTO;
import com.fruitshop.user.entity.AppUser;
import com.fruitshop.user.repository.AppUserRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminUserService {

    private final AppUserRepository userRepository;

    public AdminUserService(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * 管理员查询用户列表（分页，按状态筛选，可只看普通用户）
     */
    public PageResponse<AdminUserDTO> searchUsers(int page, int size, Boolean status, String role) {
        PageRequest pageRequest = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        // 默认只看普通用户
        String roleToUse = (role != null && !role.isBlank()) ? role : "ROLE_USER";

        Page<AppUser> userPage;
        if (status != null) {
            userPage = userRepository.findByRoleAndStatus(roleToUse, status, pageRequest);
        } else {
            userPage = userRepository.findByRole(roleToUse, pageRequest);
        }

        List<AdminUserDTO> dtoList = userPage
                .map(u -> new AdminUserDTO(
                        u.getId(),
                        u.getUsername(),
                        u.getRole(),
                        u.getStatus(),
                        u.getCreatedAt()
                ))
                .getContent();

        return new PageResponse<>(
                dtoList,
                userPage.getTotalElements(),
                userPage.getTotalPages(),
                userPage.getNumber(),
                userPage.getSize()
        );
    }

    /**
     * 启用用户
     */
    @Transactional
    public void enableUser(Long userId) {
        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        if (Boolean.TRUE.equals(user.getStatus())) {
            throw new BusinessException("用户已是启用状态");
        }
        user.setStatus(true);
        userRepository.save(user);
    }

    /**
     * 禁用用户
     */
    @Transactional
    public void disableUser(Long userId) {
        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        if (Boolean.FALSE.equals(user.getStatus())) {
            throw new BusinessException("用户已是禁用状态");
        }
        user.setStatus(false);
        userRepository.save(user);
    }
}