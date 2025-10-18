package com.ecommerce.project.dto;

import java.sql.Timestamp;

import lombok.Data;

@Data
public class CompanyDTO {

    private int id;
    private String siteName;
    private String siteUrl;
    private String bzmnName;
    private String bzmnNum;
    private String rprsvName;
    private String marketingCode;
    private String email;
    private String tel;
    private String faxTel;
    private String dailyTel;
    private String dailyServiceTime;
    private String pastTel;
    private String pastServiceTime;
    private String address;
    private Timestamp createDtm;
    private Timestamp updateDtm;

}
