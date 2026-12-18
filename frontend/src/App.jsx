
import './App.css'
import { useState } from 'react'

import Dashboard from './components/Dashboard.jsx'
import Citizens from './components/Citizens.jsx'
import Grievances from './components/Grievances.jsx'
import GrievanceDetail from './components/GrievanceDetail.jsx'
import Welfare from './components/Welfare.jsx'
import Budget from './components/Budget.jsx'
import Analytics from './components/Analytics.jsx'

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

  const pages = [
    'Dashboard',
    'Citizens',
    'Grievances',
    'Welfare',
    'Budget',
    'Analytics',
  ]

  return (
    <div className="app">
      <aside className="sidebar">
        <h2>CivicPulse Nexus</h2>
        <p>Citizen Services</p>

        <nav>
          {pages.map((item) => (
            <button
              key={item}
              className={page === item ? 'active' : ''}
              onClick={() => setPage(item)}
            >
              {item}
            </button>
          ))}
        </nav>
      </aside>

      <main className="main-content">
        {page === 'Dashboard' && (
          <Dashboard onOpen={openGrievance} />
        )}

        {page === 'Citizens' && <Citizens />}

        {page === 'Grievances' && (
          <Grievances onOpen={openGrievance} />
        )}

        {page === 'Detail' && (
          <GrievanceDetail
            id={selectedId}
            onBack={goBack}
          />
        )}

        {page === 'Welfare' && <Welfare />}

        {page === 'Budget' && <Budget />}

        {page === 'Analytics' && <Analytics />}
      </main>
    </div>
  )
}
