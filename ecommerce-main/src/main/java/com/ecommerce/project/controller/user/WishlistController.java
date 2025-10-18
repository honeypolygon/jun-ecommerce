package com.ecommerce.project.controller.user;

import com.ecommerce.project.dto.ItemDTO;
import com.ecommerce.project.dto.WishlistDTO;
import com.ecommerce.project.service.user.WIshlistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/wishlist")
public class WishlistController {

    @Autowired
    private WIshlistService wishlistService;

    @PostMapping
    public ResponseEntity<?> addWishlist(@RequestBody WishlistDTO dto) {
        wishlistService.addWishlist(dto);
        return ResponseEntity.ok("관심물품이 등록되었습니다.");
    }

    @PostMapping("/delete")
    public ResponseEntity<?> removeWishlist(@RequestBody WishlistDTO dto) {
        wishlistService.removeWishlist(dto.getUserId(), dto.getItemId());
        return ResponseEntity.ok("관심물품이 삭제되었습니다.");
    }

    @GetMapping("/{userId}")
    public ResponseEntity<List<WishlistDTO>> getUserWishlist(@PathVariable int userId) {
        List<WishlistDTO> list = wishlistService.getWishlistByUser(userId);
        return ResponseEntity.ok(list);
    }

    @GetMapping("/check")
    public ResponseEntity<Boolean> isWishlisted(@RequestParam("userId") int userId, @RequestParam("itemId") int itemId) {
        boolean result = wishlistService.isWishlisted(userId, itemId);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/my")
    public ResponseEntity<List<Integer>> getMyWishlistItemIds(@RequestParam("userId") int userId) {
        List<Integer> itemIdList = wishlistService.getItemIdListByUserId(userId);
        return ResponseEntity.ok(itemIdList);
    }

  @GetMapping("/wishlist/{userId}")
public ResponseEntity<List<ItemDTO>> getWishlistItems(@PathVariable("userId") int userId) {
    List<ItemDTO> list = wishlistService.getWishlistItemDetailByUser(userId);
    return ResponseEntity.ok(list);
}
}