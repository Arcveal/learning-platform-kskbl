<template>
  <div class="page-container">
    <!-- 面包屑 -->
    <div class="mb-16">
      <el-breadcrumb separator=">">
        <el-breadcrumb-item :to="{ path: '/resources' }">资源中心</el-breadcrumb-item>
        <el-breadcrumb-item>资源详情</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <div class="s3-layout">
      <!-- 左侧主内容 -->
      <main class="s3-main">
        <!-- 播放器区域（静态展示） -->
        <div class="player-wrap">
          <div class="player">
            <div class="play-btn">▶</div>
            <div class="player-chapters">
              <div class="ch" style="width:15%;background:#6366f1;"></div>
              <div class="ch" style="width:22%;background:#8b5cf6;"></div>
              <div class="ch" style="width:18%;background:#a78bfa;"></div>
              <div class="ch" style="width:10%;background:#c4b5fd;"></div>
              <div class="ch" style="width:35%;background:rgba(255,255,255,.15);"></div>
            </div>
          </div>
          <div class="player-controls">
            <span style="cursor:pointer">▶</span>
            <span>00:14:32</span>
            <div class="progress-bar">
              <div class="fill"></div>
            </div>
            <span>00:42:15</span>
            <span>🔊</span>
            <span>⚙️</span>
            <span>⛶</span>
          </div>
        </div>

        <!-- AI 关键节点 -->
        <div class="ai-hint">🤖 AI 已为你标记关键节点：</div>
        <div class="key-moments">
          <div class="key-moment">
            <div class="km-time">00:00</div>
            <div class="km-text">课程引入 · 线性回归概述</div>
          </div>
          <div class="key-moment">
            <div class="km-time">08:42</div>
            <div class="km-text">最小二乘法推导</div>
          </div>
          <div class="key-moment">
            <div class="km-time">18:15</div>
            <div class="km-text">梯度下降可视化</div>
          </div>
          <div class="key-moment">
            <div class="km-time">29:30</div>
            <div class="km-text">Python sklearn 实战</div>
          </div>
          <div class="key-moment">
            <div class="km-time">38:00</div>
            <div class="km-text">本章总结与作业</div>
          </div>
        </div>

        <!-- 标题行 -->
        <div class="res-title-row">
          <div>
            <h2>{{ resource.title }}</h2>
            <div class="title-meta">
              <span>👤 {{ resource.author }}</span>
              <span>📅 {{ resource.date }}</span>
              <span>👁 {{ resource.views }}</span>
              <span class="stars">{{ '★'.repeat(resource.stars) }}{{ '☆'.repeat(5-resource.stars) }}</span>
              <span>{{ resource.rating }} ({{ resource.reviewCount }} 评价)</span>
            </div>
          </div>
          <div class="action-btns">
            <el-button>❤️ 收藏 <span class="count">{{ resource.likes }}</span></el-button>
            <el-button>📥 下载课件</el-button>
            <el-button>📤 分享</el-button>
            <el-button>🔖 书签</el-button>
          </div>
        </div>

        <!-- 详情标签 -->
        <div class="detail-tabs">
          <span :class="{ sel: detailTab === 'intro' }" @click="detailTab = 'intro'">📋 课程简介</span>
          <span :class="{ sel: detailTab === 'toc' }" @click="detailTab = 'toc'">📑 目录 (12)</span>
          <span :class="{ sel: detailTab === 'discuss' }" @click="detailTab = 'discuss'">💬 讨论 (32)</span>
          <span :class="{ sel: detailTab === 'ainotes' }" @click="detailTab = 'ainotes'">📝 AI 笔记</span>
          <span :class="{ sel: detailTab === 'subtitle' }" @click="detailTab = 'subtitle'">📜 字幕</span>
        </div>

        <p class="desc-text" v-if="detailTab === 'intro'">{{ resource.description }}</p>
        <p class="desc-text" v-else-if="detailTab === 'toc'">
          第1讲：机器学习概述<br>第2讲：线性回归<br>第3讲：逻辑回归<br>第4讲：决策树<br>
          第5讲：随机森林<br>第6讲：SVM<br>第7讲：K-Means聚类<br>第8讲：PCA降维<br>
          第9讲：神经网络基础<br>第10讲：CNN<br>第11讲：RNN/LSTM<br>第12讲：项目实战
        </p>
        <p class="desc-text" v-else>切换标签查看对应内容。</p>

        <!-- 标签 -->
        <div class="tag-row">
          <span class="tag-pill" v-for="tag in resource.tags" :key="tag">#{{ tag }}</span>
        </div>
      </main>

      <!-- 右侧边栏 -->
      <aside class="s3-sidebar">
        <!-- AI 摘要 -->
        <div class="card ai-summary ai-flash">
          <div class="ai-badge">✨ AI 驱动</div>
          <h4>🤖 智能摘要</h4>
          <ul>
            <li>线性回归的数学原理推导与几何直觉</li>
            <li>最小二乘法与均方误差损失函数</li>
            <li>梯度下降优化算法详解与学习率调参</li>
            <li>Python sklearn 房价预测实战</li>
          </ul>
          <div class="ai-summary-footer">⏱️ 预计学习时长：45分钟 · 📈 难度：入门</div>
        </div>

        <!-- 资源信息 -->
        <div class="card info-card-side">
          <h4>📁 资源信息</h4>
          <div class="info-list">
            <div><strong>格式</strong>MP4 (1080P)</div>
            <div><strong>大小</strong>680 MB</div>
            <div><strong>时长</strong>42:15</div>
            <div><strong>来源</strong>慕课网</div>
            <div><strong>下载</strong>3,280 次</div>
            <div><strong>更新</strong>{{ resource.date }}</div>
          </div>
        </div>

        <!-- 相关推荐 -->
        <h4 class="rel-heading">📺 相关推荐</h4>
        <div class="card rel-card" v-for="rel in relatedResources" :key="rel.id" @click="$router.push(`/resources/detail/${rel.id}`)">
          <div class="rel-thumb" :style="{ background: rel.gradient }"></div>
          <div class="rel-info">
            <div class="rel-title">{{ rel.title }}</div>
            <div class="rel-meta">⭐ {{ rel.rating }} · {{ rel.duration }} · {{ rel.author }}</div>
          </div>
        </div>
      </aside>
    </div>

    <!-- 返回按钮 -->
    <div class="mt-24">
      <el-button @click="$router.back()">← 返回</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const detailTab = ref('intro')

