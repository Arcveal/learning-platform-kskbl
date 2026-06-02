<template>
  <div class="page-container">
    <div class="do-exam">
    <!-- 试卷信息头 -->
    <div class="exam-header" v-if="paper">
      <div class="exam-info">
        <h2>{{ paper.title }}</h2>
        <div class="exam-meta">
          <el-tag type="primary">{{ paper.subject }}</el-tag>
          <span>总分：<b>{{ paper.totalScore }}分</b></span>
          <span>时长：<b>{{ paper.duration }}分钟</b></span>
          <span>题目数：<b>{{ questions.length }}题</b></span>
        </div>
      </div>
      <div class="exam-timer" v-if="!submitted">
        <el-icon :size="18"><Timer /></el-icon>
        <span :class="{ 'time-warning': remainingTime < 300 }">
          {{ formatTime(remainingTime) }}
        </span>
      </div>
    </div>

    <!-- 题目列表 -->
    <div class="questions-area" v-if="!submitted">
      <el-card
        v-for="(q, index) in questions"
        :key="q.id"
        class="question-card"
      >
        <template #header>
          <div class="flex-between">
            <div>
              <el-tag size="small" :type="qTypeColor(q.type)">{{ qTypeName(q.type) }}</el-tag>
              <el-tag size="small" :type="qDiffColor(q.difficulty)" style="margin-left: 8px">
                {{ qDiffName(q.difficulty) }}
              </el-tag>
              <span class="question-score text-muted">（{{ q.score || 5 }}分）</span>
            </div>
            <span class="question-num">第 {{ index + 1 }} 题</span>
          </div>
        </template>

        <div class="question-body">
          <div class="question-title">{{ q.title }}</div>

          <!-- 单选题 -->
          <el-radio-group v-if="q.type === 'SINGLE'" v-model="answers[q.id]" class="options-group">
            <div
              v-for="(opt, oi) in parseOptions(q.options)"
              :key="oi"
              class="option-item"
              :class="{ selected: answers[q.id] === String.fromCharCode(65 + oi) }"
            >
              <el-radio :value="String.fromCharCode(65 + oi)">
                {{ String.fromCharCode(65 + oi) }}. {{ opt }}
              </el-radio>
            </div>
          </el-radio-group>

          <!-- 多选题 -->
          <el-checkbox-group v-if="q.type === 'MULTI'" v-model="multiAnswers[q.id]" class="options-group">
            <div
              v-for="(opt, oi) in parseOptions(q.options)"
              :key="oi"
              class="option-item"
            >
              <el-checkbox :value="String.fromCharCode(65 + oi)">
                {{ String.fromCharCode(65 + oi) }}. {{ opt }}
              </el-checkbox>
            </div>
          </el-checkbox-group>

          <!-- 填空题 -->
          <el-input
            v-if="q.type === 'FILL'"
            v-model="answers[q.id]"
            type="textarea"
            :rows="2"
            placeholder="请输入答案"
          />

          <!-- 主观题 -->
          <el-input
            v-if="q.type === 'SUBJECTIVE'"
            v-model="answers[q.id]"
            type="textarea"
            :rows="4"
            placeholder="请在此作答，主观题不自动判分"
          />
        </div>
      </el-card>

      <div class="submit-area">
        <el-button type="primary" size="large" :loading="submitting" @click="handleSubmit">
          <el-icon><Finished /></el-icon> 提交试卷
        </el-button>
      </div>
    </div>

    <!-- 成绩展示 -->
    <div class="result-area" v-if="submitted">
      <el-card class="result-card">
        <div class="result-header">
          <el-icon :size="48" :color="resultIcon === 'success' ? '#00b42a' : '#f53f3f'">
            <CircleCheck v-if="resultIcon === 'success'" />
            <CircleClose v-else />
          </el-icon>
          <h1>考试成绩：{{ resultData.totalScore }} 分</h1>
        </div>

        <div class="result-stats">
          <div class="result-stat-item">
            <span class="stat-num">{{ resultData.correctCount }}</span>
            <span class="stat-label">答对</span>
          </div>
          <div class="result-stat-item">
            <span class="stat-num text-danger">{{ resultData.totalQuestions - resultData.correctCount }}</span>
            <span class="stat-label">答错/待批</span>
          </div>
          <div class="result-stat-item">
            <span class="stat-num">{{ resultData.objectiveCount }}</span>
            <span class="stat-label">客观题</span>
          </div>
          <div class="result-stat-item">
            <span class="stat-num">{{ paper?.totalScore || 100 }}</span>
            <span class="stat-label">试卷总分</span>
          </div>
        </div>

        <div class="mt-16">
          <el-button @click="$router.push('/exam')">返回组卷中心</el-button>
          <el-button type="primary" @click="$router.push('/records')">查看错题本</el-button>
        </div>
      </el-card>
    </div>
  </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import { useRoute } from 'vue-router'
import { Timer, Finished, CircleCheck, CircleClose } from '@element-plus/icons-vue'
import { getExamPaper as getExamPaperApi, submitAnswers as submitAnswersApi } from '@/api/exam'
import { ElMessage, ElMessageBox } from 'element-plus'

