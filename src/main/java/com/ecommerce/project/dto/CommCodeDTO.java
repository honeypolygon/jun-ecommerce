package com.ecommerce.project.dto;

import java.sql.Timestamp;

import lombok.Data;

@Data
public class CommCodeDTO {

    private int id;
    private String groupCode;
    private String commCode;
    private String codeKorName;
    private String codeEnName;
    private String useYn;
    private Timestamp createDtm;
    private Timestamp updateDtm;

}
