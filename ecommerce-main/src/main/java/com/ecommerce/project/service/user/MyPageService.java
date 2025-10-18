package com.ecommerce.project.service.user;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ecommerce.project.dto.MyBidDTO;
import com.ecommerce.project.dto.UserDTO;
import com.ecommerce.project.mappers.user.MyPageMapper;

@Service
public class MyPageService {

    @Autowired
    private MyPageMapper myPageMapper;

    public List<MyBidDTO> getMyWinningBids(Long userId) {
        return myPageMapper.getMyWinningBids(userId);
    }

    public List<MyBidDTO> getEndedBids(Long userId) {
        return myPageMapper.getEndedBids(userId);
    }

    // 기존 메서드들도 여기에 함께
    public List<MyBidDTO> getMyBids(Long userId) {
        return myPageMapper.selectMyBids(userId);
    }

    public UserDTO getUserInfo(Long userId) {
        return myPageMapper.getUserInfo(userId);
    }
}