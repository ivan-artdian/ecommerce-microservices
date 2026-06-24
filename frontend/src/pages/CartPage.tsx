import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { useNavigate } from 'react-router-dom'
import { getCart, updateItem, removeItem, clearCart } from '../api/cart'
import { placeOrder } from '../api/orders'

function getOrCreateIdempotencyKey(): string {
  const existing = sessionStorage.getItem('checkout_idempotency_key')
  if (existing) return existing
  const key = crypto.randomUUID()
  sessionStorage.setItem('checkout_idempotency_key', key)
  return key
}

export default function CartPage() {
  const qc = useQueryClient()
  const navigate = useNavigate()
  const [address, setAddress] = useState('')
  const [checkoutError, setCheckoutError] = useState('')

  const { data: cart, isLoading } = useQuery({
    queryKey: ['cart'],
    queryFn: () => getCart().then((r) => r.data),
  })

  const updateMut = useMutation({
    mutationFn: ({ productId, quantity }: { productId: string; quantity: number }) =>
      updateItem(productId, quantity),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['cart'] }),
  })

  const removeMut = useMutation({
    mutationFn: (productId: string) => removeItem(productId),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['cart'] }),
  })

  const clearMut = useMutation({
    mutationFn: clearCart,
    onSuccess: () => qc.invalidateQueries({ queryKey: ['cart'] }),
  })

  const checkoutMut = useMutation({
    mutationFn: () => placeOrder({ shippingAddress: address }),
    onSuccess: (res) => {
      sessionStorage.removeItem('checkout_idempotency_key')
      qc.invalidateQueries({ queryKey: ['cart'] })
      navigate(`/orders/${res.data.id}`)
    },
    onError: (err: unknown) => {
      const detail = (err as { response?: { data?: { detail?: string } } }).response?.data?.detail
      setCheckoutError(detail ?? 'Checkout failed. Try again.')
    },
  })

  if (isLoading) return <p className="p-6 text-gray-500">Loading cart...</p>

  const items = cart?.items ?? []
  const empty = items.length === 0

  return (
    <div className="max-w-2xl mx-auto p-6">
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-2xl font-bold text-gray-800">Cart</h1>
        {!empty && (
          <button
            onClick={() => clearMut.mutate()}
            className="text-sm text-red-500 hover:underline"
          >
            Clear cart
          </button>
        )}
      </div>

      {empty ? (
        <p className="text-gray-400 text-center mt-16">Your cart is empty.</p>
      ) : (
        <>
          <div className="flex flex-col gap-3 mb-6">
            {items.map((item) => (
              <div
                key={item.productId}
                className="flex items-center gap-4 border rounded p-3"
              >
                <div className="flex-1">
                  <p className="font-medium text-sm">{item.productName}</p>
                  <p className="text-xs text-gray-500">
                    ${item.unitPrice.toFixed(2)} each
                  </p>
                </div>
                <input
                  type="number"
                  min={1}
                  value={item.quantity}
                  onChange={(e) =>
                    updateMut.mutate({
                      productId: item.productId,
                      quantity: Number(e.target.value),
                    })
                  }
                  className="w-16 border rounded px-2 py-1 text-sm"
                />
                <p className="font-semibold text-sm w-20 text-right">
                  ${item.subtotal.toFixed(2)}
                </p>
                <button
                  onClick={() => removeMut.mutate(item.productId)}
                  className="text-red-400 hover:text-red-600 text-lg leading-none"
                >
                  ×
                </button>
              </div>
            ))}
          </div>

          <div className="border-t pt-4 mb-6 flex justify-between font-bold text-lg">
            <span>Total</span>
            <span>${cart?.totalPrice.toFixed(2)}</span>
          </div>

          <div className="flex flex-col gap-3">
            <input
              type="text"
              placeholder="Shipping address"
              value={address}
              onChange={(e) => setAddress(e.target.value)}
              className="border rounded px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-400"
            />
            <p className="text-xs text-gray-400">
              Idempotency key: <code>{getOrCreateIdempotencyKey()}</code>
            </p>
            {checkoutError && <p className="text-red-500 text-sm">{checkoutError}</p>}
            <button
              onClick={() => {
                setCheckoutError('')
                checkoutMut.mutate()
              }}
              disabled={checkoutMut.isPending || !address.trim()}
              className="bg-blue-600 hover:bg-blue-500 disabled:opacity-50 text-white py-2 rounded font-medium"
            >
              {checkoutMut.isPending ? 'Placing order...' : 'Place Order'}
            </button>
          </div>
        </>
      )}
    </div>
  )
}
