package com.ecommerce.project.dto;

import java.sql.Timestamp;

import org.springframework.web.multipart.MultipartFile;

import lombok.Data;

@Data
public class PopupDTO {

    private int id;
    private String popName;
    private int attachId;
    private MultipartFile attachFile;
    private Integer width;
    private Integer height;
    private Integer top;
    private Integer left;
    private String linkUrl;
    private String scrollYn;
    private String oneDayYn = "N";
    private String closeYn = "N";
    private String useYn;
    private String blankYn = "N";
    private Timestamp startDtm;
    private Timestamp endDtm;
    private Timestamp createDtm;
    private Timestamp updateDtm;

}
