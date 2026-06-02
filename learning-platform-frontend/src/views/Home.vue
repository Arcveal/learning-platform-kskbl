<template>
  <div class="page-container">
    <!-- ==================== 欢迎横幅 ==================== -->
    <div class="hero-banner">
      <div class="hero-content">
        <div class="greeting">👋 欢迎回来，{{ userName }}</div>
        <h1>学习综合平台</h1>
        <p>知识改变命运，学习成就未来 —— 题库、组卷、AI助手、二手交易一站式解决</p>
        <div class="hero-stats">
          <div class="h-stat">
            <div class="h-stat-num">{{ stats.totalQuestions }}</div>
            <div class="h-stat-label">题库总量</div>
          </div>
          <div class="h-stat">
            <div class="h-stat-num">{{ stats.wrongCount }}</div>
            <div class="h-stat-label">错题数量</div>
          </div>
          <div class="h-stat">
            <div class="h-stat-num">{{ stats.examCount }}</div>
            <div class="h-stat-label">试卷数量</div>
          </div>
          <div class="h-stat">
            <div class="h-stat-num">{{ stats.productCount }}</div>
            <div class="h-stat-label">二手商品</div>
          </div>
        </div>
      </div>
    </div>

    <!-- ==================== 快捷入口 ==================== -->
    <div class="section-head">
      <h3>🚀 快捷入口</h3>
    </div>
    <div class="quick-grid">
      <div class="quick-card" @click="$router.push('/questions')">
        <div class="quick-icon" style="background: #EEF2FF; color: #4F46E5;">📚</div>
        <h3>题库中心</h3>
        <p>海量题目，多科目覆盖</p>
      </div>
      <div class="quick-card" @click="$router.push('/exam')">
        <div class="quick-icon" style="background: #F0FDF4; color: #059669;">📝</div>
        <h3>智能组卷</h3>
        <p>一键生成专属试卷</p>
      </div>
      <div class="quick-card" @click="$router.push('/ai')">
        <div class="quick-icon" style="background: #F5F3FF; color: #7C3AED;">🤖</div>
        <h3>AI助手</h3>
        <p>智能问答，高效学习</p>
      </div>
      <div class="quick-card" @click="$router.push('/trading')">
        <div class="quick-icon" style="background: #FFF7ED; color: #EA580C;">🛒</div>
        <h3>二手交易</h3>
        <p>学习资料自由流通</p>
      </div>
      <div class="quick-card" @click="$router.push('/resources')">
        <div class="quick-icon" style="background: #ECFEFF; color: #0891B2;">📂</div>
        <h3>资源中心</h3>
        <p>AI驱动的学习资源库</p>
      </div>
      <div class="quick-card" @click="$router.push('/records')">
        <div class="quick-icon" style="background: #FDF2F8; color: #DB2777;">📊</div>
        <h3>学习记录</h3>
        <p>追踪学习轨迹</p>
      </div>
    </div>

    <!-- ==================== 最近试卷 ==================== -->
    <div class="section-head mt-24">
      <h3>📋 最近试卷</h3>
      <router-link to="/exam">查看全部 →</router-link>
    </div>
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
              <span class="font-bold">{{ paper.totalScore }}分</span>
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
/* 英雄横幅 */
.hero-banner {
  background: linear-gradient(135deg, #1e1b4b, #312e81, #3730a3);
  border-radius: 20px;
  padding: 44px;
  text-align: center;
  margin-bottom: 24px;
  position: relative;
  overflow: hidden;
}
.hero-banner::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -20%;
  width: 400px;
  height: 400px;
  background: radial-gradient(circle, rgba(124,58,237,.3), transparent 70%);
  border-radius: 50%;
}
.hero-banner::after {
  content: '';
  position: absolute;
  bottom: -30%;
  left: -10%;
  width: 300px;
  height: 300px;
  background: radial-gradient(circle, rgba(236,72,153,.2), transparent 70%);
  border-radius: 50%;
}
.hero-content { position: relative; z-index: 1; }
.greeting { color: rgba(255,255,255,.7); font-size: 14px; margin-bottom: 4px; }
.hero-banner h1 { color: #fff; font-size: 32px; font-weight: 800; margin-bottom: 8px; letter-spacing: -.5px; }
.hero-banner p { color: rgba(255,255,255,.65); font-size: 15px; margin-bottom: 24px; max-width: 560px; margin-left: auto; margin-right: auto; }

.hero-stats { display: flex; justify-content: center; gap: 32px; flex-wrap: wrap; }
.h-stat { text-align: center; }
.h-stat-num { color: #fff; font-size: 28px; font-weight: 700; }
.h-stat-label { color: rgba(255,255,255,.5); font-size: 12px; margin-top: 2px; }

/* 快捷入口 */
.quick-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 12px;
  margin-bottom: 24px;
}
.quick-card {
  background: var(--card);
  border-radius: var(--r);
  border: 1px solid var(--b);
  padding: 24px 16px;
  text-align: center;
  cursor: pointer;
  transition: all .2s;
}
.quick-card:hover { box-shadow: var(--shl); border-color: var(--p); transform: translateY(-2px); }
.quick-icon {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  margin: 0 auto 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  transition: .2s;
}
.quick-card:hover .quick-icon { transform: scale(1.08); }
.quick-card h3 { font-size: 14px; font-weight: 600; color: var(--t); margin-bottom: 4px; }
.quick-card p { font-size: 12px; color: var(--t3); }

/* 试卷卡片 */
.paper-card { cursor: pointer; }
.paper-title { font-size: 14px; font-weight: 600; color: var(--t); }
.paper-info { display: flex; flex-direction: column; gap: 8px; }
.info-row { display: flex; justify-content: space-between; font-size: 13px; color: var(--t2); }

@media (max-width: 1024px) { .quick-grid { grid-template-columns: repeat(3, 1fr); } }
@media (max-width: 640px) { .quick-grid { grid-template-columns: repeat(2, 1fr); } .hero-banner { padding: 28px 20px; } }
</style>
