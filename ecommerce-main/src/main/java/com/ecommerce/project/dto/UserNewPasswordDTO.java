package com.ecommerce.project.dto;

import lombok.Data;

@Data
public class UserNewPasswordDTO {
    private String userId;
    private String currentPass; // 기존 비밀번호 (확인용)
    private String userPass; // 새 비밀번호 (저장용)
}
