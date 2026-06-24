import api from './axios'
import type { PageResponse } from './products'

export interface Review {
  id: string
  productId: string
  userId: string
  rating: number
  comment: string
  createdAt: string
}

export interface RatingSummary {
  productId: string
  reviewCount: number
  averageRating: number
}

export const createReview = (productId: string, rating: number, comment: string) =>
  api.post<Review>(`/reviews/products/${productId}`, { rating, comment })

export const listReviews = (productId: string, page = 0, size = 10) =>
  api.get<PageResponse<Review>>(`/reviews/products/${productId}`, {
    params: { page, size },
  })

export const getRatingSummary = (productId: string) =>
  api.get<RatingSummary>(`/reviews/products/${productId}/summary`)
