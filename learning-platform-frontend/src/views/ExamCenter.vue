<template>
  <div class="page-container">
    <div class="exam-center">
    <!-- 标签页切换 -->
    <el-tabs v-model="activeTab" type="border-card">
      <!-- 手动组卷 -->
      <el-tab-pane label="手动组卷" name="manual">
        <div class="tab-content">
          <div class="section-desc">从题库中勾选题目，自定义分值，生成专属试卷。</div>

          <!-- 筛选 -->
          <div class="inline-filters">
            <el-select v-model="mqFilter.subject" placeholder="科目" clearable style="width: 130px">
              <el-option label="数学" value="数学" /><el-option label="语文" value="语文" />
              <el-option label="英语" value="英语" /><el-option label="计算机" value="计算机" />
            </el-select>
            <el-select v-model="mqFilter.type" placeholder="题型" clearable style="width: 130px">
              <el-option label="单选" value="SINGLE" /><el-option label="多选" value="MULTI" />
              <el-option label="填空" value="FILL" /><el-option label="主观" value="SUBJECTIVE" />
            </el-select>
            <el-select v-model="mqFilter.difficulty" placeholder="难度" clearable style="width: 130px">
              <el-option label="简单" value="EASY" /><el-option label="中等" value="MEDIUM" />
              <el-option label="困难" value="HARD" />
            </el-select>
            <el-button type="primary" @click="fetchManualQuestions">查询</el-button>
          </div>

          <!-- 题目选择表格 -->
          <el-table
            :data="mqQuestions"
            v-loading="mqLoading"
            @selection-change="handleSelectionChange"
            style="width: 100%; margin-top: 12px;"
            max-height="400"
          >
            <el-table-column type="selection" width="40" />
            <el-table-column type="index" label="#" width="40" />
            <el-table-column prop="title" label="题干" show-overflow-tooltip min-width="250" />
            <el-table-column prop="subject" label="科目" width="70" align="center" />
            <el-table-column label="题型" width="70" align="center">
              <template #default="{ row }">
                <el-tag size="small">{{ typeName(row.type) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="难度" width="70" align="center">
              <template #default="{ row }">
                <el-tag size="small" :type="diffTagColor(row.difficulty)">{{ diffName(row.difficulty) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="分值" width="100" align="center">
              <template #default="{ row }">
                <el-input-number
                  v-model="scoreMap[row.id]"
                  :min="1"
                  :max="100"
                  size="small"
                  controls-position="right"
                  style="width: 90px"
                />
              </template>
            </el-table-column>
          </el-table>

          <div class="flex-between mt-16">
            <span class="text-secondary">已选 {{ selectedQuestions.length }} 题，总分 {{ totalScore }} 分</span>
            <div>
              <el-input v-model="manualPaperTitle" placeholder="试卷标题" style="width: 200px; margin-right: 8px" />
              <el-input-number v-model="manualDuration" :min="10" :max="180" style="width: 100px; margin-right: 8px" /> 分钟
              <el-button type="primary" @click="createManualExam" :disabled="selectedQuestions.length === 0">
                生成试卷
              </el-button>
            </div>
          </div>
        </div>
      </el-tab-pane>

      <!-- 自动组卷 -->
      <el-tab-pane label="自动组卷" name="auto">
        <div class="tab-content">
          <div class="section-desc">选择科目、题型数量和难度分布，系统自动从题库随机抽取题目生成试卷。</div>

          <el-form :model="autoForm" label-width="110px" class="auto-exam-form">
            <el-row :gutter="24">
              <el-col :span="8">
                <el-form-item label="试卷标题">
                  <el-input v-model="autoForm.title" placeholder="如：期中自测卷" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="科目">
                  <el-select v-model="autoForm.subject" style="width: 100%">
                    <el-option label="数学" value="数学" /><el-option label="语文" value="语文" />
                    <el-option label="英语" value="英语" /><el-option label="计算机" value="计算机" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="时长(分钟)">
                  <el-input-number v-model="autoForm.duration" :min="10" :max="180" />
                </el-form-item>
              </el-col>
            </el-row>

            <div class="config-section">
              <h4>题型与数量配置</h4>
              <el-row :gutter="16">
                <el-col :span="6">
                  <div class="config-card">
                    <div class="config-title">单选题</div>
                    <div class="config-row">
                      <span>数量：</span>
                      <el-input-number v-model="autoForm.singleCount" :min="0" :max="50" size="small" />
                    </div>
                    <div class="config-row">
                      <span>每题分值：</span>
                      <el-input-number v-model="autoForm.singleScore" :min="1" :max="100" size="small" />
                    </div>
                  </div>
                </el-col>
                <el-col :span="6">
                  <div class="config-card">
                    <div class="config-title">多选题</div>
                    <div class="config-row">
                      <span>数量：</span>
                      <el-input-number v-model="autoForm.multiCount" :min="0" :max="50" size="small" />
                    </div>
                    <div class="config-row">
                      <span>每题分值：</span>
                      <el-input-number v-model="autoForm.multiScore" :min="1" :max="100" size="small" />
                    </div>
                  </div>
                </el-col>
                <el-col :span="6">
                  <div class="config-card">
                    <div class="config-title">填空题</div>
                    <div class="config-row">
                      <span>数量：</span>
                      <el-input-number v-model="autoForm.fillCount" :min="0" :max="50" size="small" />
                    </div>
                    <div class="config-row">
                      <span>每题分值：</span>
                      <el-input-number v-model="autoForm.fillScore" :min="1" :max="100" size="small" />
                    </div>
                  </div>
                </el-col>
                <el-col :span="6">
                  <div class="config-card">
                    <div class="config-title">主观题</div>
                    <div class="config-row">
                      <span>数量：</span>
                      <el-input-number v-model="autoForm.subjectiveCount" :min="0" :max="20" size="small" />
                    </div>
                    <div class="config-row">
                      <span>每题分值：</span>
                      <el-input-number v-model="autoForm.subjectiveScore" :min="1" :max="100" size="small" />
                    </div>
                  </div>
                </el-col>
              </el-row>
            </div>

            <div class="config-section">
              <h4>难度分布比例（%）</h4>
              <el-row :gutter="16">
                <el-col :span="8">
                  <el-form-item label="简单题占比">
                    <el-slider v-model="autoForm.easyRatio" :min="0" :max="100" show-input />
                  </el-form-item>
                </el-col>
                <el-col :span="8">
                  <el-form-item label="中等题占比">
                    <el-slider v-model="autoForm.mediumRatio" :min="0" :max="100" show-input />
                  </el-form-item>
                </el-col>
                <el-col :span="8">
                  <el-form-item label="困难题占比">
                    <el-slider v-model="autoForm.hardRatio" :min="0" :max="100" show-input />
                  </el-form-item>
                </el-col>
              </el-row>
            </div>

            <el-form-item label="试卷描述">
              <el-input v-model="autoForm.description" type="textarea" :rows="2" placeholder="可选填写试卷描述" />
            </el-form-item>

            <el-button type="primary" size="large" :loading="autoLoading" @click="createAutoExam">
              <el-icon><MagicStick /></el-icon> 一键自动组卷
            </el-button>
            <span class="text-muted" style="margin-left: 12px">
              预计总分：{{ computedAutoTotalScore }} 分
            </span>
          </el-form>
        </div>
      </el-tab-pane>

      <!-- 试卷列表 -->
      <el-tab-pane label="试卷列表" name="list">
        <div class="tab-content">
          <el-row :gutter="16">
            <el-col :span="8" v-for="paper in examPapers" :key="paper.id">
              <el-card class="paper-card card-hover" shadow="hover">
                <template #header>
                  <div class="flex-between">
                    <span class="paper-title">{{ paper.title }}</span>
                    <el-tag size="small">{{ paper.subject }}</el-tag>
                  </div>
                </template>
                <div class="paper-body">
                  <div class="info-row"><span>总分：</span><b>{{ paper.totalScore }}分</b></div>
                  <div class="info-row"><span>时长：</span><b>{{ paper.duration }}分钟</b></div>
                  <div class="info-row"><span>创建时间：</span>{{ formatDate(paper.createdAt) }}</div>
                </div>
                <div class="paper-actions mt-16">
                  <el-button type="primary" size="small" @click="$router.push(`/exam/do/${paper.id}`)">
                    开始答题
                  </el-button>
                </div>
              </el-card>
            </el-col>
          </el-row>
          <el-empty v-if="examPapers.length === 0" description="暂无试卷，快去组卷吧" />

          <div class="pagination-wrap mt-16">
            <el-pagination
              v-model:current-page="examPage"
              :total="examTotal"
              :page-size="9"
              layout="prev, pager, next"
              @current-change="fetchExamPapers"
            />
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { MagicStick } from '@element-plus/icons-vue'
import { getQuestions } from '@/api/question'
import { createManualExam as createManualExamApi, createAutoExam as createAutoExamApi, getExamPapers } from '@/api/exam'
import { ElMessage } from 'element-plus'

const activeTab = ref('manual')

// ==================== 手动组卷 ====================

const mqLoading = ref(false)
const mqQuestions = ref([])
const selectedQuestions = ref([])
const scoreMap = reactive({})
const manualPaperTitle = ref('自定义试卷')
const manualDuration = ref(60)

const mqFilter = reactive({ subject: '', type: '', difficulty: '' })

const totalScore = computed(() => {
  let sum = 0
  selectedQuestions.value.forEach(q => {
    sum += scoreMap[q.id] || 5
  })
  return sum
})

const fetchManualQuestions = async () => {
  mqLoading.value = true
  try {
    const params = { page: 0, size: 50 }
    if (mqFilter.subject) params.subject = mqFilter.subject
    if (mqFilter.type) params.type = mqFilter.type
    if (mqFilter.difficulty) params.difficulty = mqFilter.difficulty
    const res = await getQuestions(params)
    mqQuestions.value = (res.data.records || []).map(q => {
      if (!scoreMap[q.id]) scoreMap[q.id] = 5
      return q
    })
  } finally {
    mqLoading.value = false
  }
}

const handleSelectionChange = (rows) => {
  selectedQuestions.value = rows
}

const createManualExam = async () => {
  if (selectedQuestions.value.length === 0) {
    ElMessage.warning('请至少选择一道题目')
    return
  }
  const params = {
    title: manualPaperTitle.value || '自定义试卷',
    subject: selectedQuestions.value[0]?.subject || '通用',
    duration: manualDuration.value,
    questionIds: selectedQuestions.value.map(q => q.id),
    scores: selectedQuestions.value.map(q => scoreMap[q.id] || 5),
  }
  try {
    const res = await createManualExamApi(params)
    ElMessage.success('试卷创建成功')
    activeTab.value = 'list'
    fetchExamPapers()
  } catch {}
}

// ==================== 自动组卷 ====================

const autoLoading = ref(false)

const autoForm = reactive({
  title: '自动组卷-' + new Date().toLocaleDateString(),
  subject: '数学',
  duration: 60,
  description: '',
  singleCount: 10, singleScore: 5,
  multiCount: 5, multiScore: 5,
  fillCount: 5, fillScore: 5,
  subjectiveCount: 2, subjectiveScore: 10,
  easyRatio: 30, mediumRatio: 50, hardRatio: 20,
})

const computedAutoTotalScore = computed(() => {
  return autoForm.singleCount * autoForm.singleScore
    + autoForm.multiCount * autoForm.multiScore
    + autoForm.fillCount * autoForm.fillScore
    + autoForm.subjectiveCount * autoForm.subjectiveScore
})

const createAutoExam = async () => {
  autoLoading.value = true
  try {
    await createAutoExamApi(autoForm)
    ElMessage.success('自动组卷成功')
    activeTab.value = 'list'
    fetchExamPapers()
  } catch {} finally {
    autoLoading.value = false
  }
}

// ==================== 试卷列表 ====================

const examPapers = ref([])
const examPage = ref(1)
const examTotal = ref(0)

const fetchExamPapers = async (page = 1) => {
  try {
    const res = await getExamPapers({ page: page - 1, size: 9 })
    examPapers.value = res.data.records || []
    examTotal.value = res.data.total || 0
  } catch {}
}

// ==================== 工具函数 ====================

const typeName = (t) => ({ SINGLE: '单选', MULTI: '多选', FILL: '填空', SUBJECTIVE: '主观' }[t] || t)
const diffName = (d) => ({ EASY: '简单', MEDIUM: '中等', HARD: '困难' }[d] || d)
const diffTagColor = (d) => ({ EASY: 'success', MEDIUM: 'warning', HARD: 'danger' }[d] || 'info')
const formatDate = (d) => d ? new Date(d).toLocaleDateString('zh-CN') : '-'

onMounted(() => {
  fetchManualQuestions()
  fetchExamPapers()
})
</script>

<style scoped>
.tab-content { padding: 8px 0; }
.section-desc { color: var(--text-muted); font-size: 13px; margin-bottom: 16px; }
.inline-filters { display: flex; gap: 10px; align-items: center; flex-wrap: wrap; }

.config-section { margin-bottom: 20px; }
.config-section h4 { color: var(--text-primary); margin-bottom: 12px; font-size: 14px; }

.config-card {
  background: var(--bg-input);
  border: 1px solid var(--border-color);
  border-radius: 8px;
  padding: 12px;
}
.config-title { font-weight: 600; color: var(--primary-color); margin-bottom: 8px; font-size: 13px; }
.config-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 6px;
  font-size: 13px;
  color: var(--text-secondary);
}

.auto-exam-form { max-width: 100%; }

.paper-card { cursor: pointer; }
.paper-title { font-size: 14px; color: var(--text-primary); width: 180px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.paper-body { font-size: 13px; }
.info-row { margin-bottom: 6px; color: var(--text-secondary); }
.info-row b { color: var(--text-primary); }

.pagination-wrap { display: flex; justify-content: center; }
</style>
