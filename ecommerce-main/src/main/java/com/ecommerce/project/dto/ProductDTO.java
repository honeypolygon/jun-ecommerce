package com.ecommerce.project.dto;

import java.sql.Timestamp;

import lombok.Data;

@Data
public class ProductDTO {

    private int id;
    private String productCode;
    private String productName;
    private String productExp;  // 상품 설명
    private int minBidPrice;    // 최소 입찰금액
    private int addUnit;    // 입찰단위
    private Timestamp startDtm; // 입찰 시작일시
    private Timestamp endDtm;   // 입찰 마감일시
    private long attachId;  // 첨부파일 id
    private int regUserId;  // 등록한 유저의 id값
    private int depth1; // 카테고리 depth1
    private int depth2; // 카테고리 depth2
    private String img;
    private String memo;    // 상품에 대한 메모(관리자용)
    private Timestamp createDtm;
    private Timestamp updateDtm;
    private int hit; //조회수
}
