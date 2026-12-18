
import { useEffect, useState } from 'react'
import { welfareApi } from '../api/api.js'

export default function Welfare() {
  const [schemes, setSchemes] = useState([])
  const [beneficiaries, setBeneficiaries] = useState([])
  const [payments, setPayments] = useState([])
  const [selectedScheme, setSelectedScheme] = useState('')
  const [age, setAge] = useState('')
  const [income, setIncome] = useState('')
  const [eligibility, setEligibility] = useState(null)
  const [error, setError] = useState('')

  useEffect(() => {
    Promise.all([
      welfareApi.schemes(),
      welfareApi.beneficiaries(),
    ])
      .then(([s, b]) => {
        setSchemes(s)
        setBeneficiaries(b)
        if (s.length) setSelectedScheme(String(s[0].id))
      })
      .catch((e) => setError(e.message))
  }, [])

  useEffect(() => {
    if (!selectedScheme) {
      setPayments([])
      return
    }

    welfareApi.disbursements(selectedScheme)
      .then(setPayments)
      .catch((e) => setError(e.message))
  }, [selectedScheme])

  async function checkEligibility(e) {
    e.preventDefault()
    setError('')
    setEligibility(null)

    try {
      const result = await welfareApi.eligibility(
        selectedScheme,
        { age: Number(age), annualIncome: Number(income) }
      )
      setEligibility(result)
    } catch (e) {
      setError(e.message)
    }
  }

  const money = (value) =>
    `₹${Number(value || 0).toLocaleString('en-IN')}`

  return (
    <div>
      <h1>Welfare Management</h1>
      <p>Manage government schemes, beneficiaries and financial assistance.</p>

      {error && <div className="card">Error: {error}</div>}

      <div className="stats">
        <div className="card">
          <h3>Total Schemes</h3>
          <h2>{schemes.length}</h2>
        </div>
        <div className="card">
          <h3>Beneficiaries</h3>
          <h2>{beneficiaries.length}</h2>
        </div>
        <div className="card">
          <h3>Disbursements</h3>
          <h2>{payments.length}</h2>
        </div>
        <div className="card">
          <h3>Paid Amount</h3>
          <h2>{money(payments.filter(p => p.status === 'PAID')
            .reduce((sum, p) => sum + Number(p.amount || 0), 0))}</h2>
        </div>
      </div>

      <div className="card">
        <h3>Welfare Schemes</h3>
        <table>
          <thead>
            <tr>
              <th>Code</th>
              <th>Scheme</th>
              <th>Department</th>
              <th>Benefit</th>
              <th>Status</th>
            </tr>
          </thead>
          <tbody>
            {schemes.map(s => (
              <tr key={s.id}>
                <td>{s.code}</td>
                <td>{s.name}</td>
                <td>{s.department}</td>
                <td>{money(s.benefitAmount)}</td>
                <td>{s.status}</td>
              </tr>
            ))}
            {!schemes.length && (
              <tr><td colSpan="5">No schemes found.</td></tr>
            )}
          </tbody>
        </table>
      </div>

      <div className="card">
        <h3>Check Scheme Eligibility</h3>
        <form onSubmit={checkEligibility}>
          <label>Choose Scheme</label>
          <select
            value={selectedScheme}
            onChange={e => {
              setSelectedScheme(e.target.value)
              setEligibility(null)
            }}
            required
          >
            {schemes.map(s => (
              <option key={s.id} value={s.id}>
                {s.name}
              </option>
            ))}
          </select>

          <label>Age</label>
          <input
            type="number"
            min="1"
            value={age}
            onChange={e => setAge(e.target.value)}
            required
          />

          <label>Annual Income (₹)</label>
          <input
            type="number"
            min="0"
            value={income}
            onChange={e => setIncome(e.target.value)}
            required
          />

          <button type="submit" disabled={!selectedScheme}>
            Check Eligibility
          </button>
        </form>

        {eligibility && (
          <div className="card">
            <h3>{eligibility.eligible ? 'Eligible' : 'Not Eligible'}</h3>
            {eligibility.reasons?.map((reason, i) => (
              <p key={i}>{reason}</p>
            ))}
            {eligibility.eligible && <p>No eligibility issues found.</p>}
          </div>
        )}
      </div>

      <div className="card">
        <h3>Beneficiaries</h3>
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Citizen</th>
              <th>Scheme ID</th>
              <th>Age</th>
              <th>Income</th>
              <th>Ward</th>
              <th>Status</th>
            </tr>
          </thead>
          <tbody>
            {beneficiaries.map(b => (
              <tr key={b.id}>
                <td>{b.id}</td>
                <td>{b.citizenName}</td>
                <td>{b.schemeId}</td>
                <td>{b.age}</td>
                <td>{money(b.declaredIncome)}</td>
                <td>{b.ward}</td>
                <td>{b.status}</td>
              </tr>
            ))}
            {!beneficiaries.length && (
              <tr><td colSpan="7">No beneficiaries found.</td></tr>
            )}
          </tbody>
        </table>
      </div>

      <div className="card">
        <h3>Disbursement Records</h3>
        <label>Filter by Scheme</label>
        <select
          value={selectedScheme}
          onChange={e => setSelectedScheme(e.target.value)}
        >
          {schemes.map(s => (
            <option key={s.id} value={s.id}>
              {s.name}
            </option>
          ))}
        </select>

        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Beneficiary ID</th>
              <th>Amount</th>
              <th>Period</th>
              <th>Status</th>
              <th>Reference</th>
            </tr>
          </thead>
          <tbody>
            {payments.map(p => (
              <tr key={p.id}>
                <td>{p.id}</td>
                <td>{p.beneficiaryId}</td>
                <td>{money(p.amount)}</td>
                <td>{p.paymentPeriod}</td>
                <td>{p.status}</td>
                <td>{p.reference || '-'}</td>
              </tr>
            ))}
            {!payments.length && (
              <tr><td colSpan="6">No disbursements found.</td></tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  )
}
