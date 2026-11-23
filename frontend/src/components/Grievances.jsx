
import { useEffect, useState } from 'react'
import { grievanceApi } from '../api/api.js'
import { StatusBadge, SlaBadge, ErrorBox } from './Badges.jsx'

export default function Grievances({ onOpen }) {
  const [grievances, setGrievances] = useState([])
  const [status, setStatus] = useState('')
  const [error, setError] = useState(null)
  const [citizenId, setCitizenId] = useState('1')
  const [category, setCategory] = useState('WATER_SUPPLY')
  const [severity, setSeverity] = useState('HIGH')
  const [title, setTitle] = useState('')
  const [description, setDescription] = useState('')
  const [location, setLocation] = useState('')

  function load() {
    grievanceApi.list(status)
      .then(setGrievances)
      .catch(setError)
  }

  useEffect(() => {
    load()
  }, [status])

  async function registerGrievance(e) {
    e.preventDefault()
    setError(null)

    try {
      await grievanceApi.register({
        citizenId: Number(citizenId),
        category,
        severity,
        title,
        description,
        location,
      })

      alert('Grievance registered successfully!')
      setTitle('')
      setDescription('')
      setLocation('')
      load()
    } catch (err) {
      setError(err)
    }
  }

  if (error) return <ErrorBox error={error} />

  return (
    <>
      <h1>Grievance Management</h1>

      <div className="card">
        <h3>Register New Grievance</h3>

        <form onSubmit={registerGrievance}>
          <input
            type="number"
            placeholder="Citizen ID"
            value={citizenId}
            onChange={(e) => setCitizenId(e.target.value)}
            required
          />

          <select value={category} onChange={(e) => setCategory(e.target.value)}>
            <option value="WATER_SUPPLY">Water Supply</option>
            <option value="ROADS">Roads</option>
            <option value="ELECTRICITY">Electricity</option>
            <option value="SANITATION">Sanitation</option>
          </select>

          <select value={severity} onChange={(e) => setSeverity(e.target.value)}>
            <option value="LOW">Low</option>
            <option value="MEDIUM">Medium</option>
            <option value="HIGH">High</option>
            <option value="CRITICAL">Critical</option>
          </select>

          <input
            placeholder="Grievance title"
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            required
          />

          <textarea
            placeholder="Describe the problem"
            value={description}
            onChange={(e) => setDescription(e.target.value)}
            required
          />

          <input
            placeholder="Location"
            value={location}
            onChange={(e) => setLocation(e.target.value)}
            required
          />

          <button type="submit">Register Grievance</button>
        </form>
      </div>

      <div className="card">
        <label>Filter by status: </label>
        <select value={status} onChange={(e) => setStatus(e.target.value)}>
          <option value="">All Grievances</option>
          <option value="REGISTERED">Registered</option>
          <option value="ASSIGNED">Assigned</option>
          <option value="IN_PROGRESS">In Progress</option>
          <option value="RESOLVED">Resolved</option>
          <option value="CLOSED">Closed</option>
          <option value="REJECTED">Rejected</option>
        </select>
      </div>

      <div className="card">
        <h3>Grievance List</h3>
        <table>
          <thead>
            <tr>
              <th>Grievance No.</th>
              <th>Citizen</th>
              <th>Category</th>
              <th>Severity</th>
              <th>Department</th>
              <th>Status</th>
              <th>SLA</th>
              <th>Action</th>
            </tr>
          </thead>
          <tbody>
            {grievances.map((g) => (
              <tr key={g.id}>
                <td>{g.grievanceNumber}</td>
                <td>{g.citizenName}</td>
                <td>{g.category}</td>
                <td>{g.severity}</td>
                <td>{g.departmentName}</td>
                <td><StatusBadge status={g.status} /></td>
                <td><SlaBadge sla={g.slaStatus} /></td>
                <td>
                  <button onClick={() => onOpen(g.id)}>View</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>

        {grievances.length === 0 && <p>No grievances found.</p>}
      </div>
    </>
  )
}
