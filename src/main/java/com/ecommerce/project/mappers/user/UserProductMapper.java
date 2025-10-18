package com.ecommerce.project.mappers.user;

import com.ecommerce.project.dto.ProductDTO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserProductMapper {
    List<ProductDTO> getAllProducts(); // 정렬 없이 전체 조회

    ProductDTO getProductById(@Param("id") Long id);
}