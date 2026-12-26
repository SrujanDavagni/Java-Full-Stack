import { useState } from 'react';
import Auth from './components/Auth';
import RiderDashboard from './components/RiderDashboard';
import MechanicDashboard from './components/MechanicDashboard';

export default function App() {
  const [user, setUser] = useState(() => {
    const saved = localStorage.getItem('bikeassist_user');
    return saved ? JSON.parse(saved) : null;
  });
  const [view, setView] = useState('rider');

  const handleLogout = () => {
    localStorage.removeItem('bikeassist_user');
    setUser(null);
  };

  return (
    <div style={{ fontFamily: 'system-ui, sans-serif', minHeight: '100vh', background: '#f8fafc', color: '#0f172a' }}>
      <header style={styles.header}>
        <h1 style={{ margin: 0, fontSize: 20 }}>BikeAssist</h1>
        <nav style={styles.nav}>
          <button onClick={() => setView('rider')} style={view === 'rider' ? styles.activeTab : styles.tab}>
            Rider View
          </button>
          <button onClick={() => setView('mechanic')} style={view === 'mechanic' ? styles.activeTab : styles.tab}>
            Mechanic View
          </button>
          {user && (
            <button onClick={handleLogout} style={styles.logoutBtn}>
              Logout ({user.name})
            </button>
          )}
        </nav>
      </header>

      <main style={{ maxWidth: 960, margin: '0 auto', padding: 20 }}>
        {view === 'rider' && !user ? (
          <Auth onAuthSuccess={setUser} />
        ) : view === 'rider' ? (
          <RiderDashboard user={user} />
        ) : (
          <MechanicDashboard />
        )}
      </main>
    </div>
  );
}

const styles = {
  header: { display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '14px 24px', background: '#1e293b', color: '#fff' },
  nav: { display: 'flex', gap: 10, alignItems: 'center' },
  tab: { background: 'transparent', color: '#cbd5e1', border: '1px solid #475569', padding: '6px 12px', borderRadius: 6, cursor: 'pointer' },
  activeTab: { background: '#2563eb', color: '#fff', border: '1px solid #2563eb', padding: '6px 12px', borderRadius: 6, cursor: 'pointer' },
  logoutBtn: { background: '#dc2626', color: '#fff', border: 'none', padding: '6px 12px', borderRadius: 6, cursor: 'pointer' },
};