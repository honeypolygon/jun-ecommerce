package com.ecommerce.project.mappers.user;

import com.ecommerce.project.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface CategoryMapper {

    List<Category> selectAllCategories();
}