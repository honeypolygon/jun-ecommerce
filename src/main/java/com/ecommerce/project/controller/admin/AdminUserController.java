package com.ecommerce.project.controller.admin;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.ecommerce.project.dto.SearchDTO;
import com.ecommerce.project.dto.UserDTO;
import com.ecommerce.project.service.admin.AdminUserService;

import jakarta.servlet.http.HttpServletRequest;

@RequestMapping("/admin/usermng")
@Controller
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    @Autowired
    private AdminController adminController;

    @Autowired
    private AdminUserService adminUserService;

    @RequestMapping("/userinfolist")
    public String userInfoList(SearchDTO searchDTO, Model model, HttpServletRequest request) {

        int totalCount = 0; // 회원관리 totalCount
        int totalPages = 0; // 리스트 전체 페이지 갯수

        // 회원관리 리스트
        List<HashMap<String,Object>> userInfoList = adminUserService.selectUserInfoList(searchDTO);

        if(!userInfoList.isEmpty()) {
            totalCount = adminUserService.selectUserInfoListCount(searchDTO);
            totalPages = (int) Math.ceil((double) totalCount / searchDTO.getPageSize());
        }

        adminController.insertAccessMenuInfo("/admin/usermng/userinfolist", request); // 메뉴 접근이력 저장

        model.addAttribute("menuName", "userInfoList");
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("userInfoList", userInfoList);
        model.addAttribute("searchDTO", searchDTO); // 페이징 및 검색테이블 값 세팅을 위한 searchDTO를 model에 담음

        return "admin/userMng/userInfoList";
    }

    @RequestMapping("/useredit/{id}")
    public String userInfoView(@PathVariable("id") int id, @ModelAttribute SearchDTO searchDTO, Model model, HttpServletRequest request) {

        adminController.insertAccessMenuInfo("/admin/usermng/useredit", request); // 메뉴 접근이력 저장

        int totalCount = 0;
        int totalPages = 0;

        // User 기본정보
        UserDTO userInfo = adminUserService.selectUserInfo(id);

        // User 로그인 이력 정보
        List<HashMap<String, Object>> loginHistoryList = adminUserService.selectLoginHistoryListPopup(id, searchDTO);

        if(!loginHistoryList.isEmpty()) {
            totalCount = adminUserService.selectLoginHistoryListPopupTotalCount(id);
            totalPages = (int) Math.ceil((double) totalCount / searchDTO.getPageSize());

        }

        List<Map<String, Object>> emailCodeList = adminUserService.selectEmailCode();
        List<Map<String, Object>> telCodeList = adminUserService.selectTelCode();

        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("searchDTO", searchDTO);
        model.addAttribute("userInfo", userInfo);
        model.addAttribute("emailCodeList", emailCodeList);
        model.addAttribute("telCodeList", telCodeList);
        model.addAttribute("loginHistoryList", loginHistoryList);

        return "admin/userMng/userInfoEdit";
    }

    @GetMapping("/usersubpaging/{id}")
    @ResponseBody
    public Map<String, Object> userSubPaging(@PathVariable("id") int id, SearchDTO searchDTO) {
        int totalCount = 0;
        int totalPages = 0;

        Map<String, Object> resultMap = new HashMap<>();

        List<HashMap<String, Object>> loginHistoryList = adminUserService.selectLoginHistoryListPopup(id, searchDTO);

        if(!loginHistoryList.isEmpty()) {
            totalCount = adminUserService.selectLoginHistoryListPopupTotalCount(id);
            totalPages = (int) Math.ceil((double) totalCount / searchDTO.getSubPageSize());
        }

        int startPage = ((searchDTO.getSubCurrentPage() - 1) / searchDTO.getSubMaxPage_10()) * searchDTO.getSubMaxPage_10() + 1;
        int endPage = Math.min(startPage + searchDTO.getSubMaxPage_10() - 1, totalPages);

        Map<String, Object> pagination = new HashMap<>();

        pagination.put("start", startPage);
        pagination.put("end", endPage);
        pagination.put("subCurrentPage", searchDTO.getSubCurrentPage());
        pagination.put("totalPages", totalPages);

        resultMap.put("loginHistoryList", loginHistoryList); // 로그인 이력 리스트
        resultMap.put("pagination", pagination); // 페이징 정보

        return resultMap;
    }

    @PostMapping("/updateuserpassword")
    @ResponseBody
    public Map<String, Object> updateUserPassword(@RequestParam("id") int id) {
        int result = 0;
        Map<String, Object> resultMap = new HashMap<>();

        String password = "";
        String passChar = "!@#$%&*";
        
        StringBuilder sb = new StringBuilder();
        Random random = new Random();

        for(int i=0; i<5; i++) sb.append(random.nextInt(10));   // 10까지의 5자리 랜덤숫자 생성
        for(int i=0; i<2; i++) sb.append(passChar.charAt(random.nextInt(passChar.length())));   // 두자리의 특수기호 생성

        password = sb.toString();

        result = adminUserService.updateUserPassword(id, password);

        resultMap.put("result", result);
        resultMap.put("password", password);

        return resultMap;
    }

    @RequestMapping("/updateuserinfo")
    @ResponseBody
    public Map<String, Object> updateUserInfo(UserDTO userDTO, HttpServletRequest request) {

        Map<String, Object> resultMap = new HashMap<String, Object>();
        UserDTO userInfo = new UserDTO();
        String msg = "fail";

        int result = adminUserService.updateUserInfo(userDTO);
        if(result > 0) {
            msg = "success";
            userInfo = adminUserService.selectUserInfo(userDTO.getId());
        }

        adminController.insertAccessMenuInfo("/admin/usermng/updateuserinfo", request); // 메뉴 접근이력 저장

        resultMap.put("msg", msg);
        resultMap.put("userInfo", userInfo);

        return resultMap;
    }

    @RequestMapping("/userloginhistorylist")
    public String userLoginHistoryList(SearchDTO searchDTO, Model model, HttpServletRequest request) {
        int totalCount = 0;
        int totalPages = 0;
        
        // 이전 URL 저장
        String beforeAddress = request.getHeader("referer");
        
        if(!beforeAddress.contains("userloginhistorylist")){
            
            // 다른 메뉴에서 userloginhistorylist 초기 접근시 검색일자 오늘날짜로 세팅
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Calendar cal = Calendar.getInstance();
            String today = sdf.format(cal.getTime());
            
            searchDTO.setSearchStartDate(today);
            searchDTO.setSearchEndDate(today);
            
            adminController.insertAccessMenuInfo("/admin/usermng/userloginhistorylist", request); // 메뉴 접근이력 저장
        }
        
        List<HashMap<String, Object>> historyList = adminUserService.selectLoginHistory(searchDTO);

        if(!historyList.isEmpty()) {
            totalCount = adminUserService.selectLoginHistoryListCount(searchDTO);
            totalPages = (int) Math.ceil((double) totalCount / searchDTO.getPageSize());

        }

        model.addAttribute("totalCount", totalCount);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("menuName", "userLoginHistoryList");
        model.addAttribute("historyList", historyList);
        model.addAttribute("searchDTO", searchDTO);
        return "admin/userMng/userLoginHistoryList";
    }

}
