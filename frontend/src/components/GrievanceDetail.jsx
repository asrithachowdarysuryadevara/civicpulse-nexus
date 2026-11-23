import { useEffect, useState } from 'react'
import { grievanceApi } from '../api/api.js'
import { StatusBadge, SlaBadge, ErrorBox } from './Badges.jsx'

export default function GrievanceDetail({ id, onBack }) {
  const [grievance, setGrievance] = useState(null)
  const [history, setHistory] = useState([])
  const [error, setError] = useState(null)
  const [officer, setOfficer] = useState('')
  const [department, setDepartment] = useState('')
  const [remarks, setRemarks] = useState('')
  const [newStatus, setNewStatus] = useState('')
  const [resolutionNotes, setResolutionNotes] = useState('')

  function load() {
    Promise.all([grievanceApi.get(id), grievanceApi.history(id)])
      .then(([g, h]) => {
        setGrievance(g)
        setHistory(h)
        setNewStatus(g.status)
      })
      .catch(setError)
  }

  useEffect(() => {
    load()
  }, [id])

  async function assign() {
    try {
      await grievanceApi.assign(id, {
        officerName: officer,
        department,
        remarks,
      })
      setRemarks('')
      load()
    } catch (e) {
      setError(e)
    }
  }

  async function updateStatus() {
    try {
      await grievanceApi.status(id, {
        status: newStatus,
        remarks,
        resolutionNotes,
        performedBy: 'admin',
      })
      setRemarks('')
      load()
    } catch (e) {
      setError(e)
    }
  }

  async function escalate() {
    try {
      await grievanceApi.escalate(id, remarks || 'Manual escalation')
      setRemarks('')
      load()
    } catch (e) {
      setError(e)
    }
  }

  if (error) return <ErrorBox error={error} />
  if (!grievance) return <p>Loading grievance...</p>

  return (
    <>
      <button onClick={onBack}>Back</button>
      <h1>{grievance.grievanceNumber}</h1>

      <div className="card">
        <h3>Grievance Details</h3>
        <p>Citizen: {grievance.citizenName}</p>
        <p>Category: {grievance.category}</p>
        <p>Severity: {grievance.severity}</p>
        <p>Title: {grievance.title}</p>
        <p>Description: {grievance.description}</p>
        <p>Location: {grievance.location}</p>
        <p>Status: <StatusBadge status={grievance.status} /></p>
        <p>Department: {grievance.departmentName}</p>
        <p>Officer: {grievance.assignedOfficer || 'Not assigned'}</p>
        <p>SLA: <SlaBadge sla={grievance.slaStatus} /></p>
        <p>Escalation Level: {grievance.escalationLevel}</p>
      </div>

      <div className="card">
        <h3>Assign Officer</h3>
        <input placeholder="Officer name" value={officer} onChange={(e) => setOfficer(e.target.value)} />
        <input placeholder="Department" value={department} onChange={(e) => setDepartment(e.target.value)} />
        <input placeholder="Remarks" value={remarks} onChange={(e) => setRemarks(e.target.value)} />
        <button onClick={assign}>Assign</button>
      </div>

      <div className="card">
        <h3>Update Status</h3>
        <select value={newStatus} onChange={(e) => setNewStatus(e.target.value)}>
          <option value="REGISTERED">Registered</option>
          <option value="ASSIGNED">Assigned</option>
          <option value="IN_PROGRESS">In Progress</option>
          <option value="RESOLVED">Resolved</option>
          <option value="CLOSED">Closed</option>
          <option value="REJECTED">Rejected</option>
        </select>
        <input placeholder="Remarks" value={remarks} onChange={(e) => setRemarks(e.target.value)} />
        <textarea
          placeholder="Resolution notes (required when resolving)"
          value={resolutionNotes}
          onChange={(e) => setResolutionNotes(e.target.value)}
        />
        <button onClick={updateStatus}>Update Status</button>
      </div>

      <div className="card">
        <h3>Escalation</h3>
        <button onClick={escalate}>Escalate Grievance</button>
      </div>

      <div className="card">
        <h3>Grievance History</h3>
        {history.map((h, i) => (
          <p key={h.id || i}>
            {h.action} - {h.remarks} - {h.performedBy}
          </p>
        ))}
      </div>
    </>
  )
}