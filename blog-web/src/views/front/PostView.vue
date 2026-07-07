<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getArticleDetail } from '@/api/article'
import { getComments, createComment } from '@/api/comment'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const user = useUserStore()

const article = ref(null)
const comments = ref([])
const loading = ref(false)
const commentText = ref('')
const replyTo = ref(null)
const submitting = ref(false)

async function loadAll() {
  loading.value = true
  try {
    article.value = await getArticleDetail(route.params.id)
    comments.value = await getComments(route.params.id)
  } finally {
    loading.value = false
  }
}

function setReply(comment) {
  replyTo.value = { id: comment.id, name: comment.nickname || comment.username }
}

function cancelReply() {
  replyTo.value = null
}

async function submitComment() {
  if (!user.isLoggedIn) {
    ElMessage.warning('请先登录后再评论')
    router.push('/login')
    return
  }
  if (!commentText.value.trim()) {
    ElMessage.warning('评论内容不能为空')
    return
  }
  submitting.value = true
  try {
    await createComment({
      articleId: Number(route.params.id),
      content: commentText.value,
      parentId: replyTo.value?.id || null
    })
    ElMessage.success('评论成功')
    commentText.value = ''
    replyTo.value = null
    comments.value = await getComments(route.params.id)
  } finally {
    submitting.value = false
  }
}

onMounted(loadAll)
</script>

<template>
  <div class="post-view" v-loading="loading">
    <header class="top-bar">
      <div class="brand" @click="router.push('/home')">
        <span class="brand-mark">BC</span>
        <span>Blog CMS</span>
      </div>
      <el-button type="primary" plain @click="router.push('/home')">
        <el-icon><Back /></el-icon>
        返回首页
      </el-button>
    </header>

    <main class="container" v-if="article">
      <article class="article-shell">
        <header class="article-head">
          <span class="eyebrow">{{ article.categoryName || '未分类' }}</span>
          <h1>{{ article.title }}</h1>
          <div class="meta">
            <span>{{ article.authorName }}</span>
            <span>浏览 {{ article.viewCount }}</span>
            <span>{{ article.createdAt }}</span>
          </div>
          <div class="tags">
            <el-tag v-for="t in article.tags" :key="t.id" size="small">{{ t.name }}</el-tag>
          </div>
        </header>

        <div class="content" v-html="article.contentHtml || article.content"></div>
      </article>

      <section class="comment-section">
        <div class="section-title">
          <h2>评论</h2>
          <span>{{ comments.length }} 条</span>
        </div>

        <div class="comment-box">
          <div v-if="replyTo" class="reply-tip">
            回复 @{{ replyTo.name }}
            <el-button link type="info" size="small" @click="cancelReply">取消</el-button>
          </div>
          <el-input
            v-model="commentText"
            type="textarea"
            :rows="4"
            :placeholder="user.isLoggedIn ? '写下你的评论...' : '请先登录后评论'"
          />
          <div class="comment-actions">
            <el-button type="primary" :loading="submitting" @click="submitComment">发表评论</el-button>
          </div>
        </div>

        <div class="comment-list">
          <div v-for="c in comments" :key="c.id" class="comment-item">
            <div class="comment-head">
              <span class="avatar">{{ (c.nickname || c.username || '匿').slice(0, 1) }}</span>
              <div>
                <strong>{{ c.nickname || c.username || '匿名' }}</strong>
                <span>{{ c.createdAt }}</span>
              </div>
            </div>
            <div class="comment-content">{{ c.content }}</div>
            <el-button link type="primary" size="small" @click="setReply(c)">回复</el-button>

            <div v-for="child in c.children" :key="child.id" class="comment-child">
              <div class="comment-head">
                <span class="avatar small">{{ (child.nickname || child.username || '匿').slice(0, 1) }}</span>
                <div>
                  <strong>{{ child.nickname || child.username || '匿名' }}</strong>
                  <span>{{ child.createdAt }}</span>
                </div>
              </div>
              <div class="comment-content">{{ child.content }}</div>
              <el-button link type="primary" size="small" @click="setReply(c)">回复</el-button>
            </div>
          </div>
          <el-empty v-if="!comments.length" description="暂无评论，快来抢沙发" />
        </div>
      </section>
    </main>
  </div>
</template>

<style scoped>
.post-view {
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

.brand {
  display: inline-flex;
  align-items: center;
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

.container {
  width: min(900px, calc(100% - 36px));
  margin: 0 auto;
  padding: 42px 0 60px;
}

.article-shell,
.comment-section {
  border: 1px solid var(--cms-line);
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 16px 40px rgba(24, 35, 52, 0.08);
}

.article-head {
  padding: clamp(30px, 6vw, 58px);
  border-bottom: 1px solid var(--cms-line);
  background:
    linear-gradient(135deg, rgba(247, 201, 72, 0.16), transparent 38%),
    #fff;
}

.eyebrow {
  color: var(--cms-blue);
  font-size: 12px;
  font-weight: 900;
}

.article-head h1 {
  margin-top: 14px;
  font-size: clamp(34px, 6vw, 58px);
  line-height: 1.08;
  font-weight: 900;
}

.meta,
.tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.meta {
  margin-top: 18px;
  color: var(--cms-muted);
  font-size: 14px;
}

.tags {
  margin-top: 18px;
}

.content {
  padding: clamp(30px, 6vw, 58px);
  color: #2d3748;
  font-size: 16px;
  line-height: 1.95;
}

.content :deep(h1),
.content :deep(h2) {
  margin: 22px 0 12px;
  color: var(--cms-ink);
}

.content :deep(p) {
  margin: 12px 0;
}

.comment-section {
  margin-top: 24px;
  padding: clamp(24px, 5vw, 38px);
}

.section-title {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 18px;
}

.section-title h2 {
  font-size: 24px;
  font-weight: 900;
}

.section-title span {
  color: var(--cms-muted);
}

.comment-box {
  margin-bottom: 26px;
}

.reply-tip {
  margin-bottom: 10px;
  color: var(--cms-blue);
  font-size: 13px;
}

.comment-actions {
  margin-top: 12px;
  text-align: right;
}

.comment-item {
  padding: 18px 0;
  border-top: 1px solid #eef2f7;
}

.comment-head {
  display: flex;
  gap: 12px;
  align-items: center;
  margin-bottom: 8px;
}

.comment-head strong {
  display: block;
}

.comment-head span:not(.avatar) {
  color: #9aa4b2;
  font-size: 12px;
}

.avatar {
  width: 36px;
  height: 36px;
  display: grid;
  place-items: center;
  border-radius: 50%;
  background: var(--cms-navy);
  color: #f7c948;
  font-weight: 900;
}

.avatar.small {
  width: 30px;
  height: 30px;
}

.comment-content {
  color: var(--cms-muted);
  line-height: 1.7;
}

.comment-child {
  margin: 14px 0 0 48px;
  padding: 14px;
  border-radius: 8px;
  background: #f6f8fb;
}
</style>
