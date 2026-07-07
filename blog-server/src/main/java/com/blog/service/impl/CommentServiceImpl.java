package com.blog.service.impl;

import com.blog.dto.CommentCreateDTO;
import com.blog.entity.Comment;
import com.blog.mapper.CommentMapper;
import com.blog.security.UserContext;
import com.blog.service.CommentService;
import com.blog.vo.CommentVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentMapper commentMapper;

    @Override
    public List<CommentVO> listByArticle(Long articleId) {
        List<CommentVO> flat = commentMapper.findByArticleId(articleId);
        Map<Long, CommentVO> map = new HashMap<>();
        for (CommentVO vo : flat) {
            vo.setChildren(new ArrayList<>());
            map.put(vo.getId(), vo);
        }
        List<CommentVO> roots = new ArrayList<>();
        for (CommentVO vo : flat) {
            if (vo.getParentId() == null) {
                roots.add(vo);
            } else {
                CommentVO parent = map.get(vo.getParentId());
                if (parent != null) {
                    parent.getChildren().add(vo);
                } else {
                    roots.add(vo);
                }
            }
        }
        return roots;
    }

    @Override
    public void create(CommentCreateDTO dto) {
        Comment comment = new Comment();
        comment.setArticleId(dto.getArticleId());
        comment.setContent(dto.getContent());
        comment.setParentId(dto.getParentId());
        comment.setUserId(UserContext.getCurrentUserId());
        comment.setStatus(1);
        commentMapper.insert(comment);
    }

    @Override
    public void delete(Long id) {
        commentMapper.deleteById(id);
    }
}
