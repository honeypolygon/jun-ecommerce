package com.ecommerce.project.dto;

import lombok.Data;

@Data
public class UserUpdateDTO {
    private Long id;
    private String userId;
    private String userName;
    private String userBirth;
    private String userEmail;
    private String userTel;
    private String zipCode;
    private String address;
    private String detailAddress;
    private String extraAddress;
    private String receiveYn;
}

