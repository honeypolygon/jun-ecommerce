package com.ecommerce.project.mappers.admin;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ecommerce.project.dto.InquiryReplyDTO;
import com.ecommerce.project.dto.SearchDTO;
import com.ecommerce.project.entity.Item;

@Mapper
public interface ProductMapper {

    List<Map<String, Object>> selectProductList(SearchDTO searchDTO); // 접수대장 리스트

    int selectProductListCount(SearchDTO searchDTO);    // 접수대장 리스트 카운트

    List<Map<String, Object>> selectCategoryList();    // 접숙대장 리스트 - 검색테이블 카테고리 1depth

    List<Map<String, Object>> selectProductMemoList();  // 접수대장 리스트 중 메모리스트

    Map<String, Object> selectProductInfo(int id);  // 접수대장 상세화면 - 상품정보

    List<Map<String, Object>> selectProductImage(int id);   // 접수대장 상세화면 - 상품이미지

    List<Map<String, Object>> selectProductBidInfo(int id); // 접수대장 상세화면 - 입찰정보

    int updateBidUserUseYn(@Param("productSeq") int productSeq, @Param("userSeq") String userSeq); // 접수대장 상세화면 : 입찰자삭제(useYn : N으로 업데이트)

    int saveProductMemo(@Param("userSeq") int userSeq, @Param("productSeq") int productSeq, @Param("memo") String memo);   // 접수대장 상세화면 - 메모 저장

    List<Map<String, Object>> selectProductMemo(int id);    // 접수대장 상세화면 - 메모 정보 조회

    int deleteProductMemo(@Param("memoId") int memoId);  // 접수대장 상세화면 - 메모 삭제

    Map<String, Object> selectExhibitReceipt(int productSeq);   // 접수대장 상세화면 - 출품정산서 조회

    int updateSucBidUser(@Param("sucBidId") int sucBidId, @Param("bidSeq") int bidSeq, @Param("productSeq") int productSeq, @Param("userId") int userId);   // 접수대장 상세화면 - 낙찰자 변경

    int saveBidUserMemo(@Param("bidSeq") int bidSeq, @Param("totalPrice") int totalPrice, @Param("bidPrice") int bidPrice
        , @Param("commPrice") int commPrice, @Param("taxPrice") int taxPrice, @Param("bidMemo") String bidMemo);   // 접수대장 상세화면 - 입찰자명단 비고 저장

    Map<String, Object> selectSucBidInfo(int id);   // 접수대장 상세화면 - 낙찰정보 조회

    int saveSucBidMemo(@Param("bidSeq") int bidSeq, @Param("productSeq") int productSeq, @Param("bidMemo") String bidMemo); // 접수대장 상세화면 - 낙찰정산서 유의사항 저장

    Map<String, Object> selectSucBidReceipt(int productSeq);    // 접수대장 상세화면 - 낙찰정산서

    int saveAdminBidProduct(@Param("productSeq") int productSeq, @Param("bidPrice") int bidPrice, @Param("commPrice") int commPrice
        , @Param("taxPrice") int taxPrice, @Param("totalPrice") int totalPrice, @Param("userId") int userId, @Param("userIp") String userIp);

    int updateProductInfo(Item item);   // 접수대장 상세화면 - 물품정보 수정

	List<Map<String, Object>> selectInquiryList(SearchDTO searchDTO);   // 물품문의 리스트 조회

    int selectInquiryListCount(SearchDTO searchDTO);    // 물품문의 리스트 카운트

    int saveInquiryReply(@Param("id") int id, @Param("replyContent") String replyContent, @Param("userId") int userId); // 물품문의 리스트 답변 저장

    List<Map<String, Object>> selectReplyList();  // 물품문의 : 답변정보

    List<Map<String, Object>> selectReplyListById(int inquirySeq);  // 물품문의 답변 저장, 삭제 후 fragment 조회

    int deleteInquiryReply(int id); // 물품문의 답변 삭제

}
