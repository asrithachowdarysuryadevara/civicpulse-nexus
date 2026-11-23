import { useState } from 'react'
import Dashboard from './components/Dashboard.jsx'
import Citizens from './components/Citizens.jsx'
import Grievances from './components/Grievances.jsx'
import GrievanceDetail from './components/GrievanceDetail.jsx'

export default function App() {
  const [page, setPage] = useState('Dashboard')
  const [selectedId, setSelectedId] = useState(null)

  function openGrievance(id) {
    setSelectedId(id)
    setPage('Detail')
  }

  function goBack() {
    setSelectedId(null)
    setPage('Grievances')
  }

  return (
    <div className="app">
      <aside className="sidebar">
        <h2>CivicPulse Nexus</h2>
        <p>Citizen Services</p>

        <button onClick={() => setPage('Dashboard')}>Dashboard</button>
        <button onClick={() => setPage('Citizens')}>Citizens</button>
        <button onClick={() => setPage('Grievances')}>Grievances</button>
      </aside>

      <main className="main-content">
        {page === 'Dashboard' && <Dashboard onOpen={openGrievance} />}
        {page === 'Citizens' && <Citizens />}
        {page === 'Grievances' && <Grievances onOpen={openGrievance} />}
        {page === 'Detail' && (
          <GrievanceDetail id={selectedId} onBack={goBack} />
        )}
      </main>
    </div>
  )
}