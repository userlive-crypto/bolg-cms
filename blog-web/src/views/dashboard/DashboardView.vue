<script setup>
import { ref, onMounted } from 'vue'
import { getArticleList } from '@/api/article'
import { getCategoryList } from '@/api/category'
import { getTagList } from '@/api/tag'
import { useUserStore } from '@/stores/user'

const user = useUserStore()
const stats = ref({ articles: 0, categories: 0, tags: 0 })

const statCards = [
  { key: 'articles', label: '文章总数', icon: 'Document', tone: 'blue' },
  { key: 'categories', label: '分类总数', icon: 'Folder', tone: 'green' },
  { key: 'tags', label: '标签总数', icon: 'CollectionTag', tone: 'amber' }
]

async function fetchStats() {
  const [articleRes, categories, tags] = await Promise.all([
    getArticleList({ page: 1, pageSize: 1 }),
    getCategoryList(),
    getTagList()
  ])
  stats.value = {
    articles: articleRes.total,
    categories: categories.length,
    tags: tags.length
  }
}

onMounted(fetchStats)
</script>

<template>
  <div class="dashboard">
    <section class="welcome">
      <div>
        <span class="eyebrow">TODAY'S DESK</span>
        <h2>欢迎回来，{{ user.userInfo?.nickname || user.userInfo?.username }}</h2>
        <p>今日的内容、分类和标签都在这里。先掌握全局，再进入具体模块处理。</p>
      </div>
      <div class="date-card">
        <span>Blog CMS</span>
        <strong>Content Ops</strong>
      </div>
    </section>

    <section class="stats">
      <article v-for="card in statCards" :key="card.key" class="stat-card" :class="card.tone">
        <div class="stat-icon">
          <el-icon><component :is="card.icon" /></el-icon>
        </div>
        <div>
          <div class="num">{{ stats[card.key] }}</div>
          <div class="label">{{ card.label }}</div>
        </div>
      </article>
    </section>

    <section class="workbench">
      <div class="panel">
        <h3>工作流</h3>
        <div class="steps">
          <div class="step">
            <span>01</span>
            <strong>撰写文章</strong>
            <p>创建草稿，维护标题、摘要、分类与标签。</p>
          </div>
          <div class="step">
            <span>02</span>
            <strong>发布内容</strong>
            <p>检查正文展示效果，切换发布状态。</p>
          </div>
          <div class="step">
            <span>03</span>
            <strong>管理互动</strong>
            <p>查看评论反馈，维护前台阅读秩序。</p>
          </div>
        </div>
      </div>
      <div class="panel note">
        <h3>项目状态</h3>
        <p>后端接口、JWT 登录、MyBatis 查询和前端代理已经联调通过。下一步可以继续补 BCrypt、权限守卫和逻辑删除。</p>
      </div>
    </section>
  </div>
</template>

<style scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.welcome {
  min-height: 176px;
  display: flex;
  justify-content: space-between;
  gap: 24px;
  padding: 28px;
  border-radius: 8px;
  background:
    linear-gradient(135deg, rgba(23, 32, 47, 0.96), rgba(39, 54, 76, 0.94)),
    repeating-linear-gradient(135deg, rgba(255, 255, 255, 0.08) 0 1px, transparent 1px 18px);
  color: #fff;
  box-shadow: var(--cms-shadow);
}

.eyebrow {
  color: #f7c948;
  font-size: 12px;
  font-weight: 900;
}

.welcome h2 {
  margin-top: 12px;
  font-size: 32px;
  font-weight: 900;
}

.welcome p {
  max-width: 520px;
  margin-top: 12px;
  color: rgba(255, 255, 255, 0.72);
  line-height: 1.8;
}

.date-card {
  width: 190px;
  align-self: stretch;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
  padding: 18px;
  border: 1px solid rgba(255, 255, 255, 0.18);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.08);
}

.date-card span {
  color: rgba(255, 255, 255, 0.68);
  font-size: 13px;
}

.date-card strong {
  margin-top: 6px;
  font-size: 21px;
}

.stats {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 16px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 18px;
  min-height: 126px;
  padding: 24px;
  border: 1px solid var(--cms-line);
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 10px 28px rgba(24, 35, 52, 0.07);
}

.stat-icon {
  width: 54px;
  height: 54px;
  display: grid;
  place-items: center;
  border-radius: 8px;
  font-size: 28px;
}

.blue .stat-icon {
  color: var(--cms-blue);
  background: rgba(39, 110, 241, 0.1);
}

.green .stat-icon {
  color: var(--cms-green);
  background: rgba(47, 155, 105, 0.11);
}

.amber .stat-icon {
  color: var(--cms-amber);
  background: rgba(183, 121, 31, 0.12);
}

.num {
  font-size: 34px;
  line-height: 1;
  font-weight: 900;
}

.label {
  margin-top: 8px;
  color: var(--cms-muted);
}

.workbench {
  display: grid;
  grid-template-columns: minmax(0, 1.4fr) minmax(260px, 0.6fr);
  gap: 16px;
}

.panel {
  padding: 22px;
  border: 1px solid var(--cms-line);
  border-radius: 8px;
  background: #fff;
}

.panel h3 {
  font-size: 18px;
  font-weight: 900;
}

.steps {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
  margin-top: 18px;
}

.step {
  padding: 16px;
  border-radius: 8px;
  background: #f6f8fb;
}

.step span {
  color: var(--cms-blue);
  font-weight: 900;
  font-size: 12px;
}

.step strong {
  display: block;
  margin-top: 8px;
}

.step p,
.note p {
  margin-top: 8px;
  color: var(--cms-muted);
  line-height: 1.7;
}

@media (max-width: 980px) {
  .stats,
  .workbench,
  .steps {
    grid-template-columns: 1fr;
  }

  .welcome {
    flex-direction: column;
  }

  .date-card {
    width: 100%;
  }
}
</style>
