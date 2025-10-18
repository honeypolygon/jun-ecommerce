package com.ecommerce.project.service.admin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ecommerce.project.dto.SearchDTO;
import com.ecommerce.project.mappers.admin.AdminMapper;

@Service
public class AdminService {

    @Autowired
    private AdminMapper adminMapper;

    public List<HashMap<String, Object>> excelDownloadUserInfoList(SearchDTO searchDTO) {
        return adminMapper.excelDownloadUserInfoList(searchDTO);
    }

    public List<HashMap<String, Object>> excelDownloadLoginHistoryList(SearchDTO searchDTO) {
        return adminMapper.excelDownloadLoginHistoryList(searchDTO);
    }

    public List<HashMap<String, Object>> excelDownloadMenuAccessList(SearchDTO searchDTO) {
        return adminMapper.excelDownloadMenuAccessList(searchDTO);
    }

    public int selectUserIdInfo(int userId) {
        return adminMapper.selectUserIdInfo(userId);
    }
    
    public int selectMenuIdInfo(String menuUrl) {
        return adminMapper.selectMenuIdInfo(menuUrl);
    }

    public void insertAccessMenuInfo(int userId, int menuId, String ip, String browser) {
        adminMapper.insertAccessMenuInfo(userId, menuId, ip, browser);
    }

    public Map<String, Object> selectTodayEndBidCount() {
        return adminMapper.selectTodayEndBidCount();
    }

}
