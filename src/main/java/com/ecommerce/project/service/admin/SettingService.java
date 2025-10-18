package com.ecommerce.project.service.admin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ecommerce.project.dto.BannerDTO;
import com.ecommerce.project.dto.CompanyDTO;
import com.ecommerce.project.dto.PopupDTO;
import com.ecommerce.project.mappers.admin.SettingMapper;

@Service
public class SettingService {

    @Autowired
    private SettingMapper settingMapper;

    public CompanyDTO selectCompanyInfo() {
        return settingMapper.selectCompanyInfo();
    }

    public int updateCompanyInfo(CompanyDTO companyDTO) {
        return settingMapper.updateCompanyInfo(companyDTO);
    }

    public int insertPopupInfo(PopupDTO popupDTO) {
        return settingMapper.insertPopupInfo(popupDTO);
    }

    public List<Map<String, Object>> selectPopupList() {
        return settingMapper.selectPopupList();
    }

    public HashMap<String, Object> selectPopupInfo(int id) {
        return settingMapper.selectPopupInfo(id);
    }

    public int updatePopupInfo(PopupDTO popupDTO) {
        return settingMapper.updatePopupInfo(popupDTO);
    }

    public int insertBannerInfo(BannerDTO bannerDTO) {
        return settingMapper.insertBannerInfo(bannerDTO);
    }

    public List<Map<String, Object>> selectBannerList() {
        List<Map<String, Object>> bannerList = settingMapper.selectBannerList();
        return bannerList;
    }

    public int deleteBanner(int id) {
        return settingMapper.deleteBannerInfo(id);
    }

    public int selectAttachId() {
        return settingMapper.selectAttachId() + 1;
    }

    public int updateBannerInfo(BannerDTO bannerDTO) {
        return settingMapper.updateBannerInfo(bannerDTO);
    }

    public int selectAttachIdForDelete(int id) {
        return settingMapper.selectAttachIdForDelete(id);
    }

    public int deletePopupInfo(int id) {
        return settingMapper.deletePopupInfo(id);
    }

}
