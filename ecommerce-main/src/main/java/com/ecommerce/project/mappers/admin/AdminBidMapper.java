package com.ecommerce.project.mappers.admin;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;

import com.ecommerce.project.dto.SearchDTO;

@Mapper
public interface AdminBidMapper {

    List<Map<String, Object>> selectTodayEndList(SearchDTO searchDTO); // 입찰현황

    int selectTodayEndListCount(SearchDTO searchDTO);   // 입찰현황 리스트 카운트

}
