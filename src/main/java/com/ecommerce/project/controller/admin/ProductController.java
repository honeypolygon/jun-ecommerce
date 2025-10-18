package com.ecommerce.project.controller.admin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ecommerce.project.dto.InquiryReplyDTO;
import com.ecommerce.project.dto.SearchDTO;
import com.ecommerce.project.dto.UserDTO;
import com.ecommerce.project.entity.Item;
import com.ecommerce.project.service.admin.ProductService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@RequestMapping("/admin/pdctmng")
@Controller
@PreAuthorize("hasRole('ADMIN')")
public class ProductController {
    @Autowired
    private AdminController adminController;
    
    @Autowired
    private ProductService productService;

    @RequestMapping("/productlist")
    public String selectProductList(SearchDTO searchDTO, Model model, HttpServletRequest request) {

        int totalCount = 0;
        int totalPages = 0;

        // 물품리스트
        List<Map<String, Object>> pdctList = productService.selectProductList(searchDTO);
        List<Map<String, Object>> categoryList = productService.selectCategoryList();
        List<Map<String, Object>> memoList = productService.selectProductMemoList();

        if(!pdctList.isEmpty()) {
            totalCount = productService.selectProductListCount(searchDTO);
            totalPages = (int) Math.ceil((double) totalCount / searchDTO.getPageSize());

            System.out.println(totalPages + " totalPages #################################");
        }

        String catrgoryJson = "";
        try {
            // Map 데이터를 JSON 데이터로 변환(Jackson사용)
            catrgoryJson = new ObjectMapper().writeValueAsString(categoryList);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }

        adminController.insertAccessMenuInfo("/admin/pdctmng/productlist", request); // 메뉴 접근이력 저장

        model.addAttribute("pdctList", pdctList);
        model.addAttribute("searchDTO", searchDTO);
        model.addAttribute("categoryList", catrgoryJson);
        model.addAttribute("memoList", memoList);
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("totalPages", totalPages);

        return "admin/productmng/productlist";
    }

    @RequestMapping("/productview/{id}")
    public String productInfoView(@PathVariable("id") int id, @ModelAttribute SearchDTO searchDTO, Model model, HttpServletRequest request) {
        Map<String, Object> productInfo = productService.selectProductInfo(id);
        List<Map<String, Object>> bidMap = productService.selectProductBidInfo(id);
        List<Map<String, Object>> imageMap = productService.selectProductImage(id);
        List<Map<String, Object>> memoMap = productService.selectProductMemo(id);
        Map<String, Object> sucBidInfo = productService.selectSucBidInfo(id);

        adminController.insertAccessMenuInfo("/admin/pdctmng/productview", request); // 메뉴 접근이력 저장

        model.addAttribute("memoMap", memoMap); // 관리자용 메모리스트
        model.addAttribute("productInfo", productInfo); // 물품정보
        model.addAttribute("imageMap", imageMap);   // 물품이미지
        model.addAttribute("bidMap", bidMap);   // 입찰정보
        model.addAttribute("sucBidInfo", sucBidInfo);   // 낙찰정보

        return "admin/productMng/productInfoView";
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

            adminController.insertAccessMenuInfo("/admin/pdctmng/changebiduseruseyn", request); // 메뉴 접근이력 저장
            
            return (result > 0) ? "success" : "fail";
    }

    @GetMapping("/selectbiduserlistfragment")
    public String selectBidUserListFragment(@RequestParam("productSeq") int productSeq, Model model) {

        List<Map<String, Object>> bidMap = productService.selectProductBidInfo(productSeq);

        model.addAttribute("bidMap", bidMap);
        return "admin/productMng/productInfoView :: bidUserList";
    }

