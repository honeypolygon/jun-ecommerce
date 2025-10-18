package com.ecommerce.project.mappers.admin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;

import com.ecommerce.project.dto.BannerDTO;
import com.ecommerce.project.dto.CompanyDTO;
import com.ecommerce.project.dto.PopupDTO;

@Mapper
public interface SettingMapper {


    CompanyDTO selectCompanyInfo();    // 환경설정 - 기본설정 : 회사정보, 사용자 footer 회사정보

    int updateCompanyInfo(CompanyDTO companyDTO);   // 환경설정 - 기본설정 : 회사정보 수정

    int insertPopupInfo(PopupDTO popupDTO); // 환경설정 - 팝업관리 : 팝업저장

    int selectAttachId();   // popup, banner attachId max값 구하기
    
    List<Map<String, Object>> selectPopupList();    // 환경설정 - 팝업관리 리스트
    
    HashMap<String, Object> selectPopupInfo(int id);    // 환경설정 - 팝업관리 edit
    
    int updatePopupInfo(PopupDTO popupDTO); // 환경설정 - 팝업관리 상세화면 수정
    
    int insertBannerInfo(BannerDTO bannerDTO); // 환경설정 - 배너관리 : 배너저장

    List<Map<String, Object>> selectBannerList(); // 환경설정 - 배너관리 : 배너관리리스트

    int deleteBannerInfo(int id);   // 환경설정 - 배너관리 : 배너정보 삭제

    int updateBannerInfo(BannerDTO bannerDTO);  // 환경설정 - 배너관리 : 배너정보 수정

    int selectAttachIdForDelete(int id);    // 팝업 첨부파일 데이터 및 이미지 삭제를 위한 attachId 조회

    int deletePopupInfo(int id);    // 팝업테이블 데이터 삭제
}
