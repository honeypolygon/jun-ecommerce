package com.ecommerce.project.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ItemRegisterRequestDTO {
    private String title;
    private String description;
    private String size;
    private String taxStatus;
    private Long categoryId;
    private String categoryPath;
    private Long startPrice;
    private Integer bidUnit;
    private LocalDateTime auctionStartDatetime;
    private LocalDateTime auctionEndDatetime;
    private String deliveryMethod;
    private String feeResponsibility;
    private Long prepaidCost;
    private Long collectCost;
    private String mixDelivery;
    private List<ImageRegisterDTO> images;
}
