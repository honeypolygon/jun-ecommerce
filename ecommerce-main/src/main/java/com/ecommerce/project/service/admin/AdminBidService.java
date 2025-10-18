package com.ecommerce.project.service.admin;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ecommerce.project.dto.SearchDTO;
import com.ecommerce.project.mappers.admin.AdminBidMapper;

@Service
public class AdminBidService {

    @Autowired
    private AdminBidMapper adminBidMapper;

    public List<Map<String, Object>> selectTodayEndList(SearchDTO searchDTO) {
        return adminBidMapper.selectTodayEndList(searchDTO);
    }

    public int selectTodayEndListCount(SearchDTO searchDTO) {
        return adminBidMapper.selectTodayEndListCount(searchDTO);
    }

}
