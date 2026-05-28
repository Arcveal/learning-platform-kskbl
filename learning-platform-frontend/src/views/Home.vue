<template>
  <div class="home-page">
    <!-- 欢迎横幅 -->
    <div class="welcome-banner">
      <div class="banner-text">
        <h1>欢迎回来，{{ userName }}</h1>
        <p>今天也要努力学习哦！知识改变命运，学习成就未来。</p>
      </div>
      <div class="banner-stats">
        <div class="stat-item">
          <span class="stat-value">{{ stats.totalQuestions }}</span>
          <span class="stat-label">题库总量</span>
        </div>
        <div class="stat-item">
          <span class="stat-value">{{ stats.wrongCount }}</span>
          <span class="stat-label">错题数量</span>
        </div>
        <div class="stat-item">
          <span class="stat-value">{{ stats.examCount }}</span>
          <span class="stat-label">试卷数量</span>
        </div>
        <div class="stat-item">
          <span class="stat-value">{{ stats.productCount }}</span>
          <span class="stat-label">二手商品</span>
        </div>
      </div>
    </div>

    <!-- 快捷入口 -->
    <div class="section-title">快捷入口</div>
    <div class="quick-actions">
      <div class="action-card card-hover" @click="$router.push('/questions')">
        <el-icon :size="32" color="#165DFF"><Collection /></el-icon>
        <h3>题库中心</h3>
        <p>海量题目，多科目覆盖</p>
      </div>
      <div class="action-card card-hover" @click="$router.push('/exam')">
        <el-icon :size="32" color="#00b42a"><Document /></el-icon>
        <h3>智能组卷</h3>
        <p>一键生成专属试卷</p>
      </div>
      <div class="action-card card-hover" @click="$router.push('/ai')">
        <el-icon :size="32" color="#ff7d00"><ChatDotRound /></el-icon>
        <h3>AI助手</h3>
        <p>智能问答，高效学习</p>
      </div>
      <div class="action-card card-hover" @click="$router.push('/trading')">
        <el-icon :size="32" color="#f53f3f"><ShoppingCart /></el-icon>
        <h3>二手交易</h3>
        <p>学习资料自由流通</p>
      </div>
    </div>

    <!-- 最近试卷 -->
    <div class="section-title mt-24">最近试卷</div>
    <el-row :gutter="16">
      <el-col :span="8" v-for="paper in recentPapers" :key="paper.id">
        <el-card class="paper-card card-hover" shadow="hover" @click="$router.push(`/exam/do/${paper.id}`)">
          <template #header>
            <div class="flex-between">
              <span class="paper-title">{{ paper.title }}</span>
              <el-tag size="small" type="primary">{{ paper.subject }}</el-tag>
            </div>
          </template>
          <div class="paper-info">
            <div class="info-row">
              <span class="text-secondary">总分</span>
              <span class="text-primary font-bold">{{ paper.totalScore }}分</span>
            </div>
            <div class="info-row">
              <span class="text-secondary">时长</span>
              <span>{{ paper.duration }}分钟</span>
            </div>
            <div class="info-row">
              <span class="text-secondary">创建时间</span>
              <span class="text-muted">{{ formatDate(paper.createdAt) }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8" v-if="recentPapers.length === 0">
        <el-empty description="暂无试卷，快去组卷吧" />
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getExamPapers } from '@/api/exam'
import { getProducts } from '@/api/product'
import { getWrongQuestions } from '@/api/exam'
import { getQuestions } from '@/api/question'

const userName = ref('同学')
const recentPapers = ref([])

const stats = reactive({
  totalQuestions: 0,
  wrongCount: 0,
  examCount: 0,
  productCount: 0,
})

onMounted(async () => {
  try {
    const user = JSON.parse(localStorage.getItem('user') || '{}')
    userName.value = user.nickname || user.username || '同学'
  } catch {}

  try {
    const [qRes, wRes, eRes, pRes] = await Promise.all([
      getQuestions({ page: 0, size: 1 }),
      getWrongQuestions({ page: 0, size: 1 }),
      getExamPapers({ page: 0, size: 10 }),
      getProducts({ page: 0, size: 1 }),
    ])
    stats.totalQuestions = qRes.data?.total || 0
    stats.wrongCount = wRes.data?.total || 0
    stats.examCount = eRes.data?.total || 0
    stats.productCount = pRes.data?.total || 0
    recentPapers.value = eRes.data?.records?.slice(0, 3) || []
  } catch {}
})

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleDateString('zh-CN')
}
</script>

<style scoped>
.welcome-banner {
  background: linear-gradient(135deg, rgba(22,93,255,0.15), rgba(22,93,255,0.05));
  border: 1px solid rgba(22,93,255,0.2);
  border-radius: 12px;
  padding: 28px 32px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}
.banner-text h1 {
  font-size: 22px;
  margin-bottom: 6px;
  color: var(--text-primary);
}
.banner-text p {
  color: var(--text-secondary);
  font-size: 14px;
}
.banner-stats {
  display: flex;
  gap: 32px;
}
.stat-item {
  text-align: center;
}
.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--primary-color);
  display: block;
}
.stat-label {
  font-size: 12px;
  color: var(--text-muted);
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 16px;
}

.quick-actions {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}
.action-card {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: var(--border-radius);
  padding: 24px;
  text-align: center;
}
.action-card h3 {
  margin: 12px 0 6px;
  font-size: 15px;
  color: var(--text-primary);
}
.action-card p {
  font-size: 12px;
  color: var(--text-muted);
}

.paper-card {
  cursor: pointer;
}
.paper-title {
  font-size: 14px;
  color: var(--text-primary);
}
.paper-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.info-row {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
}
.font-bold {
  font-weight: 600;
}
</style>
