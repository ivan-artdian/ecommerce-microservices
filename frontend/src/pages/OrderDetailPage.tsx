import { useState, useRef } from 'react'
import { useParams } from 'react-router-dom'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { getOrder, type OrderStatus } from '../api/orders'
import { getPaymentByOrder, processPayment } from '../api/payments'
import { listReviews, getRatingSummary, createReview } from '../api/reviews'

const STATUS_COLORS: Record<OrderStatus, string> = {
  PENDING: 'bg-yellow-100 text-yellow-800',
  CONFIRMED: 'bg-green-100 text-green-800',
  PAYMENT_FAILED: 'bg-red-100 text-red-800',
  CANCELLED: 'bg-gray-100 text-gray-600',
  SHIPPED: 'bg-blue-100 text-blue-800',
  DELIVERED: 'bg-purple-100 text-purple-800',
}

function Stars({ value }: { value: number }) {
  return (
    <span className="text-yellow-500">
      {'★'.repeat(Math.round(value))}{'☆'.repeat(5 - Math.round(value))}
    </span>
  )
}

export default function OrderDetailPage() {
  const { orderId } = useParams<{ orderId: string }>()
  const qc = useQueryClient()
  const idempotencyKey = useRef(crypto.randomUUID())

  const { data: order } = useQuery({
    queryKey: ['order', orderId],
    queryFn: () => getOrder(orderId!).then((r) => r.data),
    refetchInterval: (query) => {
      const status = query.state.data?.status
      return status === 'PENDING' ? 3000 : false
    },
  })

  const { data: payment } = useQuery({
    queryKey: ['payment', orderId],
    queryFn: () => getPaymentByOrder(orderId!).then((r) => r.data),
    enabled: order?.status === 'CONFIRMED' || order?.status === 'PAYMENT_FAILED',
    retry: false,
  })

  const firstProductId = order?.items[0]?.productId

  const { data: reviewsPage } = useQuery({
    queryKey: ['reviews', firstProductId],
    queryFn: () => listReviews(firstProductId!).then((r) => r.data),
    enabled: !!firstProductId,
  })

  const { data: summary } = useQuery({
    queryKey: ['rating-summary', firstProductId],
    queryFn: () => getRatingSummary(firstProductId!).then((r) => r.data),
    enabled: !!firstProductId,
  })

  const [rating, setRating] = useState(5)
  const [comment, setComment] = useState('')
  const [reviewSuccess, setReviewSuccess] = useState(false)

  const payMut = useMutation({
    mutationFn: () => processPayment(idempotencyKey.current, orderId!, order!.totalAmount),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['order', orderId] }),
  })

  const reviewMut = useMutation({
    mutationFn: () => createReview(firstProductId!, rating, comment),
    onSuccess: () => {
      setComment('')
      setReviewSuccess(true)
      qc.invalidateQueries({ queryKey: ['reviews', firstProductId] })
      qc.invalidateQueries({ queryKey: ['rating-summary', firstProductId] })
    },
  })

  if (!order) return <p className="p-6 text-gray-500">Loading...</p>

  return (
    <div className="max-w-2xl mx-auto p-6 flex flex-col gap-6">
      {/* Order Header */}
      <div>
        <div className="flex items-center gap-3 mb-2">
          <h1 className="text-xl font-bold text-gray-800">Order Detail</h1>
          <span
            className={`text-xs font-semibold px-2 py-0.5 rounded-full ${STATUS_COLORS[order.status]}`}
          >
            {order.status}
          </span>
          {order.status === 'PENDING' && (
            <span className="text-xs text-gray-400 animate-pulse">polling saga…</span>
          )}
        </div>
        {order.status === 'PENDING' && (
          <button
            onClick={() => payMut.mutate()}
            disabled={payMut.isPending}
            className="mt-2 bg-blue-600 hover:bg-blue-500 disabled:opacity-50 text-white px-4 py-1.5 rounded text-sm font-medium"
          >
            {payMut.isPending ? 'Processing…' : 'Pay Now'}
          </button>
        )}
        {payMut.isError && (
          <p className="text-red-600 text-xs mt-1">Payment failed. Try again.</p>
        )}
        <p className="font-mono text-xs text-gray-400">{order.id}</p>
        <p className="text-sm text-gray-500 mt-1">📦 {order.shippingAddress}</p>
      </div>

      {/* Items */}
      <div className="border rounded-lg overflow-hidden">
        <table className="w-full text-sm">
          <thead className="bg-gray-50 text-gray-600">
            <tr>
              <th className="text-left p-3">Product</th>
              <th className="text-center p-3">Qty</th>
              <th className="text-right p-3">Subtotal</th>
            </tr>
          </thead>
          <tbody>
            {order.items.map((item) => (
              <tr key={item.productId} className="border-t">
                <td className="p-3">
                  <p className="font-medium">{item.productName}</p>
                  <p className="text-gray-400 text-xs">${(item.unitPrice ?? 0).toFixed(2)} each</p>
                </td>
                <td className="p-3 text-center">{item.quantity}</td>
                <td className="p-3 text-right font-semibold">
                  ${((item.subtotal ?? item.unitPrice * item.quantity) ?? 0).toFixed(2)}
                </td>
              </tr>
            ))}
          </tbody>
          <tfoot>
            <tr className="border-t bg-gray-50">
              <td colSpan={2} className="p-3 font-bold text-right">
                Total
              </td>
              <td className="p-3 font-bold text-right text-blue-700">
                ${order.totalAmount.toFixed(2)}
              </td>
            </tr>
          </tfoot>
        </table>
      </div>

      {/* Payment */}
      {payment && (
        <div className="border rounded-lg p-4">
          <h2 className="font-semibold text-gray-700 mb-2">Payment</h2>
          <div className="grid grid-cols-2 gap-y-1 text-sm">
            <span className="text-gray-500">Status</span>
            <span
              className={`font-semibold ${payment.status === 'COMPLETED' ? 'text-green-700' : 'text-red-600'}`}
            >
              {payment.status}
            </span>
            <span className="text-gray-500">Method</span>
            <span>{payment.paymentMethod}</span>
            <span className="text-gray-500">Amount</span>
            <span>${payment.amount.toFixed(2)}</span>
            <span className="text-gray-500">Idempotency key</span>
            <span className="font-mono text-xs text-gray-400 truncate">{payment.idempotencyKey}</span>
          </div>
        </div>
      )}

      {/* CQRS Demo — Rating Summary */}
      {summary && (
        <div className="border rounded-lg p-4 bg-blue-50">
          <h2 className="font-semibold text-gray-700 mb-1">
            Rating Summary{' '}
            <span className="text-xs font-normal text-gray-400">(CQRS read model)</span>
          </h2>
          <div className="flex items-center gap-2">
            <Stars value={summary.averageRating} />
            <span className="text-sm font-semibold">{summary.averageRating.toFixed(1)}</span>
            <span className="text-sm text-gray-500">({summary.reviewCount} reviews)</span>
          </div>
        </div>
      )}

      {/* Reviews */}
      {firstProductId && (
        <div className="border rounded-lg p-4">
          <h2 className="font-semibold text-gray-700 mb-3">
            Reviews for first product
          </h2>
          <div className="flex flex-col gap-2 mb-4 max-h-48 overflow-y-auto">
            {(reviewsPage?.content ?? []).length === 0 ? (
              <p className="text-gray-400 text-sm">No reviews yet.</p>
            ) : (
              reviewsPage?.content.map((r) => (
                <div key={r.id} className="border rounded p-2 text-sm">
                  <Stars value={r.rating} />
                  <p className="text-gray-700 mt-0.5">{r.comment}</p>
                  <p className="text-gray-400 text-xs mt-0.5">
                    {new Date(r.createdAt).toLocaleDateString()}
                  </p>
                </div>
              ))
            )}
          </div>

          {/* Write review */}
          <div className="border-t pt-3 flex flex-col gap-2">
            <h3 className="text-sm font-semibold text-gray-600">Write a review</h3>
            <div className="flex gap-1">
              {[1, 2, 3, 4, 5].map((s) => (
                <button
                  key={s}
                  onClick={() => setRating(s)}
                  className={`text-xl ${s <= rating ? 'text-yellow-500' : 'text-gray-300'}`}
                >
                  ★
                </button>
              ))}
            </div>
            <textarea
              placeholder="Your comment..."
              value={comment}
              onChange={(e) => setComment(e.target.value)}
              rows={3}
              maxLength={1000}
              className="border rounded px-3 py-2 text-sm resize-none focus:outline-none focus:ring-2 focus:ring-blue-400"
            />
            {reviewSuccess && (
              <p className="text-green-600 text-sm">Review submitted! Rating summary updated via CQRS.</p>
            )}
            <button
              onClick={() => {
                setReviewSuccess(false)
                reviewMut.mutate()
              }}
              disabled={reviewMut.isPending || !comment.trim()}
              className="bg-blue-600 hover:bg-blue-500 disabled:opacity-50 text-white py-1.5 rounded text-sm font-medium"
            >
              {reviewMut.isPending ? 'Submitting...' : 'Submit Review'}
            </button>
          </div>
        </div>
      )}
    </div>
  )
}
