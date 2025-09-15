<template>
  <div class="main-container">
    <!-- 顶部导航栏 -->
    <el-container v-if="userStore.isLoggedIn">
      <el-header class="header">
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <div style="display: flex; align-items: center;">
            <h2 style="margin: 0; color: white;">微商系统</h2>
            <el-badge :value="cartStore.getCartItemCount()" class="cart-badge" v-if="!userStore.isAdmin">
              <el-button 
                type="primary" 
                :icon="ShoppingCart" 
                @click="$router.push('/cart')"
                style="margin-left: 20px;"
              >
                购物车
              </el-button>
            </el-badge>
          </div>
          
          <div style="display: flex; align-items: center; gap: 15px;">
            <span style="color: white;">
              欢迎，{{ userStore.user?.username }} 
              <el-tag v-if="userStore.isAdmin" type="danger" size="small">管理员</el-tag>
            </span>
            <el-button type="info" @click="handleLogout">退出登录</el-button>
          </div>
        </div>
      </el-header>

      <el-container>
        <!-- 侧边栏 -->
        <el-aside width="200px" class="sidebar">
          <el-menu
            :default-active="$route.path"
            router
            mode="vertical"
            :collapse="false"
          >
            <el-menu-item index="/home">
              <el-icon><House /></el-icon>
              <span>首页</span>
            </el-menu-item>
            
            <template v-if="!userStore.isAdmin">
              <el-menu-item index="/products">
                <el-icon><Goods /></el-icon>
                <span>商品中心</span>
              </el-menu-item>
              <el-menu-item index="/cart">
                <el-icon><ShoppingCart /></el-icon>
                <span>购物车</span>
              </el-menu-item>
            </template>

            <template v-if="userStore.isAdmin">
              <el-sub-menu index="/admin">
                <template #title>
                  <el-icon><Setting /></el-icon>
                  <span>管理中心</span>
                </template>
                <el-menu-item index="/admin">>
                  <el-icon><DataBoard /></el-icon>
                  <span>数据统计</span>
                </el-menu-item>
                <el-menu-item index="/admin/promotions">
                  <el-icon><Discount /></el-icon>
                  <span>促销管理</span>
                </el-menu-item>
                <el-menu-item index="/admin/users">
                  <el-icon><User /></el-icon>
                  <span>用户管理</span>
                </el-menu-item>
                <el-menu-item index="/admin/products">
                  <el-icon><Goods /></el-icon>
                  <span>商品管理</span>
                </el-menu-item>
              </el-sub-menu>
            </template>
          </el-menu>
        </el-aside>

        <!-- 主内容区域 -->
        <el-main class="content-area">
          <router-view />
        </el-main>
      </el-container>
    </el-container>

    <!-- 未登录时显示登录/注册页面 -->
    <router-view v-else />
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { 
  House, 
  Goods, 
  ShoppingCart, 
  Setting, 
  DataBoard, 
  Discount, 
  User 
} from '@element-plus/icons-vue'
import { useUserStore } from './stores/user'
import { useCartStore } from './stores/cart'
import apiService from './services/httpApi'

const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const handleLogout = () => {
  userStore.logout()
  apiService.disconnect()
  ElMessage.success('已退出登录')
  router.push('/login')
}

onMounted(async () => {
  // 如果用户已登录，初始化购物车数据
  if (userStore.isLoggedIn && !userStore.isAdmin) {
    try {
      await cartStore.fetchCart()
    } catch (error) {
      console.error('初始化购物车失败:', error)
    }
  }
})
</script>

<style scoped>
.cart-badge {
  margin-left: 20px;
}

.cart-badge :deep(.el-badge__content) {
  background-color: #f56565;
}
</style>