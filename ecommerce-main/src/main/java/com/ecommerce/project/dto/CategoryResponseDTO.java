package com.ecommerce.project.dto;

import lombok.Data;

@Data
public class CategoryResponseDTO {
    private Long id;
    private String categoryName;
    private Integer categoryLevel;
    private Long parentId;
}
