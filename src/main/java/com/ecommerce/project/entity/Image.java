package com.ecommerce.project.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Image {
    private Long id;
    private Long itemId;
    private String filename;
    private String imageUrl;
    private Integer sortOrder;
    private Integer isMain;
    private LocalDateTime createDtm;
    private LocalDateTime updateDtm;
}