package com.fruitshop.user.controller;

import com.fruitshop.common.api.ApiResponse;
import com.fruitshop.user.dto.AddressDTO;
import com.fruitshop.user.dto.AddressSaveRequest;
import com.fruitshop.user.service.AddressService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/address")
public class AddressController {

    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    @GetMapping("/my")
    public ApiResponse<List<AddressDTO>> myAddresses() {
        return ApiResponse.success(addressService.listMyAddresses());
    }

    @PostMapping
    public ApiResponse<Void> create(@RequestBody AddressSaveRequest req) {
        addressService.create(req);
        return ApiResponse.success(null);
    }

    @PutMapping("/{id}")
    public ApiResponse<Void> update(@PathVariable("id") Long id,
                                    @RequestBody AddressSaveRequest req) {
        addressService.update(id, req);
        return ApiResponse.success(null);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable("id") Long id) {
        addressService.delete(id);
        return ApiResponse.success(null);
    }

    @PostMapping("/{id}/default")
    public ApiResponse<Void> setDefault(@PathVariable("id") Long id) {
        addressService.setDefault(id);
        return ApiResponse.success(null);
    }
}