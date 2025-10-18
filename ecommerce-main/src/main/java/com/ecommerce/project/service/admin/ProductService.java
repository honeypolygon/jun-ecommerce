package com.ecommerce.project.service.admin;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ecommerce.project.dto.InquiryReplyDTO;
import com.ecommerce.project.dto.SearchDTO;
import com.ecommerce.project.entity.Item;
import com.ecommerce.project.mappers.admin.ProductMapper;

@Service
public class ProductService {

    @Autowired
    private ProductMapper productMapper;

    public List<Map<String, Object>> selectProductList(SearchDTO searchDTO) {
        return productMapper.selectProductList(searchDTO);
    }
    
    public int selectProductListCount(SearchDTO searchDTO) {
        return productMapper.selectProductListCount(searchDTO);
    }

    public List<Map<String, Object>> selectCategoryList() {
        return productMapper.selectCategoryList();
    }

    public List<Map<String, Object>> selectProductMemoList() {
        return productMapper.selectProductMemoList();
    }

    public Map<String, Object> selectProductInfo(int id) {
        return productMapper.selectProductInfo(id);
    }

    public List<Map<String, Object>> selectProductImage(int id) {
        return productMapper.selectProductImage(id);
    }

    public List<Map<String, Object>> selectProductBidInfo(int id) {
        return productMapper.selectProductBidInfo(id);
    }

    public int updateBidUserUseYn(int productSeq, String userSeq) {
        return productMapper.updateBidUserUseYn(productSeq, userSeq);
    }

    public int saveProductMemo(int userSeq, int productSeq, String memo) {
        return productMapper.saveProductMemo(userSeq, productSeq, memo);
    }

    public List<Map<String, Object>> selectProductMemo(int id) {
        return productMapper.selectProductMemo(id);
    }

    public int deleteProductMemo(int memoId) {
        return productMapper.deleteProductMemo(memoId);
    }

    public Map<String, Object> selectExhibitReceipt(int productSeq) {
        return productMapper.selectExhibitReceipt(productSeq);
    }

    public int updateSucBidUser(int sucBidId, int bidSeq, int productSeq, int userId) {
        return productMapper.updateSucBidUser(sucBidId, bidSeq, productSeq, userId);
    }

    public int saveBidUserMemo(int bidSeq, int totalPrice, int bidPrice, int commPrice, int taxPrice, String bidMemo) {
        return productMapper.saveBidUserMemo(bidSeq, totalPrice, bidPrice, commPrice, taxPrice, bidMemo);
    }

    public Map<String, Object> selectSucBidInfo(int id) {
        return productMapper.selectSucBidInfo(id);
    }

    public int saveSucBidMemo(int bidSeq, int productSeq, String bidMemo) {
        return productMapper.saveSucBidMemo(bidSeq, productSeq, bidMemo);
    }

    public Map<String, Object> selectSucBidReceipt(int productSeq) {
        return productMapper.selectSucBidReceipt(productSeq);
    }

    public int saveAdminBidProduct(int productSeq, int bidPrice, int commPrice, int taxPrice, int totalPrice, int userId, String userIp) {
        return productMapper.saveAdminBidProduct(productSeq, bidPrice, commPrice, taxPrice, totalPrice, userId, userIp);
    }

    public int updateProductInfo(Item item) {
        return productMapper.updateProductInfo(item);
    }

    public List<Map<String, Object>> selectInquiryList(SearchDTO searchDTO) {
        return productMapper.selectInquiryList(searchDTO);
    }

    public int selectInquiryListCount(SearchDTO searchDTO) {
        return productMapper.selectInquiryListCount(searchDTO);
    }

    public int saveInquiryReply(int id, String replyContent, int userId) {
        return productMapper.saveInquiryReply(id, replyContent, userId);
    }

    public List<Map<String, Object>> selectReplyList() {
        return productMapper.selectReplyList();
    }

    public List<Map<String, Object>> selectReplyListById(int inquirySeq) {
        return productMapper.selectReplyListById(inquirySeq);
    }

    public int deleteInquiryReply(int id) {
        return productMapper.deleteInquiryReply(id);
    }


}
