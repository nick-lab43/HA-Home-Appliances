import { useCallback, useEffect, useState } from 'react'
import { ArrowLeft, LogOut, RefreshCw, ShieldCheck, Package, ShoppingCart, CircleDollarSign, AlertTriangle, XCircle } from 'lucide-react'

const API = (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080').replace(/[/]$/, '')
const money = value => new Intl.NumberFormat('en-ZA', { style: 'currency', currency: 'ZAR', maximumFractionDigits: 0 }).format(Number(value || 0))

export default function AdminPanel() {
  const [credentials, setCredentials] = useState(() => sessionStorage.getItem('ha-admin-auth') || '')
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const [dashboard, setDashboard] = useState(null)
  const [orders, setOrders] = useState([])

  const loadDashboard = useCallback(async auth => {
    const headers = { Accept: 'application/json', Authorization: `Basic ${auth}` }
    const [summaryResponse, ordersResponse] = await Promise.all([
      fetch(`${API}/api/admin/dashboard`, { headers }),
      fetch(`${API}/api/admin/orders`, { headers }),
    ])
    if (summaryResponse.status === 401 || ordersResponse.status === 401) {
      sessionStorage.removeItem('ha-admin-auth')
      setCredentials('')
      throw new Error('Administrator session is no longer valid. Sign in again.')
    }
    if (!summaryResponse.ok || !ordersResponse.ok) throw new Error('Unable to load administrator data.')
    setDashboard(await summaryResponse.json())
    setOrders(await ordersResponse.json())
  }, [])

  useEffect(() => {
    if (!credentials) return
    loadDashboard(credentials).catch(e => setError(e.message))
  }, [credentials, loadDashboard])

  async function signIn(event) {
    event.preventDefault()
    setBusy(true)
    setError('')
    const auth = btoa(`${username}:${password}`)
    try {
      const response = await fetch(`${API}/api/admin/me`, {
        headers: { Authorization: `Basic ${auth}`, Accept: 'application/json' },
      })
      if (!response.ok) throw new Error('Incorrect administrator username or password.')
      sessionStorage.setItem('ha-admin-auth', auth)
      setCredentials(auth)
      setPassword('')
    } catch (e) {
      setError(e.message || 'Administrator sign-in failed.')
    } finally {
      setBusy(false)
    }
  }

  async function refresh() {
    if (!credentials) return
    setBusy(true)
    setError('')
    try { await loadDashboard(credentials) } catch (e) { setError(e.message) }
    finally { setBusy(false) }
  }

  async function cancelOrder(reference) {
    if (!window.confirm(`Cancel order ${reference}? The purchased stock will be returned to inventory.`)) return
    setBusy(true)
    setError('')
    try {
      const response = await fetch(`${API}/api/orders/${encodeURIComponent(reference)}/cancel`, {
        method: 'POST',
        headers: { Authorization: `Basic ${credentials}`, Accept: 'application/json' },
      })
      const data = await response.json().catch(() => ({}))
      if (!response.ok) throw new Error(data.message || 'Order cancellation failed.')
      await loadDashboard(credentials)
    } catch (e) { setError(e.message) }
    finally { setBusy(false) }
  }

  function signOut() {
    sessionStorage.removeItem('ha-admin-auth')
    setCredentials('')
    setDashboard(null)
    setOrders([])
    setError('')
  }

  if (!credentials) return <main className="admin-login-page">
    <a className="admin-back" href="/"><ArrowLeft size={16}/> Return to storefront</a>
    <form className="admin-login-card" onSubmit={signIn}>
      <div className="admin-symbol"><ShieldCheck size={25}/></div>
      <span className="section-kicker">HA MANAGEMENT</span>
      <h1>Administrator sign in</h1>
      <p>Access to order and inventory reporting is restricted.</p>
      <label>Username<input autoComplete="username" value={username} onChange={e => setUsername(e.target.value)} required/></label>
      <label>Password<input type="password" autoComplete="current-password" value={password} onChange={e => setPassword(e.target.value)} required/></label>
      {error && <div className="admin-error" role="alert">{error}</div>}
      <button className="primary-button full" disabled={busy}>{busy ? 'Signing in…' : 'Sign in'}</button>
    </form>
  </main>

  return <main className="admin-page">
    <header className="admin-header">
      <a className="brand" href="/"><span className="brand-mark">HA</span><span className="brand-name">HOME &<br/>APPLIANCES</span></a>
      <div className="admin-header-actions"><span><ShieldCheck size={15}/> Administrator</span><button onClick={refresh} disabled={busy}><RefreshCw size={15}/> Refresh</button><button onClick={signOut}><LogOut size={15}/> Sign out</button></div>
    </header>
    <section className="admin-content">
      <div className="admin-title"><div><span className="section-kicker">HA MANAGEMENT</span><h1>Dashboard</h1><p>Order activity and current stock indicators.</p></div></div>
      {error && <div className="admin-error" role="alert">{error}</div>}
      {dashboard && <div className="admin-metrics">
        <article><ShoppingCart/><span>Total orders</span><strong>{dashboard.totalOrders}</strong></article>
        <article><Package/><span>Orders awaiting fulfilment</span><strong>{dashboard.placedOrders}</strong></article>
        <article><CircleDollarSign/><span>Placed order value</span><strong>{money(dashboard.placedRevenue)}</strong></article>
        <article><AlertTriangle/><span>Low-stock products</span><strong>{dashboard.lowStockProducts}</strong></article>
      </div>}
      <section className="admin-orders">
        <div className="admin-section-heading"><div><h2>Recent orders</h2><p>{orders.length} orders recorded</p></div><span>{dashboard?.cancelledOrders || 0} cancelled</span></div>
        {orders.length ? <div className="admin-table-wrap"><table className="admin-table"><thead><tr><th>Order</th><th>Customer</th><th>Date</th><th>Status</th><th>Total</th><th>Action</th></tr></thead><tbody>
          {orders.map(order => <tr key={order.orderReference}><td><b>{order.orderReference}</b><small>{order.items.length} line item(s)</small></td><td>{order.customerName}<small>{order.customerEmail}</small></td><td>{order.createdAt ? new Date(order.createdAt).toLocaleDateString('en-ZA') : '—'}</td><td><span className={order.status === 'PLACED' ? 'admin-status placed' : 'admin-status cancelled'}>{order.status}</span></td><td>{money(order.total)}</td><td>{order.status === 'PLACED' ? <button className="cancel-order" disabled={busy} onClick={() => cancelOrder(order.orderReference)}><XCircle size={14}/> Cancel</button> : '—'}</td></tr>)}
        </tbody></table></div> : <div className="admin-empty">No orders have been placed yet.</div>}
      </section>
      <p className="admin-footnote">Order value includes placed orders only. Payment processing is simulated; no funds are collected.</p>
    </section>
  </main>
}
