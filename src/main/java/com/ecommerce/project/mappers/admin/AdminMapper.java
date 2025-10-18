package com.ecommerce.project.mappers.admin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ecommerce.project.dto.SearchDTO;

@Mapper
public interface AdminMapper {

    List<HashMap<String, Object>> excelDownloadUserInfoList(SearchDTO searchDTO);   // 회원관리 리스트 엑셀다운로드
    
    List<HashMap<String, Object>> excelDownloadLoginHistoryList(SearchDTO searchDTO);   // 로그인이력 리스트 엑셀다운로드 
    
    List<HashMap<String, Object>> excelDownloadMenuAccessList(SearchDTO searchDTO);   // 메뉴접근이력 리스트 엑셀다운로드 


	int selectUserIdInfo(int userId); // 메뉴 접근이력 저장을 위한 user 테이블 id(키값) 조회
    
    int selectMenuIdInfo(String menuUrl); // 메뉴 접근이력 저장을 위한 menu 테이블 id(키값) 조회
    
    // 메뉴 접근이력 저장
    void insertAccessMenuInfo(@Param("userId") int userId, @Param("menuId") int menuId, @Param("ip") String ip, @Param("browser") String  browser);

    Map<String, Object> selectTodayEndBidCount();   // 오늘마감, 오늘 낙찰인 물품 카운트

}
