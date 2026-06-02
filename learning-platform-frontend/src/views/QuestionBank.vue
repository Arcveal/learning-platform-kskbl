<template>
  <div class="page-container">
    <div class="question-bank">
    <!-- 筛选工具栏 -->
    <div class="toolbar">
      <div class="toolbar-left">
        <el-select v-model="filters.subject" placeholder="科目" clearable style="width: 140px">
          <el-option label="数学" value="数学" />
          <el-option label="语文" value="语文" />
          <el-option label="英语" value="英语" />
          <el-option label="计算机" value="计算机" />
        </el-select>
        <el-select v-model="filters.type" placeholder="题型" clearable style="width: 140px">
          <el-option label="单选题" value="SINGLE" />
          <el-option label="多选题" value="MULTI" />
          <el-option label="填空题" value="FILL" />
          <el-option label="主观题" value="SUBJECTIVE" />
        </el-select>
        <el-select v-model="filters.difficulty" placeholder="难度" clearable style="width: 140px">
          <el-option label="简单" value="EASY" />
          <el-option label="中等" value="MEDIUM" />
          <el-option label="困难" value="HARD" />
        </el-select>
        <el-input
          v-model="filters.keyword"
          placeholder="搜索题干/标签"
          clearable
          style="width: 220px"
          :prefix-icon="Search"
        />
        <el-button type="primary" @click="fetchQuestions">查询</el-button>
        <el-button @click="resetFilters">重置</el-button>
      </div>
      <div class="toolbar-right">
        <el-button type="primary" @click="showAddDialog">添加题目</el-button>
      </div>
    </div>

    <!-- 题目表格 -->
    <el-card>
      <el-table :data="questions" stripe v-loading="loading" style="width: 100%">
        <el-table-column type="index" label="#" width="50" />
        <el-table-column prop="title" label="题干" min-width="300" show-overflow-tooltip />
        <el-table-column prop="subject" label="科目" width="80" align="center" />
        <el-table-column label="题型" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="typeTagColor(row.type)" size="small">{{ typeName(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="难度" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="diffTagColor(row.difficulty)" size="small">{{ diffName(row.difficulty) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="tags" label="标签" width="120" show-overflow-tooltip />
        <el-table-column label="操作" width="200" fixed="right" align="center">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="showDetailDialog(row)">详情</el-button>
            <el-button size="small" type="warning" link @click="showEditDialog(row)">编辑</el-button>
            <el-button size="small" type="danger" link @click="handleDelete(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @size-change="fetchQuestions"
          @current-change="fetchQuestions"
        />
      </div>
    </el-card>

    <!-- 添加/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑题目' : '添加题目'"
      width="700px"
      destroy-on-close
    >
      <el-form :model="form" label-width="80px">
        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="科目">
              <el-select v-model="form.subject" style="width: 100%">
                <el-option label="数学" value="数学" />
                <el-option label="语文" value="语文" />
                <el-option label="英语" value="英语" />
                <el-option label="计算机" value="计算机" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="题型">
              <el-select v-model="form.type" style="width: 100%">
                <el-option label="单选题" value="SINGLE" />
                <el-option label="多选题" value="MULTI" />
                <el-option label="填空题" value="FILL" />
                <el-option label="主观题" value="SUBJECTIVE" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="难度">
              <el-select v-model="form.difficulty" style="width: 100%">
                <el-option label="简单" value="EASY" />
                <el-option label="中等" value="MEDIUM" />
                <el-option label="困难" value="HARD" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="题干">
          <el-input v-model="form.title" type="textarea" :rows="3" placeholder="请输入题干" />
        </el-form-item>

        <el-form-item label="选项" v-if="['SINGLE', 'MULTI'].includes(form.type)">
          <el-input
            v-model="form.optionsText"
            type="textarea"
            :rows="4"
            placeholder="每行一个选项，如：&#10;A选项内容&#10;B选项内容&#10;C选项内容&#10;D选项内容"
          />
        </el-form-item>

        <el-form-item label="答案">
          <el-input
            v-model="form.answer"
            :placeholder="['SINGLE', 'MULTI'].includes(form.type) ? '如：A 或 AB' : '请输入答案'"
          />
        </el-form-item>

        <el-form-item label="解析">
          <el-input v-model="form.analysis" type="textarea" :rows="3" placeholder="请输入解析（可选）" />
        </el-form-item>

        <el-form-item label="标签">
          <el-input v-model="form.tags" placeholder="逗号分隔，如：函数,基础" />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">{{ isEdit ? '保存修改' : '添加' }}</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="题目详情" width="600px">
      <template v-if="currentQuestion">
        <div class="detail-item">
          <span class="detail-label">科目：</span>{{ currentQuestion.subject }}
        </div>
        <div class="detail-item">
          <span class="detail-label">题型：</span>{{ typeName(currentQuestion.type) }}
          &nbsp;&nbsp;&nbsp;
          <span class="detail-label">难度：</span>{{ diffName(currentQuestion.difficulty) }}
        </div>
        <div class="detail-block">
          <div class="detail-label">题干：</div>
          <div class="detail-content">{{ currentQuestion.title }}</div>
        </div>
        <div class="detail-block" v-if="currentQuestion.options">
          <div class="detail-label">选项：</div>
          <div class="detail-content">
            <div v-for="(opt, i) in parseOptions(currentQuestion.options)" :key="i">
              {{ String.fromCharCode(65 + i) }}. {{ opt }}
            </div>
          </div>
        </div>
        <div class="detail-block">
          <span class="detail-label">答案：</span>
          <span class="text-primary font-bold">{{ currentQuestion.answer }}</span>
        </div>
        <div class="detail-block" v-if="currentQuestion.analysis">
          <div class="detail-label">解析：</div>
          <div class="detail-content">{{ currentQuestion.analysis }}</div>
        </div>
      </template>
    </el-dialog>
  </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { getQuestions, addQuestion, updateQuestion, deleteQuestion } from '@/api/question'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const questions = ref([])
const dialogVisible = ref(false)
const detailVisible = ref(false)
const isEdit = ref(false)
const currentQuestion = ref(null)

const filters = reactive({
  subject: '',
  type: '',
  difficulty: '',
  keyword: '',
})

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0,
})

const form = reactive({
  id: null,
  subject: '数学',
  type: 'SINGLE',
  difficulty: 'EASY',
  title: '',
  optionsText: '',
  answer: '',
  analysis: '',
  tags: '',
})

// ==================== 数据获取 ====================

const fetchQuestions = async () => {
  loading.value = true
  try {
    const params = {
      ...filters,
      page: pagination.page - 1,
      size: pagination.size,
    }
    Object.keys(params).forEach(k => { if (!params[k]) delete params[k] })
    const res = await getQuestions(params)
    questions.value = res.data.records || []
    pagination.total = res.data.total || 0
  } finally {
    loading.value = false
  }
}

const resetFilters = () => {
  Object.assign(filters, { subject: '', type: '', difficulty: '', keyword: '' })
  pagination.page = 1
  fetchQuestions()
}

// ==================== CRUD操作 ====================

const showAddDialog = () => {
  isEdit.value = false
  Object.assign(form, {
    id: null, subject: '数学', type: 'SINGLE', difficulty: 'EASY',
    title: '', optionsText: '', answer: '', analysis: '', tags: '',
  })
  dialogVisible.value = true
}

const showEditDialog = (row) => {
  isEdit.value = true
  Object.assign(form, {
    id: row.id, subject: row.subject, type: row.type, difficulty: row.difficulty,
    title: row.title, answer: row.answer, analysis: row.analysis || '', tags: row.tags || '',
    optionsText: row.options ? JSON.parse(row.options).join('\n') : '',
  })
  dialogVisible.value = true
}

const handleSave = async () => {
  const data = {
    subject: form.subject,
    type: form.type,
    difficulty: form.difficulty,
    title: form.title,
    answer: form.answer,
    analysis: form.analysis,
    tags: form.tags,
  }

  if (['SINGLE', 'MULTI'].includes(form.type) && form.optionsText) {
    data.options = JSON.stringify(form.optionsText.split('\n').filter(Boolean))
  } else {
    data.options = null
  }

  try {
    if (isEdit.value) {
      await updateQuestion(form.id, data)
      ElMessage.success('修改成功')
    } else {
      await addQuestion(data)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    fetchQuestions()
  } catch {}
}

const handleDelete = async (id) => {
  await ElMessageBox.confirm('确定删除该题目吗？', '确认删除', { type: 'warning' })
  try {
    await deleteQuestion(id)
    ElMessage.success('删除成功')
    fetchQuestions()
  } catch {}
}

const showDetailDialog = (row) => {
  currentQuestion.value = row
  detailVisible.value = true
}

// ==================== 工具函数 ====================

const parseOptions = (optionsStr) => {
  try { return JSON.parse(optionsStr) } catch { return [] }
}

const typeName = (t) => ({ SINGLE: '单选', MULTI: '多选', FILL: '填空', SUBJECTIVE: '主观' }[t] || t)
const typeTagColor = (t) => ({ SINGLE: 'primary', MULTI: 'success', FILL: 'warning', SUBJECTIVE: 'info' }[t] || 'info')
const diffName = (d) => ({ EASY: '简单', MEDIUM: '中等', HARD: '困难' }[d] || d)
const diffTagColor = (d) => ({ EASY: 'success', MEDIUM: 'warning', HARD: 'danger' }[d] || 'info')

onMounted(fetchQuestions)
</script>

<style scoped>
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  flex-wrap: wrap;
  gap: 12px;
}
.toolbar-left {
  display: flex;
  gap: 10px;
  align-items: center;
  flex-wrap: wrap;
}
.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.detail-item {
  margin-bottom: 8px;
  color: var(--text-secondary);
  font-size: 14px;
}
.detail-block {
  margin-bottom: 12px;
}
.detail-label {
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 4px;
}
.detail-content {
  color: var(--text-secondary);
  line-height: 1.8;
  white-space: pre-wrap;
}
.font-bold { font-weight: 700; }
</style>
