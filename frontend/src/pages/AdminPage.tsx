import { useState } from 'react'
import { Link } from 'react-router-dom'
import { useMutation, useQueryClient } from '@tanstack/react-query'
import { createProduct } from '../api/products'

export default function AdminPage() {
  const qc = useQueryClient()
  const [form, setForm] = useState({
    name: '',
    description: '',
    price: '',
    stockQuantity: '',
    category: '',
    imageUrl: '',
  })
  const [success, setSuccess] = useState(false)
  const [errorMsg, setErrorMsg] = useState<string | null>(null)

  const mut = useMutation({
    mutationFn: () =>
      createProduct({
        name: form.name,
        description: form.description,
        price: parseFloat(form.price),
        stockQuantity: parseInt(form.stockQuantity),
        category: form.category,
        imageUrl: form.imageUrl || undefined,
      }),
    onSuccess: () => {
      setErrorMsg(null)
      setSuccess(true)
      setForm({ name: '', description: '', price: '', stockQuantity: '', category: '', imageUrl: '' })
      qc.invalidateQueries({ queryKey: ['products'] })
    },
    onError: (err: unknown) => {
      const detail = (err as { response?: { data?: { detail?: string } } }).response?.data?.detail
      setErrorMsg(detail ?? 'Failed to create product.')
    },
  })

  const set = (k: keyof typeof form) => (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) =>
    setForm((f) => ({ ...f, [k]: e.target.value }))

  return (
    <div className="max-w-lg mx-auto p-6">
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-2xl font-bold text-gray-800">Admin — Create Product</h1>
        <div className="flex gap-4">
          <Link to="/admin/products" className="text-sm text-blue-600 hover:underline">
            Manage products →
          </Link>
          <Link to="/admin/orders" className="text-sm text-blue-600 hover:underline">
            Manage orders →
          </Link>
        </div>
      </div>
      <form
        onSubmit={(e) => {
          e.preventDefault()
          setSuccess(false)
          mut.mutate()
        }}
        className="flex flex-col gap-4"
      >
        <input className="input" placeholder="Name" value={form.name} onChange={set('name')} required />
        <textarea
          className="border rounded px-3 py-2 text-sm resize-none focus:outline-none focus:ring-2 focus:ring-blue-400"
          placeholder="Description"
          rows={3}
          value={form.description}
          onChange={set('description')}
          required
        />
        <div className="grid grid-cols-2 gap-3">
          <input
            type="number"
            step="0.01"
            min="0"
            placeholder="Price"
            value={form.price}
            onChange={set('price')}
            required
            className="border rounded px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-400"
          />
          <input
            type="number"
            min="0"
            placeholder="Stock qty"
            value={form.stockQuantity}
            onChange={set('stockQuantity')}
            required
            className="border rounded px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-400"
          />
        </div>
        <input
          className="border rounded px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-400"
          placeholder="Category"
          value={form.category}
          onChange={set('category')}
          required
        />
        <input
          className="border rounded px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-400"
          placeholder="Image URL (optional)"
          value={form.imageUrl}
          onChange={set('imageUrl')}
        />
        {errorMsg && (
          <p className="text-red-500 text-sm">{errorMsg}</p>
        )}
        {success && (
          <p className="text-green-600 text-sm">Product created successfully!</p>
        )}
        <button
          type="submit"
          disabled={mut.isPending}
          className="bg-yellow-500 hover:bg-yellow-400 disabled:opacity-50 text-black font-semibold py-2 rounded"
        >
          {mut.isPending ? 'Creating...' : 'Create Product'}
        </button>
      </form>
    </div>
  )
}
