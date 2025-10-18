package com.ecommerce.project.dto;

import lombok.Data;

@Data
public class ImageRegisterDTO {
    private String filename;
    private String imageUrl;
    private Integer sortOrder;
    private Integer isMain;
}
