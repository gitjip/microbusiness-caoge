import { defineStore } from 'pinia'
import { ref } from 'vue'
import apiService from '../services/api'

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
        productList = await apiService.getProductsByCategory(category)
        currentCategory.value = category
      } else {
        productList = await apiService.getProducts()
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
      const categoryList = await apiService.getCategories()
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