<template>
  <div class="cart-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>购物车</h1>
      <div class="cart-summary">
        <span>共 {{ cartItems.length }} 种商品</span>
      </div>
    </div>

    <!-- 购物车内容 -->
    <div v-loading="loading">
      <!-- 有商品时显示 -->
      <div v-if="cartItems.length > 0">
        <!-- 购物车列表 -->
        <el-card>
          <div class="cart-header">
            <el-checkbox
              v-model="selectAll"
              @change="handleSelectAll"
              :indeterminate="isIndeterminate"
            >
              全选
            </el-checkbox>
            <span>商品信息</span>
            <span>单价</span>
            <span>数量</span>
            <span>小计</span>
            <span>操作</span>
          </div>

          <div class="cart-items">
            <div
              v-for="item in cartItems"
              :key="item.id"
              class="cart-item"
              :class="{ 'out-of-stock': item.stock === 0 }"
            >
              <el-checkbox
                v-model="item.selected"
                @change="updateSelections"
                :disabled="item.stock === 0"
              />
              
              <div class="product-info">
                <img :src="item.imageUrl || '/placeholder.jpg'" :alt="item.name" class="product-image" />
                <div class="product-details">
                  <h4>{{ item.name }}</h4>
                  <p v-if="item.stock === 0" class="out-of-stock-text">商品缺货</p>
                  <p v-else-if="item.stock < item.quantity" class="low-stock-text">
                    库存不足，仅剩 {{ item.stock }} 件
                  </p>
                </div>
              </div>

              <div class="product-price">
                ¥{{ item.price.toFixed(2) }}
              </div>

              <div class="quantity-control">
                <el-input-number
                  v-model="item.quantity"
                  :min="1"
                  :max="item.stock"
                  :disabled="item.stock === 0"
                  @change="updateQuantity(item.id, item.quantity)"
                  size="small"
                />
              </div>

              <div class="subtotal">
                ¥{{ (item.price * item.quantity).toFixed(2) }}
              </div>

              <div class="actions">
                <el-button
                  type="danger"
                  text
                  @click="removeFromCart(item.id)"
                  :icon="Delete"
                />
              </div>
            </div>
          </div>
        </el-card>

        <!-- 促销信息 -->
        <el-card v-if="promotionInfo" style="margin-top: 20px;">
          <div class="promotion-info">
            <el-icon><Discount /></el-icon>
            <span>{{ promotionInfo.strategyDescription }}</span>
            <span class="discount-amount" v-if="discountAmount > 0">
              已优惠: ¥{{ discountAmount.toFixed(2) }}
            </span>
          </div>
        </el-card>

        <!-- 结算区域 -->
        <el-card class="checkout-section">
          <div class="checkout-content">
            <div class="checkout-info">
              <div class="selected-count">
                已选择 {{ selectedItems.length }} 件商品
              </div>
              <div class="total-amount">
                <span>总计: </span>
                <span class="original-total" v-if="discountAmount > 0">
                  ¥{{ originalTotal.toFixed(2) }}
                </span>
                <span class="final-total">¥{{ finalTotal.toFixed(2) }}</span>
              </div>
            </div>
            <div class="checkout-actions">
              <el-button @click="clearSelectedItems" :disabled="selectedItems.length === 0">
                删除选中
              </el-button>
              <el-button
                type="primary"
                @click="proceedToCheckout"
                :disabled="selectedItems.length === 0 || hasOutOfStockSelected"
                size="large"
              >
                结算 ({{ selectedItems.length }})
              </el-button>
            </div>
          </div>
        </el-card>
      </div>

      <!-- 空购物车 -->
      <div v-else class="empty-cart">
        <el-empty description="购物车空空如也">
          <el-button type="primary" @click="$router.push('/products')">
            去逛逛
          </el-button>
        </el-empty>
      </div>
    </div>

    <!-- 结算确认对话框 -->
    <el-dialog
      v-model="checkoutDialogVisible"
      title="确认结算"
      width="500px"
    >
      <div class="checkout-dialog">
        <h4>结算商品清单：</h4>
        <div class="checkout-items">
          <div v-for="item in selectedItems" :key="item.id" class="checkout-item">
            <span>{{ item.name }}</span>
            <span>x{{ item.quantity }}</span>
            <span>¥{{ (item.price * item.quantity).toFixed(2) }}</span>
          </div>
        </div>
        <div class="checkout-total">
          <div v-if="discountAmount > 0">
            <span>原价: ¥{{ originalTotal.toFixed(2) }}</span>
            <span>优惠: -¥{{ discountAmount.toFixed(2) }}</span>
          </div>
          <div class="final-amount">
            <strong>实付金额: ¥{{ finalTotal.toFixed(2) }}</strong>
          </div>
        </div>
      </div>
      
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="checkoutDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmCheckout" :loading="checkoutLoading">
            确认支付
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete, Discount } from '@element-plus/icons-vue'
import { useCartStore } from '../stores/cart'
import { useUserStore } from '../stores/user'
import httpApiService from '../services/httpApi'

