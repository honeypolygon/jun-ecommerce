package com.ecommerce.project.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.ecommerce.project.dto.BannerDTO;
import com.ecommerce.project.service.UserService;
import com.ecommerce.project.service.user.CategoryService;

import jakarta.servlet.http.HttpServletResponse;

@Controller
public class HomeController {

    @Autowired
    private UserService userService;

    @Autowired
    private CategoryService categoryService;

    // 메인 페이지
    @GetMapping("/")
    public String index(Model model, HttpServletResponse response) {
        // UserDTO user = new UserDTO();
        // String userId = "admin";
        // user.setUserId(userId);
        // user = userService.selectUserId(user);

        // model.addAttribute("user", user);

        
        // 캐시 방지 헤더 설정 (페이지 새로고침 시 최신 내용 보장)
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        boolean isAdmin = false;
        if (authentication != null) {
            isAdmin = authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));
        }

        List<Map<String, Object>> bannerList = userService.selectBannerList();

        // 'isAdmin'을 모델에 추가
        model.addAttribute("isAdmin", isAdmin);
        model.addAttribute("bannerList", bannerList);
        
        return "index";
    }
    
    @PostMapping("/")
    @ResponseBody
    public List<Map<String, Object>> userPopupList() {
        List<Map<String, Object>> popupList = userService.selectUserPopupList();
    
        return popupList;
    }

    // 사용자 화면 초기진입시 팝업 리스트 조회
    @PostMapping("/selectuserpopupinfo")
    @ResponseBody
    public Map<String, Object> selectUserPopupInfo(@RequestParam("id") int id) {
        Map<String, Object> popupInfo = new HashMap<>();

        popupInfo = userService.selectUserPopupInfo(id);

        return popupInfo;
    }

    // 이용약관 페이지
    @GetMapping("/user/agree")
    public String agree() {
        return "agree";
    }
    
    // 개인정보 취급방침 페이지
    @GetMapping("/user/privacy")
    public String privacy() {
        return "privacy";
    }
    
    // 사용자 상품 목록 페이지
    @GetMapping("/user/itemlist")
    public String itemList() {
        return "/user/product/itemList";
    }

    // 상품 상세 페이지
    @GetMapping("/user/itempage")
    public String itempage() {
        return "/user/product/itempage";
    }

    // 커뮤니티 - 공지사항 목록
    @GetMapping("/user/community/noticelist")
    public String noticeList() {
        return "/user/community/noticeList";
    }

    // 회원가입 1단계 페이지
    @GetMapping("/user/register/registerFirst")
    public String registerPageF() {
        return "/user/register/registerFirst";
    }

}
