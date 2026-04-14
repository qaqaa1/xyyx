import { useState } from 'react'
import type { FormEvent } from 'react'
import { api } from '../api/client'
import { useAuth } from '../context/AuthContext'

export function Chat() {
  const { user, loading } = useAuth()
  const [message, setMessage] = useState('')
  const [reply, setReply] = useState('')
  const [sources, setSources] = useState<string[]>([])
  const [error, setError] = useState('')
  const [pending, setPending] = useState(false)

  async function onSubmit(e: FormEvent) {
    e.preventDefault()
    if (!user) {
      setError('请先登录后再使用智能客服。')
      return
    }
    setError('')
    setPending(true)
    setReply('')
    setSources([])
    try {
      const { data } = await api.post<{ reply: string; sources: string[] }>('/chat/complete', {
        message,
      })
      setReply(data.reply)
      setSources(data.sources ?? [])
    } catch (err: unknown) {
      const m =
        err && typeof err === 'object' && 'response' in err
          ? (err as { response?: { data?: { error?: string } } }).response?.data?.error
          : undefined
      setError(m ?? '请求失败（请检查 OPENAI_API_KEY 与网络）')
    } finally {
      setPending(false)
    }
  }

  if (loading) {
    return <p className="muted">加载中…</p>
  }

  return (
    <div className="card">
      <h2>智能客服</h2>
      <p className="muted">
        基于知识库检索 + OpenAI 回答。未配置 API Key 时后端会返回提示。知识库种子见后端 README。
      </p>
      {!user ? <p className="error">请先登录。</p> : null}
      <form onSubmit={onSubmit} className="form">
        <label>
          你的问题
          <textarea
            value={message}
            onChange={(e) => setMessage(e.target.value)}
            rows={4}
            required
            placeholder="例如：配送范围是多大？"
          />
        </label>
        {error ? <p className="error">{error}</p> : null}
        <button type="submit" className="btn primary" disabled={pending || !user}>
          {pending ? '思考中…' : '发送'}
        </button>
      </form>
      {reply ? (
        <div className="chat-reply">
          <h3>回复</h3>
          <p className="reply-body">{reply}</p>
          {sources.length > 0 ? (
            <div className="sources">
              <h4>参考片段</h4>
              <ul>
                {sources.map((s, i) => (
                  <li key={i}>{s}</li>
                ))}
              </ul>
            </div>
          ) : null}
        </div>
      ) : null}
    </div>
  )
}
