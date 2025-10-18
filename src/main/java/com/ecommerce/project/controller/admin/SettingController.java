package com.ecommerce.project.controller.admin;

import java.beans.PropertyEditorSupport;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ecommerce.project.dto.AttachFileDTO;
import com.ecommerce.project.dto.BannerDTO;
import com.ecommerce.project.dto.CompanyDTO;
import com.ecommerce.project.dto.PopupDTO;
import com.ecommerce.project.service.admin.FileService;
import com.ecommerce.project.service.admin.SettingService;

import jakarta.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("/admin/settingmng")
@PreAuthorize("hasRole('ADMIN')")
public class SettingController {

    @Autowired
    private AdminController adminController;

    @Autowired
    private SettingService settingService;

    @Autowired
    private FileService fileService;

    @RequestMapping("/settingcompanyinfo")
    public String selectSettingCompanyInfo(CompanyDTO companyDTO, Model model, HttpServletRequest request) {

        CompanyDTO companyInfo = settingService.selectCompanyInfo();
        adminController.insertAccessMenuInfo("/admin/settingmng/settingcompanyinfo", request); // 메뉴 접근이력 저장

        model.addAttribute("companyInfo", companyInfo);
        
        return "admin/settingMng/adminSetting";
    }

    @PostMapping("/updatecompanyinfo")
    @ResponseBody
    public String updateCompanyInfo(CompanyDTO companyDTO) {
        System.out.println("들어오냐#######################");
        int result = 0;
        result = settingService.updateCompanyInfo(companyDTO);

        System.out.println(result + "    result ##########################");

        return (result > 0) ? "success" : "fail";
    }

    @RequestMapping("/changecompanyinfofragment")
    public String changeCompanyInfoFragment(Model model) {

        CompanyDTO companyInfo = settingService.selectCompanyInfo();
        model.addAttribute("companyInfo", companyInfo);
        return "admin/settingMng/adminSetting :: companyInfoView";
    }

    @RequestMapping("/selectpopuplist")
    public String selectSettingPopupInfo(PopupDTO popupDTO, AttachFileDTO attachFileDTO, Model model, HttpServletRequest request) {
        List<Map<String, Object>> popupList = settingService.selectPopupList();
        adminController.insertAccessMenuInfo("/admin/settingmng/selectpopuplist", request); // 메뉴 접근이력 저장

        model.addAttribute("popupList",popupList);

        return "admin/settingMng/popupList";
    }

    @GetMapping("/registerpopup")
    public String registerPopupCreate(HttpServletRequest request) {
        adminController.insertAccessMenuInfo("/admin/settingmng/registerpopup", request); // 메뉴 접근이력 저장
        return "admin/settingMng/popupRegister";
    }
    
    @GetMapping("/selectpopup/{id}")
    public String registerPopupUpdate(@PathVariable("id") int id, Model model, HttpServletRequest request) {
        HashMap<String, Object> popupInfo = settingService.selectPopupInfo(id);
        adminController.insertAccessMenuInfo("/admin/settingmng/selectpopup", request); // 메뉴 접근이력 저장

        model.addAttribute("popupInfo", popupInfo);

        return "admin/settingMng/popupEdit";
    }
    
    @RequestMapping("/insertpopupinfo")
    public String insertPopupInfo(PopupDTO popupDTO, RedirectAttributes redirectAttributes, HttpServletRequest request) {
        int fileId = 0;
        int result = 0;
        String msg = "";

        MultipartFile file = popupDTO.getAttachFile();

        int attachId = 0;
        if(file != null && !file.isEmpty()) {
            // 실제 사진 파일 저장 및 attach_file 테이블 정보저장
            attachId = settingService.selectAttachId();
            fileId = fileService.saveFileInfo(file, attachId, "I", "P");    // I: insert, P: popup
        }

        // 팝업테이블 데이터 저장
        popupDTO.setAttachId(attachId);
        result = settingService.insertPopupInfo(popupDTO);

        if(result > 0 && fileId > 0) msg = "저장되었습니다.";
        else msg = "저장에 실패했습니다.";

        // 메뉴 접근이력 저장
        adminController.insertAccessMenuInfo("/admin/settingmng/insertpopupinfo", request);

        redirectAttributes.addFlashAttribute("msg", msg);
        return "redirect:/admin/settingmng/selectpopuplist";
    }

    @RequestMapping("/updatepopupinfo")
    @ResponseBody
    public Map<String, Object> updatePopupInfo(
            @ModelAttribute PopupDTO popupDTO
            // , @RequestBody AttachFileDTO attachFileDTO
            , @ModelAttribute("attachId") int attachId
            , @RequestParam("isImgUpdate") String isImgUpdate
            , @RequestParam(value = "attachFile", required = false) MultipartFile file
            , HttpServletRequest request
            ) {

        Map<String, Object> resultMap = new HashMap<>();
        int result1 = 0;
        int result2 = 0;
        String msg = "";

        result1 = settingService.updatePopupInfo(popupDTO);
        result2 = (isImgUpdate.equals("imgUpdate")) ?
            fileService.saveFileInfo(file, attachId, "U", "P") : 1;   // U: update,  P: popup
            //  팝업 신규 저장과 같은 service를 타므로 구분값 U(Update)를 같이 보냄
            // 1 => 팝업정보 수정시 input type file의 값이 없으면 기존 이미지로 남겨둠

        msg = (result1 > 0 && result2 > 0) ? "수정되었습니다." : "수정에 실패했습니다.";
        HashMap<String, Object> popupInfo = settingService.selectPopupInfo(popupDTO.getId());

        // 메뉴 접근이력 저장
        adminController.insertAccessMenuInfo("/admin/settingmng/updatepopupinfo", request);

        resultMap.put("msg", msg);
        resultMap.put("popupInfo", popupInfo);

        return resultMap;
    }

