package com.ecommerce.project.mappers.user;

import com.ecommerce.project.dto.ItemDTO;
import com.ecommerce.project.entity.Item;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ItemMapper {
    
    //상품 리스트(-Ryu)
    List<Item> selectAllItems();
    ItemDTO selectItemById(@Param("id") Long id);
    List<ItemDTO> selectAllItemsWithSummary();
    Integer selectStartPriceById(@Param("itemId") Long itemId);
    ///

    void insertItem(Item item);
}
