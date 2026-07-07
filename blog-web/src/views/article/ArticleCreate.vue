<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getArticleDetail, createArticle, updateArticle } from '@/api/article'
import { getCategoryList } from '@/api/category'
import { getTagList } from '@/api/tag'
import { generateSummary, recommendTags } from '@/api/ai'

const route = useRoute()
const router = useRouter()
const formRef = ref()
const loading = ref(false)
const aiLoading = reactive({
  summary: false,
  tags: false
})
const categories = ref([])
const tags = ref([])

const id = computed(() => route.params.id)
const isEdit = computed(() => !!id.value)
const isFrontEditor = computed(() => route.path.startsWith('/front/articles'))
const backPath = computed(() => (isFrontEditor.value ? '/front/articles' : '/articles'))
const pageTitle = computed(() => (isEdit.value ? '编辑文章' : '写文章'))
const contentCount = computed(() => form.content.length)
const statusText = {
  DRAFT: '草稿',
  PUBLISHED: '已发布',
  RECYCLED: '回收站'
}

const form = reactive({
  title: '',
  categoryId: null,
  tagIds: [],
  summary: '',
  cover: '',
  content: '',
  status: 'DRAFT',
  isTop: 0
})

const rules = {
  title: [{ required: true, message: '请输入文章标题', trigger: 'blur' }]
}

function toHtml(text) {
  if (!text) return ''
  const escaped = text
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
  return escaped
    .split('\n')
    .map(line => {
      if (line.startsWith('## ')) return `<h2>${line.slice(3)}</h2>`
      if (line.startsWith('# ')) return `<h1>${line.slice(2)}</h1>`
      return line.trim() ? `<p>${line}</p>` : ''
    })
    .join('')
}

function buildAiPayload() {
  return {
    title: form.title,
    content: form.content,
    existingTags: tags.value.map(t => t.name)
  }
}

function checkAiContent() {
  if (!form.content.trim()) {
    ElMessage.warning('请先输入正文内容')
    return false
  }
  return true
}

async function handleAiSummary() {
  if (!checkAiContent()) return
  aiLoading.summary = true
  try {
    form.summary = await generateSummary(buildAiPayload())
    ElMessage.success('AI 摘要已生成')
  } finally {
    aiLoading.summary = false
  }
}

async function handleAiTags() {
  if (!checkAiContent()) return
  aiLoading.tags = true
  try {
    const names = await recommendTags(buildAiPayload())
    const matchedIds = tags.value
      .filter(t => names.includes(t.name))
      .map(t => t.id)
    form.tagIds = Array.from(new Set([...form.tagIds, ...matchedIds]))
    ElMessage.success(matchedIds.length ? 'AI 标签已推荐' : '暂无匹配的已有标签')
  } finally {
    aiLoading.tags = false
  }
}

function goBack() {
  router.push(backPath.value)
}

async function handleSubmit() {
  await formRef.value.validate()
  loading.value = true
  const payload = {
    title: form.title,
    categoryId: form.categoryId,
    tagIds: form.tagIds,
    summary: form.summary,
    cover: form.cover,
    content: form.content,
    contentHtml: toHtml(form.content),
    status: form.status,
    isTop: form.isTop
  }
  try {
    if (isEdit.value) {
      await updateArticle(id.value, payload)
      ElMessage.success('更新成功')
    } else {
      await createArticle(payload)
      ElMessage.success('创建成功')
    }
    goBack()
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  ;[categories.value, tags.value] = await Promise.all([getCategoryList(), getTagList()])
  if (isEdit.value) {
    const detail = await getArticleDetail(id.value)
    form.title = detail.title
    form.categoryId = detail.categoryId
    form.tagIds = (detail.tags || []).map(t => t.id)
    form.summary = detail.summary
    form.cover = detail.cover
    form.content = detail.content
    form.status = detail.status
    form.isTop = detail.isTop
  }
})
</script>

