package com.fruitshop.user.service;

import com.fruitshop.common.exception.BusinessException;
import com.fruitshop.common.util.SecurityUtil;
import com.fruitshop.user.dto.AddressDTO;
import com.fruitshop.user.dto.AddressSaveRequest;
import com.fruitshop.user.entity.UserAddress;
import com.fruitshop.user.repository.UserAddressRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AddressService {

    private final UserAddressRepository userAddressRepository;

    public AddressService(UserAddressRepository userAddressRepository) {
        this.userAddressRepository = userAddressRepository;
    }

    private Long requireCurrentUserId() {
        Long userId = SecurityUtil.getCurrentUserId();
        if (userId == null) {
            throw new BusinessException("未登录");
        }
        return userId;
    }

    public List<AddressDTO> listMyAddresses() {
        Long userId = requireCurrentUserId();
        List<UserAddress> list =
                userAddressRepository.findByUserIdOrderByIsDefaultDescCreatedAtDesc(userId);
        return list.stream()
                .map(a -> new AddressDTO(
                        a.getId(),
                        a.getReceiver(),
                        a.getPhone(),
                        a.getProvince(),
                        a.getCity(),
                        a.getDistrict(),
                        a.getDetail(),
                        a.getIsDefault()
                ))
                .toList();
    }

    @Transactional
    public void create(AddressSaveRequest req) {
        Long userId = requireCurrentUserId();
        validate(req);

        UserAddress addr = new UserAddress();
        addr.setUserId(userId);
        addr.setReceiver(req.getReceiver());
        addr.setPhone(req.getPhone());
        addr.setProvince(req.getProvince());
        addr.setCity(req.getCity());
        addr.setDistrict(req.getDistrict());
        addr.setDetail(req.getDetail());
        addr.setIsDefault(Boolean.TRUE.equals(req.getIsDefault()));

        userAddressRepository.save(addr);

        if (Boolean.TRUE.equals(req.getIsDefault())) {
            setDefaultInternal(userId, addr.getId());
        }
    }

    @Transactional
    public void update(Long id, AddressSaveRequest req) {
        Long userId = requireCurrentUserId();
        validate(req);

        UserAddress addr = userAddressRepository.findById(id)
                .orElseThrow(() -> new BusinessException("地址不存在"));
        if (!addr.getUserId().equals(userId)) {
            throw new BusinessException("不能修改他人的地址");
        }

        addr.setReceiver(req.getReceiver());
        addr.setPhone(req.getPhone());
        addr.setProvince(req.getProvince());
        addr.setCity(req.getCity());
        addr.setDistrict(req.getDistrict());
        addr.setDetail(req.getDetail());

        boolean isDefault = Boolean.TRUE.equals(req.getIsDefault());
        addr.setIsDefault(isDefault);

        userAddressRepository.save(addr);

        if (isDefault) {
            setDefaultInternal(userId, addr.getId());
        }
    }

    @Transactional
    public void delete(Long id) {
        Long userId = requireCurrentUserId();
        UserAddress addr = userAddressRepository.findById(id)
                .orElseThrow(() -> new BusinessException("地址不存在"));
        if (!addr.getUserId().equals(userId)) {
            throw new BusinessException("不能删除他人的地址");
        }
        userAddressRepository.delete(addr);
    }

    @Transactional
    public void setDefault(Long id) {
        Long userId = requireCurrentUserId();
        UserAddress addr = userAddressRepository.findById(id)
                .orElseThrow(() -> new BusinessException("地址不存在"));
        if (!addr.getUserId().equals(userId)) {
            throw new BusinessException("不能操作他人的地址");
        }
        setDefaultInternal(userId, id);
    }

    private void setDefaultInternal(Long userId, Long defaultId) {
        List<UserAddress> list = userAddressRepository.findByUserId(userId);
        for (UserAddress a : list) {
            a.setIsDefault(a.getId().equals(defaultId));
        }
        userAddressRepository.saveAll(list);
    }

    private void validate(AddressSaveRequest req) {
        if (req.getReceiver() == null || req.getReceiver().isBlank()) {
            throw new BusinessException("收货人不能为空");
        }
        if (req.getPhone() == null || req.getPhone().isBlank()) {
            throw new BusinessException("手机号不能为空");
        }
        if (req.getDetail() == null || req.getDetail().isBlank()) {
            throw new BusinessException("详细地址不能为空");
        }
    }
}