class WebSocketService {
  constructor() {
    this.socket = null
    this.isConnected = false
    this.messageHandlers = new Map()
    this.sessionId = null
  }

  connect(host = 'localhost', port = 8888) {
    return new Promise((resolve, reject) => {
      try {
        // WebSocket连接到Java服务器
        // 注意：Java服务器需要支持WebSocket或者我们需要一个WebSocket代理
        this.socket = new WebSocket(`ws://${host}:${port}`)
        
        this.socket.onopen = () => {
          console.log('WebSocket连接已建立')
          this.isConnected = true
          resolve()
        }

        this.socket.onmessage = (event) => {
          this.handleMessage(event.data)
        }

        this.socket.onclose = () => {
          console.log('WebSocket连接已关闭')
          this.isConnected = false
        }

        this.socket.onerror = (error) => {
          console.error('WebSocket错误:', error)
          reject(error)
        }
      } catch (error) {
        reject(error)
      }
    })
  }

  disconnect() {
    if (this.socket) {
      this.socket.close()
      this.socket = null
      this.isConnected = false
    }
  }

  send(command, data = '') {
    return new Promise((resolve, reject) => {
      if (!this.isConnected || !this.socket) {
        reject(new Error('WebSocket未连接'))
        return
      }

      // 构建请求消息
      let message = command
      if (this.sessionId) {
        message = `${this.sessionId}:${command}`
      }
      if (data) {
        message += data
      }

      console.log('发送消息:', message)

      // 设置消息处理器
      const messageId = Date.now().toString()
      const timeout = setTimeout(() => {
        this.messageHandlers.delete(messageId)
        reject(new Error('请求超时'))
      }, 10000) // 10秒超时

      this.messageHandlers.set(messageId, (response) => {
        clearTimeout(timeout)
        resolve(response)
      })

      // 发送消息（添加messageId用于响应匹配）
      this.socket.send(`${messageId}:${message}`)
    })
  }

  handleMessage(data) {
    console.log('收到消息:', data)
    
    // 解析消息格式: messageId:responseCode:responseData
    const parts = data.split(':', 3)
    if (parts.length >= 2) {
      const messageId = parts[0]
      const responseCode = parts[1]
      const responseData = parts.length > 2 ? parts[2] : ''

      // 查找对应的消息处理器
      const handler = this.messageHandlers.get(messageId)
      if (handler) {
        this.messageHandlers.delete(messageId)
        
        // 解析响应
        const response = this.parseResponse(responseCode, responseData)
        handler(response)
      }
    }
  }

  parseResponse(responseCode, responseData) {
    const code = parseInt(responseCode)
    
    if (code >= 2000 && code < 3000) {
      // 成功响应
      try {
        // 尝试解析JSON数据
        if (responseData.startsWith('[') || responseData.startsWith('{')) {
          return {
            success: true,
            data: JSON.parse(responseData),
            code: code
          }
        } else {
          return {
            success: true,
            data: responseData,
            code: code
          }
        }
      } catch (error) {
        return {
          success: true,
          data: responseData,
          code: code
        }
      }
    } else {
      // 错误响应
      return {
        success: false,
        message: responseData || '请求失败',
        code: code
      }
    }
  }

  setSessionId(sessionId) {
    this.sessionId = sessionId
  }

  clearSessionId() {
    this.sessionId = null
  }
}

export default new WebSocketService()