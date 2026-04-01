package com.fruitshop.user.dto;

public class AddressSaveRequest {

    private String receiver;
    private String phone;
    private String province;
    private String city;
    private String district;
    private String detail;
    private Boolean isDefault;

    public String getReceiver() { return receiver; }
    public String getPhone() { return phone; }
    public String getProvince() { return province; }
    public String getCity() { return city; }
    public String getDistrict() { return district; }
    public String getDetail() { return detail; }
    public Boolean getIsDefault() { return isDefault; }
}