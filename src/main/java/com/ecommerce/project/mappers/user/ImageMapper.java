package com.ecommerce.project.mappers.user;

import com.ecommerce.project.entity.Image;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface ImageMapper {

    void insertImage(Image image);

    List<Image> selectImagesByItemId(Long itemId);

    //대표 이미지 (-Ryu)
    Image selectMainImageByItemId(Long itemId);
}