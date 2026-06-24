import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export default function Navbar() {
  const { user, isAdmin, logout } = useAuth()
  const navigate = useNavigate()

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  return (
    <nav className="bg-gray-900 text-white px-6 py-3 flex items-center gap-6">
      <Link to="/" className="font-bold text-lg tracking-tight">
        🛒 Ecommerce
      </Link>
      <Link to="/products" className="hover:text-gray-300 text-sm">
        Products
      </Link>
      {user && (
        <>
          <Link to="/cart" className="hover:text-gray-300 text-sm">
            Cart
          </Link>
          <Link to="/orders" className="hover:text-gray-300 text-sm">
            Orders
          </Link>
          {isAdmin && (
            <Link to="/admin" className="hover:text-yellow-400 text-sm font-medium">
              Admin
            </Link>
          )}
        </>
      )}
      <div className="ml-auto flex items-center gap-4 text-sm">
        {user ? (
          <>
            <span className="text-gray-400">{user.email}</span>
            {isAdmin && (
              <span className="bg-yellow-500 text-black text-xs px-2 py-0.5 rounded font-semibold">
                ADMIN
              </span>
            )}
            <button
              onClick={handleLogout}
              className="bg-gray-700 hover:bg-gray-600 px-3 py-1 rounded"
            >
              Logout
            </button>
          </>
        ) : (
          <>
            <Link to="/login" className="hover:text-gray-300">
              Login
            </Link>
            <Link
              to="/register"
              className="bg-blue-600 hover:bg-blue-500 px-3 py-1 rounded"
            >
              Register
            </Link>
          </>
        )}
      </div>
    </nav>
  )
}
