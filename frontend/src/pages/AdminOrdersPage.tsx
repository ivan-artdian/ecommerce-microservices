import { Link } from 'react-router-dom'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { listAllOrders, updateOrderStatus, type OrderStatus } from '../api/orders'

const STATUS_COLORS: Record<OrderStatus, string> = {
  PENDING: 'bg-yellow-100 text-yellow-800',
  CONFIRMED: 'bg-green-100 text-green-800',
  PAYMENT_FAILED: 'bg-red-100 text-red-800',
  CANCELLED: 'bg-gray-100 text-gray-600',
  SHIPPED: 'bg-blue-100 text-blue-800',
  DELIVERED: 'bg-purple-100 text-purple-800',
}

const NEXT_STATUS: Partial<Record<OrderStatus, OrderStatus>> = {
  CONFIRMED: 'SHIPPED',
  SHIPPED: 'DELIVERED',
}

const NEXT_LABEL: Partial<Record<OrderStatus, string>> = {
  CONFIRMED: 'Mark Shipped',
  SHIPPED: 'Mark Delivered',
}

export default function AdminOrdersPage() {
  const qc = useQueryClient()

  const { data, isLoading } = useQuery({
    queryKey: ['admin-orders'],
    queryFn: () => listAllOrders().then((r) => r.data),
  })

  const advanceMut = useMutation({
    mutationFn: ({ orderId, status }: { orderId: string; status: OrderStatus }) =>
      updateOrderStatus(orderId, status),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['admin-orders'] }),
  })

  return (
    <div className="max-w-4xl mx-auto p-6">
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-2xl font-bold text-gray-800">Admin — Orders</h1>
        <Link to="/admin" className="text-sm text-blue-600 hover:underline">
          ← Back to Admin
        </Link>
      </div>

      {isLoading && <p className="text-gray-500">Loading orders...</p>}

      {data && data.content.length === 0 && (
        <p className="text-gray-400">No orders yet.</p>
      )}

      {data && data.content.length > 0 && (
        <div className="border rounded-lg overflow-hidden">
          <table className="w-full text-sm">
            <thead className="bg-gray-50 text-gray-600">
              <tr>
                <th className="text-left p-3">Order ID</th>
                <th className="text-left p-3">Status</th>
                <th className="text-right p-3">Total</th>
                <th className="text-left p-3">Date</th>
                <th className="text-center p-3">Action</th>
              </tr>
            </thead>
            <tbody>
              {data.content.map((order) => {
                const nextStatus = NEXT_STATUS[order.status]
                const nextLabel = NEXT_LABEL[order.status]
                const isPending =
                  advanceMut.isPending &&
                  (advanceMut.variables as { orderId: string })?.orderId === order.id

                return (
                  <tr key={order.id} className="border-t hover:bg-gray-50">
                    <td className="p-3">
                      <Link
                        to={`/orders/${order.id}`}
                        className="font-mono text-xs text-blue-600 hover:underline"
                      >
                        {order.id.slice(0, 8)}…
                      </Link>
                    </td>
                    <td className="p-3">
                      <span
                        className={`text-xs font-semibold px-2 py-0.5 rounded-full ${STATUS_COLORS[order.status]}`}
                      >
                        {order.status}
                      </span>
                    </td>
                    <td className="p-3 text-right font-semibold">
                      ${order.totalAmount.toFixed(2)}
                    </td>
                    <td className="p-3 text-gray-500">
                      {new Date(order.createdAt).toLocaleDateString()}
                    </td>
                    <td className="p-3 text-center">
                      {nextStatus && (
                        <button
                          onClick={() =>
                            advanceMut.mutate({ orderId: order.id, status: nextStatus })
                          }
                          disabled={isPending}
                          className="bg-blue-600 hover:bg-blue-500 disabled:opacity-50 text-white px-3 py-1 rounded text-xs font-medium"
                        >
                          {isPending ? '...' : nextLabel}
                        </button>
                      )}
                    </td>
                  </tr>
                )
              })}
            </tbody>
          </table>
        </div>
      )}
    </div>
  )
}
