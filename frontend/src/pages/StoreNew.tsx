import { useState } from 'react'
import type { FormEvent } from 'react'
import { useNavigate } from 'react-router-dom'
import { api } from '../api/client'
import { useAuth } from '../context/AuthContext'

export function StoreNew() {
  const { user } = useAuth()
  const navigate = useNavigate()
  const [name, setName] = useState('')
  const [description, setDescription] = useState('')
  const [address, setAddress] = useState('')
  const [error, setError] = useState('')
  const [pending, setPending] = useState(false)

  if (!user || (user.role !== 'MERCHANT' && user.role !== 'ADMIN')) {
    return <p className="error">需要商户账号登录。</p>
  }

  async function onSubmit(e: FormEvent) {
    e.preventDefault()
    setError('')
    setPending(true)
    try {
      const { data } = await api.post<{ id: number }>('/stores', {
        name,
        description: description || undefined,
        address: address || undefined,
      })
      navigate(`/stores/${data.id}`)
    } catch (err: unknown) {
      const msg =
        err && typeof err === 'object' && 'response' in err
          ? (err as { response?: { data?: { error?: string } } }).response?.data?.error
          : undefined
      setError(msg ?? '创建失败')
    } finally {
      setPending(false)
    }
  }

  return (
    <div className="card narrow">
      <h2>发布店铺</h2>
      <form onSubmit={onSubmit} className="form">
        <label>
          名称
          <input value={name} onChange={(e) => setName(e.target.value)} required />
        </label>
        <label>
          描述
          <textarea value={description} onChange={(e) => setDescription(e.target.value)} rows={4} />
        </label>
        <label>
          地址
          <input value={address} onChange={(e) => setAddress(e.target.value)} />
        </label>
        {error ? <p className="error">{error}</p> : null}
        <button type="submit" className="btn primary" disabled={pending}>
          {pending ? '提交中…' : '创建'}
        </button>
      </form>
    </div>
  )
}
