<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getTagList, createTag, deleteTag } from '@/api/tag'

const loading = ref(false)
const list = ref([])
const dialogVisible = ref(false)
const formRef = ref()
const form = reactive({ name: '' })
const rules = { name: [{ required: true, message: '请输入标签名称', trigger: 'blur' }] }

async function fetchData() {
  loading.value = true
  try {
    list.value = await getTagList()
  } finally {
    loading.value = false
  }
}

function openCreate() {
  form.name = ''
  dialogVisible.value = true
}

async function handleSubmit() {
  await formRef.value.validate()
  await createTag(form)
  ElMessage.success('创建成功')
  dialogVisible.value = false
  fetchData()
}

function handleDelete(id) {
  ElMessageBox.confirm('确定删除该标签？', '提示', { type: 'warning' })
    .then(async () => {
      await deleteTag(id)
      ElMessage.success('删除成功')
      fetchData()
    })
    .catch(() => {})
}

onMounted(fetchData)
</script>

<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-button type="primary" @click="openCreate"><el-icon><Plus /></el-icon> 新增标签</el-button>
      </div>
      <div v-loading="loading" class="tag-list">
        <el-tag v-for="t in list" :key="t.id" closable size="large" class="tag-item"
                @close="handleDelete(t.id)">
          {{ t.name }}
        </el-tag>
        <el-empty v-if="!list.length && !loading" description="暂无标签" />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" title="新增标签" width="400px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="70px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.toolbar { margin-bottom: 16px; }
.tag-list { display: flex; flex-wrap: wrap; gap: 12px; min-height: 60px; }
.tag-item { cursor: default; }
</style>
