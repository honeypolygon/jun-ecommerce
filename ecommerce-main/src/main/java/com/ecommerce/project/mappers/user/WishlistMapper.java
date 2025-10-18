package com.ecommerce.project.mappers.user;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.ecommerce.project.dto.ItemDTO;
import com.ecommerce.project.dto.WishlistDTO;

@Mapper
public interface WishlistMapper {

    int insertWishlist(WishlistDTO wishlist);
    int deleteWishlist(@Param("userId") int userId, @Param("itemId") int itemId);
    List<WishlistDTO> getUserWishlist(@Param("userId") int userId);
    int isWishlisted(@Param("userId") int userId, @Param("itemId") int itemId);
    List<Integer> selectItemIdsByUserId(@Param("userId") int userId);
    List<ItemDTO> selectWishlistItemDetail(@Param("userId") int userId);
}