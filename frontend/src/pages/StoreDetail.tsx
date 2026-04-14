import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { api } from '../api/client'

type Store = {
  id: number
  ownerUserId: number
  name: string
  description: string | null
  address: string | null
  latitude: number | null
  longitude: number | null
}

export function StoreDetail() {
  const { id } = useParams()
  const [store, setStore] = useState<Store | null>(null)
  const [error, setError] = useState('')

  useEffect(() => {
    if (!id) return
    api
      .get<Store>(`/stores/${id}`)
      .then((r) => setStore(r.data))
      .catch(() => setError('未找到店铺'))
  }, [id])

  if (error) {
    return <p className="error">{error}</p>
  }
  if (!store) {
    return <p className="muted">加载中…</p>
  }

  return (
    <div className="card">
      <Link to="/stores" className="back">
        ← 返回列表
      </Link>
      <h2>{store.name}</h2>
      {store.description ? <p>{store.description}</p> : null}
      {store.address ? <p className="muted">地址：{store.address}</p> : null}
      {store.latitude != null && store.longitude != null ? (
        <p className="muted">
          坐标：{store.latitude}, {store.longitude}
        </p>
      ) : null}
    </div>
  )
}
