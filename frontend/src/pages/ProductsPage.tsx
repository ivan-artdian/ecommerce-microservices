import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import { listProducts } from '../api/products'
import { searchProducts } from '../api/search'
import { useAuth } from '../context/AuthContext'
import ProductCard from '../components/ProductCard'

export default function ProductsPage() {
  const { isAdmin } = useAuth()
  const [query, setQuery] = useState('')
  const [page, setPage] = useState(0)
  const isSearching = query.trim().length > 0

  const browseQuery = useQuery({
    queryKey: ['products', page],
    queryFn: () => listProducts(page).then((r) => r.data),
    enabled: !isSearching,
  })

  const searchQuery = useQuery({
    queryKey: ['search', query],
    queryFn: () => searchProducts({ q: query }).then((r) => r.data),
    enabled: isSearching,
  })

  const products = isSearching ? searchQuery.data ?? [] : browseQuery.data?.content ?? []
  const totalPages = browseQuery.data?.totalPages ?? 1
  const loading = isSearching ? searchQuery.isLoading : browseQuery.isLoading

  return (
    <div className="max-w-6xl mx-auto p-6">
      <div className="flex items-center gap-4 mb-6">
        <h1 className="text-2xl font-bold text-gray-800">Products</h1>
        {isAdmin && (
          <Link
            to="/admin"
            className="bg-yellow-500 hover:bg-yellow-400 text-black text-sm font-semibold px-4 py-2 rounded"
          >
            + Add Product
          </Link>
        )}
        <input
          type="text"
          placeholder="Search products..."
          value={query}
          onChange={(e) => {
            setQuery(e.target.value)
            setPage(0)
          }}
          className="ml-auto border rounded px-3 py-2 text-sm w-72 focus:outline-none focus:ring-2 focus:ring-blue-400"
        />
      </div>

      {loading && <p className="text-gray-500">Loading...</p>}

      {!loading && products.length === 0 && (
        <p className="text-gray-400 mt-12 text-center">No products found.</p>
      )}

      <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-4">
        {products.map((p) => (
          <ProductCard key={p.id} product={p} />
        ))}
      </div>

      {!isSearching && totalPages > 1 && (
        <div className="flex justify-center gap-2 mt-8">
          <button
            onClick={() => setPage((p) => Math.max(0, p - 1))}
            disabled={page === 0}
            className="px-3 py-1 border rounded disabled:opacity-40 hover:bg-gray-100 text-sm"
          >
            Prev
          </button>
          <span className="px-3 py-1 text-sm text-gray-600">
            {page + 1} / {totalPages}
          </span>
          <button
            onClick={() => setPage((p) => Math.min(totalPages - 1, p + 1))}
            disabled={page >= totalPages - 1}
            className="px-3 py-1 border rounded disabled:opacity-40 hover:bg-gray-100 text-sm"
          >
            Next
          </button>
        </div>
      )}
    </div>
  )
}
