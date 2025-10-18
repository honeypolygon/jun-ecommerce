package com.ecommerce.project.mappers.user;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.ecommerce.project.dto.InquiryDTO;

@Mapper
public interface InquiryMapper {

    //문의 등록
    void insertInquiry(InquiryDTO inquiry);

    //특정 상품의 모든 문의 조회
    List<InquiryDTO> selectInquiriesByProductCode(String productCode);

    

}
