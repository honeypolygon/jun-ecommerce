package com.ecommerce.project.dto;

import java.sql.Date;
import java.sql.Timestamp;

import lombok.Data;

@Data
public class SucBidDTO {

    private int id;
    private int bidSeq;
    private int sucBidUserSeq;
    private int sucBidProductSeq;
    private String sucBidMemo;
    private Timestamp sucBidDtm;
    private Date payTermDtm;
}
