package com.ecommerce.project.dto;

import java.sql.Timestamp;

import lombok.Data;

@Data
public class ItemMemoDTO {

    private int id;
    private int userSeq;
    private int productSeq;
    private String memo;
    private Timestamp createDtm;
}
