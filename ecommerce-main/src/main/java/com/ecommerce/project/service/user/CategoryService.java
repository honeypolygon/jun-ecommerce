package com.ecommerce.project.service.user;

import com.ecommerce.project.entity.Category;  // ← これ
import com.ecommerce.project.mappers.user.CategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryMapper categoryMapper;

    public List<Category> getCategoryTree() {
        List<Category> allCategories = categoryMapper.selectAllCategories();
        Map<Long, Category> categoryMap = allCategories.stream()
                .collect(Collectors.toMap(Category::getId, c -> c));

        List<Category> rootCategories = new ArrayList<>();
        for (Category category : allCategories) {
            if (category.getRefId() == null || category.getRefId() == 0) {
                rootCategories.add(category);
            } else {
                Category parent = categoryMap.get(category.getRefId());
                if (parent != null) {
                    parent.getChildren().add(category);
                }
            }
        }

        for (Category root : rootCategories) {
            for (Category child : root.getChildren()) {
                for (Category grandchild : child.getChildren()) {
                    grandchild.setChildren(new ArrayList<>());
                }
            }
        }

        return rootCategories;
    }
}
