package com.ecommerce.project.dto;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class CommunityDTO {

    private Long id;
    private String title;
    private String content;
    private String writer;
    private LocalDateTime createDtm;
}
