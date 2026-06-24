import api from './axios'

export interface CartItem {
  productId: string
  productName: string
  unitPrice: number
  quantity: number
  subtotal: number
}

export interface Cart {
  userId: string
  items: CartItem[]
  totalPrice: number
  itemCount: number
}

export const getCart = () => api.get<Cart>('/cart')

export const addItem = (productId: string, quantity: number) =>
  api.post('/cart/items', { productId, quantity })

export const updateItem = (productId: string, quantity: number) =>
  api.put(`/cart/items/${productId}`, { quantity })

export const removeItem = (productId: string) =>
  api.delete(`/cart/items/${productId}`)

export const clearCart = () => api.delete('/cart')
