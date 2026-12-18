
import { useEffect, useState } from 'react'
import { budgetApi } from '../api/api.js'

export default function Budget() {
  const [fiscalYear, setFiscalYear] = useState('2028-29')
  const [budgets, setBudgets] = useState([])
  const [reports, setReports] = useState([])
  const [expenses, setExpenses] = useState([])
  const [selectedBudget, setSelectedBudget] = useState('')
  const [error, setError] = useState('')

  const money = value =>
    `₹${Number(value || 0).toLocaleString('en-IN')}`

  async function loadData(year) {
    setError('')
    try {
      const [budgetData, reportData] = await Promise.all([
        budgetApi.list(year),
        budgetApi.report(year),
      ])

      setBudgets(budgetData)
      setReports(reportData)

      if (budgetData.length) {
        setSelectedBudget(String(budgetData[0].id))
      } else {
        setSelectedBudget('')
        setExpenses([])
      }
    } catch (e) {
      setError(e.message)
    }
  }

  useEffect(() => {
    loadData(fiscalYear)
  }, [fiscalYear])

  useEffect(() => {
    if (!selectedBudget) {
      setExpenses([])
      return
    }

    budgetApi.expenses(selectedBudget)
      .then(setExpenses)
      .catch(e => setError(e.message))
  }, [selectedBudget])

  const totalAllocated = reports.reduce(
    (sum, r) => sum + Number(r.allocated || 0), 0
  )

  const totalSpent = reports.reduce(
    (sum, r) => sum + Number(r.spent || 0), 0
  )

  const totalRemaining = reports.reduce(
    (sum, r) => sum + Number(r.remaining || 0), 0
  )

  return (
    <div>
      <h1>Budget Management</h1>
      <p>Monitor department allocations, expenses and financial utilization.</p>

      {error && <div className="card">Error: {error}</div>}

      <div className="card">
        <label>Fiscal Year</label>
        <select
          value={fiscalYear}
          onChange={e => setFiscalYear(e.target.value)}
        >
          <option value="2028-29">2028-29</option>
          <option value="2027-28">2027-28</option>
          <option value="2026-27">2026-27</option>
        </select>
      </div>

      <div className="stats">
        <div className="card">
          <h3>Total Allocated</h3>
          <h2>{money(totalAllocated)}</h2>
        </div>

        <div className="card">
          <h3>Total Spent</h3>
          <h2>{money(totalSpent)}</h2>
        </div>

        <div className="card">
          <h3>Remaining Budget</h3>
          <h2>{money(totalRemaining)}</h2>
        </div>

        <div className="card">
          <h3>Departments</h3>
          <h2>{budgets.length}</h2>
        </div>
      </div>

      <div className="card">
        <h3>Department Budgets</h3>

        <table>
          <thead>
            <tr>
              <th>Department</th>
              <th>Fiscal Year</th>
              <th>Allocated</th>
              <th>Spent</th>
              <th>Remaining</th>
            </tr>
          </thead>

          <tbody>
            {reports.map(r => (
              <tr key={r.id}>
                <td>{r.department}</td>
                <td>{r.fiscalYear}</td>
                <td>{money(r.allocated)}</td>
                <td>{money(r.spent)}</td>
                <td>{money(r.remaining)}</td>
              </tr>
            ))}

            {!reports.length && (
              <tr><td colSpan="5">No budget records found.</td></tr>
            )}
          </tbody>
        </table>
      </div>

      <div className="card">
        <h3>Budget Utilization Report</h3>

        {reports.map(r => (
          <div key={r.id}>
            <p>
              <b>{r.department}</b> — {r.utilizationPercent}% utilized
              ({r.status})
            </p>

            <progress
              value={Number(r.utilizationPercent)}
              max="100"
              style={{ width: '100%', height: '18px' }}
            />
          </div>
        ))}
      </div>

      <div className="card">
        <h3>Expense Records</h3>

        <label>Select Department Budget</label>
        <select
          value={selectedBudget}
          onChange={e => setSelectedBudget(e.target.value)}
        >
          {budgets.map(b => (
            <option key={b.id} value={b.id}>
              {b.department} - {b.fiscalYear}
            </option>
          ))}
        </select>

        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Category</th>
              <th>Amount</th>
              <th>Description</th>
              <th>Source</th>
              <th>Reference</th>
            </tr>
          </thead>

          <tbody>
            {expenses.map(e => (
              <tr key={e.id}>
                <td>{e.id}</td>
                <td>{e.category}</td>
                <td>{money(e.amount)}</td>
                <td>{e.description}</td>
                <td>{e.sourceType}</td>
                <td>{e.sourceRef}</td>
              </tr>
            ))}

            {!expenses.length && (
              <tr><td colSpan="6">No expense records found.</td></tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  )
}
