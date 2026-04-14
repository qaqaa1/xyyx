import { useEffect, useState } from 'react'
import { api } from '../api/client'
import { useAuth } from '../context/AuthContext'

type Template = {
  id: number
  name: string
  description: string | null
  discountCents: number
  remainingStock: number
  startsAt: string
  endsAt: string
}

export function Coupons() {
  const { user } = useAuth()
  const [list, setList] = useState<Template[]>([])
  const [error, setError] = useState('')
  const [msg, setMsg] = useState('')
  const [claiming, setClaiming] = useState<number | null>(null)

  function load() {
    api
      .get<Template[]>('/coupons/templates')
      .then((r) => setList(r.data))
      .catch(() => setError('加载失败'))
  }

  useEffect(() => {
    load()
  }, [])

  async function claim(id: number) {
    if (!user) {
      setMsg('请先登录')
      return
    }
    setMsg('')
    setClaiming(id)
    try {
      await api.post(`/coupons/seckill/${id}/claim`)
      setMsg('领取成功')
      load()
    } catch (err: unknown) {
      const m =
        err && typeof err === 'object' && 'response' in err
          ? (err as { response?: { data?: { error?: string } } }).response?.data?.error
          : undefined
      setMsg(m ?? '领取失败')
    } finally {
      setClaiming(null)
    }
  }

  if (error) {
    return <p className="error">{error}</p>
  }

  return (
    <div>
      <h2>优惠券秒杀</h2>
      <p className="muted">演示：Redis 原子扣减 + MySQL 领券记录（同用户同券仅一次）。</p>
      {msg ? <p className={msg.includes('成功') ? 'success' : 'error'}>{msg}</p> : null}
      <table className="table">
        <thead>
          <tr>
            <th>名称</th>
            <th>面额（分）</th>
            <th>剩余</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          {list.map((t) => (
            <tr key={t.id}>
              <td>{t.name}</td>
              <td>{t.discountCents}</td>
              <td>{t.remainingStock}</td>
              <td>
                <button
                  type="button"
                  className="btn small primary"
                  disabled={claiming === t.id || t.remainingStock <= 0}
                  onClick={() => claim(t.id)}
                >
                  {claiming === t.id ? '处理中…' : '立即抢'}
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      {list.length === 0 ? <p className="muted">暂无活动。</p> : null}
    </div>
  )
}
