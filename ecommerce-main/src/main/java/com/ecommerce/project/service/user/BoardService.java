package com.ecommerce.project.service.user;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ecommerce.project.dto.BoardDTO;
import com.ecommerce.project.mappers.user.BoardMapper;

@Service
public class BoardService {

    private final BoardMapper boardMapper;

    @Autowired
    public BoardService(BoardMapper boardMapper) {
        this.boardMapper = boardMapper;
    }

    public void saveBoard(BoardDTO boardDTO) {
        boardMapper.insertBoard(boardDTO);
    }

    public List<BoardDTO> getAllBoards() {
        return boardMapper.selectAllBoards();
    }

    public BoardDTO getBoardById(Long id) {
        return boardMapper.selectBoardById(id);
    }

    public void deleteBoard(Long id) {
        boardMapper.deleteBoard(id);
    }
}