    @PostMapping("/deletepopup")
    @ResponseBody
    public String deletePopup(
        @RequestParam("popupArr") String popupArr
        , Model model
        , HttpServletRequest request) {

        PopupDTO popup = new PopupDTO();
        int attachId = 0;
        int result1 = 0;
        int result2 = 0;
        String msg = "";

        String[] popupIdArr = popupArr.split(",");
        int arrLength = popupIdArr.length;

        for(int i=0; i<popupIdArr.length; i++) {
            popup.setId(Integer.parseInt(popupIdArr[i]));
            attachId = settingService.selectAttachIdForDelete(popup.getId());
            result1 += fileService.deleteAttachFile(attachId);
            result2 += settingService.deletePopupInfo(popup.getId());
        }

        msg = (result1 == arrLength && result2 == arrLength) ? "success" : "fail";
        return msg;
    }

    @GetMapping("/selectpopuplistfragment")
    public String selectPopupListFragment(Model model) {
        List<Map<String, Object>> popupList = settingService.selectPopupList();
        model.addAttribute("popupList", popupList);
        return "admin/settingMng/popupList :: popupList";
    }

    @RequestMapping("/selectbannerlist")
    public String selectBannerList(
        Model model, HttpServletRequest request) {

        List<Map<String, Object>> bannerList = settingService.selectBannerList();

        // 메뉴 접근이력 저장
        adminController.insertAccessMenuInfo("/admin/settingmng/selectbannerlist", request);
        
        model.addAttribute("bannerList", bannerList);

        return "admin/settingMng/bannerList";
    }

    @RequestMapping("/insertbannerinfo")
    public String insertBannerInfo(BannerDTO bannerDTO, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        int attachId = 0;
        String msg = "";
        int result = 0;
        int fileResult = 0;

        MultipartFile file = bannerDTO.getAttachFile();

        if(file != null && !file.isEmpty()) {
            // 실제 배너 이미지 파일 저장
            attachId = settingService.selectAttachId();
            fileResult = fileService.saveFileInfo(file, attachId, "I", "B");  // I: insert, B: banner
        }

        // banner 테이블 데이터 저장
        bannerDTO.setAttachId(attachId);
        result = settingService.insertBannerInfo(bannerDTO);
        
        msg = (fileResult > 0 && result > 0) ? "저장되었습니다." : "저장에 실패했습니다.";
        redirectAttributes.addFlashAttribute("msg", msg);

        // 메뉴 접근이력 저장
        adminController.insertAccessMenuInfo("/admin/settingmng/insertbannerinfo", request);

        return "redirect:/admin/settingmng/selectbannerlist";
    }

    @PostMapping("/updatebannerinfo")
    @ResponseBody
    public Map<String, Object> updateBannerInfo(
        @ModelAttribute BannerDTO bannerDTO
        , @RequestParam("id") int id
        , @RequestParam("attachId") int attachId
        , @RequestParam("isImgUpdate") String isImgUpdate
        , @RequestParam(value = "attachFile", required = false) MultipartFile file
        , HttpServletRequest request
        ) {
        Map<String, Object> resultMap = new HashMap<>();

        int result1 = 0;
        int result2 = 0;
        String msg = "";

        result1 = settingService.updateBannerInfo(bannerDTO);
        result2 = (isImgUpdate.equals("imgUpdate")) ?
            fileService.saveFileInfo(file, attachId, "U", "B") : 1;   // U: update,  B: banner
            //  팝업 신규 저장과 같은 service를 타므로 구분값 U(Update)를 같이 보냄
            // 1 => 팝업정보 수정시 input type file의 값이 없으면 기존 이미지로 남겨둠

        msg = (result1 > 0 && result2 > 0) ? "success" : "fail";
        
        // 메뉴 접근이력 저장
        adminController.insertAccessMenuInfo("/admin/settingmng/updatebannerinfo", request);

        resultMap.put("msg", msg);
        return resultMap;
    }

    @GetMapping("/selectbannerlistfragment")
    public String selectBannerListFragment(Model model) {
        List<Map<String, Object>> bannerList = settingService.selectBannerList();
        model.addAttribute("bannerList", bannerList);
        return "admin/settingMng/bannerList :: bannerList";
    }

    @PostMapping("/deletebanner")
    @ResponseBody
    public Map<String, Object> deleteBanner(
        @RequestParam("id") int id
        , @RequestParam("attachId") int attachId
        , Model model
        , HttpServletRequest request) {
            Map<String, Object> resultMap = new HashMap<>();
            int result1 = 0;
            int result2 = 0;
            String msg = "";
            
            result1 = fileService.deleteAttachFile(attachId);
            result2 = settingService.deleteBanner(id);

            msg = (result1 > 0 && result2 > 0) ? "success" : "fail";

            // 메뉴 접근이력 저장
            adminController.insertAccessMenuInfo("/admin/settingmng/deletebanner", request);

            resultMap.put("msg", msg);
        return resultMap;
    }

    // 날짜 형식 포멧
    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(Timestamp.class, new PropertyEditorSupport() {
            @Override
            public void setAsText(String text) throws IllegalArgumentException {
                if (text == null || text.isEmpty()) {
                    setValue(null);
                } else {
                    try {
                        if (text.length() == 10) {
                            text += " 00:00:00"; // 시간 없는 경우 보정
                        }
                        setValue(Timestamp.valueOf(text));
                    } catch (IllegalArgumentException e) {
                        throw new IllegalArgumentException("Timestamp 형식이 잘못되었습니다. yyyy-MM-dd HH:mm:ss 이어야 합니다.");
                    }
                }
            }
        });
    }
}
