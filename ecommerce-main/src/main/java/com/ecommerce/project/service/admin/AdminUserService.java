package com.ecommerce.project.service.admin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ecommerce.project.dto.SearchDTO;
import com.ecommerce.project.dto.UserDTO;
import com.ecommerce.project.mappers.admin.AdminUserMapper;

@Service
public class AdminUserService {

    @Autowired
    private AdminUserMapper adminUserMapper;

    public List<HashMap<String,Object>> selectUserInfoList(SearchDTO searchDTO) {
        return adminUserMapper.selectUserInfoList(searchDTO);
    }

    public int selectUserInfoListCount(SearchDTO searchDTO) {
        return adminUserMapper.selectUserInfoListCount(searchDTO);
    }
    
    public UserDTO selectUserInfo(int id) {
        return adminUserMapper.selectUserInfo(id);
    }

    public List<HashMap<String, Object>> selectLoginHistoryListPopup(@Param("id") int id, @Param("searchDTO") SearchDTO searchDTO) {
        return adminUserMapper.selectLoginHistoryListPopup(id, searchDTO);
    }

    public  List<HashMap<String,Object>> selectLoginHistory(SearchDTO searchDTO) {
        return adminUserMapper.selectLoginHistoryList(searchDTO);
    }

    public int selectLoginHistoryListCount(SearchDTO searchDTO) {
        return adminUserMapper.selectLoginHistoryListCount(searchDTO);
    }

    public int selectLoginHistoryListPopupTotalCount(@Param("id") int id) {
        return adminUserMapper.selectLoginHistoryListPopupTotalCount(id);
    }

    public int updateUserPassword(@Param("id") int id, @Param("password") String password) {
        return adminUserMapper.updateUserPassword(id, password);
    }

    public List<Map<String, Object>> selectEmailCode() {
        return adminUserMapper.selectEmailCode();
    }

    public List<Map<String, Object>> selectTelCode() {
        return adminUserMapper.selectTelCode();
    }

    public int updateUserInfo(UserDTO userDTO) {
        return adminUserMapper.updateUserInfo(userDTO);
    }


}
