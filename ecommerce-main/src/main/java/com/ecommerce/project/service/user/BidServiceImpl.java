package com.ecommerce.project.service.user;

import com.ecommerce.project.dto.BidDTO;
import com.ecommerce.project.mappers.user.BidMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BidServiceImpl implements BidService {

    private final BidMapper bidMapper;

    @Override
    public void placeBid(BidDTO bidDTO) {
        // DB에 저장
        bidMapper.insertBid(bidDTO);

        // 콘솔 확인용 로그
        System.out.println("입찰 처리 완료: " + bidDTO);
    }

    @Override
    public List<BidDTO> getBidsByProductSeq(Long productSeq) {
        return bidMapper.selectBidsByProductSeq(productSeq);
    }

    @Override
    public BidDTO getHighestBidByProductSeq(Long productSeq) {
        return bidMapper.selectHighestBidByProductSeq(productSeq);
    }

   @Override
   public int getBidCountByProductSeq(Long productSeq) {
    return bidMapper.countBidsByProductSeq(productSeq);
   }

   @Override
   public List<BidDTO> getBidUserInfoByProductSeq(Long productSeq) {
    return bidMapper.joinBidUserByProductSeq(productSeq);
   }
   @Override
    public Integer getHighestBidPrice(Long itemId) {    
    return bidMapper.selectHighestBidPrice(itemId);  // 이 메서드는 아래에 설명할게
}
}