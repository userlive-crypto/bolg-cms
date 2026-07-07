package com.blog.service.impl;

import com.blog.common.BusinessException;
import com.blog.dto.TagDTO;
import com.blog.entity.Tag;
import com.blog.mapper.ArticleTagMapper;
import com.blog.mapper.TagMapper;
import com.blog.service.TagService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TagServiceImpl implements TagService {

    private final TagMapper tagMapper;
    private final ArticleTagMapper articleTagMapper;

    @Override
    public List<Tag> list() {
        return tagMapper.findAll();
    }

    @Override
    public Tag create(TagDTO dto) {
        Tag exist = tagMapper.findByName(dto.getName());
        if (exist != null) {
            return exist;
        }
        Tag tag = new Tag();
        tag.setName(dto.getName());
        tagMapper.insert(tag);
        return tag;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        articleTagMapper.deleteByTagId(id);
        tagMapper.deleteById(id);
    }
}
