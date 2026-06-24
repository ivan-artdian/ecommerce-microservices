import api from './axios'
import type { PageResponse } from './products'

export type OrderStatus =
  | 'PENDING'
  | 'CONFIRMED'
  | 'PAYMENT_FAILED'
  | 'CANCELLED'
  | 'SHIPPED'
  | 'DELIVERED'

export interface OrderItem {
  productId: string
  productName: string
  quantity: number
  unitPrice: number
  subtotal: number
}

export interface Order {
  id: string
  userId: string
  status: OrderStatus
  shippingAddress: string
  items: OrderItem[]
  totalAmount: number
  createdAt: string
  updatedAt: string
}

export interface PlaceOrderRequest {
  shippingAddress: string
}

export const placeOrder = (data: PlaceOrderRequest) =>
  api.post<Order>('/orders', data)

export const getOrder = (orderId: string) =>
  api.get<Order>(`/orders/${orderId}`)

export const listOrders = (page = 0, size = 10) =>
  api.get<PageResponse<Order>>('/orders', { params: { page, size } })

export const listAllOrders = (page = 0, size = 50) =>
  api.get<PageResponse<Order>>('/orders/all', { params: { page, size } })

export const updateOrderStatus = (orderId: string, status: OrderStatus) =>
  api.patch<Order>(`/orders/${orderId}/status`, { status })
