package com.ecommerce.project.controller.admin;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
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
import com.ecommerce.project.service.admin.AdminBidService;
import com.ecommerce.project.service.admin.ProductService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin/bidmng")
public class AdminBidController {

    @Autowired
    private AdminController adminController;

    @Autowired
    private ProductService productService;

    @Autowired
    private AdminBidService adminBidService;

    @RequestMapping("/bidlist")
    public String selectBidList(SearchDTO searchDTO, Model model, HttpServletRequest request) {

        int totalCount = 0;
        int totalPages = 0;

        adminController.setToday(searchDTO);

        List<Map<String, Object>> categoryList = productService.selectCategoryList();
        List<Map<String, Object>> todayEndProductList = adminBidService.selectTodayEndList(searchDTO);

        if(!todayEndProductList.isEmpty()) {
            totalCount = adminBidService.selectTodayEndListCount(searchDTO);
            totalPages = (int) Math.ceil((double) totalCount / searchDTO.getPageSize());
        }

        String catrgoryJson = "";
        try {
            // Map 데이터를 JSON 데이터로 변환(Jackson사용)
            catrgoryJson = new ObjectMapper().writeValueAsString(categoryList);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }

        adminController.insertAccessMenuInfo("/admin/bidmng/bidlist", request); // 메뉴 접근이력 저장

        model.addAttribute("categoryList", catrgoryJson);
        model.addAttribute("searchDTO", searchDTO);
        model.addAttribute("list", todayEndProductList);
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("totalPages", totalPages);

        return "admin/bidMng/bidList";
    }

    @RequestMapping("/bidproductview/{id}")
    public String productInfoView(@PathVariable("id") int id, @ModelAttribute SearchDTO searchDTO, Model model, HttpServletRequest request) {
        Map<String, Object> productInfo = productService.selectProductInfo(id);
        List<Map<String, Object>> bidMap = productService.selectProductBidInfo(id);
        List<Map<String, Object>> imageMap = productService.selectProductImage(id);
        List<Map<String, Object>> memoMap = productService.selectProductMemo(id);
        Map<String, Object> sucBidInfo = productService.selectSucBidInfo(id);

        adminController.insertAccessMenuInfo("/admin/bidmng/bidproductview", request); // 메뉴 접근이력 저장

        model.addAttribute("memoMap", memoMap);
        model.addAttribute("productInfo", productInfo);
        model.addAttribute("imageMap", imageMap);
        model.addAttribute("bidMap", bidMap);
        model.addAttribute("sucBidInfo", sucBidInfo);   // 낙찰정보

        return "admin/bidMng/bidProductInfoView";
    }

    @RequestMapping("/savebidmemo")
    @ResponseBody
    public String saveBidMemo(
        @RequestParam("productSeq") int productSeq
        , @RequestParam("memo") String memo
        , HttpSession session
        , HttpServletRequest request) {

        int userId = 0;
        int result = 0;

        userId = adminController.findUserId(request);
        userId = (userId == 0) ? 1 : 1; // TODO: 삭제
        if(userId > 0) {
            result = productService.saveProductMemo(userId, productSeq, memo);
            adminController.insertAccessMenuInfo("/admin/bidmng/savebidmemo", request); // 메뉴 접근이력 저장
        }


        return (result > 0) ? "success" : "fail";
    }

    @PostMapping("/saveadminbidproduct")
    @ResponseBody
    public String saveAdminBidProduct(
        @RequestParam("productSeq") int productSeq
        , @RequestParam("bidPrice") int bidPrice
        , @RequestParam("commPrice") int commPrice
        , @RequestParam("taxPrice") int taxPrice
        , @RequestParam("totalPrice") int totalPrice
        , HttpServletRequest request
        ) {
            int userId = adminController.findUserId(request);
            String userIp = adminController.findUserIp(request);
        int result = 0;
        String msg = "";
        
        if(userId != 0 && userIp != null) {
            result = productService.saveAdminBidProduct(productSeq, bidPrice, commPrice, taxPrice, totalPrice, userId, userIp);
            msg = (result > 0) ? "success" : "fail";
        } else {
            msg = "NOT LOGIN INFO";
        }

            adminController.insertAccessMenuInfo("/admin/bidmng/saveadminbidproduct", request); // 메뉴 접근이력 저장
            return msg;
        }

