package com.ecommerce.project.mappers.admin;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;

import com.ecommerce.project.dto.SearchDTO;

@Mapper
public interface AdminSucBidMapper {

    List<Map<String, Object>> selectSucBidList(SearchDTO searchDTO);    // 낙찰대장 리스트

    int selectSucBidListCount(SearchDTO searchDTO); // 낙찰대장 리스트 카운트

}
