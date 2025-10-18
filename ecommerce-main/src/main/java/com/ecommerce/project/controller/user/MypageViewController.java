package com.ecommerce.project.controller.user;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/user/mypage")
public class MypageViewController {

    @GetMapping("/myWishlist")
    public String myWishlistPage() {
        return "user/mypage/myWishlist";
    }
}