package com.ecommerce.project.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class ItemDTO {
    private Long id;
    private String title;
    private String description;
    private Integer categoryId;
    private String categoryPath;
    private String userId;
    private Long startPrice;
    private Long prepaidCost;
    private Long collectCost;
    private Integer bidUnit;
    private Long buyoutPrice;
    private Long reservePrice;
    private String auctionStartDatetime;
    private String auctionEndDatetime;
    private Integer autoExtend;
    private String deliveryMethod;
    private String mixDelivery;
    private String feeResponsibility;
    private String shippingArea;
    private String shippingDays;
    private String size;
    private String taxStatus;
    private Integer viewCount;
    private Integer favoriteCount;
    private Integer status;
    private Integer deleted;
    private String auctionCode;
    private String memo;
    private LocalDateTime createDtm;
    private LocalDateTime updateDtm;
    private Integer highestBidPrice;  // 현재가
    private Integer bidCount;         // 입찰 수
    private Long currentPrice;
}