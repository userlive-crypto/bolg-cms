-- 博客 CMS 初始数据（测试项目，密码为明文）
USE blog;

-- 默认用户（密码明文）
INSERT INTO t_user(username, password, nickname, email, role, status) VALUES
('admin', 'admin123', '管理员', 'admin@blog.com', 'ADMIN', 1),
('user',  'user123',  '普通用户', 'user@blog.com',  'USER',  1);

-- 默认分类
INSERT INTO t_category(name, description, sort_order) VALUES
('技术', '技术相关文章', 1),
('生活', '生活随笔', 2),
('随笔', '日常记录', 3);

-- 默认标签
INSERT INTO t_tag(name) VALUES
('Java'), ('Spring Boot'), ('Vue'), ('MySQL'), ('前端'), ('后端');

-- 示例文章
INSERT INTO t_article(title, content, content_html, summary, category_id, author_id, status, view_count, is_top) VALUES
('第一篇博客：欢迎使用 Blog CMS',
 '# 欢迎\n\n这是一篇示例文章，使用 Markdown 编写。',
 '<h1>欢迎</h1><p>这是一篇示例文章，使用 Markdown 编写。</p>',
 '这是一篇示例文章，介绍博客系统的基本功能。',
 1, 1, 'PUBLISHED', 10, 1),
('Spring Boot 3 快速入门',
 '## Spring Boot 3\n\nSpring Boot 3 需要 JDK 17 及以上。',
 '<h2>Spring Boot 3</h2><p>Spring Boot 3 需要 JDK 17 及以上。</p>',
 '介绍 Spring Boot 3 的基本用法与环境要求。',
 1, 1, 'PUBLISHED', 5, 0);

-- 示例文章标签关联
INSERT INTO t_article_tag(article_id, tag_id) VALUES
(1, 6),
(2, 1), (2, 2), (2, 6);

-- 示例评论
INSERT INTO t_comment(article_id, user_id, content, parent_id, status) VALUES
(1, 2, '写得不错，学习了！', NULL, 1),
(1, 1, '感谢支持！', 1, 1);