    @RequestMapping("/receiptpopup/{popkind}/{productSeq}")
    public String openPopup(
        @PathVariable("popkind") String popKind
        , @PathVariable("productSeq") int productSeq
        , Model model
        , HttpServletRequest request) {

        String receiptName = "";
        Map<String, Object> resultMap = new HashMap<>();

        if(popKind.equals("sucBid")) {  // 낙찰정산서
            receiptName = "sucBidReceiptPopup";
            resultMap = productService.selectSucBidReceipt(productSeq);
            model.addAttribute("sucBid", resultMap);
        } else if(popKind.equals("exProduct")) {    // 출품확인서
            receiptName = "exProductReceiptPopup";
            resultMap = productService.selectExhibitReceipt(productSeq);
            model.addAttribute("exProduct", resultMap);
        }
        adminController.insertAccessMenuInfo("/admin/pdctmng/receiptpopup/" + receiptName, request); // 메뉴 접근이력 저장

        return "admin/productMng/" + receiptName;
    }

    @RequestMapping("/saveproductmemo")
    @ResponseBody
    public String saveProductMemo(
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
            adminController.insertAccessMenuInfo("/admin/pdctmng/saveproductmemo", request); // 메뉴 접근이력 저장
        }

        return (result > 0) ? "success" : "fail";
    }

    @GetMapping("/selectproductmemofragment")
    public String selectProductMemoFragment(@RequestParam("productSeq") int id, Model model) {

        List<Map<String, Object>> memoMap = productService.selectProductMemo(id);
        Map<String, Object> productInfo = productService.selectProductInfo(id);

        model.addAttribute("memoMap", memoMap);
        model.addAttribute("productInfo", productInfo);
        return "admin/productMng/productInfoView :: productMemoList";
    }

    @RequestMapping("/deleteproductmemo")
    @ResponseBody
    public String deleteProductMemo(@RequestParam("memoId") int memoId, HttpServletRequest request) {

        int result = 0;
        result = productService.deleteProductMemo(memoId);

        adminController.insertAccessMenuInfo("/admin/pdctmng/deleteproductmemo", request); // 메뉴 접근이력 저장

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
        System.out.println("###############");
            int userId = adminController.findUserId(request);
        System.out.println(userId +    "###############");
            String userIp = adminController.findUserIp(request);
        System.out.println(userIp +    "###############");
        int result = 0;
        String msg = "";
        
        if(userId != 0 && userIp != null) {
            result = productService.saveAdminBidProduct(productSeq, bidPrice, commPrice, taxPrice, totalPrice, userId, userIp);
            msg = (result > 0) ? "success" : "fail";
        } else {
            msg = "NOT LOGIN INFO";
        }

            adminController.insertAccessMenuInfo("/admin/pdctmng/saveadminbidproduct", request); // 메뉴 접근이력 저장
            return msg;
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

            adminController.insertAccessMenuInfo("/admin/pdctmng/changesucbiduser", request); // 메뉴 접근이력 저장

        return (result > 0) ? "수정되었습니다." : "수정에 실패했습니다.";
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
            adminController.insertAccessMenuInfo("/admin/pdctmng/savebiduserInfo", request); // 메뉴 접근이력 저장

        return (result == listSize) ? "저장되었습니다." : "저장에 실패했습니다.";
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

            adminController.insertAccessMenuInfo("/admin/pdctmng/savesucbidmemo", request); // 메뉴 접근이력 저장
            return (result > 0) ? "저장되었습니다." : "저장에 실패했습니다.";
        }

    @RequestMapping("/editproductinfo/{productSeq}")
    public String goEditProductInfo(
        @PathVariable("productSeq") int productSeq
        , SearchDTO searchDTO
        , Model model
        , HttpServletRequest request) {

        Map<String, Object> productInfo = productService.selectProductInfo(productSeq);
        List<Map<String, Object>> bidMap = productService.selectProductBidInfo(productSeq);
        List<Map<String, Object>> imageMap = productService.selectProductImage(productSeq);
        List<Map<String, Object>> memoMap = productService.selectProductMemo(productSeq);
        Map<String, Object> sucBidInfo = productService.selectSucBidInfo(productSeq);
        List<Map<String, Object>> categoryList = productService.selectCategoryList();

        String catrgoryJson = "";
        try {
            // Map 데이터를 JSON 데이터로 변환(Jackson사용)
            catrgoryJson = new ObjectMapper().writeValueAsString(categoryList);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }

        // DB에 있는 html태그 replace
        String description= productInfo.get("description").toString();
        String cleanDescription = description.replaceAll("<[^>]*>", " ");

        productInfo.put("description", cleanDescription);

        adminController.insertAccessMenuInfo("/admin/pdctmng/productview", request); // 메뉴 접근이력 저장

        model.addAttribute("memoMap", memoMap); // 관리자용 메모리스트
        model.addAttribute("productInfo", productInfo); // 물품정보
        model.addAttribute("imageMap", imageMap);   // 물품이미지
        model.addAttribute("categoryList", catrgoryJson); // 카테고리 정보
        model.addAttribute("bidMap", bidMap);   // 입찰정보
        model.addAttribute("sucBidInfo", sucBidInfo);   // 낙찰정보

        adminController.insertAccessMenuInfo("/admin/pdctmng/editproductinfo", request); // 메뉴 접근이력 저장
        return "admin/productMng/productInfoEdit";
    }

    @RequestMapping("/updateproductinfo")
    public String updateProductInfo(Item item, RedirectAttributes redirectAttributes, HttpServletRequest request) {

        int result = 0;
        String msg = "";
        result = productService.updateProductInfo(item);

        if(result > 0) {
            msg = "수정되었습니다.";
        } else{
            msg = "수정에 실패했습니다.";
        }

        redirectAttributes.addFlashAttribute("msg", msg);

        adminController.insertAccessMenuInfo("/admin/pdctmng/updateproductinfo", request); // 메뉴 접근이력 저장
        
        return "redirect:/admin/pdctmng/productview/" + item.getId();
    }
    
    @RequestMapping("/productinquirylist")
    public String goProductInquiryList(SearchDTO searchDTO, Model model, HttpServletRequest request) {
        int totalCount = 0;
        int totalPages = 0;

        List<Map<String, Object>> categoryList = productService.selectCategoryList();
        List<Map<String, Object>> inquiryList = productService.selectInquiryList(searchDTO);
        List<Map<String, Object>> replyList = productService.selectReplyList();
        
        if(!inquiryList.isEmpty()) {
            totalCount = productService.selectInquiryListCount(searchDTO);
            totalPages = (int) Math.ceil((double) totalCount / searchDTO.getPageSize());

        }

        String catrgoryJson = "";
        try {
            // Map 데이터를 JSON 데이터로 변환(Jackson사용)
            catrgoryJson = new ObjectMapper().writeValueAsString(categoryList);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        adminController.insertAccessMenuInfo("/admin/pdctmng/productinquirylist", request); // 메뉴 접근이력 저장

        model.addAttribute("categoryList", catrgoryJson);
        model.addAttribute("inquiryList", inquiryList);
        model.addAttribute("replyList", replyList);
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("totalPages", totalPages);

        return "admin/productMng/productInquiryList";
    }

    @RequestMapping("/saveinquiryreply")
    @ResponseBody
    public String  saveInquiryReply(
        @RequestParam("id") int id
        , @RequestParam("replyContent") String replyContent
        , HttpServletRequest request) {
            int result = 0;
            int userId = adminController.findUserId(request);

            result = productService.saveInquiryReply(id, replyContent, userId);

            return (result > 0) ? "success" : "fail";
        }
    
    @RequestMapping("/selectreplyfragment")
    public String selectReplyFragment(@RequestParam("inquirySeq") int inquirySeq, SearchDTO searchDTO, Model model) {

        // List<Map<String, Object>> inquiryList = productService.selectInquiryList(searchDTO);
        List<Map<String, Object>> replyList = productService.selectReplyListById(inquirySeq);

        // model.addAttribute("inquiryList", inquiryList);
        model.addAttribute("inquirySeq", inquirySeq);
        model.addAttribute("replyList", replyList);

        return "admin/productMng/productInquiryList :: bbb";
    }

    @RequestMapping("/deleteinquiryreply")
    @ResponseBody
    public String deleteInquiryReply(@RequestParam("replyId") int id, Model model, HttpServletRequest request) {
        int result = 0;
        result = productService.deleteInquiryReply(id);

        return (result > 0) ? "success" : "fail";
    }
}
