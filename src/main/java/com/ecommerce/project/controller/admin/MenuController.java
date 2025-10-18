package com.ecommerce.project.controller.admin;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.ecommerce.project.dto.MenuDTO;
import com.ecommerce.project.dto.SearchDTO;
import com.ecommerce.project.service.admin.MenuService;

import jakarta.servlet.http.HttpServletRequest;

@RequestMapping("/admin/menumng")
@Controller
@PreAuthorize("hasRole('ADMIN')")
public class MenuController {

    @Autowired
    private AdminController adminController;

    @Autowired
    private MenuService menuService;

    @RequestMapping("/menumnglist")
    public String menuMngList(MenuDTO menuDTO, Model model, HttpServletRequest request) {
        adminController.insertAccessMenuInfo("/admin/menumng/menumnglist", request); // 메뉴 접근이력 저장

        model.addAttribute("menuName", "menuMngList");
        model.addAttribute("useRole", menuDTO.getUseRole());

        return "admin/menuMng/menuMngList";
    }

    @GetMapping("/menujson")
    @ResponseBody
    public List<Map<String, Object>> getMenuJson(MenuDTO menuDTO) {
        List<MenuDTO> menuList = menuService.selectMenuList(menuDTO);
        List<Map<String, Object>> treeData = new ArrayList<>();

        for (MenuDTO menu : menuList) {
            Map<String, Object> node = new HashMap<>();
            node.put("id", menu.getId());
            node.put("parent", menu.getParentId() == null ? "#" : menu.getParentId());
            node.put("text", menu.getMenuName());
            treeData.add(node);
        }
        return treeData;
    }

    @GetMapping("/updatemenusort")
    @ResponseBody
    public String updatemenusort(
        @RequestParam("id") int id
        , @RequestParam(value = "parent", required = false) Integer parent
        , @RequestParam("position") int position
        , @RequestParam(value = "old_parent", required = false) Integer old_parent
        , @RequestParam("old_position") int old_position
        ) {

        int result = 0;
        result = menuService.updateMenuSort(id, parent, position, old_parent, old_position);

        return (result > 0) ? "success" : "fail";
    }

    @GetMapping("/selectmenudetailinfo/{id}")
    @ResponseBody
    public MenuDTO selectMenuDetailInfo(@PathVariable("id") int id) {

        MenuDTO menuDTO = menuService.selectMenuDetailInfo(id);

        return menuDTO;
    }

    @PostMapping("/insertmenu")
    @ResponseBody
    public Map<String, Object> insertMenu(
        @RequestParam(value = "parentId", required = false) Integer parentId
        , @RequestParam(value = "menuName") String menuName
        , @RequestParam(value = "sortOrder") int sortOrder
        , @RequestParam(value = "useRole") String useRole
        ) {

        int resultId = 0;
        resultId = menuService.insertMenu(parentId, menuName, sortOrder, useRole);

        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("success", resultId > 0);
        resultMap.put("id", resultId);

        return resultMap;
    }

    @PostMapping("/deletemenu")
    @ResponseBody
    public String deleteMenu(@RequestParam("id") int id) {

        int result = 0;
        result = menuService.deleteMenu(id);

        return (result > 0) ? "삭제되었습니다." : "삭제에 실패했습니다.";
    }

    @PostMapping("/updatemenuinfo/{id}")
    @ResponseBody
    public String updateMenuInfo(MenuDTO menuDTO){

        int result = 0;
        result = menuService.updateMenuInfo(menuDTO);

        return (result > 0) ? "요청에 성공했습니다." : "요청에 실패했습니다.";
    }

    @RequestMapping("/menuaccesslist")
    public String menuAccessList(SearchDTO searchDTO, Model model, HttpServletRequest request) {
        
        int totalCount = 0;
        int totalPages = 0;

        // 이전 URL 조회
        String beforAddess = request.getHeader("referer");
        
        if(!beforAddess.contains("menuaccesslist")) {
            // 다른 메뉴에서 userloginhistorylist 초기 접근시 검색일자 오늘날짜로 세팅
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Calendar cal = Calendar.getInstance();
            String today = sdf.format(cal.getTime());
            
            searchDTO.setSearchStartDate(today);
            searchDTO.setSearchEndDate(today);
            
            adminController.insertAccessMenuInfo("/admin/menumng/menuaccesslist", request); // 메뉴 접근이력 저장
        }
        
        List<Map<String, Object>> menuAccessList = menuService.selectMenuAccessList(searchDTO);

        if(!menuAccessList.isEmpty()) {
            totalCount = menuService.selectMenuAccessListCount(searchDTO);
            totalPages = (int) Math.ceil((double) totalCount / searchDTO.getPageSize());

        }

        model.addAttribute("menuName", "menuAccessList");
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("menuAccessList", menuAccessList);
        model.addAttribute("searchDTO", searchDTO);

        return "admin/menuMng/menuAccessList";
    }
}
