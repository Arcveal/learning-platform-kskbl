<template>
  <div class="page-container">
    <div class="profile">
    <!-- 用户信息卡片 -->
    <el-card class="profile-card">
      <div class="profile-header">
        <el-avatar :size="80" :src="user.avatar">
          <el-icon :size="40"><User /></el-icon>
        </el-avatar>
        <div class="profile-info">
          <h2>{{ user.nickname || user.username }}</h2>
          <p class="text-secondary">@{{ user.username }}</p>
          <p class="text-muted" style="font-size: 12px">
            注册时间：{{ formatDate(user.createdAt) }}
            <span v-if="user.email" style="margin-left: 16px">邮箱：{{ user.email }}</span>
            <span v-if="user.phone" style="margin-left: 16px">手机：{{ user.phone }}</span>
          </p>
        </div>
        <el-button type="primary" plain @click="showEditProfileDialog">编辑资料</el-button>
      </div>
    </el-card>

    <!-- 数据统计 -->
    <el-row :gutter="16" class="mt-16">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon" style="background: rgba(22,93,255,0.15)">
            <el-icon :size="24" color="#165DFF"><Document /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-num">{{ stats.examCount }}</span>
            <span class="stat-text">我的试卷</span>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon" style="background: rgba(245,63,63,0.15)">
            <el-icon :size="24" color="#f53f3f"><Warning /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-num">{{ stats.wrongCount }}</span>
            <span class="stat-text">错题数量</span>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon" style="background: rgba(0,180,42,0.15)">
            <el-icon :size="24" color="#00b42a"><Goods /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-num">{{ stats.productCount }}</span>
            <span class="stat-text">发布商品</span>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon" style="background: rgba(255,125,0,0.15)">
            <el-icon :size="24" color="#ff7d00"><Tickets /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-num">{{ stats.orderCount }}</span>
            <span class="stat-text">交易订单</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 标签页：我的发布 / 我的订单 -->
    <el-tabs v-model="activeTab" class="mt-16" type="border-card">
      <!-- 我的发布 -->
      <el-tab-pane label="我的发布" name="products">
        <el-table :data="myProducts" v-loading="prodLoading">
          <el-table-column prop="title" label="商品" min-width="200" show-overflow-tooltip />
          <el-table-column label="分类" width="80" align="center">
            <template #default="{ row }">
              <el-tag size="small">{{ catName(row.category) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="price" label="价格" width="100" align="center">
            <template #default="{ row }">¥{{ row.price }}</template>
          </el-table-column>
          <el-table-column label="状态" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="statusType(row.status)" size="small">{{ statusName(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="viewCount" label="浏览" width="70" align="center" />
          <el-table-column label="操作" width="180" align="center">
            <template #default="{ row }">
              <el-button size="small" link @click="handleEditProduct(row)">编辑</el-button>
              <el-button v-if="row.status === 'ON_SALE'" size="small" type="warning" link @click="handleOffShelf(row.id)">下架</el-button>
              <el-button v-if="row.status === 'OFF_SHELF'" size="small" type="success" link @click="handleOnShelf(row.id)">上架</el-button>
              <el-button size="small" type="danger" link @click="handleDeleteProduct(row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-if="!prodLoading && myProducts.length === 0" description="还没有发布商品" />
      </el-tab-pane>

      <!-- 我买的 -->
      <el-tab-pane label="我买的" name="buyOrders">
        <el-table :data="buyOrders" v-loading="buyLoading">
          <el-table-column prop="orderNo" label="订单编号" width="280" />
          <el-table-column prop="productTitle" label="商品" min-width="150" show-overflow-tooltip />
          <el-table-column prop="price" label="金额" width="100" align="center">
            <template #default="{ row }">¥{{ row.price }}</template>
          </el-table-column>
          <el-table-column label="状态" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="orderStatusType(row.status)" size="small">{{ orderStatusName(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="sellerName" label="卖家" width="100" align="center" />
          <el-table-column label="操作" width="180" align="center">
            <template #default="{ row }">
              <el-button v-if="row.status === 'PENDING'" size="small" type="primary" link @click="handlePay(row.id)">付款</el-button>
              <el-button v-if="row.status === 'SHIPPED'" size="small" type="success" link @click="handleComplete(row.id)">确认收货</el-button>
              <el-button v-if="row.status === 'PENDING'" size="small" type="danger" link @click="handleCancel(row.id)">取消</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <!-- 我卖的 -->
      <el-tab-pane label="我卖的" name="sellOrders">
        <el-table :data="sellOrders" v-loading="sellLoading">
          <el-table-column prop="orderNo" label="订单编号" width="280" />
          <el-table-column prop="productTitle" label="商品" min-width="150" show-overflow-tooltip />
          <el-table-column prop="price" label="金额" width="100" align="center">
            <template #default="{ row }">¥{{ row.price }}</template>
          </el-table-column>
          <el-table-column label="状态" width="100" align="center">
            <template #default="{ row }">
              <el-tag :type="orderStatusType(row.status)" size="small">{{ orderStatusName(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="buyerName" label="买家" width="100" align="center" />
          <el-table-column label="操作" width="100" align="center">
            <template #default="{ row }">
              <el-button v-if="row.status === 'PAID'" size="small" type="primary" link @click="handleShip(row.id)">发货</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <!-- 编辑资料弹窗 -->
    <el-dialog v-model="editDialogVisible" title="编辑个人资料" width="450px">
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="昵称">
          <el-input v-model="editForm.nickname" placeholder="给自己起个昵称" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="editForm.phone" placeholder="请输入手机号（选填）" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="editForm.email" placeholder="请输入邮箱（选填）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveProfile">保存</el-button>
      </template>
    </el-dialog>
  </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { User, Document, Warning, Goods, Tickets } from '@element-plus/icons-vue'
import { getProfile, updateProfile } from '@/api/auth'
import { getMyProducts, deleteProduct, offShelf, onShelf } from '@/api/product'
import { getBuyOrders, getSellOrders, payOrder, shipOrder, completeOrder, cancelOrder } from '@/api/order'
import { getWrongQuestions } from '@/api/exam'
import { getExamPapers } from '@/api/exam'
import { ElMessage, ElMessageBox } from 'element-plus'

const user = reactive({ username: '', nickname: '', avatar: '', email: '', phone: '', createdAt: '' })
const activeTab = ref('products')
const stats = reactive({ examCount: 0, wrongCount: 0, productCount: 0, orderCount: 0 })

// 加载用户信息
onMounted(async () => {
  try {
    const res = await getProfile()
    Object.assign(user, res.data)
  } catch {}
  loadData()
})

watch(activeTab, (tab) => {
  if (tab === 'products') fetchMyProducts()
  if (tab === 'buyOrders') fetchBuyOrders()
  if (tab === 'sellOrders') fetchSellOrders()
})

const loadData = async () => {
  try {
    const [wRes, eRes, pRes, bRes] = await Promise.all([
      getWrongQuestions({ page: 0, size: 1 }),
      getExamPapers({ page: 0, size: 1 }),
      getMyProducts({ page: 0, size: 1 }),
      getBuyOrders({ page: 0, size: 1 }),
    ])
    stats.wrongCount = wRes.data?.total || 0
    stats.examCount = eRes.data?.total || 0
    stats.productCount = pRes.data?.total || 0
    stats.orderCount = bRes.data?.total || 0
  } catch {}
  fetchMyProducts()
}

// 编辑资料
const editDialogVisible = ref(false)
const editForm = reactive({ nickname: '', phone: '', email: '' })

const showEditProfileDialog = () => {
  editForm.nickname = user.nickname || ''
  editForm.phone = user.phone || ''
  editForm.email = user.email || ''
  editDialogVisible.value = true
}

const handleSaveProfile = async () => {
  try {
    await updateProfile(editForm)
    ElMessage.success('保存成功')
    editDialogVisible.value = false
    const res = await getProfile()
    Object.assign(user, res.data)
  } catch {}
}

// 我的发布
const prodLoading = ref(false)
const myProducts = ref([])
const fetchMyProducts = async () => {
  prodLoading.value = true
  try {
    const res = await getMyProducts({ page: 0, size: 50 })
    myProducts.value = res.data.records || []
  } finally { prodLoading.value = false }
}

const handleOffShelf = async (id) => { await offShelf(id); ElMessage.success('已下架'); fetchMyProducts(); loadData() }
const handleOnShelf = async (id) => { await onShelf(id); ElMessage.success('已上架'); fetchMyProducts(); loadData() }
const handleDeleteProduct = async (id) => {
  try {
    await ElMessageBox.confirm('确定删除该商品？', '确认', { type: 'warning' })
    await deleteProduct(id)
    ElMessage.success('已删除')
    fetchMyProducts()
    loadData()
  } catch {}
}

// 我的订单
const buyLoading = ref(false), sellLoading = ref(false)
const buyOrders = ref([]), sellOrders = ref([])

const fetchBuyOrders = async () => {
  buyLoading.value = true
  try { const res = await getBuyOrders({ page: 0, size: 50 }); buyOrders.value = res.data.records || [] }
  finally { buyLoading.value = false }
}
const fetchSellOrders = async () => {
  sellLoading.value = true
  try { const res = await getSellOrders({ page: 0, size: 50 }); sellOrders.value = res.data.records || [] }
  finally { sellLoading.value = false }
}

const handlePay = async (id) => { await payOrder(id); ElMessage.success('付款成功'); fetchBuyOrders() }
const handleShip = async (id) => { await shipOrder(id); ElMessage.success('已发货'); fetchSellOrders() }
const handleComplete = async (id) => { await completeOrder(id); ElMessage.success('已确认收货'); fetchBuyOrders() }
const handleCancel = async (id) => {
  try {
    await ElMessageBox.confirm('确定取消订单？', '确认', { type: 'warning' })
    await cancelOrder(id)
    ElMessage.success('已取消')
    fetchBuyOrders()
  } catch {}
}

// 工具函数
const formatDate = (d) => d ? new Date(d).toLocaleString('zh-CN') : '-'
const catName = (c) => ({ TEXTBOOK: '教材', NOTES: '笔记', EXERCISE: '习题', OTHER: '其他' }[c] || c)
const statusName = (s) => ({ ON_SALE: '在售', OFF_SHELF: '已下架', SOLD: '已售出' }[s] || s)
const statusType = (s) => ({ ON_SALE: 'success', OFF_SHELF: 'warning', SOLD: 'info' }[s] || 'info')
const orderStatusName = (s) => ({ PENDING: '待付款', PAID: '已付款', SHIPPED: '待收货', COMPLETED: '已完成', CANCELLED: '已取消' }[s] || s)
const orderStatusType = (s) => ({ PENDING: 'warning', PAID: 'primary', SHIPPED: '', COMPLETED: 'success', CANCELLED: 'info' }[s] || 'info')
</script>

<style scoped>
.profile-card { margin-bottom: 0; }
.profile-header { display: flex; align-items: center; gap: 24px; }
.profile-info h2 { font-size: 20px; margin-bottom: 4px; }
.profile-info p { font-size: 13px; }

.stat-card { display: flex; align-items: center; gap: 16px; cursor: pointer; }
.stat-icon { width: 48px; height: 48px; border-radius: 10px; display: flex; align-items: center; justify-content: center; }
.stat-info { display: flex; flex-direction: column; }
.stat-num { font-size: 24px; font-weight: 700; color: var(--text-primary); }
.stat-text { font-size: 12px; color: var(--text-muted); }
</style>
