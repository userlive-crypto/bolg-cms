<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyArticleList, deleteArticle } from '@/api/article'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const user = useUserStore()
const loading = ref(false)
const list = ref([])
const pagination = reactive({ page: 1, pageSize: 10, total: 0 })

const statusText = {
  DRAFT: '草稿',
  PUBLISHED: '已发布',
  RECYCLED: '回收站'
}

async function fetchData() {
  loading.value = true
  try {
    const res = await getMyArticleList({
      page: pagination.page,
      pageSize: pagination.pageSize
    })
    list.value = res.records
    pagination.total = res.total
  } finally {
    loading.value = false
  }
}

function editArticle(id) {
  router.push(`/front/articles/${id}/edit`)
}

function createArticle() {
  router.push('/front/articles/create')
}

function handleDelete(id) {
  ElMessageBox.confirm('确定删除这篇文章？', '提示', { type: 'warning' })
    .then(async () => {
      await deleteArticle(id)
      ElMessage.success('删除成功')
      fetchData()
    })
    .catch(() => {})
}

onMounted(fetchData)
</script>

<template>
  <div class="my-articles-page">
    <header class="top-bar">
      <div class="brand" @click="router.push('/home')">
        <span class="brand-mark">BC</span>
        <span>Blog CMS</span>
      </div>
      <div class="actions">
        <span class="reader">{{ user.userInfo?.nickname || user.userInfo?.username }}</span>
        <el-button plain @click="router.push('/home')">返回首页</el-button>
        <el-button type="primary" @click="createArticle">写文章</el-button>
      </div>
    </header>

    <main class="container">
      <section class="page-head">
        <span class="eyebrow">AUTHOR DESK</span>
        <h1>我的文章</h1>
        <p>这里管理你自己创建的文章。管理员的全站内容管理仍然在后台完成。</p>
      </section>

      <section v-loading="loading" class="article-list">
        <article v-for="item in list" :key="item.id" class="article-card">
          <div>
            <div class="meta">
              <el-tag size="small" :type="item.status === 'PUBLISHED' ? 'success' : 'info'">
                {{ statusText[item.status] || item.status }}
              </el-tag>
              <span>{{ item.createdAt }}</span>
              <span>{{ item.categoryName || '未分类' }}</span>
            </div>
            <h2>{{ item.title }}</h2>
            <p>{{ item.summary || '暂无摘要' }}</p>
            <div class="tags">
              <span v-for="tag in item.tags" :key="tag.id">{{ tag.name }}</span>
            </div>
          </div>
          <div class="card-actions">
            <el-button plain @click="editArticle(item.id)">编辑</el-button>
            <el-button plain type="danger" @click="handleDelete(item.id)">删除</el-button>
          </div>
        </article>

        <el-empty v-if="!list.length && !loading" description="还没有文章">
          <el-button type="primary" @click="createArticle">写第一篇文章</el-button>
        </el-empty>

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
    </main>
  </div>
</template>

<style scoped>
.my-articles-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #fbfaf6 0%, #eef2f7 100%);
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
  background: rgba(251, 250, 246, 0.86);
  border-bottom: 1px solid rgba(220, 227, 237, 0.9);
  backdrop-filter: blur(12px);
}

.brand,
.actions,
.meta,
.tags,
.card-actions {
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
  gap: 10px;
}

.reader {
  color: var(--cms-muted);
  font-size: 14px;
}

.container {
  width: min(980px, calc(100% - 36px));
  margin: 0 auto;
  padding: 42px 0 60px;
}

.page-head {
  padding: 30px;
  border: 1px solid var(--cms-line);
  border-radius: 8px;
  background: #fff;
  box-shadow: var(--cms-shadow);
}

.eyebrow {
  color: var(--cms-blue);
  font-size: 12px;
  font-weight: 900;
}

.page-head h1 {
  margin-top: 10px;
  font-size: 42px;
  font-weight: 900;
}

.page-head p {
  margin-top: 10px;
  color: var(--cms-muted);
}

.article-list {
  margin-top: 20px;
  min-height: 240px;
}

.article-card {
  display: grid;
  grid-template-columns: minmax(0, 1fr) auto;
  gap: 20px;
  padding: 24px;
  border: 1px solid var(--cms-line);
  border-radius: 8px;
  background: #fff;
}

.article-card + .article-card {
  margin-top: 14px;
}

.meta {
  gap: 10px;
  color: var(--cms-muted);
  font-size: 13px;
}

.article-card h2 {
  margin-top: 12px;
  font-size: 24px;
  font-weight: 900;
}

.article-card p {
  margin-top: 8px;
  color: var(--cms-muted);
  line-height: 1.7;
}

.tags {
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 12px;
}

.tags span {
  color: #7a8495;
  font-size: 13px;
}

.card-actions {
  gap: 8px;
}

.pager {
  justify-content: center;
  margin-top: 24px;
}

@media (max-width: 760px) {
  .top-bar,
  .article-card {
    align-items: flex-start;
  }

  .top-bar,
  .actions {
    flex-wrap: wrap;
    height: auto;
    padding-top: 12px;
    padding-bottom: 12px;
  }

  .article-card {
    grid-template-columns: 1fr;
  }
}
</style>