    @GetMapping("/selectbidmemofragment")
    public String selectBidMemoFragment(@RequestParam("productSeq") int id, Model model) {

        List<Map<String, Object>> memoMap = productService.selectProductMemo(id);
        Map<String, Object> productInfo = productService.selectProductInfo(id);

        model.addAttribute("memoMap", memoMap);
        model.addAttribute("productInfo", productInfo);
        return "admin/bidMng/bidProductInfoView :: bidMemoList";
    }

    @RequestMapping("/deleteproductmemo")
    @ResponseBody
    public String deleteBidMemo(@RequestParam("memoId") int memoId, HttpServletRequest request) {

        int result = 0;
        result = productService.deleteProductMemo(memoId);

        adminController.insertAccessMenuInfo("/admin/bidmng/deletebidmemo", request); // 메뉴 접근이력 저장

        return (result > 0) ? "success" : "fail";
    }

    @RequestMapping("/changebiduseruseyn")
    @ResponseBody
    public String changeBidUserUseYn(
        @RequestParam("productSeq") int productSeq
        , @RequestParam("userSeq") String userSeq
        , Model model
        , HttpServletRequest request) {

            int result = 0;
            result = productService.updateBidUserUseYn(productSeq, userSeq);

            adminController.insertAccessMenuInfo("/admin/bidmng/changebiduseruseyn", request); // 메뉴 접근이력 저장
            
            return (result > 0) ? "success" : "fail";
    }

    @GetMapping("/selectbiduserlistfragment")
    public String selectBidUserListFragment(@RequestParam("productSeq") int productSeq, Model model) {

        List<Map<String, Object>> bidMap = productService.selectProductBidInfo(productSeq);

        model.addAttribute("bidMap", bidMap);
        return "admin/bidMng/bidProductInfoView :: bidUserList";
    }

    @RequestMapping("/savebiduserInfo")
    @ResponseBody
    public String saveBidUserMemo(HttpServletRequest request) throws JsonMappingException, JsonProcessingException {
            int result = 0;
            int listSize = 0;
            String infoArr = request.getParameter("infoArr");

            ObjectMapper objectMapper = new ObjectMapper();
            List<Map<String, Object>> infoList = objectMapper.readValue(infoArr, new TypeReference<List<Map<String, Object>>>() {});

            listSize = infoList.size();

            for(Map<String, Object> map : infoList) {
                int bidSeq = Integer.parseInt(map.get("bidSeq").toString());
                int totalPrice = Integer.parseInt(map.get("totalPrice").toString());
                int bidPrice = Integer.parseInt(map.get("bidPrice").toString());
                int commPrice = Integer.parseInt(map.get("commPrice").toString());
                int taxPrice = Integer.parseInt(map.get("taxPrice").toString());
                String bidMemo = map.get("bidMemo").toString();

                result += productService.saveBidUserMemo(bidSeq, totalPrice, bidPrice, commPrice, taxPrice, bidMemo);
            }
            adminController.insertAccessMenuInfo("/admin/bidmng/savebiduserInfo", request); // 메뉴 접근이력 저장

        return (result == listSize) ? "저장되었습니다." : "저장에 실패했습니다.";
    }

    @RequestMapping("/changesucbiduser")
    @ResponseBody
    public String changeSucBidUser(
        @RequestParam("sucBidId") int sucBidId
        , @RequestParam("bidSeq") int bidSeq
        , @RequestParam("productSeq") int productSeq
        , @RequestParam("userId") int userId
        , HttpServletRequest request) {

        int result = 0;
        result = productService.updateSucBidUser(sucBidId, bidSeq, productSeq, userId);

        adminController.insertAccessMenuInfo("/admin/bidmng/changesucbiduser", request); // 메뉴 접근이력 저장

        return (result > 0) ? "수정되었습니다." : "수정에 실패했습니다.";
    }

    @RequestMapping("/savesucbidmemo")
    @ResponseBody
    public String saveSucBidMemo(
        @RequestParam("bidSeq") int bidSeq
        , @RequestParam("productSeq") int productSeq
        , @RequestParam("bidMemo") String bidMemo
        , HttpServletRequest request) {
            int result = 0;
            result = productService.saveSucBidMemo(bidSeq, productSeq, bidMemo);

            adminController.insertAccessMenuInfo("/admin/bidmng/savesucbidmemo", request); // 메뉴 접근이력 저장
            return (result > 0) ? "저장되었습니다." : "저장에 실패했습니다.";
        }
}
