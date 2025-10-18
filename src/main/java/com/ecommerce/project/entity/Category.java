package com.ecommerce.project.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class Category {
    private Long id;
    private Long refId;
    private String categoryName;
    private String categoryCode;
    private BigDecimal fee;
    private Integer sortOrder;
    private Boolean isVisible;
    private Integer categoryLevel;
    private String iconPath;
    private LocalDateTime createDtm;
    private LocalDateTime updateDtm;

    private List<Category> children = new ArrayList<>();
}
