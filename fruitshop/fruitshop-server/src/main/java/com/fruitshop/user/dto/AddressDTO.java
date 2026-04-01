package com.fruitshop.user.dto;

public class AddressDTO {

    private Long id;
    private String receiver;
    private String phone;
    private String province;
    private String city;
    private String district;
    private String detail;
    private Boolean isDefault;

    public AddressDTO(Long id, String receiver, String phone,
                      String province, String city, String district,
                      String detail, Boolean isDefault) {
        this.id = id;
        this.receiver = receiver;
        this.phone = phone;
        this.province = province;
        this.city = city;
        this.district = district;
        this.detail = detail;
        this.isDefault = isDefault;
    }

    public Long getId() { return id; }
    public String getReceiver() { return receiver; }
    public String getPhone() { return phone; }
    public String getProvince() { return province; }
    public String getCity() { return city; }
    public String getDistrict() { return district; }
    public String getDetail() { return detail; }
    public Boolean getIsDefault() { return isDefault; }
}