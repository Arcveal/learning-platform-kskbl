<template>
  <div class="page-container">
    <!-- ==================== 英雄横幅 ==================== -->
    <div class="hero-banner">
      <div class="hero-content">
        <div class="greeting">👋 欢迎来到</div>
        <h1>学习资源中心</h1>
        <p>AI 驱动的全网资源聚合 —— 搜索、学习、分享，一站完成</p>
        <div class="hero-search">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索课程、课件、真题、论文..."
            size="large"
            class="search-input"
            @keyup.enter="handleSearch"
          />
          <el-button type="primary" size="large" class="search-btn" @click="handleSearch">
            <el-icon><Search /></el-icon> 智能搜索
          </el-button>
        </div>
        <div class="hero-actions">
          <el-button type="primary" size="large" class="upload-hero-btn" @click="goToUpload">
            📤 上传资源
          </el-button>
        </div>
        <div class="hero-stats">
          <div class="h-stat">
            <div class="h-stat-num">21,580</div>
            <div class="h-stat-label">资源总数</div>
          </div>
          <div class="h-stat">
            <div class="h-stat-num">8,392</div>
            <div class="h-stat-label">活跃用户</div>
          </div>
          <div class="h-stat">
            <div class="h-stat-num">156K</div>
            <div class="h-stat-label">本月下载</div>
          </div>
          <div class="h-stat">
            <div class="h-stat-num">98.5%</div>
            <div class="h-stat-label">推荐满意度</div>
          </div>
        </div>
      </div>
    </div>

    <!-- ==================== 快捷分类标签 ==================== -->
    <div class="quick-tags">
      <span class="tag-pill" :class="{ active: activeTag === 'all' }" @click="activeTag = 'all'; router.push('/resources/search')">全部资源</span>
      <span class="tag-pill" :class="{ active: activeTag === 'video' }" @click="activeTag = 'video'; searchByType('video')">🎥 网课视频</span>
      <span class="tag-pill" :class="{ active: activeTag === 'ppt' }" @click="activeTag = 'ppt'; searchByType('ppt')">📊 课件PPT</span>
      <span class="tag-pill" :class="{ active: activeTag === 'exam' }" @click="activeTag = 'exam'; searchByType('exam')">📝 历年真题</span>
      <span class="tag-pill" :class="{ active: activeTag === 'paper' }" @click="activeTag = 'paper'; searchByType('paper')">📄 学术论文</span>
      <span class="tag-pill" :class="{ active: activeTag === 'notes' }" @click="activeTag = 'notes'; searchByType('notes')">📒 学习笔记</span>
    </div>

    <!-- ==================== 分类浏览 ==================== -->
    <div class="section-head">
      <h3>📂 分类浏览</h3>
      <a href="#">全部类别 →</a>
    </div>
    <div class="cat-grid">
      <div class="cat-card" v-for="cat in categories" :key="cat.name" @click="searchByType(cat.key)">
        <div class="cat-icon" :style="{ background: cat.bg, color: cat.color }">{{ cat.emoji }}</div>
        <div class="cat-name">{{ cat.name }}</div>
        <div class="cat-count">{{ cat.count }}</div>
        <div class="cat-trend">{{ cat.trend }}</div>
      </div>
    </div>

    <!-- ==================== 热门趋势 ==================== -->
    <div class="section-head">
      <h3>🔥 热门趋势</h3>
    </div>
    <div class="trend-row">
      <div class="trend-tag" v-for="trend in trends" :key="trend.name" @click="searchByTag(trend.name)">
        <span>{{ trend.icon }}</span>
        {{ trend.name }}
        <span class="count">{{ trend.count }}</span>
      </div>
    </div>

    <!-- ==================== AI 智能推荐 ==================== -->
    <div class="section-head">
      <h3>🤖 AI 智能推荐 · 为你精选</h3>
      <a href="#">查看更多 →</a>
    </div>
    <div class="res-grid">
      <div class="card res-card" v-for="item in aiRecommendations" :key="item.id" @click="goToDetail(item.id)">
        <div class="res-thumb" :style="{ background: item.gradient }">
          <div class="thumb-overlay"></div>
          <span class="thumb-badge">{{ item.badge }}</span>
          <span class="thumb-duration">{{ item.duration }}</span>
        </div>
        <div class="res-info">
          <div class="res-title">{{ item.title }}</div>
          <div class="res-meta">
            <span class="stars">{{ item.stars }}</span> {{ item.rating }}
            <span class="divider"></span> {{ item.author }}
            <span class="divider"></span> {{ item.extra }}
          </div>
        </div>
      </div>
    </div>

    <!-- ==================== 最新社区上传 ==================== -->
    <div class="section-head">
      <h3>📌 最新社区上传</h3>
      <a href="#">浏览全部 →</a>
    </div>
    <div class="res-grid">
      <div class="card res-card" v-for="item in latestUploads" :key="item.id" @click="goToDetail(item.id)">
        <div class="res-thumb" :style="{ background: item.gradient }">
          <div class="thumb-overlay"></div>
          <span class="thumb-badge" style="z-index:1">{{ item.badge }}</span>
        </div>
        <div class="res-info">
          <div class="res-title">{{ item.title }}</div>
          <div class="res-meta">
            <span class="avatar-sm" :style="{ background: item.avatarColor }">{{ item.avatar }}</span>
            {{ item.author }} · {{ item.time }} · ❤️ {{ item.likes }}
          </div>
        </div>
      </div>
    </div>

    <!-- ==================== 个人资源库概览 ==================== -->
    <div class="section-head mt-24">
      <h3>📂 我的资源库</h3>
      <a href="#">管理全部 →</a>
    </div>
    <div class="stats-row">
      <div class="card stat-card" v-for="st in myStats" :key="st.label">
        <div class="st-icon" :style="{ background: st.bg, color: st.color }">{{ st.emoji }}</div>
        <div class="st-info">
          <div class="st-num">{{ st.num }}</div>
          <div class="st-label">{{ st.label }}</div>
          <div class="st-trend">{{ st.trend }}</div>
        </div>
      </div>
    </div>

    <!-- 资源库标签切换 -->
    <div class="lib-tabs">
      <span :class="{ sel: libTab === 'upload' }" @click="libTab = 'upload'">📤 我的上传 (12)</span>
      <span :class="{ sel: libTab === 'fav' }" @click="libTab = 'fav'">❤️ 我的收藏 (36)</span>
      <span :class="{ sel: libTab === 'history' }" @click="libTab = 'history'">🕐 浏览历史</span>
      <span :class="{ sel: libTab === 'download' }" @click="libTab = 'download'">📥 下载记录</span>
    </div>

    <!-- 资源库卡片网格 -->
    <div class="lib-grid">
      <div class="card lib-card" v-for="item in libResources" :key="item.id">
        <div class="lib-thumb" :style="{ background: item.gradient }">
          {{ item.title }}
          <div class="progress-bar-wrap"><div class="progress-bar-fill" :style="{ width: item.progress }"></div></div>
        </div>
        <div class="lib-body">
          <div class="lib-title">
            <span class="badge" :class="'badge-' + item.badgeColor">{{ item.badge }}</span>
            {{ item.title }}
          </div>
          <div class="lib-meta">上传于 {{ item.date }} · ❤️ {{ item.likes }} · 👁 {{ item.views }}</div>
          <div class="lib-actions">
            <el-button size="small" text>✏️ 编辑</el-button>
            <el-button size="small" text>🗑 删除</el-button>
            <el-button size="small" text>📤 分享</el-button>
          </div>
        </div>
      </div>
    </div>

    <div class="footer-text">© 2026 学习综合平台 · 资源中心</div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()

