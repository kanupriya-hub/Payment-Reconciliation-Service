import { useCallback, useEffect, useState } from 'react'

const STATUSES = [
  ['MATCHED', 'Matched', '#1b7f4b'],
  ['MISMATCHED', 'Mismatched', '#a86400'],
  ['MISSING', 'Missing', '#b3261e'],
  ['DUPLICATE', 'Duplicate', '#3451b2'],
]

const css = `
body { margin: 0; background: #f3f6f8; color: #17232e; font-family: system-ui, sans-serif; }
main { max-width: 760px; margin: 0 auto; padding: 24px 16px; }
h1 { font-size: 1.6rem; }
form, .tabs { display: flex; flex-wrap: wrap; gap: 8px; margin-bottom: 16px; }
label { display: flex; flex-direction: column; font-size: .85rem; gap: 4px; flex: 1 1 130px; }
input, button { font: inherit; padding: 8px 10px; border: 1px solid #b8c4ce; border-radius: 4px; background: #fff; color: inherit; }
button { cursor: pointer; }
.send { background: #17232e; color: #fff; align-self: flex-end; }
.tabs button { flex: 1 1 120px; text-align: left; border-bottom-width: 5px; }
.tabs strong { display: block; font-size: 1.6rem; }
.tabs button[aria-pressed="true"] { background: #e2e9ef; }
table { width: 100%; border-collapse: collapse; background: #fff; }
th, td { text-align: left; padding: 10px; border-bottom: 1px solid #dde4ea; }
`

export default function App() {
  const [results, setResults] = useState({})
  const [selected, setSelected] = useState('MATCHED')
  const [error, setError] = useState('')
  const [form, setForm] = useState({ eventId: '', transactionId: 'T1', amount: '500', currency: 'INR' })

  const load = useCallback(async () => {
    try {
      const entries = await Promise.all(STATUSES.map(async ([key]) => {
        const res = await fetch(`/results?status=${key}`)
        if (!res.ok) throw new Error()
        return [key, await res.json()]
      }))
      setResults(Object.fromEntries(entries))
      setError('')
    } catch {
      setError('Cannot reach the backend. Check that Spring Boot is running on port 8080.')
    }
  }, [])

  // Refresh every 2 seconds, because Kafka processes payments in the background
  useEffect(() => {
    load()
    const timer = setInterval(load, 2000)
    return () => clearInterval(timer)
  }, [load])

  async function send(e) {
    e.preventDefault()
    try {
      const res = await fetch('/payments', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ ...form, amount: Number(form.amount) }),
      })
      if (!res.ok) throw new Error()
      setForm({ ...form, eventId: '' })
    } catch {
      setError('The payment was not sent. Check that the backend is running.')
    }
  }

  const field = (name, label, type = 'text') => (
      <label>
        {label}
        <input type={type} step="0.01" required value={form[name]}
               onChange={(e) => setForm({ ...form, [name]: e.target.value })} />
      </label>
  )

  const rows = results[selected] ?? []

  return (
      <main>
        <style>{css}</style>
        <h1>Payment reconciliation</h1>
        <form onSubmit={send}>
          {field('eventId', 'Event ID')}
          {field('transactionId', 'Transaction ID')}
          {field('amount', 'Amount', 'number')}
          {field('currency', 'Currency')}
          <button className="send">Send payment</button>
        </form>
        {error && <p role="alert">{error}</p>}
        <div className="tabs">
          {STATUSES.map(([key, label, color]) => (
              <button key={key} style={{ borderBottomColor: color }}
                      aria-pressed={selected === key} onClick={() => setSelected(key)}>
                <strong>{results[key]?.length ?? 0}</strong>{label}
              </button>
          ))}
        </div>
        <table>
          <thead><tr><th>Event ID</th><th>Transaction ID</th></tr></thead>
          <tbody>
          {rows.map((r) => (
              <tr key={r.eventId}><td>{r.eventId}</td><td>{r.transactionId}</td></tr>
          ))}
          {rows.length === 0 && <tr><td colSpan="2">No payments here yet. Send one above.</td></tr>}
          </tbody>
        </table>
      </main>
  )
}
