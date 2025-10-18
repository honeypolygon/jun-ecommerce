package com.ecommerce.project.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class InquiryDTO {
    private int id;               // 문의 고유 ID
    private String productCode;   // 물품 코드
    private String inquiryType;   // 상품 / 배송 / 기타
    private String inquiryForm;   // 공개 / 비공개
    private String title;         // 제목
    private String content;       // 내용
    private int userId;           // 작성자 ID (정수형 PK)
    private LocalDateTime createDtm; // 작성일시
    private String userIdStr;
}
