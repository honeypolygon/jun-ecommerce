package com.ecommerce.project.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Item {
    private Long id;    // item 테이블 키값
    private String title;   // 물품명
    private String description; // 물품설명
    private Long categoryId;    // 물품의 카테고리 테이블 키값
    private String categoryPath;    // 물품카테고리 path
    private String userId;  // 등록한 userId (user테이블 키값이 아닌 실제 회원아이디 컬럼)
    private Long startPrice;    // 입찰시작금액
    private Integer bidUnit;    // 입찰단위
    private String auctionStartDatetime;    // 입찰시작시간
    private String auctionEndDatetime;  // 입찰마감시간
    private String deliveryMethod;  // 배송방법
    private String mixDelivery; // 묶은배송 가능여부 (가능/불가능)
    private String feeResponsibility;   // 비용부담 (선/착불/무료)
    private Long prepaidCost;   // 선불비용
    private Long collectCost;   // 착불비용
    private String size;    // 물품사이즈
    private String taxStatus;   // 과세여부
    private Integer deleted;    // 삭제여부(삭제: 1 , 삭제X: 0) boolean으로 수정예정
    private String auctionCode; // 경매코드
    private LocalDateTime createDtm;    // 물품등록일시
    private LocalDateTime updateDtm;    // 물품수정일시

    // 기능확장을 위한 필드목록
    private Long buyoutPrice;   // 바로구매 금액
    private Long reservePrice;  // 예약금
    private Integer autoExtend; // 입찰일시 자동 연장 여부
    private String shippingArea;    // 배송지역
    private String shippingDays;    // 배송기간(ex: 2일, 3일 등)
    private Integer viewCount;  // 물품조회횟수
    private Integer favoriteCount;  // 물품 찜카운트
    private Integer status; // 상품상태(출품중/종료/종료예정)
}
