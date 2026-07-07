<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getArticleList, getRandomArticle } from '@/api/article'
import { getCategoryList } from '@/api/category'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const user = useUserStore()
const list = ref([])
const categories = ref([])
const loading = ref(false)
const randomLoading = ref(false)
const pagination = reactive({ page: 1, pageSize: 10, total: 0 })
const currentCategory = ref(null)

async function fetchData() {
  loading.value = true
  try {
    const res = await getArticleList({
      page: pagination.page,
      pageSize: pagination.pageSize,
      status: 'PUBLISHED',
      categoryId: currentCategory.value || undefined
    })
    list.value = res.records
    pagination.total = res.total
  } finally {
    loading.value = false
  }
}

function selectCategory(id) {
  currentCategory.value = id
  pagination.page = 1
  fetchData()
}

function handleLogout() {
  ElMessageBox.confirm('确定退出登录？', '提示', { type: 'warning' })
    .then(() => user.logout())
    .catch(() => {})
}

async function handleRandomArticle() {
  randomLoading.value = true
  try {
    const article = await getRandomArticle()
    if (!article?.id) {
      ElMessage.warning('暂无可漫游的文章')
      return
    }
    router.push(`/post/${article.id}`)
  } finally {
    randomLoading.value = false
  }
}

onMounted(async () => {
  categories.value = await getCategoryList()
  fetchData()
})
</script>

<template>
  <div class="front-home">
    <header class="top-bar">
      <div class="brand" @click="router.push('/home')">
        <span class="brand-mark">BC</span>
        <span>Blog CMS</span>
      </div>
      <div class="actions">
        <template v-if="user.isLoggedIn">
          <span class="reader">{{ user.userInfo?.nickname || user.userInfo?.username }}</span>
          <div class="account-actions">
            <el-button v-if="user.isAdmin" type="primary" plain @click="router.push('/')">进入后台</el-button>
            <el-button v-else type="primary" plain @click="router.push('/front/articles')">我的文章</el-button>
            <el-button class="logout-button" text @click="handleLogout">退出登录</el-button>
          </div>
        </template>
        <el-button v-else type="primary" plain @click="router.push('/login')">登录</el-button>
      </div>
    </header>

    <main class="container">
      <section class="hero">
        <div>
          <span class="eyebrow">BLOG JOURNAL</span>
          <h1>记录技术、生活与每一次新的发布。</h1>
          <p>一个用于实训项目的博客前台。这里展示已发布文章，也能通向完整的内容管理后台。</p>
          <div class="hero-actions">
            <el-button type="primary" :loading="randomLoading" @click="handleRandomArticle">随便看看</el-button>
          </div>
        </div>
        <div class="hero-card">
          <span>Published</span>
          <strong>{{ pagination.total }}</strong>
          <small>篇文章</small>
        </div>
      </section>

      <section class="content-shell">
        <aside class="sidebar">
          <h2>栏目</h2>
          <button :class="{ active: !currentCategory }" @click="selectCategory(null)">全部文章</button>
          <button
            v-for="c in categories"
            :key="c.id"
            :class="{ active: currentCategory === c.id }"
            @click="selectCategory(c.id)"
          >
            {{ c.name }}
          </button>
        </aside>

        <section v-loading="loading" class="post-list">
          <article v-for="a in list" :key="a.id" class="post-card" @click="router.push(`/post/${a.id}`)">
            <div class="post-index">#{{ String(a.id).padStart(2, '0') }}</div>
            <div class="post-main">
              <div class="post-kicker">
                <span>{{ a.categoryName || '未分类' }}</span>
                <span>{{ a.createdAt }}</span>
              </div>
              <h2>
                <el-tag v-if="a.isTop" type="danger" size="small">置顶</el-tag>
                {{ a.title }}
              </h2>
              <p>{{ a.summary || '暂无摘要' }}</p>
              <div class="meta">
                <span>{{ a.authorName }}</span>
                <span><el-icon><View /></el-icon> {{ a.viewCount }}</span>
                <span v-for="t in a.tags" :key="t.id">{{ t.name }}</span>
              </div>
            </div>
            <el-icon class="arrow"><ArrowRight /></el-icon>
          </article>

          <el-empty v-if="!list.length && !loading" description="暂无文章" />

          <el-pagination
            v-if="pagination.total > 0"
            class="pager"
            v-model:current-page="pagination.page"
            :page-size="pagination.pageSize"
            :total="pagination.total"
            layout="prev, pager, next"
            @change="fetchData"
          />
        </section>
      </section>
    </main>
  </div>
</template>

<style scoped>
.front-home {
  position: relative;
  isolation: isolate;
  min-height: 100vh;
  background: #eef2f7;
}

.front-home::before,
.front-home::after {
  position: fixed;
  inset: 0;
  content: '';
  pointer-events: none;
}

.front-home::before {
  z-index: 0;
  background: url('@/assets/home-bg.jpg') center center / cover no-repeat;
}

.front-home::after {
  z-index: 0;
  background:
    linear-gradient(180deg, rgba(250, 248, 241, 0.72) 0%, rgba(239, 244, 248, 0.9) 58%, rgba(239, 244, 248, 0.96) 100%),
    linear-gradient(90deg, rgba(255, 255, 255, 0.72) 0%, rgba(255, 255, 255, 0.38) 48%, rgba(255, 255, 255, 0.74) 100%);
}

.top-bar {
  height: 70px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 clamp(18px, 5vw, 72px);
  position: sticky;
  top: 0;
  z-index: 10;
  background: rgba(251, 250, 246, 0.9);
  border-bottom: 1px solid rgba(220, 227, 237, 0.9);
  backdrop-filter: blur(12px);
}

