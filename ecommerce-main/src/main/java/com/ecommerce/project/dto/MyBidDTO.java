package com.ecommerce.project.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class MyBidDTO {
    private Long bidId;           // 입찰 id
    private Long productSeq;      // 상품 id
    private String title;         // 상품명
    private Integer bidPrice;     // 입찰가격
    private LocalDateTime bidDtm; // 입찰시간
    private String bidStatus;     // 입찰 상태 (ONGOING or ENDED) 추가
}