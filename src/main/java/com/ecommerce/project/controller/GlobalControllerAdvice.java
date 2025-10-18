package com.ecommerce.project.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.ecommerce.project.dto.CompanyDTO;
import com.ecommerce.project.service.admin.AdminService;
import com.ecommerce.project.service.admin.SettingService;

@ControllerAdvice
public class GlobalControllerAdvice {

    @Autowired
    private SettingService settingService;

    @Autowired
    private AdminService adminService;

    @ModelAttribute("companyInfo")
    public CompanyDTO companyInfo() {
        return settingService.selectCompanyInfo();
    }

    @ModelAttribute("todayEndBidCount")
    public Map<String, Object> todayEndBidCount() {
        Map<String, Object> todayMap = new HashMap<>();
        todayMap = adminService.selectTodayEndBidCount();
       
        return todayMap;
    }
}
