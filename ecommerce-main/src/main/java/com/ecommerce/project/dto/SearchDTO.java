package com.ecommerce.project.dto;

import lombok.Data;

@Data
public class SearchDTO {

    // 페이징 처리를 위한 필드값(공통)
    private int currentPage = 1; // 현재페이지
    private int offset = 0; // 어느 게시물 부터 보여줄 것인지 게시글 시작 인덱스
    private int pageSize = 10; // 한 페이지당 보여줄 게시글 갯수(10개씩 보기, 20개씩 보기 등등)
    private int totalPage = 0;
    private int maxPage_10 = 10;    // 페이징 네비게이션 바(10페이지씩)

    public int getOffset() {
        int settingOffset = 0;
        
        int pageScale = (pageSize / 10); // N개 씩 보기 value(10, 20, 30)을 나눔    ex) 30개 보기시 2페이지에서 오류
        settingOffset = (currentPage - 1) * 10 * pageScale; // 조회 시작 게시물 설정

        return settingOffset;
    }

    // 상세 페이지에서 사용할 페이징 관련 필드
    private int subCurrentPage = 1;   // 상세페이지에서의 현재 페이지
    private int subOffset = 0;        // 상세페이지에서 조회할 데이터의 시작 인덱스
    private int subPageSize = 10;     // 상세페이지에서 한 번에 보여줄 게시물 갯수
    private int subTotalPage = 0;     // 상세페이지에서의 전체 페이지 수
    private int subMaxPage_10 = 10;   // 상세페이지 네비게이션에서 한 번에 표시할 최대 페이지 수

    public int getSubOffset() {
        int settingOffset = 0;
        settingOffset = (subCurrentPage - 1) * subPageSize; // 상세페이지에서는 `subPageSize`에 맞게 시작 인덱스를 계산
        return settingOffset;
    }

    
//  SearchDTO는 관리자 검색 공통 DTO로 사용하기 때문에 메뉴 변경시 초기화가 필요함 => DTO 자체에서 초기화함

    // 기본 검색어에 사용(공통)
    private String searchKey = "";
    private String searchWord = "";
    private String searchStartDate = "";
    private String searchEndDate = "";

    // 접수대장
    private String searchProgress; // 진행구분(진행, 마감, 입금완료, 종결)
    private String searchDate;  // 기간검색
    private String searchCategory1;    // 카테고리1
    private String searchCategory2;    // 카테고리2
    private String searchCategory3;    // 카테고리3

    // 입찰현황
    private String searchStartHour;
    private String searchEndHour;

    // 회원관리리스트 검색테이블
    private String searchUserYn = "";
    private String searchUserRole = "";

    // 회원관리 - 로그인이력리스트 검색테이블
    private String searchLoginBrowser = "";

    // 메뉴관리 - 메뉴접근이력 검색테이블        + searchStartDate, searchEndDate 사용
    private String searchAccessBrowser = "";
    private String searchUseRole = "";
    private String searchUrlKind = "0";
    private String searchUrlInput = "";
    
}