const searchKeyword = ref('')
const activeTag = ref('all')
const libTab = ref('upload')

const handleSearch = () => {
  const q = searchKeyword.value.trim()
  if (q) {
    router.push({ path: '/resources/search', query: { q } })
  } else {
    router.push('/resources/search')
  }
}

const goToUpload = () => router.push('/resources/upload')
const goToDetail = (id) => router.push(`/resources/detail/${id}`)
const searchByTag = (tag) => router.push({ path: '/resources/search', query: { q: tag } })
const searchByType = (typeKey) => router.push({ path: '/resources/search', query: { type: typeKey } })

const categories = [
  { emoji: '🎥', name: '网课视频', key: 'video', count: '2,845 门课程', trend: '↑ 12% 本周新增', bg: '#EEF2FF', color: '#4F46E5' },
  { emoji: '📊', name: '课件PPT', key: 'ppt', count: '1,203 份课件', trend: '↑ 8% 本周新增', bg: '#F0FDF4', color: '#059669' },
  { emoji: '📝', name: '历年真题', key: 'exam', count: '5,672 套试卷', trend: '↑ 23% 本周新增', bg: '#FFF7ED', color: '#EA580C' },
  { emoji: '📄', name: '学术论文', key: 'paper', count: '3,418 篇论文', trend: '↑ 5% 本周新增', bg: '#F5F3FF', color: '#7C3AED' },
  { emoji: '📒', name: '学习笔记', key: 'notes', count: '8,210 份笔记', trend: '↑ 31% 本周新增', bg: '#FDF2F8', color: '#DB2777' },
]