const resource = ref({
  id: 1,
  title: '机器学习入门：从零到实战 · 第3讲：线性回归',
  author: '吴老师',
  date: '2024-09-15',
  views: '12,800 次观看',
  stars: 5,
  rating: '4.8',
  reviewCount: '2,340',
  likes: '1.2k',
  tags: ['机器学习', '线性回归', 'Python', '入门', 'sklearn'],
  description: '本课程面向零基础学习者，系统讲解机器学习核心算法。第3讲深入探讨线性回归模型的原理、损失函数、梯度下降优化方法，并结合Python代码进行实战演示。通过房价预测案例帮助理解模型训练全过程。本课程已被 32所高校 列为推荐学习资源。',
})

const relatedResources = [
  { id: 2, title: '逻辑回归与分类任务', rating: '4.7', duration: '38分钟', author: '吴老师', gradient: 'linear-gradient(135deg,#1e3a5f,#3b82f6)' },
  { id: 3, title: '过拟合与正则化技术', rating: '4.9', duration: '51分钟', author: '吴老师', gradient: 'linear-gradient(135deg,#14532d,#22c55e)' },
  { id: 4, title: 'SVM：支持向量机详解', rating: '4.8', duration: '55分钟', author: '李教授', gradient: 'linear-gradient(135deg,#4c1d95,#a855f7)' },
]

onMounted(() => {
  const id = route.params.id
  // 可根据ID加载不同资源数据
})
</script>

<style scoped>
.s3-layout { display: flex; gap: 20px; }
.s3-main { flex: 1; display: flex; flex-direction: column; gap: 14px; }

