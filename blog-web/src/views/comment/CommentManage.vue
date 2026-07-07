<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getArticleList } from '@/api/article'
import { getComments, deleteComment } from '@/api/comment'

const articles = ref([])
const selectedArticle = ref(null)
const comments = ref([])
const loading = ref(false)

// 将评论树拍平，附带层级，方便表格展示
function flatten(list, level = 0, acc = []) {
  for (const c of list) {
    acc.push({ ...c, level })
    if (c.children && c.children.length) flatten(c.children, level + 1, acc)
  }
  return acc
}

async function loadComments() {
  if (!selectedArticle.value) {
    comments.value = []
    return
  }
  loading.value = true
  try {
    const tree = await getComments(selectedArticle.value)
    comments.value = flatten(tree)
  } finally {
    loading.value = false
  }
}

function handleDelete(id) {
  ElMessageBox.confirm('确定删除该评论？', '提示', { type: 'warning' })
    .then(async () => {
      await deleteComment(id)
      ElMessage.success('删除成功')
      loadComments()
    })
    .catch(() => {})
}

onMounted(async () => {
  const res = await getArticleList({ page: 1, pageSize: 100 })
  articles.value = res.records
  if (articles.value.length) {
    selectedArticle.value = articles.value[0].id
    loadComments()
  }
})
</script>

<template>
  <el-card>
    <div class="toolbar">
      <span class="label">选择文章：</span>
      <el-select v-model="selectedArticle" placeholder="请选择文章" style="width: 320px" @change="loadComments">
        <el-option v-for="a in articles" :key="a.id" :label="a.title" :value="a.id" />
      </el-select>
    </div>

    <el-table :data="comments" v-loading="loading" border>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="评论者" width="140">
        <template #default="{ row }">{{ row.nickname || row.username || '匿名' }}</template>
      </el-table-column>
      <el-table-column label="内容" min-width="300">
        <template #default="{ row }">
          <span :style="{ paddingLeft: row.level * 24 + 'px' }">
            <el-tag v-if="row.level > 0" size="small" type="info" style="margin-right: 6px">回复</el-tag>
            {{ row.content }}
          </span>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="时间" width="170" />
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button link type="danger" @click="handleDelete(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-if="!comments.length && !loading" description="暂无评论" />
  </el-card>
</template>

<style scoped>
.toolbar { margin-bottom: 16px; display: flex; align-items: center; }
.label { color: #606266; }
</style>
