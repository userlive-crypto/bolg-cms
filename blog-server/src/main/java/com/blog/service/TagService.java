package com.blog.service;

import com.blog.dto.TagDTO;
import com.blog.entity.Tag;

import java.util.List;

public interface TagService {

    List<Tag> list();

    Tag create(TagDTO dto);

    void delete(Long id);
}
