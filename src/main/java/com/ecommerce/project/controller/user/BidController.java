package com.ecommerce.project.controller.user;

import com.ecommerce.project.dto.BidDTO;
import com.ecommerce.project.service.user.BidService;
import com.ecommerce.project.service.user.ItemService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/bid")
public class BidController {

    private final BidService bidService;
    private final ItemService itemService;

    @PostMapping
    public ResponseEntity<Map<String, String>> placeBid(@RequestBody BidDTO bidDTO, HttpServletRequest request) {
        int hopePrice = bidDTO.getBidPrice();
        int commPrice = (int) Math.floor(hopePrice * 0.099);
        int totalPrice = hopePrice + commPrice;

        // IP 주소 추출
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        } else {
            ip = ip.split(",")[0]; // 프록시를 거친 경우 맨 앞 IP 사용
        }

        // IP 포함한 DTO 세팅
        bidDTO.setCommPrice(commPrice);
        bidDTO.setTotalPrice(totalPrice);
        bidDTO.setBidUserIp(ip); // 핵심 추가

        bidService.placeBid(bidDTO); // Mapper → DB 저장

        return ResponseEntity.ok(Map.of("message", "입찰 성공"));
    }

    @GetMapping("/{productSeq}")
    public List<BidDTO> getBidByProduct(@PathVariable("productSeq") Long productSeq) {
        return bidService.getBidsByProductSeq(productSeq);
    }

    @GetMapping("/highest/{productSeq}")
    public ResponseEntity<BidDTO> getHighestBid(@PathVariable("productSeq") Long productSeq) {
        BidDTO highest = bidService.getHighestBidByProductSeq(productSeq);
        return ResponseEntity.ok(highest);
    }

    @GetMapping("/{productSeq}/count")
    public ResponseEntity<Integer> getBidCount(@PathVariable("productSeq") Long productSeq) {
        int count = bidService.getBidCountByProductSeq(productSeq);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/{productSeq}/joined")
    public List<BidDTO> getBidUserInfo(@PathVariable("productSeq") Long productSeq) {
        return bidService.getBidUserInfoByProductSeq(productSeq);
    }

    @GetMapping("/test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("public API 테스트 성공");
    }

    @GetMapping("/summary/{itemId}")
    public ResponseEntity<Map<String, Integer>> getBidSummary(@PathVariable("itemId") Long itemId) {
        Integer highestBid = bidService.getHighestBidPrice(itemId);
        if (highestBid == null) {
            highestBid = itemService.getStartPrice(itemId);
        }

        int commPrice = (int) Math.floor(highestBid * 0.099);
        int totalPrice = highestBid + commPrice;

        Map<String, Integer> result = new HashMap<>();
        result.put("bidPrice", highestBid);
        result.put("commPrice", commPrice);
        result.put("totalPrice", totalPrice);

        return ResponseEntity.ok(result);
    }

    @GetMapping("/ip")
    public ResponseEntity<String> getUserIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        } else {
            // 여러 프록시를 거친 경우 맨 앞 IP 사용
            ip = ip.split(",")[0];
        }
        return ResponseEntity.ok(ip);
    }

}