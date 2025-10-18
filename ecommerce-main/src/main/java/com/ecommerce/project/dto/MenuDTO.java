package com.ecommerce.project.dto;

import java.sql.Timestamp;

import lombok.Data;

@Data
public class MenuDTO {

    private int id;
    private String useRole = "ADMIN";
    private String menuName;
    private String mapUrl;
    private String sourceUrl;
    private Integer parentId;
    private int depth;
    private int sortOrder;
    private String useYn;
    private Timestamp createDtm;
    private Timestamp updateDtm;

    
// DB컬럼 외 화면에서 필요한 필드
    private int level;
    private String fullPath;
}
