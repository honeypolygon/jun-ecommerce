package com.ecommerce.project.dto;

import java.sql.Timestamp;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UserDTO {

    private int id;
    private String userId;
    private String userPass;
    private String userName;
    private String userBirth;
    private String userEmail;
    private String userTel;
    private String zipCode;
    private String address;
    private String detailAddress;
    private String extraAddress;
    private String privacyYn;   // 개인정보동의 여부
    private String receiveYn;   // 수신동의 여부
    private Timestamp createDtm;
    private Timestamp updateDtm;
    private String userYn; // 회원여부
    private String userRole; // 회원구분
    private String loginType;
}
 