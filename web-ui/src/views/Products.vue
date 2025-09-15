<template>
  <div class="products-page">
    <!-- 页面标题和搜索 -->
    <div class="page-header">
      <div style="display: flex; justify-content: space-between; align-items: center;">
        <h1>商品中心</h1>
        <el-input
          v-model="searchKeyword"
          placeholder="搜索商品..."
          style="width: 300px;"
          :prefix-icon="Search"
          @input="handleSearch"
          clearable
        />
      </div>
    </div>

    <!-- 促销信息 -->
    <div v-if="promotionInfo" class="promotion-banner">
      <el-icon><Discount /></el-icon>
      {{ promotionInfo.strategyDescription }}
    </div>

    <!-- 分类筛选 -->
    <el-card style="margin-bottom: 20px;">
      <div class="category-filter">
        <span style="margin-right: 15px; font-weight: bold;">商品分类：</span>
        <el-button
          :type="currentCategory === '' ? 'primary' : 'default'"
          @click="filterByCategory('')"
        >
          全部
        </el-button>
        <el-button
          v-for="category in categories"
          :key="category"
          :type="currentCategory === category ? 'primary' : 'default'"
          @click="filterByCategory(category)"
        >
          {{ category }}
        </el-button>
      </div>
    </el-card>

    <!-- 商品列表 -->
    <div v-loading="loading">
      <el-row :gutter="20" v-if="displayProducts.length > 0">
        <el-col :span="6" v-for="product in displayProducts" :key="product.id">
          <div class="product-card">
            <div class="product-image">
              <img :src="product.imageUrl || '/placeholder.jpg'" :alt="product.name" />
            </div>
            <div class="product-info">
              <h3 class="product-name">{{ product.name }}</h3>
              <p class="product-description">{{ product.description }}</p>
              <div class="product-details">
                <span class="product-price">¥{{ product.price.toFixed(2) }}</span>
                <span class="product-stock" :class="{ 'out-of-stock': product.stock === 0 }">
                  库存: {{ product.stock }}
                </span>
              </div>
              <div class="product-actions">
                <el-button
                  type="primary"
                  @click="addToCart(product.id)"
                  :disabled="product.stock === 0"
                  style="width: 100%;"
                >
                  {{ product.stock === 0 ? '缺货' : '加入购物车' }}
                </el-button>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>

      <!-- 空状态 -->
      <div v-else class="empty-state">
        <el-empty :description="searchKeyword ? '未找到相关商品' : '暂无商品数据'" />
      </div>
    </div>

    <!-- 分页 -->
    <div v-if="displayProducts.length > 0" style="text-align: center; margin-top: 30px;">
      <el-pagination
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="filteredProducts.length"
        layout="prev, pager, next, jumper"
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, Discount } from '@element-plus/icons-vue'
import { useProductStore } from '../stores/product'
import { useCartStore } from '../stores/cart'
import apiService from '../services/httpApi'

const route = useRoute()
const productStore = useProductStore()
const cartStore = useCartStore()

const loading = ref(false)
const searchKeyword = ref('')
const currentCategory = ref('')
const currentPage = ref(1)
const pageSize = ref(12)
const promotionInfo = ref(null)

const categories = computed(() => productStore.categories)

// 过滤后的商品
const filteredProducts = computed(() => {
  let products = productStore.products
  
  // 分类筛选
  if (currentCategory.value) {
    products = products.filter(p => p.category === currentCategory.value)
  }
  
  // 搜索筛选
  if (searchKeyword.value) {
    products = productStore.searchProducts(searchKeyword.value)
  }
  
  return products
})

// 分页后的商品
const displayProducts = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredProducts.value.slice(start, end)
})

const loadData = async () => {
  try {
    loading.value = true
    
    // 加载商品和分类
    await Promise.all([
      productStore.fetchProducts(),
      productStore.fetchCategories()
    ])

    // 如果URL中有分类参数，设置当前分类
    if (route.query.category) {
      currentCategory.value = route.query.category
    }

    // 获取促销信息
    try {
      promotionInfo.value = await httpApiService.getCurrentPromotionInfo()
    } catch (error) {
      console.log('获取促销信息失败:', error)
    }

  } catch (error) {
    console.error('加载商品数据失败:', error)
    ElMessage.error('加载商品数据失败: ' + error.message)
  } finally {
    loading.value = false
  }
}

const filterByCategory = async (category) => {
  currentCategory.value = category
  currentPage.value = 1
  
  if (category) {
    try {
      loading.value = true
      await productStore.fetchProducts(category)
    } catch (error) {
      console.error('加载分类商品失败:', error)
      ElMessage.error('加载分类商品失败: ' + error.message)
    } finally {
      loading.value = false
    }
  } else {
    try {
      loading.value = true
      await productStore.fetchProducts()
    } catch (error) {
      console.error('加载所有商品失败:', error)
      ElMessage.error('加载所有商品失败: ' + error.message)
    } finally {
      loading.value = false
    }
  }
}

const handleSearch = () => {
  currentPage.value = 1
}

const handlePageChange = (page) => {
  currentPage.value = page
  // 滚动到顶部
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const addToCart = async (productId) => {
  const result = await cartStore.addToCart(productId)
  if (result.success) {
    ElMessage.success(result.message)
  } else {
    ElMessage.error(result.message)
  }
}

// 监听分类和搜索变化，重置页码
watch([currentCategory, searchKeyword], () => {
  currentPage.value = 1
})

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.products-page {
  max-width: 1200px;
  margin: 0 auto;
}

.category-filter {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.product-info {
  padding: 15px;
}

.product-name {
  font-size: 16px;
  font-weight: bold;
  margin: 0 0 8px 0;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-description {
  color: #666;
  font-size: 14px;
  margin: 0 0 12px 0;
  height: 40px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.product-details {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.product-price {
  color: #e74c3c;
  font-size: 18px;
  font-weight: bold;
}

.product-stock {
  color: #27ae60;
  font-size: 14px;
}

.product-stock.out-of-stock {
  color: #e74c3c;
}

.product-actions {
  margin-top: 10px;
}

@media (max-width: 768px) {
  .category-filter {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .el-col {
    margin-bottom: 20px;
  }
}
</style>