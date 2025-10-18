package com.ecommerce.project.controller.admin;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import com.ecommerce.project.dto.SearchDTO;
import com.ecommerce.project.service.admin.AdminSucBidService;
import com.ecommerce.project.service.admin.ProductService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("/admin/sucbidmng")
public class AdminSucBidController {

    @Autowired
    private AdminController adminController;

    @Autowired
    private ProductService productService;

    @Autowired
    private AdminSucBidService adminSucBidService;

    @RequestMapping("/sucbidlist")
    public String selectSucBidList(SearchDTO searchDTO, Model model, HttpServletRequest request) {

        int totalCount = 0;
        int totalPages = 0;

        // adminController.setToday(searchDTO);

        List<Map<String, Object>> categoryList = productService.selectCategoryList();
        List<Map<String, Object>> sucBidList = adminSucBidService.selectSucBidList(searchDTO);

        if(!sucBidList.isEmpty()) {
            totalCount = adminSucBidService.selectSucBidListCount(searchDTO);
            totalPages = (int) Math.ceil((double) totalCount / searchDTO.getPageSize());
        }

        String catrgoryJson = "";
        try {
            // Map 데이터를 JSON 데이터로 변환(Jackson사용)
            catrgoryJson = new ObjectMapper().writeValueAsString(categoryList);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }

        adminController.insertAccessMenuInfo("/admin/sucbidmng/sucbidlist", request); // 메뉴 접근이력 저장

        model.addAttribute("sucBidList", sucBidList);
        model.addAttribute("categoryList", catrgoryJson);
        model.addAttribute("searchDTO", searchDTO);
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("totalPages", totalPages);

        return "admin/sucBidMng/sucBidList";
    }
}
