package com.ecommerce.project.dto;

import java.sql.Timestamp;

import lombok.Data;

@Data
public class LoginHistoryDTO {
    
    private int loginHistoryId;
    private int userSeq;
    private String loginIp;
    private String loginBrowser;
    private Timestamp loginDtm;

}
