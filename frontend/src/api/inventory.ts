import api from './axios'

export const updateStock = (productId: string, quantity: number) =>
  api.put(`/inventory/${productId}/stock`, { quantity })

export const getStockLevels = (productIds: string[]) =>
  api.get<Record<string, number>>('/inventory/stock', { params: { productIds: productIds.join(',') } })
