package com.fruitshop.user.repository;

import com.fruitshop.user.entity.UserAddress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserAddressRepository extends JpaRepository<UserAddress, Long> {

    List<UserAddress> findByUserIdOrderByIsDefaultDescCreatedAtDesc(Long userId);

    Optional<UserAddress> findFirstByUserIdAndIsDefaultTrue(Long userId);

    List<UserAddress> findByUserId(Long userId);
}