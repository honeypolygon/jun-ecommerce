package com.ecommerce.project.service.admin;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ecommerce.project.dto.SearchDTO;
import com.ecommerce.project.mappers.admin.AdminSucBidMapper;

@Service
public class AdminSucBidService {

    @Autowired
    private AdminSucBidMapper adminSucBidMapper;

    public List<Map<String, Object>> selectSucBidList(SearchDTO searchDTO) {

        return adminSucBidMapper.selectSucBidList(searchDTO);
    }

    public int selectSucBidListCount(SearchDTO searchDTO) {
        return adminSucBidMapper.selectSucBidListCount(searchDTO);
    }

}
