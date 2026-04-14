import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api/client'

type Store = {
  id: number
  name: string
  description: string | null
  address: string | null
}

export function Stores() {
  const [list, setList] = useState<Store[]>([])
  const [error, setError] = useState('')

  useEffect(() => {
    api
      .get<Store[]>('/stores')
      .then((r) => setList(r.data))
      .catch(() => setError('加载失败'))
  }, [])

  if (error) {
    return <p className="error">{error}</p>
  }

  return (
    <div>
      <h2>店铺</h2>
      <ul className="store-list">
        {list.map((s) => (
          <li key={s.id}>
            <Link to={`/stores/${s.id}`}>{s.name}</Link>
            {s.address ? <span className="muted"> · {s.address}</span> : null}
          </li>
        ))}
      </ul>
      {list.length === 0 ? <p className="muted">暂无店铺（启动后端并等待种子数据）。</p> : null}
    </div>
  )
}
