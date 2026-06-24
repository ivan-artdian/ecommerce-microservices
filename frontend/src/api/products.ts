import api from './axios'

export interface Product {
  id: string
  name: string
  description: string
  price: number
  stockQuantity: number
  category: string
  imageUrl?: string
  active: boolean
}

export interface PageResponse<T> {
  content: T[]
  totalElements: number
  totalPages: number
  number: number
  size: number
}

export const listProducts = (page = 0, size = 12) =>
  api.get<PageResponse<Product>>('/products', { params: { page, size } })

export const getProduct = (id: string) =>
  api.get<Product>(`/products/${id}`)

export const createProduct = (data: Omit<Product, 'id' | 'active'>) =>
  api.post<Product>('/products', data)

export const updateProduct = (id: string, data: Partial<Omit<Product, 'id'>>) =>
  api.put<Product>(`/products/${id}`, data)

export const deleteProduct = (id: string) =>
  api.delete(`/products/${id}`)
