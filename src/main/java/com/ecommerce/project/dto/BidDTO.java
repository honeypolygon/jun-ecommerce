package com.ecommerce.project.dto;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class BidDTO {
    private Long id;
    private Long bidId;
    private Long productSeq;
    private Integer totalPrice;
    private Integer bidPrice;
    private Integer commPrice;
    private Integer taxPrice;
    private LocalDateTime bidDtm;
    private String userId;
    private String bidUserIp;
    private String userName;
    private String bidMemo;
    private String useYn;
}
