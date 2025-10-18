package com.ecommerce.project.mappers.user;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import com.ecommerce.project.dto.BidDTO;

@Mapper
public interface BidMapper {
    void insertBid(BidDTO bidDTO); // 입찰 등록
    List<BidDTO> selectBidsByProductSeq(Long productSeq);

    int countBidsByProductSeq(Long productSeq);

    BidDTO selectHighestBidByProductSeq(Long productSeq);

    List<BidDTO> joinBidUserByProductSeq(Long productSeq);

    Integer selectHighestBidPrice(Long itemId);
}