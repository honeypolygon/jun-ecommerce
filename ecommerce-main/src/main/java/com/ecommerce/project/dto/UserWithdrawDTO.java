package com.ecommerce.project.dto;

import lombok.Data;

@Data
public class UserWithdrawDTO {
    private String reason;         // 탈퇴 사유
    private String feedback;       // 추가 의견
}
