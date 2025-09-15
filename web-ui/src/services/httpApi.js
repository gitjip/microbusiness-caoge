class HttpApiService {
  constructor() {
    this.baseURL = 'http://localhost:8082/api'  // 修改为连接C++后端
    this.sessionToken = localStorage.getItem('sessionToken') || null
  }

  // 通用请求方法
  async request(endpoint, options = {}) {
    const url = `${this.baseURL}${endpoint}`
    const config = {
      headers: {
        'Content-Type': 'application/json',
        ...options.headers
      },
      ...options
    }

    // 添加会话令牌
    if (this.sessionToken) {
      config.headers['Session-Token'] = this.sessionToken
    }

    try {
      const response = await fetch(url, config)
      const data = await response.json()
      
      // 处理HTTP错误状态
      if (!response.ok) {
        throw new Error(data.message || `HTTP error! status: ${response.status}`)
      }

      return data
    } catch (error) {
      console.error('API请求失败:', error)
      throw error
    }
  }

  // 设置会话令牌
  setSessionToken(token) {
    this.sessionToken = token
    if (token) {
      localStorage.setItem('sessionToken', token)
    } else {
      localStorage.removeItem('sessionToken')
    }
  }

  // 用户认证API
  async login(username, password) {
    const response = await this.request('/login', {
      method: 'POST',
      body: JSON.stringify({ username, password })
    })

    if (response.success && response.sessionToken) {
      this.setSessionToken(response.sessionToken)
      return response
    } else {
      throw new Error(response.message || '登录失败')
    }
  }

  async register(username, password, email) {
    const response = await this.request('/register', {
      method: 'POST',
      body: JSON.stringify({ username, password, email })
    })

    if (!response.success) {
      throw new Error(response.message || '注册失败')
    }
    return response
  }

  async logout() {
    try {
      await this.request('/logout', { method: 'POST' })
    } finally {
      this.setSessionToken(null)
    }
  }

  async getUserInfo() {
    const response = await this.request('/user/info')
    
    if (response.success) {
      return response.data
    } else {
      throw new Error(response.message || '获取用户信息失败')
    }
  }

  // 商品相关API
  async getProducts() {
    const response = await this.request('/products')
    
    if (response.success) {
      return response.data
    } else {
      throw new Error(response.message || '获取商品列表失败')
    }
  }

  async getProductById(id) {
    const response = await this.request(`/products/${id}`)
    
    if (response.success) {
      return response.data
    } else {
      throw new Error(response.message || '获取商品详情失败')
    }
  }

  async getCategories() {
    const response = await this.request('/products/categories')
    
    if (response.success) {
      return response.data
    } else {
      throw new Error(response.message || '获取商品分类失败')
    }
  }

  // 购物车相关API
  async getCart() {
    const response = await this.request('/cart')
    
    if (response.success) {
      return response.data
    } else {
      throw new Error(response.message || '获取购物车失败')
    }
  }

  async addToCart(productId, quantity = 1) {
    const response = await this.request('/cart', {
      method: 'POST',
      body: JSON.stringify({ productId, quantity })
    })

    if (!response.success) {
      throw new Error(response.message || '添加商品到购物车失败')
    }
    return response
  }

  async updateCartItem(cartItemId, quantity) {
    const response = await this.request(`/cart/${cartItemId}`, {
      method: 'PUT',
      body: JSON.stringify({ quantity })
    })

    if (!response.success) {
      throw new Error(response.message || '更新购物车失败')
    }
    return response
  }

  async removeFromCart(cartItemId) {
    const response = await this.request(`/cart/${cartItemId}`, {
      method: 'DELETE'
    })

    if (!response.success) {
      throw new Error(response.message || '删除购物车商品失败')
    }
    return response
  }

  async clearCart() {
    const response = await this.request('/cart', {
      method: 'DELETE'
    })

    if (!response.success) {
      throw new Error(response.message || '清空购物车失败')
    }
    return response
  }

  // 计算优惠折扣
  async calculateDiscount(selectedItems) {
    const response = await this.request('/cart/calculate-discount', {
      method: 'POST',
      body: JSON.stringify({ items: selectedItems })
    })

    if (response.success) {
      return {
        success: true,
        discountAmount: response.data.discountAmount || 0,
        promotionInfo: response.data.promotionInfo,
        originalTotal: response.data.originalTotal,
        finalTotal: response.data.finalTotal
      }
    } else {
      // 如果计算折扣失败，返回默认值
      return {
        success: false,
        discountAmount: 0,
        promotionInfo: null
      }
    }
  }

  // 订单相关API
  async checkout(checkoutData) {
    const response = await this.request('/checkout', {
      method: 'POST',
      body: JSON.stringify(checkoutData)
    })

    if (response.success) {
      return {
        success: true,
        orderId: response.data.orderId,
        message: response.message || '结算成功'
      }
    } else {
      throw new Error(response.message || '结算失败')
    }
  }

  async selectiveCheckout(selectedItems) {
    const response = await this.request('/checkout/selective', {
      method: 'POST',
      body: JSON.stringify({ items: selectedItems })
    })

    if (response.success) {
      return {
        success: true,
        orderId: response.data.orderId,
        order: response.data.order,
        message: response.message || '结算成功'
      }
    } else {
      throw new Error(response.message || '选择性结算失败')
    }
  }

  async getOrders() {
    const response = await this.request('/orders')
    
    if (response.success) {
      return response.data
    } else {
      throw new Error(response.message || '获取订单列表失败')
    }
  }

  async getOrderById(orderId) {
    const response = await this.request(`/orders/${orderId}`)
    
    if (response.success) {
      return response.data
    } else {
      throw new Error(response.message || '获取订单详情失败')
    }
  }

  // 管理员API
  async getAdminStats() {
    const response = await this.request('/admin/stats')
    
    if (response.success) {
      return response.data
    } else {
      throw new Error(response.message || '获取统计信息失败')
    }
  }

  async getAdminUsers() {
    const response = await this.request('/admin/users')
    
    if (response.success) {
      return response.data
    } else {
      throw new Error(response.message || '获取用户列表失败')
    }
  }

  async getAdminProducts() {
    const response = await this.request('/admin/products')
    
    if (response.success) {
      return response.data
    } else {
      throw new Error(response.message || '获取商品列表失败')
    }
  }

  // 促销策略API
  async setGlobalDiscount(discountRate) {
    const response = await this.request('/admin/promotions/global-discount', {
      method: 'POST',
      body: JSON.stringify({ discountRate })
    })

    if (!response.success) {
      throw new Error(response.message || '设置全场折扣失败')
    }
    return response
  }

  async setFullReduction(threshold, reduction) {
    const response = await this.request('/admin/promotions/full-reduction', {
      method: 'POST',
      body: JSON.stringify({ threshold, reduction })
    })

    if (!response.success) {
      throw new Error(response.message || '设置满减策略失败')
    }
    return response
  }

  async setSecondItemDiscount(discountRate) {
    const response = await this.request('/admin/promotions/second-item-discount', {
      method: 'POST',
      body: JSON.stringify({ discountRate })
    })

    if (!response.success) {
      throw new Error(response.message || '设置第二件半价失败')
    }
    return response
  }

  async clearPromotions() {
    const response = await this.request('/admin/promotions', {
      method: 'DELETE'
    })

    if (!response.success) {
      throw new Error(response.message || '清除促销策略失败')
    }
    return response
  }

  async getPromotionInfo() {
    const response = await this.request('/admin/promotions')
    
    if (response.success) {
      return response.data
    } else {
      throw new Error(response.message || '获取促销信息失败')
    }
  }

  // 工具方法
  isAuthenticated() {
    return !!this.sessionToken
  }

  disconnect() {
    this.setSessionToken(null)
  }
}

export default new HttpApiService()