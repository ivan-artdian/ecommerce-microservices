import { useState } from 'react'
import { useMutation, useQueryClient } from '@tanstack/react-query'
import { addItem } from '../api/cart'
import type { Product } from '../api/products'
import { useAuth } from '../context/AuthContext'

interface Props {
  product: Product
}

export default function ProductCard({ product }: Props) {
  const { user } = useAuth()
  const qc = useQueryClient()
  const [qty, setQty] = useState(1)

  const addMutation = useMutation({
    mutationFn: () => addItem(product.id, qty),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['cart'] }),
  })

  return (
    <div className="border border-gray-200 rounded-lg p-4 flex flex-col gap-2 hover:shadow-md transition-shadow">
      <div className="bg-gray-100 rounded h-36 flex items-center justify-center text-gray-400 text-sm">
        {product.imageUrl ? (
          <img
            src={product.imageUrl}
            alt={product.name}
            className="h-full w-full object-cover rounded"
          />
        ) : (
          'No image'
        )}
      </div>
      <h3 className="font-semibold text-gray-800 truncate">{product.name}</h3>
      <p className="text-xs text-gray-500 line-clamp-2">{product.description}</p>
      <div className="flex items-center justify-between mt-auto pt-2">
        <span className="font-bold text-blue-700">${product.price.toFixed(2)}</span>
        <span className="text-xs text-gray-400">{product.category}</span>
      </div>
      {user && (
        <div className="flex gap-2 items-center mt-1">
          <input
            type="number"
            min={1}
            max={product.stockQuantity}
            value={qty}
            onChange={(e) => setQty(Number(e.target.value))}
            className="w-16 border rounded px-2 py-1 text-sm"
          />
          <button
            onClick={() => addMutation.mutate()}
            disabled={addMutation.isPending}
            className="flex-1 bg-blue-600 hover:bg-blue-500 disabled:opacity-50 text-white text-sm px-3 py-1 rounded"
          >
            {addMutation.isPending ? '...' : 'Add to Cart'}
          </button>
        </div>
      )}
      {addMutation.isSuccess && (
        <p className="text-green-600 text-xs">Added ✓</p>
      )}
    </div>
  )
}