const trends = [
  { icon: '🔥', name: '深度学习', count: '12.8k' },
  { icon: '📈', name: '考研政治', count: '9.3k' },
  { icon: '💡', name: 'Prompt工程', count: '7.6k' },
  { icon: '🗣️', name: '雅思口语', count: '6.2k' },
  { icon: '🐍', name: 'Python数据分析', count: '5.9k' },
  { icon: '📐', name: '线性代数', count: '4.7k' },
]

const aiRecommendations = [
  { id: 1, title: '机器学习基础入门：从零到实战', badge: 'AI 推荐', duration: '12课时', stars: '★★★★★', rating: '4.8', author: '吴老师', extra: 'B站', gradient: 'linear-gradient(135deg,#1e3a5f,#3b5998)' },
  { id: 2, title: '数据结构与算法面试精讲', badge: '热门', duration: '24课时', stars: '★★★★★', rating: '4.9', author: '慕课网', extra: '2.1k 收藏', gradient: 'linear-gradient(135deg,#065f46,#10b981)' },
  { id: 3, title: '2024考研数学真题全解析', badge: '高分', duration: 'PDF', stars: '★★★★', rating: '4.7', author: '用户上传', extra: '5.8k 下载', gradient: 'linear-gradient(135deg,#9a3412,#f59e0b)' },
  { id: 4, title: 'Python数据分析实战项目', badge: '新上', duration: '18课时', stars: '★★★★', rating: '4.6', author: 'YouTube', extra: '免费', gradient: 'linear-gradient(135deg,#5b21b6,#8b5cf6)' },
]

const latestUploads = [
  { id: 5, title: '操作系统期末复习笔记', badge: '笔记', author: '李同学', avatar: '李', avatarColor: '#6366f1', time: '2小时前', likes: '128', gradient: 'linear-gradient(135deg,#1e3a5f,#3b82f6)' },
  { id: 6, title: '计算机网络课件合集', badge: '课件', author: '王老师', avatar: '王', avatarColor: '#f59e0b', time: '5小时前', likes: '95', gradient: 'linear-gradient(135deg,#14532d,#22c55e)' },
  { id: 7, title: '深度学习论文精读系列', badge: '论文', author: '张博士', avatar: '张', avatarColor: '#10b981', time: '昨天', likes: '82', gradient: 'linear-gradient(135deg,#4c1d95,#a855f7)' },
  { id: 8, title: '英语六级真题 2020-2024', badge: '真题', author: '匿名', avatar: '匿', avatarColor: '#f97316', time: '昨天', likes: '256', gradient: 'linear-gradient(135deg,#7c2d12,#f97316)' },
]

const myStats = [
  { emoji: '📤', num: '12', label: '已上传资源', trend: '↑ 3 本月', bg: '#EEF2FF', color: '#4F46E5' },
  { emoji: '❤️', num: '1,280', label: '总被收藏', trend: '↑ 156 本月', bg: '#F0FDF4', color: '#059669' },
  { emoji: '👁', num: '24.5K', label: '总浏览量', trend: '↑ 12% 本月', bg: '#FFF7ED', color: '#D97706' },
  { emoji: '⭐', num: '2', label: '优质资源认证', trend: '🏅 已认证', bg: '#F5F3FF', color: '#7C3AED' },
]

