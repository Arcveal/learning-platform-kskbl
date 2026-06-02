<template>
  <div class="page-container">
    <div class="trading">
    <!-- 搜索和发布 -->
    <div class="trading-header">
      <div class="header-left">
        <el-input
          v-model="keyword"
          placeholder="搜索学习资料..."
          :prefix-icon="Search"
          clearable
          style="width: 320px"
          @keyup.enter="fetchProducts"
        />
        <el-select v-model="filterCategory" placeholder="全部分类" clearable style="width: 140px" @change="fetchProducts">
          <el-option label="教材" value="TEXTBOOK" />
          <el-option label="笔记" value="NOTES" />
          <el-option label="习题" value="EXERCISE" />
          <el-option label="其他" value="OTHER" />
        </el-select>
        <el-input-number v-model="minPrice" placeholder="最低价" :min="0" style="width: 120px" @change="fetchProducts" />
        <span class="text-muted">-</span>
        <el-input-number v-model="maxPrice" placeholder="最高价" :min="0" style="width: 120px" @change="fetchProducts" />
        <el-button type="primary" @click="fetchProducts">搜索</el-button>
      </div>
      <el-button type="primary" @click="showPublishDialog">
        <el-icon><Plus /></el-icon> 发布商品
      </el-button>
    </div>

    <!-- 商品卡片列表 -->
    <el-row :gutter="16" v-loading="loading">
      <el-col :span="6" v-for="product in products" :key="product.id">
        <el-card class="product-card card-hover" shadow="hover" @click="$router.push(`/trading/${product.id}`)">
          <div class="product-image">
            <img :src="getFirstImage(product.images)" alt="商品图片" />
          </div>
          <div class="product-info">
            <div class="product-title">{{ product.title }}</div>
            <div class="flex-between mt-8">
              <span class="product-price">¥{{ product.price }}</span>
              <el-tag size="small" type="info">{{ categoryName(product.category) }}</el-tag>
            </div>
            <div class="flex-between mt-8">
              <span class="text-muted" style="font-size: 12px">{{ product.sellerName }}</span>
              <span class="text-muted" style="font-size: 12px">{{ product.viewCount }} 次浏览</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-empty v-if="!loading && products.length === 0" description="暂无商品" />

    <div class="pagination-wrap mt-16">
      <el-pagination
        v-model:current-page="page"
        :total="total"
        :page-size="12"
        layout="prev, pager, next"
        @current-change="fetchProducts"
      />
    </div>

    <!-- 发布商品对话框 -->
    <el-dialog v-model="pubDialogVisible" title="发布商品" width="600px" destroy-on-close>
      <el-form :model="pubForm" label-width="80px">
        <el-form-item label="商品标题" required>
          <el-input v-model="pubForm.title" placeholder="请输入商品标题" maxlength="200" show-word-limit />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="分类" required>
              <el-select v-model="pubForm.category" style="width: 100%">
                <el-option label="教材" value="TEXTBOOK" />
                <el-option label="笔记" value="NOTES" />
                <el-option label="习题" value="EXERCISE" />
                <el-option label="其他" value="OTHER" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="售价" required>
              <el-input-number v-model="pubForm.price" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="原价">
              <el-input-number v-model="pubForm.originalPrice" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系方式">
              <el-input v-model="pubForm.contact" placeholder="QQ/微信/手机" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="商品描述">
          <el-input v-model="pubForm.description" type="textarea" :rows="4" placeholder="描述商品状况、使用程度等" />
        </el-form-item>
        <el-form-item label="图片URL">
          <el-input v-model="pubForm.imageUrl1" placeholder="图片URL 1（可选）" style="margin-bottom: 8px" />
          <el-input v-model="pubForm.imageUrl2" placeholder="图片URL 2（可选）" style="margin-bottom: 8px" />
          <el-input v-model="pubForm.imageUrl3" placeholder="图片URL 3（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pubDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="pubLoading" @click="handlePublish">发布</el-button>
      </template>
    </el-dialog>
  </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Search, Plus } from '@element-plus/icons-vue'
import { getProducts, publishProduct } from '@/api/product'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const products = ref([])
const keyword = ref('')
const filterCategory = ref('')
const minPrice = ref(null)
const maxPrice = ref(null)
const page = ref(1)
const total = ref(0)

onMounted(fetchProducts)

const fetchProducts = async () => {
  loading.value = true
  try {
    const params = { page: page.value - 1, size: 12 }
    if (keyword.value) params.keyword = keyword.value
    if (filterCategory.value) params.category = filterCategory.value
    if (minPrice.value != null) params.minPrice = minPrice.value
    if (maxPrice.value != null) params.maxPrice = maxPrice.value
    const res = await getProducts(params)
    products.value = res.data.records || []
    total.value = res.data.total || 0
  } finally {
    loading.value = false
  }
}

// 发布商品
const pubDialogVisible = ref(false)
const pubLoading = ref(false)
const pubForm = ref({
  title: '', category: 'TEXTBOOK', price: 0, originalPrice: null,
  contact: '', description: '', imageUrl1: '', imageUrl2: '', imageUrl3: '',
})

const showPublishDialog = () => {
  pubForm.value = {
    title: '', category: 'TEXTBOOK', price: 0, originalPrice: null,
    contact: '', description: '', imageUrl1: '', imageUrl2: '', imageUrl3: '',
  }
  pubDialogVisible.value = true
}

const handlePublish = async () => {
  if (!pubForm.value.title.trim()) { ElMessage.warning('请输入商品标题'); return }
  pubLoading.value = true
  try {
    const images = [pubForm.value.imageUrl1, pubForm.value.imageUrl2, pubForm.value.imageUrl3]
      .filter(Boolean)
    await publishProduct({
      title: pubForm.value.title,
      category: pubForm.value.category,
      price: pubForm.value.price,
      originalPrice: pubForm.value.originalPrice,
      contact: pubForm.value.contact,
      description: pubForm.value.description,
      images: images.length > 0 ? JSON.stringify(images) : null,
    })
    ElMessage.success('发布成功')
    pubDialogVisible.value = false
    fetchProducts()
  } catch {} finally {
    pubLoading.value = false
  }
}

const getFirstImage = (images) => {
  if (!images) return ''
  try {
    const arr = JSON.parse(images)
    return arr[0] || ''
  } catch { return images }
}

const categoryName = (c) => ({ TEXTBOOK: '教材', NOTES: '笔记', EXERCISE: '习题', OTHER: '其他' }[c] || c)
</script>

<style scoped>
.trading-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 12px;
}
.header-left {
  display: flex;
  gap: 10px;
  align-items: center;
  flex-wrap: wrap;
}

.product-card {
  margin-bottom: 16px;
  cursor: pointer;
}
.product-image {
  width: 100%;
  height: 160px;
  border-radius: 6px;
  overflow: hidden;
  background: var(--bg-input);
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.product-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.product-title {
  font-size: 14px;
  color: var(--text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.product-price {
  font-size: 18px;
  font-weight: 700;
  color: var(--danger-color);
}

.pagination-wrap {
  display: flex;
  justify-content: center;
}
</style>
