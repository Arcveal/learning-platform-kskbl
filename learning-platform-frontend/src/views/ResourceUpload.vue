<template>
  <div class="page-container">
    <div class="mb-16">
      <el-breadcrumb separator=">">
        <el-breadcrumb-item :to="{ path: '/resources' }">资源中心</el-breadcrumb-item>
        <el-breadcrumb-item>上传资源</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <!-- 标题 -->
    <h2 class="page-title">📤 上传学习资源</h2>

    <!-- 步骤条 -->
    <div class="upload-steps">
      <div class="upload-step done"><span class="step-num">✓</span> 选择文件</div>
      <span class="step-arrow">→</span>
      <div class="upload-step current"><span class="step-num">2</span> 填写信息</div>
      <span class="step-arrow">→</span>
      <div class="upload-step"><span class="step-num">3</span> AI 审核</div>
      <span class="step-arrow">→</span>
      <div class="upload-step"><span class="step-num">4</span> 发布</div>
    </div>

    <div class="s4-layout">
      <!-- 左侧主表单 -->
      <main class="s4-main">
        <!-- 文件拖拽区 -->
        <div class="dropzone" @click="triggerFileInput">
          <div class="dz-icon">📁</div>
          <div class="dz-title" v-if="!selectedFile">点击或拖拽文件到此处上传</div>
          <div class="dz-title" v-else>✅ 文件已选择：{{ selectedFile.name }}</div>
          <div class="dz-hint" v-if="!selectedFile">支持 MP4、PDF、PPT、DOC、ZIP 等格式 · 最大 2GB</div>
          <div class="dz-hint" v-else>{{ formatSize(selectedFile.size) }} · <a href="#" @click.stop.prevent="selectedFile = null">重新选择</a></div>
          <input type="file" ref="fileInput" style="display:none" @change="onFileSelected" />
        </div>

        <!-- 表单 -->
        <div class="form-group">
          <label>📝 资源标题 <span class="required">*</span></label>
          <el-input v-model="form.title" placeholder="请输入资源标题..." />
        </div>

        <div class="form-row">
          <div class="form-group">
            <label>📂 资源分类 <span class="required">*</span></label>
            <el-select v-model="form.category" placeholder="请选择分类" style="width:100%">
              <el-option label="学习笔记" value="NOTES" />
              <el-option label="网课视频" value="VIDEO" />
              <el-option label="课件/PPT" value="PPT" />
              <el-option label="历年真题" value="EXAM" />
              <el-option label="学术论文" value="PAPER" />
            </el-select>
          </div>
          <div class="form-group">
            <label>📈 难度等级</label>
            <el-select v-model="form.difficulty" placeholder="请选择难度" style="width:100%">
              <el-option label="入门" value="EASY" />
              <el-option label="中级" value="MEDIUM" />
              <el-option label="高级" value="HARD" />
            </el-select>
          </div>
        </div>

        <div class="form-group">
          <label>🏷️ 标签</label>
          <div class="card tag-input-wrap">
            <span class="tag-ai" v-for="(tag, i) in form.tags" :key="i">
              🏷️ {{ tag }} <span class="remove" @click="form.tags.splice(i,1)">×</span>
            </span>
            <span class="ai-hint-tag" v-if="form.tags.length === 0">← AI 自动识别</span>
            <el-input
              v-model="tagInput"
              placeholder="添加自定义标签..."
              size="small"
              class="tag-add-input"
              @keyup.enter="addTag"
            />
          </div>
        </div>

        <div class="form-group">
          <label>📄 资源描述</label>
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入资源描述..." />
        </div>

        <div class="form-group">
          <label>👁 可见性</label>
          <div class="vis-options">
            <label><input type="radio" v-model="form.visibility" value="public" /> 🌐 公开（所有人可见，可获积分奖励）</label>
            <label><input type="radio" v-model="form.visibility" value="private" /> 🔒 仅自己可见</label>
          </div>
        </div>

        <div class="form-actions">
          <el-button type="primary" size="large" @click="handleSubmit">📤 提交审核</el-button>
          <el-button size="large">💾 保存草稿</el-button>
          <el-button size="large" @click="$router.back()">取消</el-button>
        </div>
      </main>

      <!-- 右侧边栏 -->
      <aside class="s4-sidebar">
        <!-- AI 建议 -->
        <div class="card ai-suggest-card">
          <h4>🤖 AI 智能建议</h4>
          <p class="ai-suggest-desc">根据文件内容分析，建议添加以下标签：</p>
          <span class="sug-tag" v-for="s in aiSuggestions" :key="s" @click="addSuggestedTag(s)">+ {{ s }}</span>
          <p class="ai-suggest-desc" style="margin-top:8px">💡 建议难度设为「入门」，类型设为「学习笔记」</p>
        </div>

        <!-- 上传须知 -->
        <div class="card rules-card">
          <h4>📋 上传须知</h4>
          <ul class="rules-list">
            <li class="rule-ok">✓ 请上传原创或已获授权资源</li>
            <li class="rule-ok">✓ 视频文件不超过 2GB</li>
            <li class="rule-ok">✓ 文档文件不超过 200MB</li>
            <li class="rule-no">✗ 禁止上传侵权、违法内容</li>
            <li class="rule-no">✗ 禁止上传含病毒的文件</li>
          </ul>
        </div>

        <!-- 贡献奖励 -->
        <div class="card rewards-card">
          <h4>🏆 贡献奖励</h4>
          <div class="reward-list">
            <div>⭐ 通过审核 <b>+10</b> 积分</div>
            <div>⭐ 被收藏 100 次 <b>+50</b> 积分</div>
            <div>⭐ 被评为优质资源 <b>+200</b> 积分</div>
            <div>🏅 首页推荐资格</div>
          </div>
        </div>
      </aside>
    </div>

    <div class="mt-24">
      <el-button @click="$router.back()">← 返回</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'

