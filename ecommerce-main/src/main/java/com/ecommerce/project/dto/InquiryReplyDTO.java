package com.ecommerce.project.dto;

import java.sql.Timestamp;

import lombok.Data;

@Data
public class InquiryReplyDTO {

    private int id;
    private int inquirySeq;
    private String replyContent;
    private int replyUserSeq;
    private Timestamp createDtm;
}
