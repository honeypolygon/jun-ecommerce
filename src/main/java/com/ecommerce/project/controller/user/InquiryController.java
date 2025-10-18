package com.ecommerce.project.controller.user;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.project.dto.InquiryDTO;
import com.ecommerce.project.mappers.user.InquiryMapper;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/inquiry")
public class InquiryController {

    private final InquiryMapper inquiryMapper;

    // 1.문의 등록
    @PostMapping
    public ResponseEntity<String> submitInquiry(@RequestBody InquiryDTO dto){
        System.out.println("받은 문의 DTO: " + dto);
        inquiryMapper.insertInquiry(dto);
        return ResponseEntity.ok("문의가 등록되었습니다.");
    }

    //2. 특정 상품의 문의 목록 조회
    @GetMapping("/{productCode}")
    public ResponseEntity<List<InquiryDTO>> getInquiries(@PathVariable("productCode") String productCode) {
        List<InquiryDTO> list = inquiryMapper.selectInquiriesByProductCode(productCode);
        return ResponseEntity.ok(list);
    }



}