const fileInput = ref(null)
const selectedFile = ref(null)
const tagInput = ref('')

const form = reactive({
  title: '',
  category: 'NOTES',
  difficulty: 'EASY',
  tags: [],
  description: '',
  visibility: 'public',
})

const aiSuggestions = ['监督学习', '梯度下降', '深度学习', '吴恩达']

const triggerFileInput = () => fileInput.value?.click()

const onFileSelected = (e) => {
  const file = e.target.files[0]
  if (file) selectedFile.value = file
}

const formatSize = (bytes) => {
  if (!bytes) return ''
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB'
  return (bytes / (1024 * 1024)).toFixed(1) + ' MB'
}

const addTag = () => {
  const tag = tagInput.value.trim()
  if (tag && !form.tags.includes(tag)) {
    form.tags.push(tag)
    tagInput.value = ''
  }
}

const addSuggestedTag = (tag) => {
  if (!form.tags.includes(tag)) form.tags.push(tag)
}

const handleSubmit = () => {
  if (!form.title.trim()) { ElMessage.warning('请输入资源标题'); return }
  if (!form.category) { ElMessage.warning('请选择资源分类'); return }
  ElMessage.success('资源已提交审核')
}
</script>

<style scoped>
.page-title { font-size: 17px; font-weight: 700; margin-bottom: 16px; color: var(--t); }

/* 步骤条 */
.upload-steps { display: flex; align-items: center; gap: 0; margin-bottom: 16px; }
.upload-step { display: flex; align-items: center; gap: 6px; font-size: 12px; color: var(--t3); padding: 6px 0; }
.upload-step.done { color: var(--s); }
.upload-step.current { color: var(--p); font-weight: 600; }
.step-num { width: 22px; height: 22px; border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 11px; font-weight: 600; border: 1.5px solid currentColor; }
.upload-step.done .step-num { background: var(--s); border-color: var(--s); color: #fff; }
.upload-step.current .step-num { background: var(--p); border-color: var(--p); color: #fff; }
.step-arrow { margin: 0 8px; color: var(--t3); font-size: 12px; }

/* 布局 */
.s4-layout { display: flex; gap: 20px; }
.s4-main { flex: 1; display: flex; flex-direction: column; gap: 16px; }
.s4-sidebar { width: 270px; flex-shrink: 0; display: flex; flex-direction: column; gap: 14px; }

/* 拖拽区 */
.dropzone {
  border: 2px dashed var(--b); border-radius: var(--r); padding: 48px; text-align: center;
  background: var(--bg); cursor: pointer; transition: all .2s;
}
.dropzone:hover { border-color: var(--p); background: var(--pl); }
.dz-icon { font-size: 44px; margin-bottom: 8px; }
.dz-title { font-size: 16px; font-weight: 600; margin-bottom: 4px; color: var(--t); }
.dz-hint { font-size: 12px; color: var(--t3); }

/* 表单 */
.form-row { display: flex; gap: 12px; }
.form-row > * { flex: 1; }
.form-group { display: flex; flex-direction: column; gap: 5px; }
.form-group label { font-size: 13px; font-weight: 500; color: var(--t); }
.required { color: var(--r); }

.tag-input-wrap { padding: 10px 14px; min-height: 42px; display: flex; gap: 6px; flex-wrap: wrap; align-items: center; }
.tag-ai { display: inline-flex; align-items: center; gap: 4px; padding: 4px 12px; background: var(--ail); color: var(--ai); border-radius: 100px; font-size: 12px; font-weight: 500; }
.tag-ai .remove { cursor: pointer; opacity: .5; margin-left: 2px; }
.tag-ai .remove:hover { opacity: 1; }
.ai-hint-tag { font-size: 11px; color: var(--ai); }
.tag-add-input { flex: 1; min-width: 120px; }
.tag-add-input :deep(.el-input__wrapper) { border: none !important; box-shadow: none !important; background: transparent !important; }

.vis-options { display: flex; gap: 16px; margin-top: 4px; flex-wrap: wrap; }
.vis-options label { display: flex; align-items: center; gap: 6px; cursor: pointer; font-size: 13px; color: var(--t); }
.vis-options input[type=radio] { accent-color: var(--p); }

.form-actions { display: flex; gap: 10px; }

/* AI 建议卡片 */
.ai-suggest-card { background: linear-gradient(135deg,#FFFBEB,#FEF3C7); border-color: transparent; padding: 14px; }
.ai-suggest-card h4 { font-size: 13px; font-weight: 600; margin-bottom: 6px; color: #92400E; }
.ai-suggest-desc { font-size: 12px; color: #92400E; margin-bottom: 6px; line-height: 1.5; }
.sug-tag { cursor: pointer; font-size: 12px; color: #92400E; padding: 3px 10px; background: rgba(255,255,255,.5); border-radius: 100px; display: inline-block; margin: 2px 4px 2px 0; transition: .15s; }
.sug-tag:hover { background: #fff; }

/* 规则卡片 */
.rules-card { padding: 16px; }
.rules-card h4 { font-size: 14px; font-weight: 600; margin-bottom: 8px; color: var(--t); }
.rules-list { list-style: none; font-size: 13px; line-height: 2.2; }
.rule-ok { color: var(--s); }
.rule-no { color: var(--r); }

/* 奖励卡片 */
.rewards-card { padding: 16px; }
.rewards-card h4 { font-size: 14px; font-weight: 600; margin-bottom: 8px; color: var(--t); }
.reward-list { font-size: 13px; color: var(--t2); line-height: 2.2; }
.reward-list b { color: var(--t); }
</style>
