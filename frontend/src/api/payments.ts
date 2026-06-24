import api from './axios'

export type PaymentStatus = 'PENDING' | 'COMPLETED' | 'FAILED'

export interface Payment {
  id: string
  orderId: string
  userId: string
  amount: number
  status: PaymentStatus
  paymentMethod: string
  idempotencyKey: string
  createdAt: string
}

export const getPaymentByOrder = (orderId: string) =>
  api.get<Payment>(`/payments/order/${orderId}`)

export const processPayment = (
  idempotencyKey: string,
  orderId: string,
  amount: number,
) =>
  api.post<Payment>(
    '/payments',
    { orderId, amount },
    { headers: { 'X-Idempotency-Key': idempotencyKey } },
  )
