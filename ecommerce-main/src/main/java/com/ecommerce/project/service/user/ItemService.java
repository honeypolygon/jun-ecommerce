package com.ecommerce.project.service.user;

import com.ecommerce.project.dto.ImageRegisterDTO;
import com.ecommerce.project.dto.ItemDTO;
import com.ecommerce.project.dto.ItemRegisterRequestDTO;
import com.ecommerce.project.entity.Item;
import com.ecommerce.project.entity.Image;
import com.ecommerce.project.mappers.user.ImageMapper;
import com.ecommerce.project.mappers.user.ItemMapper;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ItemService {

    private final ItemMapper itemMapper;
    private final ImageMapper imageMapper;

    @Transactional
    public void registerItem(ItemRegisterRequestDTO dto) {
        Item item = new Item();
        item.setTitle(dto.getTitle());
        item.setDescription(dto.getDescription());
        item.setCategoryId(dto.getCategoryId());
        item.setCategoryPath(dto.getCategoryPath());
        item.setStartPrice(dto.getStartPrice());
        item.setBidUnit(dto.getBidUnit());
        item.setAuctionStartDatetime(dto.getAuctionStartDatetime().toString());
        item.setAuctionEndDatetime(dto.getAuctionEndDatetime().toString());
        item.setDeliveryMethod(dto.getDeliveryMethod());
        item.setFeeResponsibility(dto.getFeeResponsibility());
        item.setPrepaidCost(dto.getPrepaidCost());
        item.setCollectCost(dto.getCollectCost());
        item.setMixDelivery(dto.getMixDelivery());
        item.setSize(dto.getSize());
        item.setTaxStatus(dto.getTaxStatus());
        
        //로그인된 사용자 ID 가져오기
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String loginUserId = authentication.getName();

        item.setUserId(loginUserId);
        

        item.setViewCount(0);
        item.setFavoriteCount(0);
        item.setStatus(1);
        item.setDeleted(0);

        LocalDateTime now = LocalDateTime.now();
        item.setCreateDtm(now);
        item.setUpdateDtm(now);

        String auctionCode = "AUS-" + now.format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + "-" + (int) (Math.random() * 10000);
        item.setAuctionCode(auctionCode);

        // 1. 아이템등록
        itemMapper.insertItem(item);

        // 2. 아이템등록후 ID획득 → 이미지등록
        if (dto.getImages() != null && !dto.getImages().isEmpty()) {
            for (ImageRegisterDTO imageDTO : dto.getImages()) {
                Image image = new Image();
                image.setItemId(item.getId());
                image.setFilename(imageDTO.getFilename());
                image.setImageUrl(imageDTO.getImageUrl());
                image.setSortOrder(imageDTO.getSortOrder());
                image.setIsMain(imageDTO.getIsMain());
                image.setCreateDtm(now);
                image.setUpdateDtm(now);

                imageMapper.insertImage(image);
            }
        }
    }

    // 목록 조회(-Ryu)
    public Integer getStartPrice(Long itemId) {
    return itemMapper.selectStartPriceById(itemId);
}

    public List<Item> getAllItems() {
        return itemMapper.selectAllItems();
    }

    public ItemDTO getItemById(Long id) {
        return itemMapper.selectItemById(id);
    }
    
    public List<ItemDTO> getAllItemsWithSummary() {

        return itemMapper.selectAllItemsWithSummary();
    }


}