const router = useRouter()
const cartStore = useCartStore()
const userStore = useUserStore()

const loading = ref(false)
const checkoutDialogVisible = ref(false)
const checkoutLoading = ref(false)
const promotionInfo = ref(null)
const discountAmount = ref(0)

const cartItems = computed(() => cartStore.items)
const selectedItems = computed(() => cartItems.value.filter(item => item.selected))

const selectAll = computed({
  get() {
    return cartItems.value.length > 0 && cartItems.value.every(item => item.selected || item.stock === 0)
  },
  set(value) {
    cartItems.value.forEach(item => {
      if (item.stock > 0) {
        item.selected = value
      }
    })
  }
})

const isIndeterminate = computed(() => {
  const selectedCount = selectedItems.value.length
  return selectedCount > 0 && selectedCount < cartItems.value.filter(item => item.stock > 0).length
})

const hasOutOfStockSelected = computed(() => {
  return selectedItems.value.some(item => item.stock === 0 || item.stock < item.quantity)
})

const originalTotal = computed(() => {
  return selectedItems.value.reduce((total, item) => total + (item.price * item.quantity), 0)
})

const finalTotal = computed(() => {
  return Math.max(0, originalTotal.value - discountAmount.value)
})

const loadData = async () => {
  try {
    loading.value = true
    await cartStore.fetchCart()
    
    // 获取促销信息并计算折扣
    if (selectedItems.value.length > 0) {
      await calculateDiscount()
    }
  } catch (error) {
    console.error('加载购物车失败:', error)
    ElMessage.error('加载购物车失败: ' + error.message)
  } finally {
    loading.value = false
  }
}

const calculateDiscount = async () => {
  try {
    if (selectedItems.value.length === 0) {
      discountAmount.value = 0
      promotionInfo.value = null
      return
    }

    const selectedData = selectedItems.value.map(item => ({
      productId: item.productId || item.id,
      quantity: item.quantity,
      price: item.price
    }))

    const response = await httpApiService.calculateDiscount(selectedData)
    if (response.success) {
      discountAmount.value = response.discountAmount || 0
      promotionInfo.value = response.promotionInfo
    } else {
      discountAmount.value = 0
      promotionInfo.value = null
    }
  } catch (error) {
    console.log('计算优惠失败:', error)
    discountAmount.value = 0
    promotionInfo.value = null
  }
}

const handleSelectAll = (value) => {
  selectAll.value = value
  updateSelections()
}

const updateSelections = () => {
  // 当选择变化时重新计算折扣
  calculateDiscount()
}

const updateQuantity = async (itemId, quantity) => {
  const result = await cartStore.updateQuantity(itemId, quantity)
  if (!result.success) {
    ElMessage.error(result.message)
    // 恢复原数量
    await cartStore.fetchCart()
  } else {
    // 重新计算折扣
    await calculateDiscount()
  }
}

const removeFromCart = async (itemId) => {
  try {
    await ElMessageBox.confirm('确定要删除这个商品吗？', '确认删除')
    const result = await cartStore.removeFromCart(itemId)
    if (result.success) {
      ElMessage.success('商品已删除')
      await calculateDiscount()
    } else {
      ElMessage.error(result.message)
    }
  } catch (error) {
    // 用户取消删除
  }
}

