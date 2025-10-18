package com.ecommerce.project.controller.user;

import com.ecommerce.project.dto.MyBidDTO;
import com.ecommerce.project.dto.UserDTO;
import com.ecommerce.project.service.user.MyPageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mypage")
public class MyPageController {

    private final MyPageService myPageService;

    @Autowired
    public MyPageController(MyPageService myPageService) {
        this.myPageService = myPageService;
    }

    @GetMapping("/mybids")
    public List<MyBidDTO> getMyBids(@RequestParam("userId") Long userId) {
        return myPageService.getMyBids(userId);
    }

    @GetMapping("/userInfo")
    public UserDTO getUserInfo(@RequestParam("userId") Long userId) {
        return myPageService.getUserInfo(userId);
    }

    @GetMapping("/winningBids")
    public List<MyBidDTO> getMyWinningBids(@RequestParam("userId") Long userId) {
        return myPageService.getMyWinningBids(userId);
    }

    @GetMapping("/endedBids")
    public List<MyBidDTO> getEndedBids(@RequestParam("userId") Long userId) {
        return myPageService.getEndedBids(userId);
    }

}