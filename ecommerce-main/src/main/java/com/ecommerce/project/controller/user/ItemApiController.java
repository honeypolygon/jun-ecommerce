package com.ecommerce.project.controller.user;

import com.ecommerce.project.dto.ItemDTO;
import com.ecommerce.project.dto.ItemRegisterRequestDTO;
import com.ecommerce.project.entity.Item;
import com.ecommerce.project.service.user.ItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
public class ItemApiController {

    private final ItemService itemService;

    @PostMapping
    public ResponseEntity<Map<String, String>> registerItem(@RequestBody ItemRegisterRequestDTO itemDTO) {
        itemService.registerItem(itemDTO);
        return ResponseEntity.ok(Map.of("message", "商品が正常に登録されました。"));
    }

    //상품 리스트(-Ryu)
    @GetMapping
        public ResponseEntity<List<Item>> getItemList() {
            List<Item> itemList = itemService.getAllItems();
            return ResponseEntity.ok(itemList);
        }

    @GetMapping("/{id}")
    public ResponseEntity<ItemDTO> getItemById(@PathVariable("id") Long id) {
        ItemDTO item = itemService.getItemById(id);
        if (item != null) {
            return ResponseEntity.ok(item);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    @GetMapping("/summary")
    public ResponseEntity<List<ItemDTO>> getItemSummaries() {
        List<ItemDTO> itemList = itemService.getAllItemsWithSummary();
        return ResponseEntity.ok(itemList);
    }
    
}