const libResources = [
  { id: 1, title: '机器学习入门笔记', badge: '笔记', badgeColor: 'purple', date: '2024-09-15', likes: '128', views: '2.3k', progress: '100%', gradient: 'linear-gradient(135deg,#667eea,#764ba2)' },
  { id: 2, title: '数据结构课件合集', badge: '课件', badgeColor: 'green', date: '2024-09-10', likes: '95', views: '1.1k', progress: '60%', gradient: 'linear-gradient(135deg,#065f46,#10b981)' },
  { id: 3, title: '2024考研数学真题', badge: '真题', badgeColor: 'orange', date: '2024-09-05', likes: '256', views: '5.8k', progress: '100%', gradient: 'linear-gradient(135deg,#9a3412,#f59e0b)' },
  { id: 4, title: '深度学习论文精读', badge: '论文', badgeColor: 'blue', date: '2024-08-28', likes: '82', views: '980', progress: '45%', gradient: 'linear-gradient(135deg,#5b21b6,#8b5cf6)' },
  { id: 5, title: '操作系统期末总结', badge: '笔记', badgeColor: 'purple', date: '2024-08-20', likes: '45', views: '520', progress: '100%', gradient: 'linear-gradient(135deg,#0f766e,#14b8a6)' },
  { id: 6, title: '计算机网络谢希仁版', badge: '课件', badgeColor: 'green', date: '2024-08-15', likes: '178', views: '3.2k', progress: '80%', gradient: 'linear-gradient(135deg,#b91c1c,#ef4444)' },
  { id: 7, title: 'C++ Primer习题解答', badge: '真题', badgeColor: 'orange', date: '2024-08-10', likes: '312', views: '7.5k', progress: '100%', gradient: 'linear-gradient(135deg,#1d4ed8,#3b82f6)' },
  { id: 8, title: '六级词汇思维导图', badge: '笔记', badgeColor: 'purple', date: '2024-08-05', likes: '490', views: '12k', progress: '55%', gradient: 'linear-gradient(135deg,#6d28d9,#a78bfa)' },
]
</script>

<style scoped>
/* ==================== 英雄横幅 ==================== */
.hero-banner {
  background: linear-gradient(135deg, #1e1b4b, #312e81, #3730a3);
  border-radius: 20px;
  padding: 44px;
  text-align: center;
  margin-bottom: 20px;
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
.hero-banner p { color: rgba(255,255,255,.65); font-size: 15px; margin-bottom: 24px; }

.hero-search {
  display: flex;
  max-width: 640px;
  margin: 0 auto 16px;
  box-shadow: 0 8px 32px rgba(0,0,0,.2);
  border-radius: var(--r);
  overflow: hidden;
}
.hero-search .search-input {
  flex: 1;
}
.hero-search :deep(.el-input__wrapper) {
  border-radius: var(--r) 0 0 var(--r) !important;
  border: none !important;
  padding: 8px 20px;
}
.hero-search :deep(.el-input__inner) { font-size: 15px; }
.hero-search .search-btn {
  border-radius: 0 var(--r) var(--r) 0 !important;
  padding: 16px 28px !important;
  font-size: 15px !important;
  height: auto !important;
}

.hero-actions { display: flex; justify-content: center; margin-bottom: 16px; }
.upload-hero-btn { border-radius: var(--rs) !important; font-size: 14px !important; padding: 10px 24px !important; }

.hero-stats { display: flex; justify-content: center; gap: 32px; margin-top: 8px; }
.h-stat { text-align: center; }
.h-stat-num { color: #fff; font-size: 22px; font-weight: 700; }
.h-stat-label { color: rgba(255,255,255,.5); font-size: 12px; }

/* ==================== 分类标签 ==================== */
.quick-tags {
  display: flex;
  gap: 8px;
  justify-content: center;
  flex-wrap: wrap;
  margin-bottom: 20px;
}

/* ==================== 分类卡片 ==================== */
.cat-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 12px;
  margin-bottom: 24px;
}
.cat-card {
  background: var(--card);
  border-radius: var(--r);
  border: 1px solid var(--b);
  padding: 28px 16px;
  text-align: center;
  cursor: pointer;
  transition: all .2s;
}
.cat-card:hover { box-shadow: var(--shl); border-color: var(--p); transform: translateY(-2px); }
.cat-icon {
  width: 56px;
  height: 56px;
  border-radius: 16px;
  margin: 0 auto 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26px;
  transition: .2s;
}
.cat-card:hover .cat-icon { transform: scale(1.08); }
.cat-name { font-size: 14px; font-weight: 600; margin-bottom: 2px; color: var(--t); }
.cat-count { font-size: 12px; color: var(--t3); }
.cat-trend { font-size: 11px; color: var(--s); margin-top: 2px; }

/* ==================== 热门趋势 ==================== */
.trend-row { display: flex; gap: 10px; flex-wrap: wrap; margin-bottom: 24px; }

/* ==================== 资源卡片网格 ==================== */
.res-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}
.res-card { padding: 0; cursor: pointer; overflow: hidden; }
.res-thumb {
  height: 150px;
  position: relative;
  display: flex;
  align-items: flex-end;
  padding: 12px;
}
.thumb-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(to top, rgba(0,0,0,.6), transparent 60%);
}
.thumb-badge {
  position: relative;
  z-index: 1;
  background: rgba(255,255,255,.2);
  backdrop-filter: blur(4px);
  color: #fff;
  padding: 3px 10px;
  border-radius: 100px;
  font-size: 11px;
  font-weight: 500;
}
.thumb-duration {
  position: absolute;
  bottom: 12px;
  right: 12px;
  z-index: 1;
  color: rgba(255,255,255,.8);
  font-size: 11px;
  background: rgba(0,0,0,.4);
  padding: 2px 8px;
  border-radius: 4px;
}
.res-info { padding: 14px 16px; }
.res-title {
  font-size: 14px;
  font-weight: 600;
  line-height: 1.3;
  margin-bottom: 6px;
  color: var(--t);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.res-meta {
  font-size: 12px;
  color: var(--t2);
  display: flex;
  align-items: center;
  gap: 6px;
  flex-wrap: wrap;
}
.res-meta .divider { width: 3px; height: 3px; background: var(--t3); border-radius: 50%; }

/* ==================== 统计行 ==================== */
.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 14px;
  margin-bottom: 20px;
}
.stat-card {
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 14px;
}
.st-icon {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  flex-shrink: 0;
}
.st-num { font-size: 22px; font-weight: 700; color: var(--t); }
.st-label { font-size: 12px; color: var(--t3); }
.st-trend { font-size: 11px; color: var(--s); margin-top: 2px; }

