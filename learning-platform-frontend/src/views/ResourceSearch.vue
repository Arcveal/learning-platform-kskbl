<template>
  <div class="page-container">
    <!-- 搜索栏 -->
    <div class="search-bar-row">
      <div class="search-box-wrap">
        <el-input v-model="keyword" placeholder="搜索课程、课件、真题、论文..." size="large" class="search-main-input"
          @keyup.enter="doSearch" @input="showSuggest = keyword.length > 0">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <div class="search-suggest" :class="{ show: showSuggest && keyword }">
          <div class="sug-item" v-for="s in suggestions" :key="s.text" @click="keyword = s.text; doSearch()">
            <span>{{ s.icon }}</span> {{ s.text }} <span class="sug-type">{{ s.type }}</span>
          </div>
        </div>
      </div>
      <el-button type="primary" size="large" class="search-btn-main" @click="doSearch">
        <el-icon><Search /></el-icon> 搜索
      </el-button>
    </div>

    <div class="s2-layout">
      <!-- 左侧筛选 -->
      <aside class="s2-sidebar">
        <div class="card filter-card">
          <div class="filter-block">
            <h4>资源类型</h4>
            <label v-for="t in typeFilters" :key="t.value">
              <input type="checkbox" :value="t.value" v-model="t.checked" @change="onFilterChange" /> {{ t.label }}
            </label>
          </div>
          <hr class="filter-divider" />
          <div class="filter-block">
            <h4>学科方向</h4>
            <el-select v-model="subject" placeholder="全部学科" size="small" style="width:100%" @change="doSearch">
              <el-option label="全部学科" value="" />
              <el-option label="计算机科学" value="cs" />
              <el-option label="数学" value="math" />
              <el-option label="英语" value="english" />
              <el-option label="语文" value="chinese" />
            </el-select>
          </div>
          <hr class="filter-divider" />
          <div class="filter-block">
            <h4>难度等级</h4>
            <label v-for="d in diffFilters" :key="d.value">
              <input type="radio" name="diff" :value="d.value" v-model="difficulty" @change="doSearch" /> {{ d.label }}
            </label>
          </div>
          <hr class="filter-divider" />
          <div class="filter-block">
            <h4>资源来源</h4>
            <label v-for="s in sourceFilters" :key="s.value">
              <input type="checkbox" :value="s.value" v-model="s.checked" @change="onFilterChange" /> {{ s.label }}
            </label>
          </div>
          <el-button class="reset-btn" @click="resetFilters">重置筛选</el-button>
        </div>
      </aside>

      <!-- 右侧结果 -->
      <main class="s2-main">
        <div class="active-filters" v-if="activeFilterChips.length">
          <span class="filter-chip" v-for="chip in activeFilterChips" :key="chip">
            {{ chip }} <span class="remove" @click="removeChip(chip)">×</span>
          </span>
          <a href="#" @click.prevent="resetFilters">清除全部</a>
        </div>

        <div class="result-bar">
          <span class="result-count">共找到 <b>{{ results.length }}</b> 个结果</span>
          <div class="sort-tags">
            <span class="tag-pill" :class="{ active: sortBy === 'relevance' }" @click="sortBy = 'relevance'">相关度</span>
            <span class="tag-pill" :class="{ active: sortBy === 'newest' }" @click="sortBy = 'newest'">最新发布</span>
            <span class="tag-pill" :class="{ active: sortBy === 'popular' }" @click="sortBy = 'popular'">最多收藏</span>
          </div>
        </div>

        <!-- 结果列表 -->
        <div class="card result-item" v-for="item in sortedResults" :key="item.id"
          @click="$router.push(`/resources/detail/${item.id}`)">
          <div class="r-thumb" :class="'t' + ((item.id % 4) + 1)">
            <div class="play-icon">▶</div>
          </div>
          <div class="r-info">
            <div class="r-title">
              {{ item.title }}
              <span class="badge" :class="'badge-' + item.badgeColor">{{ item.badge }}</span>
              <span class="badge badge-purple" v-if="item.aiPick" style="font-size:10px">AI 精选</span>
            </div>
            <div class="r-desc" v-html="highlightKeyword(item.desc)"></div>
            <div class="r-meta">
              <span>👤 {{ item.author }}</span>
              <span class="stars">{{ '★'.repeat(item.stars) }}{{ '☆'.repeat(5 - item.stars) }}</span>
              <span>{{ item.rating }}</span>
              <span v-if="item.duration">🕐 {{ item.duration }}</span>
              <span>❤️ {{ item.likes }}</span>
            </div>
          </div>
        </div>

        <el-empty v-if="results.length === 0" description="未找到匹配的资源" />

        <div class="pagination" v-if="results.length > 0">
          <span>←</span><span class="active">1</span><span>2</span><span>3</span><span>→</span>
        </div>
      </main>
    </div>

    <div class="footer-text">© 2026 学习综合平台 · 搜索结果</div>
  </div>
