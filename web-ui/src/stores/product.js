import { defineStore } from 'pinia'
import { ref } from 'vue'
import httpApiService from '../services/httpApi'

export const useProductStore = defineStore('product', () => {
  const products = ref([])
  const categories = ref([])
  const currentCategory = ref('')
  const loading = ref(false)

  const fetchProducts = async (category = '') => {
    try {
      loading.value = true
      let productList
      if (category) {
        // 按分类获取商品 - 需要根据新API调整
        productList = await httpApiService.getProducts()
        productList = productList.filter(product => product.category === category)
        currentCategory.value = category
      } else {
        productList = await httpApiService.getProducts()
        currentCategory.value = ''
      }
      products.value = productList
    } catch (error) {
      console.error('获取商品列表失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  const fetchCategories = async () => {
    try {
      const categoryList = await httpApiService.getCategories()
      categories.value = categoryList
    } catch (error) {
      console.error('获取分类列表失败:', error)
      throw error
    }
  }

  const getProductById = (id) => {
    return products.value.find(product => product.id === id)
  }

  const searchProducts = (keyword) => {
    if (!keyword) return products.value
    return products.value.filter(product => 
      product.name.toLowerCase().includes(keyword.toLowerCase()) ||
      product.description.toLowerCase().includes(keyword.toLowerCase())
    )
  }

  return {
    products,
    categories,
    currentCategory,
    loading,
    fetchProducts,
    fetchCategories,
    getProductById,
    searchProducts
  }
})