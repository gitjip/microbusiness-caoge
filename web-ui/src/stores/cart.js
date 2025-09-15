import { defineStore } from 'pinia'
import { ref } from 'vue'
import httpApiService from '../services/httpApi'

export const useCartStore = defineStore('cart', () => {
  const cartItems = ref([])
  const loading = ref(false)

  const fetchCart = async () => {
    try {
      loading.value = true
      const cart = await httpApiService.getCart()
      cartItems.value = cart.items || []
      return cart
    } catch (error) {
      console.error('获取购物车失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  const addToCart = async (productId) => {
    try {
      await httpApiService.addToCart(productId)
      await fetchCart() // 重新获取购物车
      return { success: true, message: '商品已添加到购物车' }
    } catch (error) {
      return { success: false, message: error.message || '添加失败' }
    }
  }

  const updateQuantity = async (cartItemId, quantity) => {
    try {
      await httpApiService.updateCartItem(cartItemId, quantity)
      await fetchCart()
      return { success: true, message: '购物车已更新' }
    } catch (error) {
      return { success: false, message: error.message || '更新失败' }
    }
  }

  const removeFromCart = async (cartItemId) => {
    try {
      await httpApiService.removeFromCart(cartItemId)
      await fetchCart()
      return { success: true, message: '商品已从购物车移除' }
    } catch (error) {
      return { success: false, message: error.message || '移除失败' }
    }
  }

  const checkout = async (selectedItems = null) => {
    try {
      let order
      if (selectedItems) {
        // 选择性结算
        order = await httpApiService.selectiveCheckout(selectedItems)
      } else {
        // 全部结算
        order = await httpApiService.checkout()
      }
      await fetchCart() // 结算后重新获取购物车
      return { success: true, order }
    } catch (error) {
      return { success: false, message: error.message || '结算失败' }
    }
  }

  const getCartTotal = () => {
    return cartItems.value.reduce((total, item) => total + (item.price * item.quantity), 0)
  }

  const getCartItemCount = () => {
    return cartItems.value.reduce((total, item) => total + item.quantity, 0)
  }

  return {
    cartItems,
    loading,
    fetchCart,
    addToCart,
    updateQuantity,
    removeFromCart,
    checkout,
    getCartTotal,
    getCartItemCount
  }
})