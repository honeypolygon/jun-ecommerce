package com.ecommerce.project.controller.user;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.project.dto.AuctionDTO;
import com.ecommerce.project.service.user.AuctionService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auctions")
@RequiredArgsConstructor
public class AuctionApiController {
    private final AuctionService auctionService;

    @GetMapping("/past")
    public List<AuctionDTO> getPastAuctions() {
        return auctionService.getPastAuctions();
    }

}
