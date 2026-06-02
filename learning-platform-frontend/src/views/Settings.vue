<template>
  <div class="page-container">
    <div class="settings">
    <el-card class="settings-section">
      <template #header><span class="section-title">修改密码</span></template>
      <el-form :model="pwdForm" :rules="pwdRules" ref="pwdFormRef" label-width="100px" style="max-width: 450px">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="请输入新密码（6-100位）" />
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="pwdLoading" @click="handleChangePwd">保存修改</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="settings-section mt-16">
      <template #header><span class="section-title">AI接口配置</span></template>
      <el-form label-width="120px" style="max-width: 550px">
        <el-form-item label="API地址">
          <el-input v-model="aiConfig.apiUrl" placeholder="如 http://localhost:11434/api/chat" />
          <div class="form-tip">Ollama / OpenAI兼容的API地址</div>
        </el-form-item>
        <el-form-item label="模型名称">
          <el-input v-model="aiConfig.model" placeholder="如 qwen2.5:7b" />
        </el-form-item>
        <el-form-item label="API Key">
          <el-input v-model="aiConfig.apiKey" placeholder="API密钥（如不需要可为空）" />
        </el-form-item>
        <el-form-item label="启用AI">
          <el-switch v-model="aiConfig.enabled" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSaveAiConfig">保存配置</el-button>
          <el-button @click="handleResetAiConfig">恢复默认</el-button>
        </el-form-item>
      </el-form>
      <el-alert
        title="提示"
        type="info"
        :closable="false"
        show-icon
        style="max-width: 550px"
      >
        <template #default>
          <p style="font-size: 12px; line-height: 1.6;">
            这些配置需要同步修改后端 application.yml 中的 ai.api.* 参数才能生效。<br>
            前端仅做展示和参考，实际调用由后端处理。
          </p>
        </template>
      </el-alert>
    </el-card>

    <el-card class="settings-section mt-16">
      <template #header><span class="section-title">关于</span></template>
      <div class="about-content">
        <h3>学习综合平台</h3>
        <p>大二软件工程结课大作业</p>
        <div class="about-info mt-16">
          <div class="about-item"><span>技术栈：</span>Java 21 + Spring Boot 3.3.x + Vue 3 + Element Plus + MySQL</div>
          <div class="about-item"><span>版本：</span>v1.0.0</div>
          <div class="about-item"><span>功能模块：</span>题库管理 | 智能组卷 | AI学习助手 | 二手交易</div>
        </div>
      </div>
    </el-card>
  </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { changePassword } from '@/api/auth'
import { ElMessage } from 'element-plus'

// 修改密码
const pwdLoading = ref(false)
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const pwdFormRef = ref(null)

const validateConfirm = (rule, value, callback) => {
  if (value !== pwdForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 100, message: '新密码长度6-100位', trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' },
  ],
}

const handleChangePwd = async () => {
  const valid = await pwdFormRef.value.validate().catch(() => false)
  if (!valid) return
  pwdLoading.value = true
  try {
    await changePassword({
      oldPassword: pwdForm.oldPassword,
      newPassword: pwdForm.newPassword,
    })
    ElMessage.success('密码修改成功，请重新登录')
    pwdForm.oldPassword = ''
    pwdForm.newPassword = ''
    pwdForm.confirmPassword = ''
    // 清除登录状态
    setTimeout(() => {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      window.location.href = '/login'
    }, 1500)
  } catch {} finally {
    pwdLoading.value = false
  }
}

// AI配置（仅前端展示）
const aiConfig = reactive({
  apiUrl: 'http://localhost:11434/api/chat',
  model: 'qwen2.5:7b',
  apiKey: '',
  enabled: false,
})

const handleSaveAiConfig = () => {
  localStorage.setItem('aiConfig', JSON.stringify(aiConfig))
  ElMessage.success('配置已保存到本地（需同步修改后端配置）')
}

const handleResetAiConfig = () => {
  Object.assign(aiConfig, {
    apiUrl: 'http://localhost:11434/api/chat',
    model: 'qwen2.5:7b',
    apiKey: '',
    enabled: false,
  })
  ElMessage.success('已恢复默认配置')
}

onMounted(() => {
  const saved = localStorage.getItem('aiConfig')
  if (saved) {
    try { Object.assign(aiConfig, JSON.parse(saved)) } catch {}
  }
})
</script>

<style scoped>
.settings-section { margin-bottom: 0; }
.section-title { font-weight: 600; font-size: 15px; }
.form-tip { font-size: 11px; color: var(--text-muted); margin-top: 4px; }

.about-content h3 { font-size: 18px; color: var(--text-primary); }
.about-content > p { color: var(--text-secondary); font-size: 13px; margin-top: 4px; }
.about-info { border-top: 1px solid var(--border-color); padding-top: 12px; }
.about-item { margin-bottom: 6px; font-size: 13px; color: var(--text-secondary); }
.about-item span { color: var(--text-muted); }
</style>