/* 播放器 */
.player-wrap { border-radius: var(--r); overflow: hidden; box-shadow: var(--shl); }
.player {
  width: 100%; height: 400px; background: #0f172a; display: flex; align-items: center;
  justify-content: center; position: relative;
}
.play-btn {
  width: 80px; height: 80px; background: rgba(255,255,255,.2); backdrop-filter: blur(12px);
  border-radius: 50%; display: flex; align-items: center; justify-content: center;
  color: #fff; font-size: 32px; cursor: pointer; transition: transform .2s; z-index: 1;
}
.play-btn:hover { transform: scale(1.08); }
.player-chapters { display: flex; gap: 0; position: absolute; bottom: 0; left: 0; right: 0; height: 4px; }
.player-controls {
  display: flex; align-items: center; justify-content: space-between;
  padding: 12px 16px; background: #1e293b; border-radius: 0 0 var(--r) var(--r);
  color: #fff; font-size: 12px;
}
.progress-bar { flex: 1; height: 4px; background: rgba(255,255,255,.2); border-radius: 2px; margin: 0 14px; position: relative; }
.progress-bar .fill {
  position: absolute; left: 0; top: 0; height: 100%; width: 35%;
  background: var(--p); border-radius: 2px;
}
.progress-bar .fill::after { content: ''; position: absolute; right: -6px; top: -4px; width: 12px; height: 12px; background: #fff; border-radius: 50%; }

/* 关键节点 */
.ai-hint { font-size: 12px; color: var(--t3); display: flex; align-items: center; gap: 6px; }
.key-moments { display: flex; gap: 8px; }
.key-moment {
  flex: 1; background: var(--card); border: 1px solid var(--b); border-radius: var(--rs);
  padding: 10px 12px; cursor: pointer; transition: .15s; font-size: 12px;
}
.key-moment:hover { border-color: var(--p); box-shadow: var(--sh); }
.km-time { font-weight: 700; color: var(--p); margin-bottom: 2px; }
.km-text { color: var(--t2); font-size: 11px; line-height: 1.4; }

/* 标题 */
.res-title-row { display: flex; align-items: flex-start; justify-content: space-between; gap: 12px; }
.res-title-row h2 { font-size: 22px; font-weight: 700; letter-spacing: -.3px; color: var(--t); }
.title-meta { font-size: 13px; color: var(--t2); margin-top: 6px; display: flex; gap: 16px; align-items: center; flex-wrap: wrap; }
.action-btns { display: flex; gap: 8px; }
.action-btns .count { font-size: 11px; color: var(--t3); }

/* 详情标签 */
.detail-tabs { display: flex; gap: 2px; background: var(--bg); border-radius: var(--rs); padding: 3px; width: fit-content; }
.detail-tabs span { padding: 9px 20px; border-radius: 8px; font-size: 13px; font-weight: 500; color: var(--t2); cursor: pointer; transition: .15s; }
.detail-tabs span.sel { background: #fff; color: var(--t); font-weight: 600; box-shadow: var(--sh); }
.desc-text { font-size: 14px; line-height: 1.9; color: var(--t2); }
.tag-row { display: flex; gap: 6px; flex-wrap: wrap; }

/* 侧边栏 */
.s3-sidebar { width: 310px; flex-shrink: 0; display: flex; flex-direction: column; gap: 14px; }
.ai-summary {
  border: 1px solid var(--b); position: relative;
  background: linear-gradient(135deg,#FAFAFE,#F5F3FF); padding: 18px;
}
.ai-badge { display: inline-flex; align-items: center; gap: 4px; background: var(--ai); color: #fff; padding: 3px 10px; border-radius: 100px; font-size: 10px; font-weight: 600; margin-bottom: 10px; }
.ai-summary h4 { font-size: 15px; font-weight: 700; margin-bottom: 10px; color: var(--t); }
.ai-summary ul { list-style: none; padding: 0; }
.ai-summary li { font-size: 13px; color: var(--t2); padding: 4px 0; display: flex; align-items: flex-start; gap: 8px; line-height: 1.5; }
.ai-summary li::before { content: '✦'; color: var(--ai); margin-top: 1px; flex-shrink: 0; font-size: 10px; }
.ai-summary-footer { font-size: 12px; color: var(--t3); margin-top: 10px; padding-top: 10px; border-top: 1px solid var(--b); }

.info-card-side { padding: 16px; }
.info-card-side h4 { font-size: 14px; font-weight: 600; margin-bottom: 10px; color: var(--t); }
.info-list { font-size: 13px; color: var(--t2); line-height: 2.3; }
.info-list strong { color: var(--t); font-weight: 500; display: inline-block; width: 80px; }

.rel-heading { font-size: 14px; font-weight: 700; color: var(--t); }
.rel-card { padding: 12px; display: flex; gap: 10px; cursor: pointer; align-items: center; }
.rel-thumb { width: 92px; height: 56px; border-radius: 8px; flex-shrink: 0; }
.rel-title { font-size: 13px; font-weight: 500; line-height: 1.3; color: var(--t); }
.rel-meta { font-size: 11px; color: var(--t3); margin-top: 3px; }
</style>
