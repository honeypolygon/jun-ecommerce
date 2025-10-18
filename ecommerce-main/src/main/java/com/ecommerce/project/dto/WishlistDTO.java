package com.ecommerce.project.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class WishlistDTO {
    private Long id;
    private int userId;
    private int itemId;
    private LocalDateTime createDtm;

}
