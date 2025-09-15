<template>
  <div class="home-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>欢迎使用微商系统</h1>
      <p>{{ userStore.isAdmin ? '管理员控制面板' : '发现优质商品，享受购物乐趣' }}</p>
    </div>

    <!-- 促销信息横幅 -->
    <div v-if="promotionInfo && !userStore.isAdmin" class="promotion-banner">
      <el-icon><Discount /></el-icon>
      {{ promotionInfo.strategyDescription }}
    </div>

    <!-- 管理员首页 -->
    <template v-if="userStore.isAdmin">
      <div class="admin-overview">
        <el-row :gutter="20">
          <el-col :span="6">
            <div class="statistics-card">
              <div class="stat-number">{{ stats.totalUsers || 0 }}</div>
              <div class="stat-label">总用户数</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="statistics-card">
              <div class="stat-number">{{ stats.totalProducts || 0 }}</div>
              <div class="stat-label">商品总数</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="statistics-card">
              <div class="stat-number">{{ stats.totalOrders || 0 }}</div>
              <div class="stat-label">订单总数</div>
            </div>
          </el-col>
          <el-col :span="6">
            <div class="statistics-card">
              <div class="stat-number">¥{{ (stats.totalRevenue || 0).toFixed(2) }}</div>
              <div class="stat-label">总收入</div>
            </div>
          </el-col>
        </el-row>

        <el-row :gutter="20" style="margin-top: 20px;">
          <el-col :span="12">
            <el-card>
              <template #header>
                <div style="display: flex; justify-content: space-between; align-items: center;">
                  <span>快速操作</span>
                </div>
              </template>
              <div class="quick-actions">
                <el-button type="primary" @click="$router.push('/admin/promotions')">
                  <el-icon><Discount /></el-icon>
                  促销管理
                </el-button>
                <el-button type="success" @click="$router.push('/admin/users')">
                  <el-icon><User /></el-icon>
                  用户管理
                </el-button>
                <el-button type="info" @click="$router.push('/admin/products')">
                  <el-icon><Goods /></el-icon>
                  商品管理
                </el-button>
                <el-button type="warning" @click="$router.push('/admin')">>
                  <el-icon><DataBoard /></el-icon>
                  数据统计
                </el-button>
              </div>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card>
              <template #header>
                <span>系统状态</span>
              </template>
              <div class="system-status">
                <el-descriptions :column="1" border>
                  <el-descriptions-item label="在线用户">{{ stats.recentLoginUsers || 0 }}</el-descriptions-item>
                  <el-descriptions-item label="本月新用户">{{ stats.newUsersThisMonth || 0 }}</el-descriptions-item>
                  <el-descriptions-item label="今日订单">{{ stats.todayOrders || 0 }}</el-descriptions-item>
                  <el-descriptions-item label="今日收入">¥{{ (stats.todayRevenue || 0).toFixed(2) }}</el-descriptions-item>
                </el-descriptions>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </template>

    <!-- 普通用户首页 -->
    <template v-else>
      <div class="user-overview">
        <!-- 商品分类 -->
        <el-card style="margin-bottom: 20px;">
          <template #header>
            <span>商品分类</span>
          </template>
          <div class="categories">
            <el-button
              v-for="category in categories"
              :key="category"
              @click="goToCategory(category)"
              type="primary"
              plain
              style="margin: 5px;"
            >
              {{ category }}
            </el-button>
          </div>
        </el-card>

        <!-- 热门商品 -->
        <el-card>
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <span>热门商品</span>
              <el-button type="primary" @click="$router.push('/products')">
                查看全部
              </el-button>
            </div>
          </template>
          <div v-loading="loading">
            <el-row :gutter="20" v-if="featuredProducts.length > 0">
              <el-col :span="8" v-for="product in featuredProducts.slice(0, 3)" :key="product.id">
                <div class="product-card">
                  <div class="product-image">
                    <img :src="product.imageUrl || '/placeholder.jpg'" :alt="product.name" />
                  </div>
                  <div style="padding: 15px;">
                    <h3>{{ product.name }}</h3>
                    <p class="product-price">¥{{ product.price.toFixed(2) }}</p>
                    <p class="product-stock">库存: {{ product.stock }}</p>
                    <el-button 
                      type="primary" 
                      @click="addToCart(product.id)"
                      :disabled="product.stock === 0"
                    >
                      加入购物车
                    </el-button>
                  </div>
                </div>
              </el-col>
            </el-row>
            <div v-else class="empty-state">
              <el-empty description="暂无商品数据" />
            </div>
          </div>
        </el-card>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  Discount, 
  User, 
  Goods, 
  DataBoard 
} from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'
import { useProductStore } from '../stores/product'
import { useCartStore } from '../stores/cart'
import httpApiService from '../services/httpApi'

const router = useRouter()
const userStore = useUserStore()
const productStore = useProductStore()
const cartStore = useCartStore()

const loading = ref(false)
const stats = ref({})
const promotionInfo = ref(null)
const featuredProducts = ref([])
const categories = ref([])

const loadData = async () => {
  try {
    loading.value = true

    if (userStore.isAdmin) {
      // 管理员数据
      stats.value = await httpApiService.getAdminStats()
    } else {
      // 普通用户数据
      await productStore.fetchProducts()
      await productStore.fetchCategories()
      
      featuredProducts.value = productStore.products.slice(0, 6)
      categories.value = productStore.categories
    }

    // 获取促销信息
    try {
      promotionInfo.value = await httpApiService.getCurrentPromotionInfo()
    } catch (error) {
      console.log('获取促销信息失败:', error)
    }

  } catch (error) {
    console.error('加载数据失败:', error)
    ElMessage.error('加载数据失败: ' + error.message)
  } finally {
    loading.value = false
  }
}

const addToCart = async (productId) => {
  const result = await cartStore.addToCart(productId)
  if (result.success) {
    ElMessage.success(result.message)
  } else {
    ElMessage.error(result.message)
  }
}

const goToCategory = (category) => {
  router.push({
    path: '/products',
    query: { category }
  })
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.home-page {
  max-width: 1200px;
  margin: 0 auto;
}

.admin-overview .quick-actions {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}

.admin-overview .quick-actions .el-button {
  height: 60px;
  font-size: 16px;
}

.user-overview .categories {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.product-price {
  color: #e74c3c;
  font-size: 18px;
  font-weight: bold;
  margin: 10px 0;
}

.product-stock {
  color: #666;
  margin-bottom: 10px;
}

.stat-number {
  font-size: 2.5em;
  font-weight: bold;
  margin-bottom: 10px;
}

.stat-label {
  font-size: 1.1em;
  opacity: 0.9;
}
</style>