</template>

<script setup>
import { ref, computed, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { Search } from '@element-plus/icons-vue'

const route = useRoute()
const keyword = ref('')
const showSuggest = ref(false)
const sortBy = ref('relevance')
const subject = ref('')
const difficulty = ref('')

// ============================================================
// 📌 筛选配置（资源类型对应关系）
// ============================================================
const typeFilters = reactive([
  { label: '网课视频', value: 'video', checked: false },
  { label: '课件/PPT', value: 'ppt', checked: false },
  { label: '历年真题', value: 'exam', checked: false },
  { label: '学术论文', value: 'paper', checked: false },
  { label: '学习笔记', value: 'notes', checked: false },
])
const diffFilters = [
  { label: '不限', value: '' },
  { label: '入门', value: 'easy' },
  { label: '中级', value: 'medium' },
  { label: '高级', value: 'hard' },
]
const sourceFilters = reactive([
  { label: '官方课程', value: 'official', checked: true },
  { label: '用户上传', value: 'user', checked: true },
  { label: '外部平台', value: 'external', checked: true },
])

const suggestions = [
  { icon: '🔍', text: '机器学习', type: '搜索' },
  { icon: '📖', text: '机器学习入门教程', type: '课程' },
  { icon: '📝', text: '机器学习面试题', type: '真题' },
  { icon: '📄', text: '机器学习论文合集', type: '论文' },
]

// ============================================================
// 📌 示例数据（仅用于前端展示，后期接入真实数据时替换此区块）
// ============================================================
// -- 示例数据开始 --
const ALL_SAMPLE_DATA = [
  // ---- 网课视频 (video) ----
  { id: 101, type: 'video', title: '机器学习入门：从零到实战', badge: '网课', badgeColor: 'blue', aiPick: true,
    desc: '本课程面向零基础学习者，系统讲解机器学习核心算法，包含手写数字识别、房价预测等实战项目…',
    author: '吴老师', stars: 5, rating: '4.8', duration: '18课时', likes: '1.2k' },
  { id: 102, type: 'video', title: '数据结构与算法面试精讲', badge: '网课', badgeColor: 'blue', aiPick: false,
    desc: '大厂面试官亲授，涵盖数组、链表、树、图、动态规划等核心数据结构和算法…',
    author: '慕课网', stars: 5, rating: '4.9', duration: '24课时', likes: '2.1k' },
  { id: 103, type: 'video', title: 'Python数据分析实战项目', badge: '网课', badgeColor: 'blue', aiPick: false,
    desc: '从Pandas入门到机器学习实战，5个真实企业项目带你掌握数据分析全流程…',
    author: 'YouTube', stars: 4, rating: '4.6', duration: '18课时', likes: '890' },

  // ---- 课件PPT (ppt) ----
  { id: 201, type: 'ppt', title: '机器学习课件：决策树与随机森林', badge: '课件', badgeColor: 'green', aiPick: false,
    desc: '大学机器学习课程配套课件，包含决策树ID3/C4.5/CART算法详解及随机森林原理与调参…',
    author: '王教授', stars: 4, rating: '4.5', duration: '48页', likes: '560' },
  { id: 202, type: 'ppt', title: '计算机网络课件合集（谢希仁版）', badge: '课件', badgeColor: 'green', aiPick: false,
    desc: '完整覆盖OSI七层模型、TCP/IP协议栈、HTTP/HTTPS、网络安全等核心内容…',
    author: '王老师', stars: 5, rating: '4.8', duration: '120页', likes: '1.8k' },
  { id: 203, type: 'ppt', title: '操作系统期末复习课件', badge: '课件', badgeColor: 'green', aiPick: false,
    desc: '涵盖进程管理、内存管理、文件系统、I/O系统，附带期末考点总结…',
    author: '李教授', stars: 4, rating: '4.3', duration: '65页', likes: '320' },

  // ---- 历年真题 (exam) ----
  { id: 301, type: 'exam', title: '机器学习面试宝典：百题精讲', badge: '真题', badgeColor: 'orange', aiPick: true,
    desc: '涵盖大厂机器学习岗常考面试题，SVM推导、集成学习、深度学习基础等高频考点…',
    author: '张博士', stars: 4, rating: '4.7', duration: '100题', likes: '890' },
  { id: 302, type: 'exam', title: '2024考研数学真题全解析', badge: '真题', badgeColor: 'orange', aiPick: false,
    desc: '逐题精讲2024年考研数学一/二/三真题，含详细解题步骤和知识点拓展…',
    author: '考研数学组', stars: 5, rating: '4.9', duration: '300页', likes: '5.8k' },
  { id: 303, type: 'exam', title: '英语六级真题 2020-2024合集', badge: '真题', badgeColor: 'orange', aiPick: false,
    desc: '近五年大学英语六级考试真题+听力音频+答案解析，助你一次过级…',
    author: '匿名', stars: 5, rating: '4.8', duration: '25套', likes: '3.2k' },

  // ---- 学术论文 (paper) ----
  { id: 401, type: 'paper', title: '深度学习论文精读系列', badge: '论文', badgeColor: 'purple', aiPick: true,
    desc: '精读AlexNet、ResNet、Transformer、BERT等里程碑论文，附中文翻译和解读…',
    author: '张博士', stars: 5, rating: '4.9', duration: '12篇', likes: '820' },
  { id: 402, type: 'paper', title: '吴恩达机器学习课程笔记（全套）', badge: '论文', badgeColor: 'purple', aiPick: false,
    desc: '完整版吴恩达Coursera机器学习课程中文笔记，含公式推导与代码实现…',
    author: '李同学', stars: 5, rating: '4.9', duration: '156页', likes: '3.5k' },
  { id: 403, type: 'paper', title: '自然语言处理综述：从RNN到GPT', badge: '论文', badgeColor: 'purple', aiPick: false,
    desc: '全面综述NLP领域的技术演进，包括词向量、Seq2Seq、Attention、Transformer架构…',
    author: '刘教授', stars: 4, rating: '4.6', duration: '45页', likes: '1.5k' },

  // ---- 学习笔记 (notes) ----
  { id: 501, type: 'notes', title: '操作系统期末复习笔记', badge: '笔记', badgeColor: 'purple', aiPick: false,
    desc: '系统整理操作系统核心知识点，包括进程调度、死锁、内存管理、文件系统…',
    author: '李同学', stars: 4, rating: '4.5', duration: '32页', likes: '128' },
  { id: 502, type: 'notes', title: '线性代数知识点思维导图', badge: '笔记', badgeColor: 'purple', aiPick: false,
    desc: '以思维导图形式整理线性代数全部考点：行列式、矩阵、向量空间、特征值…',
    author: '王同学', stars: 5, rating: '4.8', duration: '28页', likes: '490' },
  { id: 503, type: 'notes', title: 'Java集合框架源码分析笔记', badge: '笔记', badgeColor: 'purple', aiPick: false,
    desc: '深入分析ArrayList、LinkedList、HashMap、ConcurrentHashMap等核心集合源码…',
    author: '张同学', stars: 5, rating: '4.9', duration: '58页', likes: '2.3k' },
]
// -- 示例数据结束 --
// ============================================================

const results = ref([...ALL_SAMPLE_DATA])
const activeType = ref('')

const activeFilterChips = computed(() => {
  const chips = []
  typeFilters.filter(t => t.checked).forEach(t => chips.push(t.label))
  sourceFilters.filter(s => s.checked).forEach(s => chips.push(s.label))
  return chips
})

const sortedResults = computed(() => {
  let list = [...results.value]
  if (sortBy.value === 'newest') list.reverse()
  return list
})

/** 根据选中的资源类型过滤结果 */
const applyTypeFilter = () => {
  const checkedTypes = typeFilters.filter(t => t.checked).map(t => t.value)
  if (checkedTypes.length === 0) {
    results.value = [...ALL_SAMPLE_DATA]
  } else {
    results.value = ALL_SAMPLE_DATA.filter(item => checkedTypes.includes(item.type))
  }
}

/** 筛选条件变化时更新结果 */
const onFilterChange = () => applyTypeFilter()

const doSearch = () => {
  showSuggest.value = false
  applyTypeFilter()
  if (keyword.value) {
    results.value = results.value.filter(item =>
      item.title.includes(keyword.value) || item.desc.includes(keyword.value)
    )
  }
}

const highlightKeyword = (desc) => {
  if (!keyword.value) return desc
  return desc.replace(new RegExp(keyword.value, 'g'), `<span class="r-highlight">${keyword.value}</span>`)
}

/** 重置所有筛选 */
const resetFilters = () => {
  typeFilters.forEach(t => t.checked = false)
  sourceFilters.forEach(s => s.checked = true)
  subject.value = ''
  difficulty.value = ''
  keyword.value = ''
  activeType.value = ''
  results.value = [...ALL_SAMPLE_DATA]
}

const removeChip = (chip) => {
  const tFilter = typeFilters.find(t => t.label === chip)
  if (tFilter) tFilter.checked = false
  const sFilter = sourceFilters.find(s => s.label === chip)
  if (sFilter) sFilter.checked = false
  applyTypeFilter()
}

/** 根据 type 参数预选资源类型筛选 */
const applyPresetType = (type) => {
  typeFilters.forEach(t => t.checked = false)
  const target = typeFilters.find(t => t.value === type)
  if (target) {
    target.checked = true
    activeType.value = type
  }
  applyTypeFilter()
}

onMounted(() => {
  if (route.query.q) keyword.value = route.query.q
  if (route.query.type) applyPresetType(route.query.type)
  else results.value = [...ALL_SAMPLE_DATA]
})
</script>

<style scoped>
.search-bar-row { display: flex; gap: 10px; margin-bottom: 20px; }
.search-box-wrap { flex: 1; position: relative; }
.search-main-input :deep(.el-input__wrapper) { border-radius: var(--r) !important; }
.search-btn-main { border-radius: var(--r) !important; padding: 16px 28px !important; height: auto !important; }

.search-suggest {
  position: absolute; left: 0; right: 0; top: 100%; z-index: 10; margin-top: 4px;
  background: var(--card); border-radius: var(--r); border: 1px solid var(--b);
  padding: 6px; box-shadow: var(--shl); display: none;
}
.search-suggest.show { display: block; }
.sug-item {
  padding: 8px 14px; border-radius: 8px; font-size: 13px; cursor: pointer;
  display: flex; align-items: center; gap: 8px; transition: .1s; color: var(--t2);
}
.sug-item:hover { background: var(--bg); color: var(--t); }
.sug-type { font-size: 10px; background: var(--bg); padding: 2px 6px; border-radius: 4px; color: var(--t3); margin-left: auto; }

.s2-layout { display: flex; gap: 20px; }
.s2-sidebar { width: 240px; flex-shrink: 0; display: flex; flex-direction: column; gap: 16px; }
.filter-card { padding: 16px; }
.filter-block { margin-bottom: 4px; }
.filter-block h4 { font-size: 12px; font-weight: 600; margin-bottom: 8px; text-transform: uppercase; letter-spacing: .8px; color: var(--t2); }
.filter-block label { display: flex; align-items: center; gap: 8px; font-size: 13px; padding: 4px 0; cursor: pointer; color: var(--t); transition: .1s; }
.filter-block label:hover { color: var(--p); }
.filter-block input[type=checkbox],
.filter-block input[type=radio] { accent-color: var(--p); width: 16px; height: 16px; }
.filter-divider { border: none; border-top: 1px solid var(--b); margin: 12px 0; }
.reset-btn { width: 100%; justify-content: center; margin-top: 8px; }

.s2-main { flex: 1; display: flex; flex-direction: column; gap: 14px; }
.active-filters { display: flex; gap: 6px; align-items: center; flex-wrap: wrap; }
.active-filters a { font-size: 12px; color: var(--r); }

.result-bar { display: flex; align-items: center; justify-content: space-between; }
.result-count { font-size: 13px; color: var(--t2); }
.sort-tags { display: flex; gap: 6px; }

.result-item { display: flex; gap: 16px; padding: 16px; cursor: pointer; }
.r-thumb { width: 200px; height: 116px; border-radius: 10px; flex-shrink: 0; display: flex; align-items: center; justify-content: center; position: relative; }
.r-thumb.t1 { background: linear-gradient(135deg, #1e3a5f, #3b5998); }
.r-thumb.t2 { background: linear-gradient(135deg, #134e4a, #14b8a6); }
.r-thumb.t3 { background: linear-gradient(135deg, #7c2d12, #ea580c); }
.r-thumb.t4 { background: linear-gradient(135deg, #4c1d95, #7c3aed); }
.play-icon { width: 40px; height: 40px; background: rgba(255, 255, 255, .25); backdrop-filter: blur(4px); border-radius: 50%; display: flex; align-items: center; justify-content: center; font-size: 16px; color: #fff; }

.r-info { flex: 1; min-width: 0; }
.r-title { font-size: 16px; font-weight: 600; margin-bottom: 4px; display: flex; align-items: center; gap: 8px; flex-wrap: wrap; color: var(--t); }
.r-desc { font-size: 13px; color: var(--t2); margin-bottom: 8px; line-height: 1.6; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.r-desc :deep(.r-highlight) { background: #FEF3C7; color: #92400E; padding: 1px 4px; border-radius: 3px; }
.r-meta { font-size: 12px; color: var(--t3); display: flex; gap: 14px; flex-wrap: wrap; align-items: center; }
</style>
