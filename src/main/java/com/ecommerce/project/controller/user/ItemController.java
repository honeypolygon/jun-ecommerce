package com.ecommerce.project.controller.user;

import com.ecommerce.project.service.user.CategoryService;
import com.ecommerce.project.entity.Category;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/item")
@RequiredArgsConstructor
public class ItemController {

    private final CategoryService categoryService;

    @GetMapping("/register")
    public String itemRegisterPage(Model model) {
        List<Category> categoryTree = categoryService.getCategoryTree();
        model.addAttribute("categoryTree", categoryTree);
        return "user/item/itemRegister";
    }

    
}