<template>
  <div class="article-create" :class="{ 'front-editor': isFrontEditor }">
    <header v-if="isFrontEditor" class="writer-bar">
      <div class="bar-left">
        <div class="brand" @click="router.push('/home')">
          <span class="brand-mark">BC</span>
          <span>Blog CMS</span>
        </div>
        <div class="bar-context">
          <strong>{{ pageTitle }}</strong>
          <span>{{ statusText[form.status] || form.status }}</span>
        </div>
      </div>
      <div class="bar-actions">
        <el-button plain @click="goBack">返回我的文章</el-button>
        <el-button type="primary" :loading="loading" @click="handleSubmit">保存文章</el-button>
      </div>
    </header>

    <main class="editor-shell">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="editor-form">
        <div class="editor-grid">
          <section class="writing-panel">
            <div v-if="isFrontEditor" class="document-strip">
              <span>{{ pageTitle }}</span>
              <span>{{ contentCount }} 字符</span>
            </div>

            <el-form-item prop="title" class="title-field">
              <el-input v-model="form.title" placeholder="请输入文章标题" />
            </el-form-item>

            <div class="write-meta">
              <span>Markdown 正文</span>
              <span>{{ contentCount }} 字符</span>
            </div>

            <el-form-item class="content-field">
              <el-input
                v-model="form.content"
                type="textarea"
                :autosize="{ minRows: 22 }"
                placeholder="从这里开始写作。支持简单 Markdown，例如：# 一级标题、## 二级标题。"
              />
            </el-form-item>
          </section>

          <aside class="settings-panel">
            <section class="panel-section">
              <h2>发布设置</h2>
              <el-form-item label="状态">
                <el-select v-model="form.status" style="width: 100%">
                  <el-option label="草稿" value="DRAFT" />
                  <el-option label="已发布" value="PUBLISHED" />
                  <el-option v-if="!isFrontEditor" label="回收站" value="RECYCLED" />
                </el-select>
              </el-form-item>
              <el-form-item v-if="!isFrontEditor" label="置顶">
                <el-switch v-model="form.isTop" :active-value="1" :inactive-value="0" />
              </el-form-item>
            </section>

            <section class="panel-section">
              <h2>分类与标签</h2>
              <el-form-item label="分类">
                <el-select v-model="form.categoryId" placeholder="请选择分类" clearable style="width: 100%">
                  <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
                </el-select>
              </el-form-item>
              <el-form-item label="标签">
                <el-select v-model="form.tagIds" multiple placeholder="请选择标签" style="width: 100%">
                  <el-option v-for="t in tags" :key="t.id" :label="t.name" :value="t.id" />
                </el-select>
                <el-button class="ai-button" size="small" plain :loading="aiLoading.tags" @click="handleAiTags">
                  AI 推荐标签
                </el-button>
              </el-form-item>
            </section>

            <section class="panel-section">
              <h2>摘要与封面</h2>
              <el-form-item label="摘要">
                <el-input v-model="form.summary" type="textarea" :rows="4" placeholder="文章摘要（选填）" />
                <el-button class="ai-button" size="small" plain :loading="aiLoading.summary" @click="handleAiSummary">
                  AI 生成摘要
                </el-button>
              </el-form-item>
              <el-form-item label="封面 URL">
                <el-input v-model="form.cover" placeholder="选填" />
              </el-form-item>
            </section>

            <section class="panel-actions">
              <el-button type="primary" :loading="loading" @click="handleSubmit">保存文章</el-button>
              <el-button @click="goBack">取消</el-button>
            </section>
          </aside>
        </div>
      </el-form>
    </main>
  </div>
</template>

<style scoped>
.article-create {
  min-height: 100%;
}

