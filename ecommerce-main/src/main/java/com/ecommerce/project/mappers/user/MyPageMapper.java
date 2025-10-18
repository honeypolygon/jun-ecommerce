package com.ecommerce.project.mappers.user;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import com.ecommerce.project.dto.MyBidDTO;
import com.ecommerce.project.dto.UserDTO;

@Mapper
public interface MyPageMapper {
    List<MyBidDTO> selectMyBids(Long userId);  // 상태 포함된 입찰내역 조회
    UserDTO getUserInfo(Long userId);
    List<MyBidDTO> selectMyWinningBids(Long userId);
    List<MyBidDTO> selectEndedBids(Long userId);
    List<MyBidDTO> getMyWinningBids(Long userId);
    List<MyBidDTO> getEndedBids(Long userId);
}