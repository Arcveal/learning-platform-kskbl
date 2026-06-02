<template>
  <div class="page-container">
    <div class="learning-records">
    <el-tabs v-model="activeTab" type="border-card">
      <!-- 错题本 -->
      <el-tab-pane label="错题本" name="wrong">
        <el-table :data="wrongQuestions" v-loading="wrongLoading" style="width: 100%">
          <el-table-column type="index" label="#" width="50" />
          <el-table-column prop="question.title" label="题干" min-width="300" show-overflow-tooltip />
          <el-table-column label="科目" width="80" align="center">
            <template #default="{ row }">{{ row.question?.subject || '-' }}</template>
          </el-table-column>
          <el-table-column label="题型" width="80" align="center">
            <template #default="{ row }">
              <el-tag size="small">{{ typeName(row.question?.type) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="userAnswer" label="我的答案" width="120" show-overflow-tooltip />
          <el-table-column label="正确答案" width="120" show-overflow-tooltip>
            <template #default="{ row }">
              <span class="text-primary font-bold">{{ row.question?.answer }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="wrongCount" label="错误次数" width="80" align="center" />
          <el-table-column label="最近错误" width="160">
            <template #default="{ row }">{{ formatDate(row.lastWrongAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="120" align="center">
            <template #default="{ row }">
              <el-button size="small" type="primary" link @click="showQuestionDetail(row.question)">详情</el-button>
              <el-button size="small" type="success" link @click="handleRemove(row.questionId)">已掌握</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-wrap mt-16">
          <el-pagination
            v-model:current-page="wrongPage"
            :total="wrongTotal"
            :page-size="10"
            layout="prev, pager, next"
            @current-change="fetchWrongQuestions"
          />
        </div>
      </el-tab-pane>

      <!-- 答题记录 -->
      <el-tab-pane label="答题记录" name="records">
        <el-table :data="records" v-loading="recordsLoading" style="width: 100%">
          <el-table-column type="index" label="#" width="50" />
          <el-table-column prop="examPaperId" label="试卷ID" width="80" align="center" />
          <el-table-column prop="questionId" label="题目ID" width="80" align="center" />
          <el-table-column prop="userAnswer" label="我的答案" width="160" show-overflow-tooltip />
          <el-table-column label="是否正确" width="100" align="center">
            <template #default="{ row }">
              <el-tag v-if="row.isCorrect === true" type="success" size="small">正确</el-tag>
              <el-tag v-else-if="row.isCorrect === false" type="danger" size="small">错误</el-tag>
              <el-tag v-else type="info" size="small">待批</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="scoreObtained" label="得分" width="80" align="center" />
          <el-table-column label="答题时间" width="160">
            <template #default="{ row }">{{ formatDate(row.answeredAt) }}</template>
          </el-table-column>
        </el-table>

        <el-empty v-if="!recordsLoading && records.length === 0" description="暂无答题记录" />
      </el-tab-pane>
    </el-tabs>

    <!-- 题目详情弹窗 -->
    <el-dialog v-model="detailVisible" title="题目详情" width="600px">
      <template v-if="detailQuestion">
        <div class="detail-item"><span class="detail-label">题干：</span>{{ detailQuestion.title }}</div>
        <div class="detail-item" v-if="detailQuestion.options">
          <span class="detail-label">选项：</span>
          <div v-for="(opt, i) in parseOptions(detailQuestion.options)" :key="i">
            {{ String.fromCharCode(65 + i) }}. {{ opt }}
          </div>
        </div>
        <div class="detail-item"><span class="detail-label">答案：</span><b class="text-primary">{{ detailQuestion.answer }}</b></div>
        <div class="detail-item" v-if="detailQuestion.analysis">
          <span class="detail-label">解析：</span>{{ detailQuestion.analysis }}
        </div>
      </template>
    </el-dialog>
  </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getWrongQuestions, removeWrongQuestion, getAnswerRecords } from '@/api/exam'
import { ElMessage, ElMessageBox } from 'element-plus'

const activeTab = ref('wrong')

// 错题本
const wrongLoading = ref(false)
const wrongQuestions = ref([])
const wrongPage = ref(1)
const wrongTotal = ref(0)

const fetchWrongQuestions = async () => {
  wrongLoading.value = true
  try {
    const res = await getWrongQuestions({ page: wrongPage.value - 1, size: 10 })
    wrongQuestions.value = res.data.records || []
    wrongTotal.value = res.data.total || 0
  } finally {
    wrongLoading.value = false
  }
}

const handleRemove = async (questionId) => {
  try {
    await ElMessageBox.confirm('确定已掌握该题，从错题本中移除吗？', '确认', { type: 'success' })
    await removeWrongQuestion(questionId)
    ElMessage.success('已从错题本移除')
    fetchWrongQuestions()
  } catch {}
}

// 答题记录
const recordsLoading = ref(false)
const records = ref([])

const fetchRecords = async () => {
  recordsLoading.value = true
  try {
    const res = await getAnswerRecords()
    records.value = res.data || []
  } finally {
    recordsLoading.value = false
  }
}

// 题目详情
const detailVisible = ref(false)
const detailQuestion = ref(null)
const showQuestionDetail = (q) => {
  detailQuestion.value = q
  detailVisible.value = true
}

const typeName = (t) => ({ SINGLE: '单选', MULTI: '多选', FILL: '填空', SUBJECTIVE: '主观' }[t] || t)
const parseOptions = (opt) => { try { return JSON.parse(opt) } catch { return [] } }
const formatDate = (d) => d ? new Date(d).toLocaleString('zh-CN') : '-'

onMounted(() => {
  fetchWrongQuestions()
  fetchRecords()
})
</script>

<style scoped>
.pagination-wrap { display: flex; justify-content: flex-end; }
.detail-item { margin-bottom: 10px; color: var(--text-secondary); line-height: 1.6; }
.detail-label { font-weight: 600; color: var(--text-primary); }
</style>
