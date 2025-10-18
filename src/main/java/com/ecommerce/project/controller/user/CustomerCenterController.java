package com.ecommerce.project.controller.user;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class CustomerCenterController {

    @GetMapping("/user/customer-center")
    public String customerCenter() {
        return "user/community/customer-center";
    }
}