import { Navigate, Route, Routes } from 'react-router-dom'
import { Layout } from './pages/Layout'
import { Home } from './pages/Home'
import { Login } from './pages/Login'
import { Register } from './pages/Register'
import { Stores } from './pages/Stores'
import { StoreDetail } from './pages/StoreDetail'
import { StoreNew } from './pages/StoreNew'
import { Coupons } from './pages/Coupons'
import { Chat } from './pages/Chat'

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<Layout />}>
        <Route index element={<Home />} />
        <Route path="login" element={<Login />} />
        <Route path="register" element={<Register />} />
        <Route path="stores" element={<Stores />} />
        <Route path="stores/new" element={<StoreNew />} />
        <Route path="stores/:id" element={<StoreDetail />} />
        <Route path="coupons" element={<Coupons />} />
        <Route path="chat" element={<Chat />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Route>
    </Routes>
  )
}
