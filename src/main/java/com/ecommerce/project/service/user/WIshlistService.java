package com.ecommerce.project.service.user;

import com.ecommerce.project.dto.ItemDTO;
import com.ecommerce.project.dto.WishlistDTO;
import com.ecommerce.project.mappers.user.WishlistMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class WIshlistService {

    @Autowired
    private WishlistMapper wishlistMapper;

    public void addWishlist(WishlistDTO dto) {
        wishlistMapper.insertWishlist(dto);
    }

    public void removeWishlist(int userId, int itemId) {
        wishlistMapper.deleteWishlist(userId, itemId);
    }

    public List<WishlistDTO> getWishlistByUser(int userId) {
        return wishlistMapper.getUserWishlist(userId);
    }

    public boolean isWishlisted(int userId, int itemId) {
        return wishlistMapper.isWishlisted(userId, itemId) > 0;
    }

    public List<Integer> getItemIdListByUserId(int userId) {
        return wishlistMapper.selectItemIdsByUserId(userId);
    }

    public List<ItemDTO> getWishlistItemDetailByUser(int userId) {
        return wishlistMapper.selectWishlistItemDetail(userId);
    }
}