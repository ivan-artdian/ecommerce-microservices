import api from './axios'
import type { Product } from './products'

export interface SearchParams {
  q?: string
  category?: string
  minPrice?: number
  maxPrice?: number
  page?: number
  size?: number
}

export const searchProducts = (params: SearchParams) =>
  api.get<Product[]>('/search/products', { params })
