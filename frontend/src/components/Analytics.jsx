
import { useEffect, useState } from 'react'

const API = 'http://localhost:8087/api/reports'

export default function Analytics() {
  const [summary, setSummary] = useState(null)
  const [departments, setDepartments] = useState([])
  const [trend, setTrend] = useState([])
  const [error, setError] = useState('')

  async function loadReports() {
    try {
      const [summaryRes, departmentRes, trendRes] = await Promise.all([
        fetch(`${API}/summary`),
        fetch(`${API}/departments`),
        fetch(`${API}/trend?days=7`)
      ])

      if (!summaryRes.ok || !departmentRes.ok || !trendRes.ok) {
        throw new Error('Unable to load reports')
      }

      setSummary(await summaryRes.json())
      setDepartments(await departmentRes.json())
      setTrend(await trendRes.json())
      setError('')
    } catch (err) {
      setError('Could not connect to Reporting Service. Check whether port 8087 is running.')
    }
  }

  useEffect(() => {
    loadReports()
    const timer = setInterval(loadReports, 30000)
    return () => clearInterval(timer)
  }, [])

  function exportReport() {
    window.open(`${API}/export`, '_blank')
  }

  if (error) return <div className="page"><h2>Analytics</h2><p>{error}</p><button onClick={loadReports}>Retry</button></div>
  if (!summary) return <div className="page"><h2>Loading Analytics...</h2></div>

  const cards = [
    ['Citizen Satisfaction', `${summary.citizenSatisfaction}/5`],
    ['Service SLA', `${summary.serviceSla}%`],
    ['Revenue Collected', `₹${summary.revenueCollected}`],
    ['Welfare Disbursed', `₹${summary.welfareDisbursed}`],
    ['Grievances Filed', summary.grievancesFiled],
    ['Grievances Resolved', summary.grievancesResolved],
    ['Resolution Rate', `${summary.resolutionRate}%`],
    ['Average Resolution Time', `${summary.mttrHours} hours`],
    ['Grievances Escalated', summary.grievancesEscalated],
    ['Applications Submitted', summary.applicationsSubmitted],
    ['Certificates Issued', summary.certificatesIssued]
  ]

  return (
    <div className="page">
      <div style={{display:'flex', justifyContent:'space-between', alignItems:'center', flexWrap:'wrap', gap:'12px'}}>
        <div>
          <h1>Analytics & Reports</h1>
          <p>Overall performance of CivicPulse Nexus</p>
        </div>
        <button onClick={exportReport}>Export CSV</button>
      </div>

      <h2>Key Performance Indicators</h2>
      <div style={{display:'grid', gridTemplateColumns:'repeat(auto-fit,minmax(190px,1fr))', gap:'16px'}}>
        {cards.map(([label, value]) => (
          <div key={label} style={{background:'#fff', padding:'20px', borderRadius:'12px', boxShadow:'0 2px 8px #0001'}}>
            <p style={{color:'#666', margin:0}}>{label}</p>
            <h2 style={{marginBottom:0, color:'#2457a7'}}>{value}</h2>
          </div>
        ))}
      </div>

      <h2 style={{marginTop:'30px'}}>Department Performance</h2>
      <div style={{overflowX:'auto'}}>
        <table style={{width:'100%', borderCollapse:'collapse', background:'#fff'}}>
          <thead>
            <tr>
              <th style={{padding:'12px', textAlign:'left'}}>Department</th>
              <th>Filed</th>
              <th>Resolved</th>
              <th>SLA %</th>
            </tr>
          </thead>
          <tbody>
            {departments.map((d) => (
              <tr key={d.department}>
                <td style={{padding:'12px'}}>{d.department}</td>
                <td style={{textAlign:'center'}}>{d.filed}</td>
                <td style={{textAlign:'center'}}>{d.resolved}</td>
                <td style={{textAlign:'center'}}>{d.slaPercent}%</td>
              </tr>
            ))}
            {departments.length === 0 && <tr><td colSpan="4" style={{padding:'15px'}}>No department data available</td></tr>}
          </tbody>
        </table>
      </div>

      <h2 style={{marginTop:'30px'}}>7-Day Grievance Trend</h2>
      <div style={{overflowX:'auto', background:'#fff', padding:'16px', borderRadius:'12px'}}>
        {trend.map((item) => (
          <div key={item.date} style={{display:'grid', gridTemplateColumns:'110px 1fr 1fr', gap:'12px', padding:'10px', borderBottom:'1px solid #eee'}}>
            <strong>{item.date}</strong>
            <span>Filed: {item.filed}</span>
            <span>Resolved: {item.resolved}</span>
          </div>
        ))}
      </div>
    </div>
  )
}
