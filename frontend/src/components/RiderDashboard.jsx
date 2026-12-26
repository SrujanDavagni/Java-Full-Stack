import { useEffect, useState } from 'react';
import { api } from '../api';

export default function RiderDashboard({ user }) {
  const [requests, setRequests] = useState([]);
  const [form, setForm] = useState({
    latitude: '17.3850',
    longitude: '78.4867',
    issueDescription: '',
  });
  const [latestResult, setLatestResult] = useState(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const [chatRequestId, setChatRequestId] = useState('');
  const [chatInput, setChatInput] = useState('');
  const [chatReply, setChatReply] = useState('');
  const [chatLoading, setChatLoading] = useState(false);

  const loadHistory = async () => {
    try {
      const data = await api.getRiderRequests(user.phone);
      setRequests(Array.isArray(data) ? data : []);
      if (!chatRequestId && Array.isArray(data) && data.length > 0) {
        setChatRequestId(String(data[0].id));
      }
    } catch (err) {
      setError(err?.data?.message || 'Failed to load request history.');
    }
  };

  useEffect(() => {
    loadHistory();
  }, [user.phone]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLatestResult(null);
    setLoading(true);
    try {
      const res = await api.createRequest({
        riderPhone: user.phone,
        latitude: parseFloat(form.latitude),
        longitude: parseFloat(form.longitude),
        issueDescription: form.issueDescription,
      });
      setLatestResult(res);
      setForm({ ...form, issueDescription: '' });
      await loadHistory();
    } catch (err) {
      setError(err?.data?.message || 'Failed to create service request.');
    } finally {
      setLoading(false);
    }
  };

  const handleCancel = async (id) => {
    setError('');
    try {
      await api.cancelRequest(id);
      await loadHistory();
    } catch (err) {
      setError(err?.data?.message || 'Failed to cancel request.');
    }
  };

  const handleChat = async (e) => {
    e.preventDefault();
    if (!chatRequestId || !chatInput.trim()) return;
    setChatLoading(true);
    setChatReply('');
    try {
      const res = await api.chat(Number(chatRequestId), chatInput);
      setChatReply(typeof res === 'string' ? res : res?.reply || res?.response || JSON.stringify(res));
    } catch {
      setChatReply('Could not reach BikeAssist AI. Make sure Ollama is running.');
    } finally {
      setChatLoading(false);
    }
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 20 }}>
      {error && <div style={styles.error}>{error}</div>}

      <div style={styles.card}>
        <h2 style={{ marginTop: 0 }}>Request Roadside Assistance</h2>
        <form onSubmit={handleSubmit} style={styles.form}>
          <div style={{ display: 'flex', gap: 10 }}>
            <input
              placeholder="Latitude"
              value={form.latitude}
              onChange={(e) => setForm({ ...form, latitude: e.target.value })}
              required
              style={{ ...styles.input, flex: 1 }}
            />
            <input
              placeholder="Longitude"
              value={form.longitude}
              onChange={(e) => setForm({ ...form, longitude: e.target.value })}
              required
              style={{ ...styles.input, flex: 1 }}
            />
          </div>
          <textarea
            placeholder="Describe your bike issue (e.g., flat rear tire, smoke from engine)..."
            value={form.issueDescription}
            onChange={(e) => setForm({ ...form, issueDescription: e.target.value })}
            required
            rows={3}
            style={styles.input}
          />
          <button type="submit" disabled={loading} style={styles.primaryBtn}>
            {loading ? 'Submitting & Triaging...' : 'Submit Request'}
          </button>
        </form>

        {latestResult && (
          <div style={styles.successBox}>
            <strong>Request Submitted!</strong>
            <pre style={{ margin: '8px 0 0', fontSize: 12, overflowX: 'auto' }}>
              {JSON.stringify(latestResult, null, 2)}
            </pre>
          </div>
        )}
      </div>

      <div style={styles.card}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <h2 style={{ margin: 0 }}>My Requests ({user.phone})</h2>
          <button onClick={loadHistory} style={styles.secondaryBtn}>Refresh</button>
        </div>

        {requests.length === 0 ? (
          <p style={{ color: '#64748b' }}>No requests yet.</p>
        ) : (
          <div style={{ display: 'flex', flexDirection: 'column', gap: 10, marginTop: 12 }}>
            {requests.map((req) => (
              <div key={req.id} style={styles.row}>
                <div>
                  <strong>#{req.id} — {req.issueDescription}</strong>
                  <div style={{ fontSize: 13, color: '#475569', marginTop: 4 }}>
                    Severity: <b>{req.issueSeverity}</b> | Mode: <b>{req.serviceMode}</b> | Status:{' '}
                    <b>{req.status}</b> | Extra Charge: <b>₹{req.extraCharge ?? 0}</b>
                  </div>
                </div>
                {req.status !== 'COMPLETED' && req.status !== 'CANCELLED' && (
                  <button onClick={() => handleCancel(req.id)} style={styles.dangerBtn}>
                    Cancel
                  </button>
                )}
              </div>
            ))}
          </div>
        )}
      </div>

      <div style={styles.card}>
        <h2 style={{ marginTop: 0 }}>BikeAssist AI Chat</h2>
        <form onSubmit={handleChat} style={{ display: 'flex', gap: 10, flexWrap: 'wrap' }}>
          <select
            value={chatRequestId}
            onChange={(e) => setChatRequestId(e.target.value)}
            style={{ ...styles.input, minWidth: 160 }}
          >
            <option value="">Select request...</option>
            {requests.map((r) => (
              <option key={r.id} value={r.id}>
                #{r.id} ({r.issueSeverity})
              </option>
            ))}
          </select>
          <input
            placeholder="Ask a safety or troubleshooting question..."
            value={chatInput}
            onChange={(e) => setChatInput(e.target.value)}
            style={{ ...styles.input, flex: 1, minWidth: 220 }}
          />
          <button type="submit" disabled={chatLoading || !chatRequestId} style={styles.primaryBtn}>
            {chatLoading ? 'Thinking...' : 'Ask AI'}
          </button>
        </form>
        {chatReply && (
          <div style={{ ...styles.successBox, marginTop: 12, whiteSpace: 'pre-wrap' }}>
            {chatReply}
          </div>
        )}
      </div>
    </div>
  );
}

const styles = {
  card: { background: '#fff', border: '1px solid #e2e8f0', borderRadius: 10, padding: 20, boxShadow: '0 1px 4px rgba(0,0,0,0.04)' },
  form: { display: 'flex', flexDirection: 'column', gap: 10 },
  input: { padding: '9px 12px', borderRadius: 6, border: '1px solid #cbd5e1', fontSize: 14 },
  primaryBtn: { background: '#2563eb', color: '#fff', border: 'none', padding: '9px 16px', borderRadius: 6, cursor: 'pointer', fontWeight: 600 },
  secondaryBtn: { background: '#f1f5f9', color: '#0f172a', border: '1px solid #cbd5e1', padding: '6px 12px', borderRadius: 6, cursor: 'pointer' },
  dangerBtn: { background: '#dc2626', color: '#fff', border: 'none', padding: '6px 12px', borderRadius: 6, cursor: 'pointer' },
  row: { display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: 12, border: '1px solid #e2e8f0', borderRadius: 8, background: '#f8fafc' },
  error: { background: '#fee2e2', color: '#991b1b', padding: '10px 14px', borderRadius: 8 },
  successBox: { marginTop: 12, background: '#eff6ff', border: '1px solid #bfdbfe', color: '#1e3a8a', padding: 12, borderRadius: 8, fontSize: 14 },
};