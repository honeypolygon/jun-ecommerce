package com.ecommerce.project.mappers;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ScheduleMapper {

    void insertSucBidInfo(String now);

}
