<template>
  <div class="admin-dashboard">
    <!-- 顶部统计卡片 -->
    <el-row :gutter="20" style="margin-bottom: 30px;">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon user-icon">
              <el-icon><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-number">{{ stats.totalUsers || 0 }}</div>
              <div class="stat-label">总用户数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon product-icon">
              <el-icon><Goods /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-number">{{ stats.totalProducts || 0 }}</div>
              <div class="stat-label">商品总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon order-icon">
              <el-icon><ShoppingCart /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-number">{{ stats.totalOrders || 0 }}</div>
              <div class="stat-label">订单总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon revenue-icon">
              <el-icon><Coin /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-number">¥{{ (stats.totalRevenue || 0).toFixed(2) }}</div>
              <div class="stat-label">总收入</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 主要内容区域 -->
    <el-row :gutter="20">
      <!-- 左侧：用户管理 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>用户管理</span>
              <el-button type="primary" @click="refreshUserData">
                <el-icon><Refresh /></el-icon>
                刷新
              </el-button>
            </div>
          </template>
          
          <div v-loading="userLoading">
            <!-- 用户搜索 -->
            <el-input
              v-model="userSearchKeyword"
              placeholder="搜索用户..."
              :prefix-icon="Search"
              style="margin-bottom: 15px;"
              clearable
            />

            <!-- 用户列表 -->
            <el-table :data="filteredUsers" style="width: 100%" max-height="400">
              <el-table-column prop="id" label="ID" width="60" />
              <el-table-column prop="username" label="用户名" />
              <el-table-column prop="role" label="角色">
                <template #default="scope">
                  <el-tag :type="scope.row.role === 'ADMIN' ? 'warning' : 'success'">
                    {{ scope.row.role === 'ADMIN' ? '管理员' : '普通用户' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="loginCount" label="登录次数" width="100" />
              <el-table-column prop="lastLoginAt" label="最后登录" width="120">
                <template #default="scope">
                  <span v-if="scope.row.lastLoginAt">
                    {{ formatDateTime(scope.row.lastLoginAt) }}
                  </span>
                  <span v-else class="text-gray">未登录</span>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="100">
                <template #default="scope">
                  <el-dropdown @command="(cmd) => handleUserAction(cmd, scope.row)">
                    <el-button type="primary" text>
                      操作<el-icon class="el-icon--right"><ArrowDown /></el-icon>
                    </el-button>
                    <template #dropdown>
                      <el-dropdown-menu>
                        <el-dropdown-item 
                          :command="{ action: 'toggleRole', user: scope.row }"
                          :disabled="scope.row.username === currentUser.username"
                        >
                          {{ scope.row.role === 'ADMIN' ? '设为普通用户' : '设为管理员' }}
                        </el-dropdown-item>
                        <el-dropdown-item 
                          :command="{ action: 'resetPassword', user: scope.row }"
                        >
                          重置密码
                        </el-dropdown-item>
                        <el-dropdown-item 
                          :command="{ action: 'delete', user: scope.row }"
                          :disabled="scope.row.username === currentUser.username"
                        >
                          删除用户
                        </el-dropdown-item>
                      </el-dropdown-menu>
                    </template>
                  </el-dropdown>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：商品管理 -->
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>商品管理</span>
              <div>
                <el-button type="success" @click="showAddProductDialog">
                  <el-icon><Plus /></el-icon>
                  添加商品
                </el-button>
                <el-button type="primary" @click="refreshProductData">
                  <el-icon><Refresh /></el-icon>
                  刷新
                </el-button>
              </div>
            </div>
          </template>
          
          <div v-loading="productLoading">
            <!-- 商品搜索 -->
            <el-input
              v-model="productSearchKeyword"
              placeholder="搜索商品..."
              :prefix-icon="Search"
              style="margin-bottom: 15px;"
              clearable
            />

            <!-- 商品列表 -->
            <el-table :data="filteredProducts" style="width: 100%" max-height="400">
              <el-table-column prop="id" label="ID" width="60" />
              <el-table-column prop="name" label="商品名称" />
              <el-table-column prop="category" label="分类" width="100" />
              <el-table-column prop="price" label="价格" width="80">
                <template #default="scope">
                  ¥{{ scope.row.price.toFixed(2) }}
                </template>
              </el-table-column>
              <el-table-column prop="stock" label="库存" width="80">
                <template #default="scope">
                  <span :class="{ 'text-red': scope.row.stock === 0, 'text-orange': scope.row.stock < 10 }">
                    {{ scope.row.stock }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="120">
                <template #default="scope">
                  <el-button
                    type="primary"
                    text
                    @click="editProduct(scope.row)"
                  >
                    编辑
                  </el-button>
                  <el-button
                    type="danger"
                    text
                    @click="deleteProduct(scope.row)"
                  >
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 系统活动日志 -->
    <el-card style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span>系统活动日志</span>
          <el-button type="primary" @click="refreshActivityLog">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
        </div>
      </template>
      
      <div v-loading="activityLoading">
        <el-table :data="activityLog" style="width: 100%" max-height="300">
          <el-table-column prop="timestamp" label="时间" width="180">
            <template #default="scope">
              {{ formatDateTime(scope.row.timestamp) }}
            </template>
          </el-table-column>
          <el-table-column prop="username" label="用户" width="120" />
          <el-table-column prop="action" label="操作" width="120" />
          <el-table-column prop="details" label="详情" />
          <el-table-column prop="ip" label="IP地址" width="120" />
        </el-table>
      </div>
    </el-card>

    <!-- 添加/编辑商品对话框 -->
    <el-dialog
      v-model="productDialogVisible"
      :title="editingProduct ? '编辑商品' : '添加商品'"
      width="500px"
    >
      <el-form :model="productForm" :rules="productRules" ref="productFormRef" label-width="80px">
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="productForm.name" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="商品描述" prop="description">
          <el-input
            v-model="productForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入商品描述"
          />
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-input v-model="productForm.category" placeholder="请输入商品分类" />
        </el-form-item>
        <el-form-item label="价格" prop="price">
          <el-input-number
            v-model="productForm.price"
            :min="0"
            :precision="2"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input-number
            v-model="productForm.stock"
            :min="0"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="图片URL" prop="imageUrl">
          <el-input v-model="productForm.imageUrl" placeholder="请输入图片URL（可选）" />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="productDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveProduct" :loading="saveLoading">
            {{ editingProduct ? '更新' : '添加' }}
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  User, Goods, ShoppingCart, Coin, Refresh, Search, Plus,
  ArrowDown
} from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'
import apiService from '../services/api'

const userStore = useUserStore()
const currentUser = computed(() => userStore.user)

// 数据状态
const userLoading = ref(false)
const productLoading = ref(false)
const activityLoading = ref(false)
const saveLoading = ref(false)

// 统计数据
const stats = ref({
  totalUsers: 0,
  totalProducts: 0,
  totalOrders: 0,
  totalRevenue: 0
})

// 用户管理
const users = ref([])
const userSearchKeyword = ref('')
const filteredUsers = computed(() => {
  if (!userSearchKeyword.value) return users.value
  return users.value.filter(user =>
    user.username.toLowerCase().includes(userSearchKeyword.value.toLowerCase()) ||
    user.role.toLowerCase().includes(userSearchKeyword.value.toLowerCase())
  )
})

// 商品管理
const products = ref([])
const productSearchKeyword = ref('')
const productDialogVisible = ref(false)
const editingProduct = ref(null)
const productFormRef = ref()

const filteredProducts = computed(() => {
  if (!productSearchKeyword.value) return products.value
  return products.value.filter(product =>
    product.name.toLowerCase().includes(productSearchKeyword.value.toLowerCase()) ||
    product.category.toLowerCase().includes(productSearchKeyword.value.toLowerCase())
  )
})

const productForm = ref({
  name: '',
  description: '',
  category: '',
  price: 0,
  stock: 0,
  imageUrl: ''
})

const productRules = {
  name: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  description: [{ required: true, message: '请输入商品描述', trigger: 'blur' }],
  category: [{ required: true, message: '请输入商品分类', trigger: 'blur' }],
  price: [{ required: true, message: '请输入商品价格', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存数量', trigger: 'blur' }]
}

// 活动日志
const activityLog = ref([])

// 格式化日期时间
const formatDateTime = (timestamp) => {
  if (!timestamp) return ''
  return new Date(timestamp).toLocaleString()
}

// 加载统计数据
const loadStats = async () => {
  try {
    const response = await apiService.getDatabaseStats()
    if (response.success) {
      stats.value = response.data
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

// 加载用户数据
const loadUserData = async () => {
  try {
    userLoading.value = true
    const response = await apiService.getUserManagementInfo()
    if (response.success) {
      users.value = response.data.users || []
    }
  } catch (error) {
    console.error('加载用户数据失败:', error)
    ElMessage.error('加载用户数据失败: ' + error.message)
  } finally {
    userLoading.value = false
  }
}

// 加载商品数据
const loadProductData = async () => {
  try {
    productLoading.value = true
    const response = await apiService.getAllProducts()
    if (response.success) {
      products.value = response.data || []
    }
  } catch (error) {
    console.error('加载商品数据失败:', error)
    ElMessage.error('加载商品数据失败: ' + error.message)
  } finally {
    productLoading.value = false
  }
}

// 加载活动日志
const loadActivityLog = async () => {
  try {
    activityLoading.value = true
    const response = await apiService.getActivityLog()
    if (response.success) {
      activityLog.value = response.data || []
    }
  } catch (error) {
    console.error('加载活动日志失败:', error)
    ElMessage.error('加载活动日志失败: ' + error.message)
  } finally {
    activityLoading.value = false
  }
}

// 用户操作处理
const handleUserAction = async (command) => {
  const { action, user } = command
  
  try {
    switch (action) {
      case 'toggleRole':
        await toggleUserRole(user)
        break
      case 'resetPassword':
        await resetUserPassword(user)
        break
      case 'delete':
        await deleteUser(user)
        break
    }
  } catch (error) {
    console.error('用户操作失败:', error)
    ElMessage.error('操作失败: ' + error.message)
  }
}

const toggleUserRole = async (user) => {
  const newRole = user.role === 'ADMIN' ? 'USER' : 'ADMIN'
  const roleText = newRole === 'ADMIN' ? '管理员' : '普通用户'
  
  try {
    await ElMessageBox.confirm(`确定要将用户 ${user.username} 设为${roleText}吗？`, '确认操作')
    
    const response = await apiService.updateUserRole(user.id, newRole)
    if (response.success) {
      ElMessage.success('角色更新成功')
      await loadUserData()
    } else {
      ElMessage.error(response.message || '角色更新失败')
    }
  } catch (error) {
    // 用户取消操作
  }
}

const resetUserPassword = async (user) => {
  try {
    await ElMessageBox.confirm(`确定要重置用户 ${user.username} 的密码吗？新密码将通过系统消息发送给用户。`, '确认重置密码')
    
    const response = await apiService.resetUserPassword(user.id)
    if (response.success) {
      ElMessageBox.alert(`用户 ${user.username} 的新密码是: ${response.newPassword}`, '密码重置成功')
    } else {
      ElMessage.error(response.message || '密码重置失败')
    }
  } catch (error) {
    // 用户取消操作
  }
}

const deleteUser = async (user) => {
  try {
    await ElMessageBox.confirm(`确定要删除用户 ${user.username} 吗？此操作不可恢复。`, '确认删除用户')
    
    const response = await apiService.deleteUser(user.id)
    if (response.success) {
      ElMessage.success('用户删除成功')
      await loadUserData()
    } else {
      ElMessage.error(response.message || '用户删除失败')
    }
  } catch (error) {
    // 用户取消操作
  }
}

// 商品操作
const showAddProductDialog = () => {
  editingProduct.value = null
  productForm.value = {
    name: '',
    description: '',
    category: '',
    price: 0,
    stock: 0,
    imageUrl: ''
  }
  productDialogVisible.value = true
}

const editProduct = (product) => {
  editingProduct.value = product
  productForm.value = { ...product }
  productDialogVisible.value = true
}

const saveProduct = async () => {
  try {
    await productFormRef.value.validate()
    saveLoading.value = true
    
    let response
    if (editingProduct.value) {
      response = await apiService.updateProduct(editingProduct.value.id, productForm.value)
    } else {
      response = await apiService.addProduct(productForm.value)
    }
    
    if (response.success) {
      ElMessage.success(editingProduct.value ? '商品更新成功' : '商品添加成功')
      productDialogVisible.value = false
      await loadProductData()
      await loadStats()
    } else {
      ElMessage.error(response.message || '操作失败')
    }
  } catch (error) {
    if (error !== false) { // 不是表单验证错误
      console.error('保存商品失败:', error)
      ElMessage.error('操作失败: ' + error.message)
    }
  } finally {
    saveLoading.value = false
  }
}

const deleteProduct = async (product) => {
  try {
    await ElMessageBox.confirm(`确定要删除商品 ${product.name} 吗？此操作不可恢复。`, '确认删除商品')
    
    const response = await apiService.deleteProduct(product.id)
    if (response.success) {
      ElMessage.success('商品删除成功')
      await loadProductData()
      await loadStats()
    } else {
      ElMessage.error(response.message || '商品删除失败')
    }
  } catch (error) {
    // 用户取消操作
  }
}

// 刷新数据
const refreshUserData = () => {
  loadUserData()
  loadStats()
}

const refreshProductData = () => {
  loadProductData()
  loadStats()
}

const refreshActivityLog = () => {
  loadActivityLog()
}

// 初始化加载
onMounted(() => {
  loadStats()
  loadUserData()
  loadProductData()
  loadActivityLog()
})
</script>

<style scoped>
.admin-dashboard {
  max-width: 1400px;
  margin: 0 auto;
}

.stat-card {
  cursor: pointer;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 15px;
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 24px;
}

.user-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.product-icon {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.order-icon {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.revenue-icon {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.stat-info {
  flex: 1;
}

.stat-number {
  font-size: 24px;
  font-weight: bold;
  color: #333;
  margin-bottom: 5px;
}

.stat-label {
  color: #666;
  font-size: 14px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.text-gray {
  color: #999;
}

.text-red {
  color: #e74c3c;
}

.text-orange {
  color: #f39c12;
}

@media (max-width: 768px) {
  .el-col {
    margin-bottom: 20px;
  }
  
  .stat-content {
    gap: 10px;
  }
  
  .stat-icon {
    width: 40px;
    height: 40px;
    font-size: 20px;
  }
  
  .stat-number {
    font-size: 20px;
  }
}
</style>