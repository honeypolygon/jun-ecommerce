package com.ecommerce.project.controller.user;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/user")
public class PastAuctionController {

    @GetMapping("/pastAuctions")
    public String pastAuctionPage() {
        return "user/product/pastAuctions";
    }

}
