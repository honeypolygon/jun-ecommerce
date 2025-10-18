package com.ecommerce.project.service.user;

import java.util.List;

import com.ecommerce.project.dto.BidDTO;

public interface BidService {
    void placeBid(BidDTO bidDTO);

    List<BidDTO> getBidsByProductSeq(Long productSeq);

     BidDTO getHighestBidByProductSeq(Long productSeq);

    int getBidCountByProductSeq(Long productSeq);

    List<BidDTO> getBidUserInfoByProductSeq(Long productSeq);

    Integer getHighestBidPrice(Long itemId);
}