.front-editor {
  min-height: 100vh;
  background:
    linear-gradient(90deg, rgba(18, 31, 53, 0.035) 1px, transparent 1px),
    linear-gradient(180deg, #f7f3ea 0%, #eef3f7 100%);
  background-size: 28px 28px, auto;
}

.writer-bar {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 48px;
  position: sticky;
  top: 0;
  z-index: 20;
  background: rgba(249, 246, 239, 0.92);
  border-bottom: 1px solid var(--cms-line);
  backdrop-filter: blur(12px);
}

.bar-left,
.brand,
.bar-actions,
.write-meta,
.panel-actions {
  display: flex;
  align-items: center;
}

.bar-left {
  min-width: 0;
  gap: 18px;
}

.brand {
  gap: 10px;
  flex: none;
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

.bar-context {
  min-width: 0;
  display: flex;
  align-items: baseline;
  gap: 10px;
  padding-left: 18px;
  border-left: 1px solid var(--cms-line);
}

.bar-context strong {
  color: var(--cms-ink);
  font-size: 17px;
  font-weight: 900;
}

.bar-context span {
  flex: none;
  color: var(--cms-muted);
  font-size: 13px;
  font-weight: 700;
}

.bar-actions {
  gap: 10px;
}

.bar-actions .el-button {
  min-width: 108px;
}

.editor-shell {
  width: min(1320px, calc(100% - 36px));
  margin: 0 auto;
  padding: 24px 0 56px;
}

.front-editor .editor-shell {
  width: min(1480px, calc(100% - 48px));
  padding-top: 18px;
  padding-bottom: 40px;
}

.editor-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 340px;
  gap: 20px;
  align-items: start;
}

.front-editor .editor-grid {
  grid-template-columns: minmax(720px, 1fr) 360px;
  gap: 16px;
}

.writing-panel,
.settings-panel {
  border: 1px solid var(--cms-line);
  border-radius: 8px;
  background: #fff;
  box-shadow: 0 16px 38px rgba(24, 35, 52, 0.08);
}

.writing-panel {
  min-width: 0;
  padding: 32px 36px;
}

.front-editor .writing-panel {
  min-height: calc(100vh - 122px);
}

.document-strip {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
  color: var(--cms-muted);
  font-size: 13px;
  font-weight: 800;
}

.document-strip span:last-child {
  flex: none;
}

.settings-panel {
  position: sticky;
  top: 82px;
  max-height: calc(100vh - 100px);
  overflow: auto;
  padding: 16px 18px 0;
  scrollbar-width: thin;
}

.title-field {
  margin-bottom: 14px;
}

.title-field :deep(.el-input__wrapper) {
  min-height: 64px;
  padding: 0;
  box-shadow: none;
  border-radius: 0;
  border-bottom: 2px solid #eef2f7;
}

.title-field :deep(.el-input__inner) {
  height: 64px;
  font-size: 40px;
  font-weight: 900;
  letter-spacing: 0;
  color: var(--cms-ink);
}

.write-meta {
  justify-content: space-between;
  margin-bottom: 10px;
  color: var(--cms-muted);
  font-size: 13px;
}

.content-field {
  margin-bottom: 0;
}

.content-field :deep(.el-textarea__inner) {
  min-height: 560px !important;
  padding: 24px 26px;
  border-radius: 8px;
  line-height: 1.9;
  font-size: 16px;
  letter-spacing: 0;
  resize: vertical;
  color: #172033;
  background: #fbfcfe;
  border-color: #e3e9f0;
}

.front-editor .content-field :deep(.el-textarea__inner) {
  min-height: calc(100vh - 310px) !important;
}

.panel-section {
  padding-bottom: 18px;
  border-bottom: 1px solid #edf1f6;
}

.panel-section + .panel-section {
  padding-top: 18px;
}

.panel-section h2 {
  margin-bottom: 14px;
  font-size: 16px;
  font-weight: 900;
  letter-spacing: 0;
}

.panel-section :deep(.el-form-item__label) {
  color: #4e5b6d;
  font-weight: 800;
}

.ai-button {
  margin-top: 8px;
  width: 100%;
}

.panel-actions {
  gap: 10px;
  position: sticky;
  bottom: 0;
  margin: 0 -18px;
  padding: 16px 18px;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.88), #fff 38%);
  border-top: 1px solid #edf1f6;
}

.panel-actions .el-button {
  flex: 1;
  min-height: 36px;
}

@media (max-width: 1120px) {
  .front-editor .editor-grid {
    grid-template-columns: 1fr;
  }

  .settings-panel {
    position: static;
    max-height: none;
  }
}

@media (max-width: 980px) {
  .writer-bar {
    height: auto;
    align-items: flex-start;
    flex-wrap: wrap;
    gap: 12px;
    padding: 12px 18px;
  }

  .bar-left {
    width: 100%;
    justify-content: space-between;
  }

  .bar-context {
    padding-left: 12px;
  }

  .editor-grid {
    grid-template-columns: 1fr;
  }

  .front-editor .editor-shell {
    width: min(100% - 24px, 760px);
    padding-top: 14px;
  }

  .writing-panel {
    padding: 22px 18px;
  }

  .title-field :deep(.el-input__inner) {
    font-size: 30px;
  }

  .content-field :deep(.el-textarea__inner) {
    min-height: 420px !important;
    padding: 18px;
  }

  .bar-actions {
    width: 100%;
  }

  .bar-actions .el-button {
    flex: 1;
    min-width: 0;
  }
}
</style>
