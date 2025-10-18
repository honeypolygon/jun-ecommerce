package com.ecommerce.project.mappers;

import org.apache.ibatis.annotations.Mapper;

import com.ecommerce.project.dto.LoginHistoryDTO;

@Mapper
public interface LoginHistoryMapper {
    void insertLoginHistory(LoginHistoryDTO history);
}
