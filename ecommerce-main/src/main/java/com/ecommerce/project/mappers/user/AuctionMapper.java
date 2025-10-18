package com.ecommerce.project.mappers.user;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.ecommerce.project.dto.AuctionDTO;

@Mapper
public interface AuctionMapper {

    List<AuctionDTO> selectPastAuctions();
}
