package com.ecommerce.project.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class AuctionDTO {
    private Long id;
    private String title;
    private String imageUrl;
    private Integer finalPrice;
    private LocalDateTime endDtm;
    private String userId;
    private Integer bidCount;

}
