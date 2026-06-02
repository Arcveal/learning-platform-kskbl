<template>
  <div class="page-container">
    <div class="product-detail" v-loading="loading">
    <div class="detail-breadcrumb mb-16">
      <el-breadcrumb separator=">">
        <el-breadcrumb-item :to="{ path: '/trading' }">二手交易</el-breadcrumb-item>
        <el-breadcrumb-item>商品详情</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <el-row :gutter="24" v-if="product">
      <!-- 左侧图片 -->
      <el-col :span="10">
        <div class="image-gallery">
          <img :src="currentImage" alt="" class="main-image" />
          <div class="thumb-list" v-if="imageList.length > 1">
            <div
              v-for="(img, i) in imageList"
              :key="i"
              class="thumb-item"
              :class="{ active: currentImage === img }"
              @click="currentImage = img"
            >
              <img :src="img" alt="" />
            </div>
          </div>
        </div>
      </el-col>

      <!-- 右侧信息 -->
      <el-col :span="14">
        <el-card class="info-card">
          <h2 class="product-name">{{ product.title }}</h2>
          <div class="product-meta flex-between mt-16">
            <div>
              <span class="product-price-lg">¥{{ product.price }}</span>
              <span class="original-price" v-if="product.originalPrice">¥{{ product.originalPrice }}</span>
            </div>
            <el-tag>{{ categoryName(product.category) }}</el-tag>
          </div>

          <div class="meta-list mt-24">
            <div class="meta-item">
              <span class="meta-label">发布者</span>
              <span>{{ product.sellerName }}</span>
            </div>
            <div class="meta-item">
              <span class="meta-label">联系方式</span>
              <span>{{ product.contact || '未填写' }}</span>
            </div>
            <div class="meta-item">
              <span class="meta-label">发布时间</span>
              <span>{{ formatDate(product.createdAt) }}</span>
            </div>
            <div class="meta-item">
              <span class="meta-label">浏览次数</span>
              <span>{{ product.viewCount }}</span>
            </div>
          </div>

          <div class="purchase-area mt-24">
            <el-button type="primary" size="large" @click="handleBuy">
              <el-icon><ShoppingCart /></el-icon> 立即购买
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 商品描述 -->
    <el-card class="desc-card mt-16" v-if="product">
      <template #header><span class="card-title">商品描述</span></template>
      <div class="desc-content">{{ product.description || '卖家暂无描述~' }}</div>
    </el-card>

    <!-- 购买确认弹窗 -->
    <el-dialog v-model="buyDialogVisible" title="确认购买" width="420px">
      <div class="buy-confirm" v-if="product">
        <div class="buy-item">
          <span>商品：</span><b>{{ product.title }}</b>
        </div>
        <div class="buy-item">
          <span>价格：</span><b class="text-danger">¥{{ product.price }}</b>
        </div>
        <div class="buy-item">
          <span>卖家：</span><b>{{ product.sellerName }}</b>
        </div>
        <div class="buy-item">
          <span>联系方式：</span><b>{{ product.contact || '未填写' }}</b>
        </div>
      </div>
      <template #footer>
        <el-button @click="buyDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="buyLoading" @click="confirmBuy">确认下单</el-button>
      </template>
    </el-dialog>

    <!-- 下单成功弹窗 -->
    <el-dialog v-model="resultDialogVisible" title="下单成功" width="400px">
      <div class="text-center" v-if="orderResult">
        <el-icon :size="48" color="#00b42a"><CircleCheck /></el-icon>
        <h3 style="margin: 16px 0">下单成功！</h3>
        <p class="text-secondary">订单号：{{ orderResult.orderNo }}</p>
        <p class="text-secondary">金额：¥{{ orderResult.price }}</p>
        <p class="text-muted" style="font-size: 12px; margin-top: 8px">本平台仅模拟交易流程，不涉及真实支付</p>
      </div>
      <template #footer>
        <el-button @click="resultDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="$router.push('/profile')">查看订单</el-button>
      </template>
    </el-dialog>
  </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ShoppingCart, CircleCheck } from '@element-plus/icons-vue'
import { getProduct } from '@/api/product'
import { createOrder } from '@/api/order'
import { ElMessage } from 'element-plus'

const route = useRoute()
const loading = ref(false)
const product = ref(null)

const currentImage = ref('')

const imageList = computed(() => {
  if (!product.value?.images) return []
  try { return JSON.parse(product.value.images) } catch { return [] }
})

onMounted(async () => {
  loading.value = true
  try {
    const res = await getProduct(route.params.id)
    product.value = res.data
    currentImage.value = imageList.value[0] || ''
  } finally {
    loading.value = false
  }
})

// 购买流程
const buyDialogVisible = ref(false)
const buyLoading = ref(false)
const resultDialogVisible = ref(false)
const orderResult = ref(null)

const handleBuy = () => { buyDialogVisible.value = true }

const confirmBuy = async () => {
  buyLoading.value = true
  try {
    const res = await createOrder(product.value.id)
    orderResult.value = res.data
    buyDialogVisible.value = false
    resultDialogVisible.value = true
  } catch {} finally {
    buyLoading.value = false
  }
}

const categoryName = (c) => ({ TEXTBOOK: '教材', NOTES: '笔记', EXERCISE: '习题', OTHER: '其他' }[c] || c)
const formatDate = (d) => d ? new Date(d).toLocaleString('zh-CN') : '-'
</script>

<style scoped>
.image-gallery {
  background: var(--bg-card);
  border: 1px solid var(--border-color);
  border-radius: 8px;
  padding: 16px;
}
.main-image {
  width: 100%;
  height: 320px;
  object-fit: contain;
  background: var(--bg-input);
  border-radius: 6px;
}
.thumb-list {
  display: flex;
  gap: 8px;
  margin-top: 12px;
}
.thumb-item {
  width: 60px;
  height: 60px;
  border-radius: 4px;
  overflow: hidden;
  cursor: pointer;
  border: 2px solid transparent;
}
.thumb-item.active { border-color: var(--primary-color); }
.thumb-item img { width: 100%; height: 100%; object-fit: cover; }

.product-name { font-size: 20px; color: var(--text-primary); }
.product-price-lg { font-size: 28px; font-weight: 700; color: var(--danger-color); }
.original-price { font-size: 14px; color: var(--text-muted); text-decoration: line-through; margin-left: 12px; }

.meta-list { border-top: 1px solid var(--border-color); padding-top: 16px; }
.meta-item { display: flex; justify-content: space-between; padding: 6px 0; font-size: 14px; color: var(--text-secondary); }
.meta-label { color: var(--text-muted); }

.purchase-area { text-align: center; padding: 16px 0; }

.desc-card { margin-top: 16px; }
.card-title { font-weight: 600; }
.desc-content { color: var(--text-secondary); line-height: 1.8; white-space: pre-wrap; min-height: 80px; }

.buy-item { margin-bottom: 12px; color: var(--text-secondary); }
.text-danger { color: var(--danger-color) !important; }
.text-center { text-align: center; }
</style>
