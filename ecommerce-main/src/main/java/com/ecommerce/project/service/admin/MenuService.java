package com.ecommerce.project.service.admin;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ecommerce.project.dto.MenuDTO;
import com.ecommerce.project.dto.SearchDTO;
import com.ecommerce.project.mappers.admin.MenuMapper;

@Service
public class MenuService {

    @Autowired
    private MenuMapper menuMapper;

    
    public List<MenuDTO> selectMenuList(MenuDTO menuDTO) {
        return menuMapper.selectMenuList(menuDTO);
    }

    public MenuDTO selectMenuDetailInfo(int id) {
        return menuMapper.selectMenuDetailInfo(id);
    }
    
    public int updateMenuInfo(MenuDTO menuDTO) {
        return menuMapper.updateMenuInfo(menuDTO);
    }    

    public List<Map<String, Object>> selectMenuAccessList(SearchDTO searchDTO) {
        return menuMapper.selectMenuAccessList(searchDTO);
    }    

    public int selectMenuAccessListCount(SearchDTO searchDTO) {
        return menuMapper.selectMenuAccessListCount(searchDTO);
    }

    public int updateMenuSort(@Param("id") int id, @Param("parent") Integer parent, @Param("position") int position, @Param("old_parent") Integer old_parent, @Param("old_position") int old_position) {
        return menuMapper.updateMenuSort(id, parent, position, old_parent, old_position);
    }

    public int insertMenu(@Param("parentId") Integer parentId, @Param("menuName") String menuName, @Param("sortOrder") int sortOrder, @Param("useRole") String useRole) {
        int id = menuMapper.selectMaxMenuId() + 1;  // TO-DO: AUTO INCREMENT로 할지 고민듕~!

        MenuDTO menu = new MenuDTO();
        menu.setParentId(parentId);
        menu.setMenuName(menuName);
        menu.setUseRole(useRole);
        menu.setSortOrder(sortOrder);
        menu.setId(id);
        
        int result = menuMapper.insertMenu(menu);

        return (result > 0) ? menu.getId() : 0;
    }

    public int deleteMenu(@Param("id") int id) {
        return menuMapper.deleteMenu(id);
    }


}
