package com.ecommerce.project.mappers.admin;

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.ecommerce.project.dto.MenuDTO;
import com.ecommerce.project.dto.SearchDTO;

@Mapper
public interface MenuMapper {

    List<MenuDTO> selectMenuList(MenuDTO menuDTO);    // 메뉴관리 - 메뉴관리 리스트
    
    MenuDTO selectMenuDetailInfo(int id);   // 메뉴관리 - 메뉴관리 : 선택된 트리 노드 정보 가져오기
    
    int updateMenuInfo(MenuDTO menuDTO);    // 메뉴관리 - 메뉴관리 : 메뉴 정보 업데이트
    
    List<Map<String, Object>> selectMenuAccessList(SearchDTO searchDTO);   // 메뉴관리 - 메뉴접근이력 리스트

    int selectMenuAccessListCount(SearchDTO searchDTO); // 메뉴관리 - 메뉴접근이력 리스트 totalCount

    int updateMenuSort(@Param("id") int id, @Param("parent") Integer parent, @Param("position") int position, @Param("old_parent") Integer old_parent, @Param("old_position") int old_position);    // jstree dnd 메뉴정보 저장

    int selectMaxMenuId(); // 메뉴테이블 id max값 조회

    int insertMenu(MenuDTO menu); // 메뉴추가

    int deleteMenu(@Param("id") int id); // 메뉴삭제

}
