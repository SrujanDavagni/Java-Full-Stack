import { useEffect, useState } from 'react';
import { api } from '../api';

export default function MechanicDashboard() {
  const [mechanics, setMechanics] = useState([]);
  const [selectedMechanicId, setSelectedMechanicId] = useState('');
  const [requests, setRequests] = useState([]);
  const [error, setError] = useState('');

  const loadData = async () => {
    setError('');
    try {
      const [mechs, reqs] = await Promise.all([api.getMechanics(), api.getAllRequests()]);
      setMechanics(Array.isArray(mechs) ? mechs : []);
      setRequests(Array.isArray(reqs) ? reqs : []);
      if (!selectedMechanicId && Array.isArray(mechs) && mechs.length > 0) {
        setSelectedMechanicId(String(mechs[0].id));
      }
    } catch (err) {
      setError(err?.data?.message || 'Failed to load mechanics or requests.');
    }
  };

  useEffect(() => {
    loadData();
  }, []);

  const handleAction = async (action, requestId) => {
    setError('');
    try {
      if (action === 'accept') await api.acceptRequest(requestId, selectedMechanicId);
      if (action === 'reject') await api.rejectRequest(requestId, selectedMechanicId);
      if (action === 'complete') await api.completeRequest(requestId);
      await loadData();
    } catch (err) {
      setError(err?.data?.message || `Action "${action}" failed.`);
    }
  };

  return (
    <div style={styles.card}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 10 }}>
        <h2 style={{ margin: 0 }}>Mechanic Dashboard</h2>
        <div style={{ display: 'flex', gap: 10, alignItems: 'center' }}>
          <label style={{ fontSize: 14 }}>Acting as:</label>
          <select
            value={selectedMechanicId}
            onChange={(e) => setSelectedMechanicId(e.target.value)}
            style={styles.input}
          >
            {mechanics.map((m) => (
              <option key={m.id} value={m.id}>
                #{m.id} {m.name} ({m.available ? 'Available' : 'Busy'})
              </option>
            ))}
          </select>
          <button onClick={loadData} style={styles.secondaryBtn}>Refresh</button>
        </div>
      </div>

      {error && <div style={styles.error}>{error}</div>}

      <div style={{ display: 'flex', flexDirection: 'column', gap: 10, marginTop: 16 }}>
        {requests.length === 0 ? (
          <p style={{ color: '#64748b' }}>No service requests found.</p>
        ) : (
          requests.map((req) => (
            <div key={req.id} style={styles.row}>
              <div>
                <strong>#{req.id} — {req.issueDescription}</strong>
                <div style={{ fontSize: 13, color: '#475569', marginTop: 4 }}>
                  Rider: <b>{req.riderName || req.riderPhone}</b> | Severity: <b>{req.issueSeverity}</b> | Status:{' '}
                  <b>{req.status}</b> | Assigned Mechanic: <b>{req.assignedMechanicId ?? 'None'}</b>
                </div>
              </div>
              <div style={{ display: 'flex', gap: 8 }}>
                {(req.status === 'PENDING' || req.status === 'TOWING_REQUIRED') && (
                  <>
                    <button onClick={() => handleAction('accept', req.id)} style={styles.acceptBtn}>
                      Accept
                    </button>
                    <button onClick={() => handleAction('reject', req.id)} style={styles.rejectBtn}>
                      Reject
                    </button>
                  </>
                )}
                {req.status === 'ACCEPTED' && (
                  <button onClick={() => handleAction('complete', req.id)} style={styles.completeBtn}>
                    Complete
                  </button>
                )}
              </div>
            </div>
          ))
        )}
      </div>
    </div>
  );
}

const styles = {
  card: { background: '#fff', border: '1px solid #e2e8f0', borderRadius: 10, padding: 20, boxShadow: '0 1px 4px rgba(0,0,0,0.04)' },
  input: { padding: '7px 10px', borderRadius: 6, border: '1px solid #cbd5e1', fontSize: 14 },
  secondaryBtn: { background: '#f1f5f9', color: '#0f172a', border: '1px solid #cbd5e1', padding: '7px 12px', borderRadius: 6, cursor: 'pointer' },
  row: { display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 10, padding: 12, border: '1px solid #e2e8f0', borderRadius: 8, background: '#f8fafc' },
  acceptBtn: { background: '#16a34a', color: '#fff', border: 'none', padding: '6px 12px', borderRadius: 6, cursor: 'pointer' },
  rejectBtn: { background: '#ea580c', color: '#fff', border: 'none', padding: '6px 12px', borderRadius: 6, cursor: 'pointer' },
  completeBtn: { background: '#2563eb', color: '#fff', border: 'none', padding: '6px 12px', borderRadius: 6, cursor: 'pointer' },
  error: { marginTop: 12, background: '#fee2e2', color: '#991b1b', padding: '10px 14px', borderRadius: 8 },
};