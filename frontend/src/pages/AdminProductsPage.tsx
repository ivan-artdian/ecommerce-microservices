import { useState } from 'react'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { createProduct, deleteProduct, listProducts, updateProduct, type Product } from '../api/products'
import { updateStock, getStockLevels } from '../api/inventory'

const EMPTY_FORM = {
  name: '',
  description: '',
  price: '',
  stockQuantity: '',
  category: '',
  imageUrl: '',
}

export default function AdminProductsPage() {
  const qc = useQueryClient()
  const [page, setPage] = useState(0)
  const [form, setForm] = useState(EMPTY_FORM)
  const [editingId, setEditingId] = useState<string | null>(null)
  const [formOpen, setFormOpen] = useState(false)
  const [success, setSuccess] = useState('')
  const [saveError, setSaveError] = useState<string | null>(null)

  const { data, isLoading } = useQuery({
    queryKey: ['products', page],
    queryFn: () => listProducts(page, 10).then((r) => r.data),
  })

  const productIds = data?.content.map((p) => p.id) ?? []
  const { data: stockData } = useQuery({
    queryKey: ['stock', productIds],
    queryFn: () => getStockLevels(productIds).then((r) => r.data),
    enabled: productIds.length > 0,
  })

  const set = (k: keyof typeof form) =>
    (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) =>
      setForm((f) => ({ ...f, [k]: e.target.value }))

  const openCreate = () => {
    setEditingId(null)
    setForm(EMPTY_FORM)
    setSuccess('')
    setFormOpen(true)
  }

  const openEdit = (p: Product) => {
    setEditingId(p.id)
    setForm({
      name: p.name,
      description: p.description,
      price: String(p.price),
      stockQuantity: String(stockData?.[p.id] ?? 0),
      category: p.category,
      imageUrl: p.imageUrl ?? '',
    })
    setSuccess('')
    setFormOpen(true)
  }

  const saveMut = useMutation({
    mutationFn: async () => {
      const qty = parseInt(form.stockQuantity)
      const payload = {
        name: form.name,
        description: form.description,
        price: parseFloat(form.price),
        category: form.category,
        imageUrl: form.imageUrl || undefined,
      }
      const result = editingId
        ? await updateProduct(editingId, payload)
        : await createProduct({ ...payload, stockQuantity: qty })
      const productId = editingId ?? result.data.id
      await updateStock(productId, qty)
      return result
    },
    onSuccess: () => {
      setSaveError(null)
      setSuccess(editingId ? 'Product updated.' : 'Product created.')
      setForm(EMPTY_FORM)
      setEditingId(null)
      setFormOpen(false)
      qc.invalidateQueries({ queryKey: ['products'] })
      qc.invalidateQueries({ queryKey: ['stock'] })
    },
    onError: (err: unknown) => {
      const detail = (err as { response?: { data?: { detail?: string } } }).response?.data?.detail
      setSaveError(detail ?? 'Failed to save product.')
    },
  })

  const deleteMut = useMutation({
    mutationFn: deleteProduct,
    onSuccess: () => qc.invalidateQueries({ queryKey: ['products'] }),
  })

  return (
    <div className="max-w-5xl mx-auto p-6">
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-2xl font-bold text-gray-800">Admin — Products</h1>
        <button
          onClick={openCreate}
          className="bg-yellow-500 hover:bg-yellow-400 text-black font-semibold px-4 py-2 rounded"
        >
          + New Product
        </button>
      </div>

      {success && <p className="text-green-600 text-sm mb-4">{success}</p>}

      {formOpen && (
        <div className="bg-white border rounded-lg p-5 mb-6 shadow-sm">
          <h2 className="font-semibold text-gray-700 mb-4">
            {editingId ? 'Edit Product' : 'Create Product'}
          </h2>
          <form
            onSubmit={(e) => {
              e.preventDefault()
              setSuccess('')
              saveMut.mutate()
            }}
            className="flex flex-col gap-3"
          >
            <input
              className="border rounded px-3 py-2 text-sm focus:outline-none focus:ring-2 focus:ring-blue-400"
              placeholder="Name"
              value={form.name}
              onChange={set('name')}
              required
            />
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
            {saveError && (
              <p className="text-red-500 text-sm">{saveError}</p>
            )}
            <div className="flex gap-3">
              <button
                type="submit"
                disabled={saveMut.isPending}
                className="bg-yellow-500 hover:bg-yellow-400 disabled:opacity-50 text-black font-semibold py-2 px-4 rounded"
              >
                {saveMut.isPending ? 'Saving...' : editingId ? 'Save Changes' : 'Create Product'}
              </button>
              <button
                type="button"
                onClick={() => setFormOpen(false)}
                className="bg-gray-100 hover:bg-gray-200 text-gray-700 font-medium py-2 px-4 rounded"
              >
                Cancel
              </button>
            </div>
          </form>
        </div>
      )}

      {isLoading ? (
        <p className="text-gray-500">Loading...</p>
      ) : (
        <>
          <div className="bg-white rounded-lg border shadow-sm overflow-hidden">
            <table className="w-full text-sm">
              <thead className="bg-gray-50 text-gray-600 uppercase text-xs">
                <tr>
                  <th className="px-4 py-3 text-left">Name</th>
                  <th className="px-4 py-3 text-left">Category</th>
                  <th className="px-4 py-3 text-right">Price</th>
                  <th className="px-4 py-3 text-right">Stock</th>
                  <th className="px-4 py-3 text-center">Active</th>
                  <th className="px-4 py-3 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-100">
                {data?.content.map((p) => (
                  <tr key={p.id} className="hover:bg-gray-50">
                    <td className="px-4 py-3 font-medium text-gray-800">{p.name}</td>
                    <td className="px-4 py-3 text-gray-500">{p.category}</td>
                    <td className="px-4 py-3 text-right text-gray-700">${p.price.toFixed(2)}</td>
                    <td className="px-4 py-3 text-right text-gray-700">{stockData?.[p.id] ?? '—'}</td>
                    <td className="px-4 py-3 text-center">
                      <span
                        className={`inline-block px-2 py-0.5 rounded-full text-xs font-medium ${
                          p.active
                            ? 'bg-green-100 text-green-700'
                            : 'bg-gray-100 text-gray-500'
                        }`}
                      >
                        {p.active ? 'Yes' : 'No'}
                      </span>
                    </td>
                    <td className="px-4 py-3 text-right">
                      <button
                        onClick={() => openEdit(p)}
                        className="text-blue-600 hover:underline text-xs mr-3"
                      >
                        Edit
                      </button>
                      <button
                        onClick={() => {
                          if (confirm(`Delete "${p.name}"?`)) deleteMut.mutate(p.id)
                        }}
                        className="text-red-500 hover:underline text-xs"
                      >
                        Delete
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          {data && data.totalPages > 1 && (
            <div className="flex justify-center gap-2 mt-4">
              <button
                disabled={page === 0}
                onClick={() => setPage((p) => p - 1)}
                className="px-3 py-1 rounded border text-sm disabled:opacity-40 hover:bg-gray-100"
              >
                Prev
              </button>
              <span className="px-3 py-1 text-sm text-gray-600">
                {page + 1} / {data.totalPages}
              </span>
              <button
                disabled={page + 1 >= data.totalPages}
                onClick={() => setPage((p) => p + 1)}
                className="px-3 py-1 rounded border text-sm disabled:opacity-40 hover:bg-gray-100"
              >
                Next
              </button>
            </div>
          )}
        </>
      )}
    </div>
  )
}
