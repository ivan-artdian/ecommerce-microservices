import { useQuery } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { listOrders, type OrderStatus } from '../api/orders'

const STATUS_COLORS: Record<OrderStatus, string> = {
  PENDING: 'bg-yellow-100 text-yellow-800',
  CONFIRMED: 'bg-green-100 text-green-800',
  PAYMENT_FAILED: 'bg-red-100 text-red-800',
  CANCELLED: 'bg-gray-100 text-gray-600',
  SHIPPED: 'bg-blue-100 text-blue-800',
  DELIVERED: 'bg-purple-100 text-purple-800',
}

export default function OrdersPage() {
  const { data, isLoading } = useQuery({
    queryKey: ['orders'],
    queryFn: () => listOrders().then((r) => r.data),
  })

  if (isLoading) return <p className="p-6 text-gray-500">Loading orders...</p>

  const orders = data?.content ?? []

  return (
    <div className="max-w-3xl mx-auto p-6">
      <h1 className="text-2xl font-bold text-gray-800 mb-6">My Orders</h1>

      {orders.length === 0 ? (
        <p className="text-gray-400 text-center mt-16">No orders yet.</p>
      ) : (
        <div className="flex flex-col gap-3">
          {orders.map((order) => (
            <Link
              key={order.id}
              to={`/orders/${order.id}`}
              className="border rounded-lg p-4 hover:shadow-md transition-shadow flex items-center gap-4"
            >
              <div className="flex-1">
                <p className="font-mono text-xs text-gray-400 mb-1">{order.id}</p>
                <p className="font-semibold text-gray-800">
                  ${order.totalAmount.toFixed(2)}
                </p>
                <p className="text-xs text-gray-500">
                  {order.items.length} item(s) · {order.shippingAddress}
                </p>
              </div>
              <div className="flex flex-col items-end gap-1">
                <span
                  className={`text-xs font-semibold px-2 py-0.5 rounded-full ${STATUS_COLORS[order.status]}`}
                >
                  {order.status}
                </span>
                <span className="text-xs text-gray-400">
                  {new Date(order.createdAt).toLocaleDateString()}
                </span>
              </div>
            </Link>
          ))}
        </div>
      )}
    </div>
  )
}
