import websocketService from './websocket'

class ApiService {
  constructor() {
    this.isConnected = false
  }

  async init() {
    if (!this.isConnected) {
      try {
        await websocketService.connect()
        this.isConnected = true
        
        // 如果有保存的sessionId，设置到websocket服务中
        const sessionId = localStorage.getItem('sessionId')
        if (sessionId) {
          websocketService.setSessionId(sessionId)
        }
      } catch (error) {
        console.error('连接服务器失败:', error)
        throw new Error('无法连接到服务器')
      }
    }
  }

  async ensureConnected() {
    if (!this.isConnected) {
      await this.init()
    }
  }

  // 用户认证
  async login(username, password) {
    await this.ensureConnected()
    const response = await websocketService.send('1009', `${username},${password}`)
    
    if (response.success) {
      const sessionId = response.data
      websocketService.setSessionId(sessionId)
      return { sessionId }
    } else {
      throw new Error(response.message)
    }
  }

  async register(username, password, email) {
    await this.ensureConnected()
    const response = await websocketService.send('1010', `${username},${password},${email}`)
    
    if (!response.success) {
      throw new Error(response.message)
    }
    return response.data
  }

  async getCurrentUserInfo() {
    await this.ensureConnected()
    const response = await websocketService.send('1020')
    
    if (response.success) {
      return response.data
    } else {
      throw new Error(response.message)
    }
  }

  // 商品相关
  async getProducts() {
    await this.ensureConnected()
    const response = await websocketService.send('1001')
    
    if (response.success) {
      return response.data
    } else {
      throw new Error(response.message)
    }
  }

  async getCategories() {
    await this.ensureConnected()
    const response = await websocketService.send('1007')
    
    if (response.success) {
      return response.data
    } else {
      throw new Error(response.message)
    }
  }

  async getProductsByCategory(category) {
    await this.ensureConnected()
    const response = await websocketService.send('1008', category)
    
    if (response.success) {
      return response.data
    } else {
      throw new Error(response.message)
    }
  }

  // 购物车相关
  async addToCart(productId) {
    await this.ensureConnected()
    const response = await websocketService.send('1002', productId.toString())
    
    if (!response.success) {
      throw new Error(response.message)
    }
    return response.data
  }

  async getCart() {
    await this.ensureConnected()
    const response = await websocketService.send('1003')
    
    if (response.success) {
      return response.data
    } else {
      throw new Error(response.message)
    }
  }

  async updateCartItem(productId, quantity) {
    await this.ensureConnected()
    const response = await websocketService.send('1004', `${productId},${quantity}`)
    
    if (!response.success) {
      throw new Error(response.message)
    }
    return response.data
  }

  async removeFromCart(productId) {
    await this.ensureConnected()
    const response = await websocketService.send('1005', productId.toString())
    
    if (!response.success) {
      throw new Error(response.message)
    }
    return response.data
  }

  // 订单相关
  async checkout() {
    await this.ensureConnected()
    const response = await websocketService.send('1006')
    
    if (response.success) {
      return response.data
    } else {
      throw new Error(response.message)
    }
  }

  async selectiveCheckout(items) {
    await this.ensureConnected()
    // 格式: 商品ID1,数量1;商品ID2,数量2;...
    const itemsStr = items.map(item => `${item.productId},${item.quantity}`).join(';')
    const response = await websocketService.send('1011', itemsStr)
    
    if (response.success) {
      return response.data
    } else {
      throw new Error(response.message)
    }
  }

  // 管理员功能
  async setDiscountStrategy(discountRate) {
    await this.ensureConnected()
    const response = await websocketService.send('1012', discountRate.toString())
    
    if (!response.success) {
      throw new Error(response.message)
    }
    return response.data
  }

  async setFullReductionStrategy(threshold, reduction) {
    await this.ensureConnected()
    const response = await websocketService.send('1013', `${threshold},${reduction}`)
    
    if (!response.success) {
      throw new Error(response.message)
    }
    return response.data
  }

  async setSecondItemDiscountStrategy(discountRate) {
    await this.ensureConnected()
    const response = await websocketService.send('1014', discountRate.toString())
    
    if (!response.success) {
      throw new Error(response.message)
    }
    return response.data
  }

  async clearPromotion() {
    await this.ensureConnected()
    const response = await websocketService.send('1015')
    
    if (!response.success) {
      throw new Error(response.message)
    }
    return response.data
  }

  async getCurrentPromotionInfo() {
    await this.ensureConnected()
    const response = await websocketService.send('1016')
    
    if (response.success) {
      return response.data
    } else {
      throw new Error(response.message)
    }
  }

  async getDatabaseStats() {
    await this.ensureConnected()
    const response = await websocketService.send('1017')
    
    if (response.success) {
      return response.data
    } else {
      throw new Error(response.message)
    }
  }

  async getRecentUsers(limit = 20) {
    await this.ensureConnected()
    const response = await websocketService.send('1018', limit.toString())
    
    if (response.success) {
      return response.data
    } else {
      throw new Error(response.message)
    }
  }

  async getUserManagementInfo(limit = 20) {
    await this.ensureConnected()
    const response = await websocketService.send('1021', limit.toString())
    
    if (response.success) {
      return response.data
    } else {
      throw new Error(response.message)
    }
  }

  async getPopularProducts(limit = 10) {
    await this.ensureConnected()
    const response = await websocketService.send('1019', limit.toString())
    
    if (response.success) {
      return response.data
    } else {
      throw new Error(response.message)
    }
  }

  // 断开连接
  disconnect() {
    websocketService.disconnect()
    websocketService.clearSessionId()
    this.isConnected = false
  }
}

export default new ApiService()