package com.ecommerce.project.mappers.user;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.ecommerce.project.dto.BoardDTO;

@Mapper
public interface BoardMapper {

    // 게시글 전체 조회
    List<BoardDTO> selectAllBoards();

    // 게시글 상세 조회
    BoardDTO selectBoardById(Long id);

    // 게시글 등록
    void insertBoard(BoardDTO board);

    // 게시글 삭제
    void deleteBoard(Long id);

    // 조회수 증가
    void updateViewCount(Long id);
}