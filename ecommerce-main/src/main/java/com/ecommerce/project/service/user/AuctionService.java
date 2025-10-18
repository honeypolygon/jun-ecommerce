package com.ecommerce.project.service.user;

import java.util.List;

import org.springframework.stereotype.Service;

import com.ecommerce.project.dto.AuctionDTO;
import com.ecommerce.project.mappers.user.AuctionMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuctionService {

    private final AuctionMapper auctionMapper;

    // 지난 경매 목록 조회
    public List<AuctionDTO> getPastAuctions() {
        return auctionMapper.selectPastAuctions();
    }
}
