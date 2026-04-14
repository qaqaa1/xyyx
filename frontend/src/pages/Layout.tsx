import { Link, Outlet } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export function Layout() {
  const { user, logout } = useAuth()

  return (
    <div className="app-root">
      <header className="nav">
        <Link to="/" className="brand">
          本地生活
        </Link>
        <nav className="nav-links">
          <Link to="/stores">店铺</Link>
          <Link to="/coupons">优惠券</Link>
          <Link to="/chat">客服</Link>
          {user?.role === 'MERCHANT' || user?.role === 'ADMIN' ? (
            <Link to="/stores/new">发布店铺</Link>
          ) : null}
        </nav>
        <div className="nav-auth">
          {user ? (
            <>
              <span className="muted">{user.email}</span>
              <button type="button" className="link-btn" onClick={logout}>
                退出
              </button>
            </>
          ) : (
            <>
              <Link to="/login">登录</Link>
              <Link to="/register">注册</Link>
            </>
          )}
        </div>
      </header>
      <main className="main">
        <Outlet />
      </main>
    </div>
  )
}
