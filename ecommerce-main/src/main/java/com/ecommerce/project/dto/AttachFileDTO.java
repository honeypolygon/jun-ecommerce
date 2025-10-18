package com.ecommerce.project.dto;

import java.sql.Timestamp;

import lombok.Data;

@Data
public class AttachFileDTO {

    private int id;
    private int refId;
    private String fileName;
    private String filePath;
    private int fileSize;
    private int fileWidth;
    private int fileHeight;
    private String fileExt;
    private String fileType;
    private Timestamp createDtm;
    private Timestamp updateDtm;
}
