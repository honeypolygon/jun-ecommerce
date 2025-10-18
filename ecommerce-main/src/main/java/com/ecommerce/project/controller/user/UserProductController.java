package com.ecommerce.project.controller.user;

import com.ecommerce.project.dto.ProductDTO;
import com.ecommerce.project.mappers.user.UserProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/products")
public class UserProductController {

    private final UserProductMapper userProductMapper;

    @GetMapping
    public List<ProductDTO> getProducts() {
        return userProductMapper.getAllProducts();
    }

       @GetMapping("/{id}")
    public ProductDTO getProductById(@PathVariable("id") Long id){
        return userProductMapper.getProductById(id);
    }
}