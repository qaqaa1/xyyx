import { Link } from 'react-router-dom'

export function Home() {
  return (
    <section className="hero-section">
      <h1>本地生活服务平台</h1>
      <p className="lead">
        演示：店铺浏览、优惠券秒杀、智能客服（需配置 OpenAI Key）。后端 Java + MySQL / Redis / pgvector。
      </p>
      <div className="actions">
        <Link to="/stores" className="btn primary">
          浏览店铺
        </Link>
        <Link to="/coupons" className="btn">
          限时优惠券
        </Link>
      </div>
    </section>
  )
}