const clearSelectedItems = async () => {
  if (selectedItems.value.length === 0) return
  
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedItems.value.length} 个商品吗？`, '确认删除')
    const selectedIds = selectedItems.value.map(item => item.id)
    
    for (const id of selectedIds) {
      await cartStore.removeFromCart(id)
    }
    
    ElMessage.success('已删除选中商品')
    await calculateDiscount()
  } catch (error) {
    // 用户取消删除
  }
}

const proceedToCheckout = async () => {
  if (hasOutOfStockSelected.value) {
    ElMessage.warning('选中商品中有缺货或库存不足的商品，请重新选择')
    return
  }
  
  if (selectedItems.value.length === 0) {
    ElMessage.warning('请选择要结算的商品')
    return
  }

  // 再次确认库存
  try {
    loading.value = true
    await cartStore.fetchCart()
    
    // 检查是否还有库存问题
    const invalidItems = selectedItems.value.filter(item => 
      item.stock === 0 || item.stock < item.quantity
    )
    
    if (invalidItems.length > 0) {
      ElMessage.warning('部分商品库存发生变化，请重新确认')
      return
    }

    // 重新计算折扣
    await calculateDiscount()
    checkoutDialogVisible.value = true
  } catch (error) {
    ElMessage.error('检查库存失败: ' + error.message)
  } finally {
    loading.value = false
  }
}

const confirmCheckout = async () => {
  try {
    checkoutLoading.value = true
    
    const checkoutData = {
      items: selectedItems.value.map(item => ({
        productId: item.productId || item.id,
        quantity: item.quantity,
        price: item.price
      })),
      originalTotal: originalTotal.value,
      discountAmount: discountAmount.value,
      finalTotal: finalTotal.value,
      promotionInfo: promotionInfo.value
    }

    const result = await httpApiService.checkout(checkoutData)
    
    if (result.success) {
      ElMessage.success('结算成功！')
      checkoutDialogVisible.value = false
      
      // 清空购物车中已结算的商品
      const checkedOutIds = selectedItems.value.map(item => item.id)
      for (const id of checkedOutIds) {
        await cartStore.removeFromCart(id)
      }
      
      // 可以跳转到订单页面或显示订单详情
      ElMessageBox.alert(`订单号: ${result.orderId}`, '结算成功', {
        confirmButtonText: '查看订单',
        callback: () => {
          // router.push(`/orders/${result.orderId}`)
          router.push('/home')
        }
      })
    } else {
      ElMessage.error(result.message || '结算失败')
    }
  } catch (error) {
    console.error('结算失败:', error)
    ElMessage.error('结算失败: ' + error.message)
  } finally {
    checkoutLoading.value = false
  }
}

// 监听选中项变化，自动计算折扣
watch(selectedItems, () => {
  calculateDiscount()
}, { deep: true })

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.cart-page {
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.cart-summary {
  color: #666;
}

.cart-header {
  display: grid;
  grid-template-columns: 50px 2fr 1fr 1fr 1fr 100px;
  gap: 20px;
  align-items: center;
  padding: 15px 20px;
  border-bottom: 1px solid #eee;
  font-weight: bold;
}

.cart-items {
  min-height: 200px;
}

.cart-item {
  display: grid;
  grid-template-columns: 50px 2fr 1fr 1fr 1fr 100px;
  gap: 20px;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #f5f5f5;
  transition: background-color 0.3s;
}

.cart-item:hover {
  background-color: #fafafa;
}

.cart-item.out-of-stock {
  opacity: 0.6;
  background-color: #fef0f0;
}

.product-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.product-image {
  width: 80px;
  height: 80px;
  object-fit: cover;
  border-radius: 4px;
}

.product-details h4 {
  margin: 0 0 5px 0;
  font-size: 16px;
  color: #333;
}

.out-of-stock-text {
  color: #e74c3c;
  font-size: 12px;
  margin: 0;
}

.low-stock-text {
  color: #f39c12;
  font-size: 12px;
  margin: 0;
}

.product-price {
  font-size: 16px;
  color: #333;
}

.subtotal {
  font-size: 16px;
  font-weight: bold;
  color: #e74c3c;
}

.promotion-info {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #e74c3c;
}

.discount-amount {
  margin-left: auto;
  font-weight: bold;
}

.checkout-section {
  position: sticky;
  bottom: 0;
  margin-top: 20px;
  background: #fff;
  box-shadow: 0 -2px 8px rgba(0,0,0,0.1);
}

.checkout-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.checkout-info {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.total-amount {
  display: flex;
  align-items: center;
  gap: 10px;
}

.original-total {
  text-decoration: line-through;
  color: #999;
  font-size: 14px;
}

.final-total {
  font-size: 20px;
  font-weight: bold;
  color: #e74c3c;
}

.checkout-actions {
  display: flex;
  gap: 15px;
  align-items: center;
}

.empty-cart {
  text-align: center;
  padding: 100px 20px;
}

.checkout-dialog {
  max-height: 400px;
  overflow-y: auto;
}

.checkout-items {
  margin: 15px 0;
  max-height: 200px;
  overflow-y: auto;
}

.checkout-item {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px solid #f0f0f0;
}

.checkout-total {
  margin-top: 15px;
  padding-top: 15px;
  border-top: 2px solid #eee;
}

.final-amount {
  font-size: 18px;
  color: #e74c3c;
  margin-top: 10px;
}

@media (max-width: 768px) {
  .cart-header,
  .cart-item {
    grid-template-columns: 40px 1fr;
    gap: 10px;
  }
  
  .cart-header span:not(:first-child):not(:nth-child(2)),
  .cart-item > *:not(:first-child):not(:nth-child(2)) {
    display: none;
  }
  
  .product-info {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .checkout-content {
    flex-direction: column;
    gap: 15px;
  }
}
</style>