<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { register } from '@/api/auth'

const router = useRouter()
const userStore = useUserStore()

const mode = ref('login')
const loading = ref(false)
const formRef = ref()

const form = reactive({
  username: '',
  password: '',
  nickname: '',
  email: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleSubmit() {
  await formRef.value.validate()
  loading.value = true
  try {
    if (mode.value === 'login') {
      await userStore.login(form.username, form.password)
      ElMessage.success('登录成功')
      router.push(userStore.isAdmin ? '/' : '/home')
    } else {
      await register({
        username: form.username,
        password: form.password,
        nickname: form.nickname,
        email: form.email
      })
      ElMessage.success('注册成功，请登录')
      mode.value = 'login'
    }
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <section class="login-visual">
      <div class="stamp">BLOG CMS</div>
      <h1>把文章、评论和分类收进同一张编辑桌。</h1>
      <p>面向实训项目的内容管理后台，保留清晰的业务入口，也给前台文章一个更像出版物的阅读质感。</p>
      <div class="visual-grid">
        <div class="tile strong">Write</div>
        <div class="tile">Tag</div>
        <div class="tile">Review</div>
        <div class="tile accent">Publish</div>
      </div>
    </section>

    <section class="login-panel">
      <div class="panel-head">
        <div class="brand-mark">BC</div>
        <div>
          <h2>{{ mode === 'login' ? '欢迎回来' : '创建账号' }}</h2>
          <span>{{ mode === 'login' ? '登录 Blog CMS 后台' : '注册一个普通用户账号' }}</span>
        </div>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @keyup.enter="handleSubmit">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" size="large" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" size="large" type="password" show-password placeholder="请输入密码" />
        </el-form-item>
        <template v-if="mode === 'register'">
          <el-form-item label="昵称">
            <el-input v-model="form.nickname" size="large" placeholder="选填" />
          </el-form-item>
          <el-form-item label="邮箱">
            <el-input v-model="form.email" size="large" placeholder="选填" />
          </el-form-item>
        </template>
        <el-button type="primary" :loading="loading" class="submit-btn" size="large" @click="handleSubmit">
          {{ mode === 'login' ? '登录' : '注册' }}
        </el-button>
      </el-form>

      <div class="switch">
        <span v-if="mode === 'login'">还没有账号？<a @click="mode = 'register'">去注册</a></span>
        <span v-else>已有账号？<a @click="mode = 'login'">去登录</a></span>
      </div>
      <div class="tip">默认管理员：admin / admin123</div>
    </section>
  </div>
</template>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  grid-template-columns: minmax(0, 1.1fr) 460px;
  align-items: stretch;
  background:
    radial-gradient(circle at 12% 14%, rgba(247, 201, 72, 0.2), transparent 28%),
    linear-gradient(135deg, #17202f 0%, #26364c 52%, #f7f1df 52.2%, #fbfaf6 100%);
}

.login-visual {
  color: #fff;
  padding: 78px 72px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.stamp {
  width: fit-content;
  padding: 8px 12px;
  border: 1px solid rgba(255, 255, 255, 0.32);
  border-radius: 999px;
  color: #f7c948;
  font-weight: 800;
  font-size: 12px;
}

.login-visual h1 {
  max-width: 660px;
  margin-top: 24px;
  font-size: 52px;
  line-height: 1.12;
  font-weight: 900;
}

.login-visual p {
  max-width: 560px;
  margin-top: 20px;
  color: rgba(255, 255, 255, 0.74);
  line-height: 1.8;
}

.visual-grid {
  width: min(560px, 100%);
  margin-top: 42px;
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 10px;
}

.tile {
  min-height: 86px;
  display: flex;
  align-items: flex-end;
  padding: 14px;
  border: 1px solid rgba(255, 255, 255, 0.16);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.08);
  font-weight: 800;
}

.tile.strong {
  background: #f7c948;
  color: #17202f;
}

.tile.accent {
  background: #2f9b69;
}

.login-panel {
  align-self: center;
  width: 400px;
  margin-right: 58px;
  padding: 34px;
  border: 1px solid rgba(220, 227, 237, 0.9);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.92);
  box-shadow: var(--cms-shadow);
  backdrop-filter: blur(14px);
}

.panel-head {
  display: flex;
  gap: 14px;
  align-items: center;
  margin-bottom: 26px;
}

.brand-mark {
  width: 44px;
  height: 44px;
  display: grid;
  place-items: center;
  border-radius: 8px;
  background: #17202f;
  color: #f7c948;
  font-weight: 900;
}

.panel-head h2 {
  font-size: 24px;
  font-weight: 900;
}

.panel-head span {
  color: var(--cms-muted);
  font-size: 13px;
}

.submit-btn {
  width: 100%;
  margin-top: 4px;
}

.switch {
  text-align: center;
  margin-top: 18px;
  color: var(--cms-muted);
}

.switch a {
  color: var(--cms-blue);
  cursor: pointer;
  font-weight: 800;
}

.tip {
  margin-top: 14px;
  padding: 10px 12px;
  border-radius: 6px;
  background: #f6f8fb;
  color: var(--cms-muted);
  text-align: center;
  font-size: 12px;
}

@media (max-width: 900px) {
  .login-page {
    grid-template-columns: 1fr;
    padding: 20px;
  }

  .login-visual {
    padding: 34px 4px;
  }

  .login-visual h1 {
    font-size: 34px;
  }

  .visual-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .login-panel {
    width: 100%;
    margin: 0;
  }
}
</style>
