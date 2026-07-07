package com.blog.service.impl;

import com.blog.common.BusinessException;
import com.blog.common.PageResult;
import com.blog.dto.ArticleCreateDTO;
import com.blog.dto.ArticleQueryDTO;
import com.blog.entity.Article;
import com.blog.entity.Tag;
import com.blog.mapper.ArticleMapper;
import com.blog.mapper.ArticleTagMapper;
import com.blog.mapper.CommentMapper;
import com.blog.mapper.TagMapper;
import com.blog.security.PermissionUtil;
import com.blog.security.UserContext;
import com.blog.service.ArticleService;
import com.blog.vo.ArticleListVO;
import com.blog.vo.ArticleVO;
import com.blog.vo.TagVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ArticleServiceImpl implements ArticleService {

    private final ArticleMapper articleMapper;
    private final ArticleTagMapper articleTagMapper;
    private final TagMapper tagMapper;
    private final CommentMapper commentMapper;

    @Override
    public PageResult<ArticleListVO> page(ArticleQueryDTO query) {
        List<ArticleListVO> records = articleMapper.selectPage(query, query.offset(), query.getPageSize());
        long total = articleMapper.countPage(query);
        for (ArticleListVO vo : records) {
            vo.setTags(loadTagVOs(vo.getId()));
        }
        return new PageResult<>(records, total, query.getPage(), query.getPageSize());
    }

    @Override
    public PageResult<ArticleListVO> pageMine(ArticleQueryDTO query) {
        query.setAuthorId(UserContext.getCurrentUserId());
        return page(query);
    }

    @Override
    public ArticleListVO randomPublished() {
        ArticleListVO vo = articleMapper.selectRandomPublished();
        if (vo == null) {
            throw new BusinessException(40400, "暂无已发布文章");
        }
        vo.setTags(loadTagVOs(vo.getId()));
        return vo;
    }

    @Override
    public ArticleVO getDetail(Long id) {
        ArticleVO vo = articleMapper.selectDetail(id);
        if (vo == null) {
            throw new BusinessException(40400, "文章不存在");
        }
        articleMapper.increaseViewCount(id);
        vo.setTags(loadTagVOs(id));
        return vo;
    }

    @Override
    @Transactional
    public void create(ArticleCreateDTO dto) {
        Article article = new Article();
        BeanUtils.copyProperties(dto, article, "tagIds");
        if (article.getStatus() == null) {
            article.setStatus("DRAFT");
        }
        article.setViewCount(0);
        if (article.getIsTop() == null) {
            article.setIsTop(0);
        }
        article.setAuthorId(UserContext.getCurrentUserId());
        articleMapper.insert(article);
        saveTags(article.getId(), dto.getTagIds());
    }

    @Override
    @Transactional
    public void update(Long id, ArticleCreateDTO dto) {
        Article exist = findExisting(id);
        requireOwnerOrAdmin(exist);
        Article article = new Article();
        BeanUtils.copyProperties(dto, article, "tagIds");
        article.setId(id);
        articleMapper.update(article);
        articleTagMapper.deleteByArticleId(id);
        saveTags(id, dto.getTagIds());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Article exist = findExisting(id);
        requireOwnerOrAdmin(exist);
        articleTagMapper.deleteByArticleId(id);
        commentMapper.deleteByArticleId(id);
        articleMapper.deleteById(id);
    }

    private Article findExisting(Long id) {
        Article exist = articleMapper.findById(id);
        if (exist == null) {
            throw new BusinessException(40400, "文章不存在");
        }
        return exist;
    }

    private void requireOwnerOrAdmin(Article article) {
        Long currentUserId = UserContext.getCurrentUserId();
        if (!PermissionUtil.isAdmin() && !article.getAuthorId().equals(currentUserId)) {
            throw new BusinessException(40300, "无权限操作该文章");
        }
    }

    private void saveTags(Long articleId, List<Long> tagIds) {
        if (tagIds != null) {
            for (Long tagId : tagIds) {
                articleTagMapper.insert(articleId, tagId);
            }
        }
    }

    private List<TagVO> loadTagVOs(Long articleId) {
        List<Tag> tags = tagMapper.findByArticleId(articleId);
        return tags.stream().map(t -> {
            TagVO vo = new TagVO();
            BeanUtils.copyProperties(t, vo);
            return vo;
        }).toList();
    }
}