.brand,
.actions,
.meta,
.post-kicker {
  display: flex;
  align-items: center;
}

.brand {
  gap: 10px;
  cursor: pointer;
  font-weight: 900;
}

.brand-mark {
  width: 34px;
  height: 34px;
  display: grid;
  place-items: center;
  border-radius: 7px;
  background: var(--cms-navy);
  color: #f7c948;
  font-size: 13px;
}

.actions {
  gap: 12px;
}

.reader {
  color: var(--cms-muted);
  font-size: 14px;
}

.account-actions {
  display: flex;
  flex-direction: column;
  align-items: stretch;
  gap: 4px;
}

.account-actions .el-button {
  margin-left: 0;
}

.logout-button {
  min-height: 24px;
  padding: 0 8px;
  color: #8a4650;
  font-size: 13px;
  font-weight: 800;
}

.logout-button:hover {
  color: #c83f51;
  background: rgba(200, 63, 81, 0.08);
}

.container {
  position: relative;
  z-index: 1;
  width: min(1160px, calc(100% - 36px));
  margin: 0 auto;
  padding: 44px 0 56px;
}

.hero {
  min-height: 280px;
  display: grid;
  grid-template-columns: minmax(0, 1fr) 220px;
  gap: 28px;
  align-items: end;
  padding: 36px;
  border: 1px solid var(--cms-line);
  border-radius: 8px;
  background:
    linear-gradient(135deg, rgba(255, 255, 255, 0.94), rgba(255, 255, 255, 0.78)),
    repeating-linear-gradient(90deg, rgba(23, 32, 47, 0.05) 0 1px, transparent 1px 72px);
  box-shadow: var(--cms-shadow);
  backdrop-filter: blur(6px);
}

.eyebrow {
  color: var(--cms-blue);
  font-size: 12px;
  font-weight: 900;
}

.hero h1 {
  max-width: 720px;
  margin-top: 16px;
  font-size: clamp(38px, 6vw, 70px);
  line-height: 1.05;
  font-weight: 900;
}

.hero p {
  max-width: 560px;
  margin-top: 18px;
  color: var(--cms-muted);
  line-height: 1.8;
}

.hero-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 24px;
}

.hero-actions .el-button {
  min-width: 118px;
  height: 42px;
  font-weight: 800;
}

.hero-card {
  min-height: 172px;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
  padding: 18px;
  border-radius: 8px;
  background: var(--cms-navy);
  color: #fff;
}

.hero-card span {
  color: #f7c948;
  font-size: 12px;
  font-weight: 900;
}

.hero-card strong {
  margin-top: 10px;
  font-size: 58px;
  line-height: 1;
}

.hero-card small {
  color: rgba(255, 255, 255, 0.7);
}

.content-shell {
  display: grid;
  grid-template-columns: 210px minmax(0, 1fr);
  gap: 24px;
  margin-top: 24px;
  align-items: start;
}

.sidebar {
  position: sticky;
  top: 94px;
  padding: 18px;
  border: 1px solid var(--cms-line);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.94);
  box-shadow: 0 10px 28px rgba(24, 35, 52, 0.08);
  backdrop-filter: blur(8px);
}

.sidebar h2 {
  margin-bottom: 14px;
  font-size: 17px;
  font-weight: 900;
}

.sidebar button {
  width: 100%;
  height: 38px;
  margin-top: 8px;
  padding: 0 12px;
  border: 1px solid transparent;
  border-radius: 6px;
  background: #f6f8fb;
  color: var(--cms-muted);
  text-align: left;
  cursor: pointer;
}

.sidebar button.active {
  background: var(--cms-navy);
  color: #fff;
}

.post-list {
  min-height: 220px;
}

.post-card {
  display: grid;
  grid-template-columns: 74px minmax(0, 1fr) 32px;
  gap: 18px;
  align-items: center;
  min-height: 178px;
  padding: 24px;
  border: 1px solid var(--cms-line);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.96);
  cursor: pointer;
  transition: transform 0.18s ease, box-shadow 0.18s ease, border-color 0.18s ease;
  backdrop-filter: blur(8px);
}

.post-card + .post-card {
  margin-top: 14px;
}

.post-card:hover {
  transform: translateY(-3px);
  border-color: rgba(39, 110, 241, 0.35);
  box-shadow: var(--cms-shadow);
}

.post-index {
  color: #c2cbd8;
  font-size: 24px;
  font-weight: 900;
}

.post-kicker {
  gap: 12px;
  color: var(--cms-muted);
  font-size: 13px;
}

.post-main h2 {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 10px;
  font-size: 24px;
  font-weight: 900;
}

.post-main p {
  margin-top: 10px;
  color: var(--cms-muted);
  line-height: 1.7;
}

.meta {
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 14px;
  color: #7a8495;
  font-size: 13px;
}

.meta span {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.arrow {
  color: var(--cms-blue);
  font-size: 24px;
}

.pager {
  justify-content: center;
  margin-top: 24px;
}

@media (max-width: 860px) {
  .front-home::before {
    background-position: 42% center;
  }

  .top-bar {
    height: auto;
    align-items: flex-start;
    gap: 12px;
    padding-top: 12px;
    padding-bottom: 12px;
  }

  .actions {
    align-items: flex-start;
  }

  .hero,
  .content-shell {
    grid-template-columns: 1fr;
  }

  .sidebar {
    position: static;
  }

  .post-card {
    grid-template-columns: 1fr;
  }
}
</style>
