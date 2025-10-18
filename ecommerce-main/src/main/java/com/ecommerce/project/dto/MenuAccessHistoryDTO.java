package com.ecommerce.project.dto;

import java.sql.Timestamp;

import lombok.Data;

@Data
public class MenuAccessHistoryDTO {

    private int id;
    private int userId;
    private int accessMenuId;
    private String accessIp;
    private String accessBrowser;
    private Timestamp accessDtm;

}