/* ==================== 资源库标签 ==================== */
.lib-tabs {
  display: flex;
  gap: 2px;
  background: var(--bg);
  border-radius: var(--rs);
  padding: 4px;
  width: fit-content;
  margin-bottom: 18px;
}
.lib-tabs span {
  padding: 9px 20px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  color: var(--t2);
  transition: .15s;
}
.lib-tabs span.sel {
  background: #fff;
  color: var(--t);
  font-weight: 600;
  box-shadow: var(--sh);
}

/* ==================== 资源库网格 ==================== */
.lib-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}
.lib-card { padding: 0; overflow: hidden; }
.lib-thumb {
  height: 130px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: rgba(255,255,255,.5);
  font-size: 13px;
  position: relative;
}
.progress-bar-wrap {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: rgba(255,255,255,.3);
}
.progress-bar-fill { height: 100%; background: #fff; }
.lib-body { padding: 14px 16px; }
.lib-title {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 4px;
  color: var(--t);
  display: flex;
  align-items: center;
  gap: 6px;
}
.lib-meta { font-size: 12px; color: var(--t3); margin-bottom: 10px; }
.lib-actions { display: flex; gap: 6px; }

/* ==================== 响应式 ==================== */
@media (max-width: 1024px) {
  .cat-grid { grid-template-columns: repeat(3, 1fr); }
  .res-grid { grid-template-columns: repeat(2, 1fr); }
  .lib-grid { grid-template-columns: repeat(2, 1fr); }
  .stats-row { grid-template-columns: repeat(2, 1fr); }
}
@media (max-width: 640px) {
  .cat-grid { grid-template-columns: repeat(2, 1fr); }
  .res-grid { grid-template-columns: 1fr; }
  .lib-grid { grid-template-columns: 1fr; }
  .stats-row { grid-template-columns: 1fr; }
  .hero-banner { padding: 28px 20px; }
  .hero-banner h1 { font-size: 24px; }
  .hero-stats { gap: 16px; flex-wrap: wrap; }
}
</style>
