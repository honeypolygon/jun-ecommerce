package com.ecommerce.project.mappers.admin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ecommerce.project.dto.SearchDTO;
import com.ecommerce.project.dto.UserDTO;

@Mapper
public interface AdminUserMapper {

    List<HashMap<String,Object>> selectUserInfoList(SearchDTO searchDTO); // 회원관리 리스트
    
    int selectUserInfoListCount(SearchDTO searchDTO); // 회원관리 리스트 totalCount
    
    UserDTO selectUserInfo(int id); // 회원관리 상세화면

    List<HashMap<String, Object>> selectLoginHistoryListPopup(@Param("id") int id, @Param("searchDTO") SearchDTO searchDTO); // 회원관리 상세화면 - 로그인이력 정보 팝업

    int selectLoginHistoryListPopupTotalCount(@Param("id") int id); // 회원관리 상세화면 - 로그인이력 정보 팝업 totalCount

    List<HashMap<String, Object>> selectLoginHistoryList(SearchDTO searchDTO); // 회원관리 - 로그인이력 리스트

    int selectLoginHistoryListCount(SearchDTO searchDTO);   // 회원관리 - 로그인이력 리스트 totalCount

    int updateUserPassword(@Param("id") int id, @Param("password") String password);    // 회원관리 - 회원관리리스트 - 상세 : 비밀번호 초기화

    List<Map<String, Object>> selectEmailCode();  // 회원관리 > 상세화면 : 이메일 주소 공통코드 조회

    List<Map<String, Object>> selectTelCode();   // 회원관리 > 상세화면 : 전화번호 앞자리 공통코드 조회

    int updateUserInfo(UserDTO userDTO);    // 회원관리 > 상세화면 : 회원정보 수정

}