const route = useRoute()
const paper = ref(null)
const questions = ref([])
const answers = reactive({})
const multiAnswers = reactive({})
const timer = ref(null)
const remainingTime = ref(0)
const submitted = ref(false)
const submitting = ref(false)
const resultData = reactive({ totalScore: 0, correctCount: 0, totalQuestions: 0, objectiveCount: 0 })
const resultIcon = computed(() => {
  if (resultData.totalQuestions === 0) return 'success'
  return resultData.correctCount >= resultData.totalQuestions / 2 ? 'success' : 'error'
})

onMounted(async () => {
  try {
    const res = await getExamPaperApi(route.params.id)
    paper.value = res.data
    questions.value = (res.data.questions || []).map(q => ({
      ...q,
      score: 5, // 默认分值，实际应从exam_question关联表获取
    }))
    remainingTime.value = (paper.value.duration || 60) * 60

    // 初始化答案和多选答案
    questions.value.forEach(q => {
      if (q.type === 'MULTI') {
        multiAnswers[q.id] = []
      } else {
        answers[q.id] = ''
      }
    })

    // 启动计时器
    timer.value = setInterval(() => {
      if (remainingTime.value > 0) {
        remainingTime.value--
      } else {
        ElMessage.warning('考试时间到，自动提交')
        handleSubmit()
      }
    }, 1000)
  } catch {}
})

onUnmounted(() => {
  if (timer.value) clearInterval(timer.value)
})

const handleSubmit = async () => {
  try {
    await ElMessageBox.confirm('确定要提交试卷吗？提交后不可修改。', '确认提交', {
      confirmButtonText: '确定提交',
      type: 'warning',
    })
  } catch {
    return
  }

  submitting.value = true
  try {
    // 组装答案
    const answerList = questions.value.map(q => ({
      questionId: q.id,
      userAnswer: q.type === 'MULTI' ? (multiAnswers[q.id] || []).sort().join('') : (answers[q.id] || ''),
    }))

    const res = await submitAnswersApi({
      examPaperId: paper.value.id,
      answers: answerList,
    })

    Object.assign(resultData, res.data)
    submitted.value = true
    if (timer.value) clearInterval(timer.value)
    ElMessage.success('提交成功')
  } catch {} finally {
    submitting.value = false
  }
}

// 工具函数
const parseOptions = (opt) => { try { return JSON.parse(opt) } catch { return [] } }
const qTypeName = (t) => ({ SINGLE: '单选', MULTI: '多选', FILL: '填空', SUBJECTIVE: '主观' }[t] || t)
const qTypeColor = (t) => ({ SINGLE: '', MULTI: 'success', FILL: 'warning', SUBJECTIVE: 'info' }[t] || '')
const qDiffName = (d) => ({ EASY: '简单', MEDIUM: '中等', HARD: '困难' }[d] || d)
const qDiffColor = (d) => ({ EASY: 'success', MEDIUM: 'warning', HARD: 'danger' }[d] || '')
const formatTime = (s) => {
  const m = Math.floor(s / 60)
  const sec = s % 60
  return `${m.toString().padStart(2, '0')}:${sec.toString().padStart(2, '0')}`
}
</script>

<style scoped>
.exam-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 8px;
  padding: 20px 24px;
  margin-bottom: 20px;
}
.exam-info h2 { font-size: 18px; margin-bottom: 8px; color: var(--text-primary); }
.exam-meta { display: flex; gap: 16px; align-items: center; font-size: 13px; color: var(--text-secondary); }
.exam-timer { font-size: 24px; font-weight: 700; color: var(--primary-color); display: flex; align-items: center; gap: 8px; }
.time-warning { color: var(--danger-color) !important; animation: blink 1s infinite; }
@keyframes blink { 50% { opacity: 0.5; } }

.question-card { margin-bottom: 16px; }
.question-num { color: var(--text-muted); font-size: 12px; }
.question-body { padding: 8px 0; }
.question-title { font-size: 15px; line-height: 1.8; margin-bottom: 16px; color: var(--text-primary); }
.question-score { font-size: 12px; margin-left: 4px; }

.options-group { width: 100%; display: flex; flex-direction: column; gap: 8px; }
.option-item {
  padding: 8px 12px;
  border-radius: 6px;
  background: var(--bg-input);
  border: 1px solid var(--border-color);
  transition: all 0.2s;
}
.option-item.selected {
  border-color: var(--primary-color);
  background: rgba(22,93,255,0.1);
}

.submit-area { text-align: center; margin: 24px 0; padding: 20px; }

.result-card { max-width: 600px; margin: 40px auto; text-align: center; }
.result-header { padding: 20px; }
.result-header h1 { margin-top: 16px; font-size: 28px; color: var(--text-primary); }
.result-stats { display: flex; justify-content: center; gap: 40px; margin: 20px 0; }
.result-stat-item { text-align: center; }
.stat-num { font-size: 32px; font-weight: 700; color: var(--primary-color); display: block; }
.stat-label { font-size: 12px; color: var(--text-muted); }
.text-danger { color: var(--danger-color) !important; }
</style>
