package com.ecommerce.project.dto;

import java.sql.Timestamp;

import org.springframework.web.multipart.MultipartFile;

import lombok.Data;

@Data
public class BannerDTO {

    private Integer id;
    private Integer attachId;
    private String linkUrl;
    private int sortOrder;
    private String useYn;
    private Timestamp createDtm;
    private Timestamp updateDtm;

    private MultipartFile attachFile;
}
