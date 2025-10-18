package com.ecommerce.project.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class BoardDTO {
    private Long id;
    private String title;
    private String content;
    private String writer;
    private int viewCount;
    private LocalDateTime createDtm;
       
}
