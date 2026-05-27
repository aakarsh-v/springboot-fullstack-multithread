import { useState } from 'react';
import { runDemo } from '../api/atmClient';
import ThreadTimeline from './ThreadTimeline';
import ExecutionOrderList from './ExecutionOrderList';
import ResultsTable from './ResultsTable';

export default function DemoRunner({ onDemoComplete, loading, setLoading, setError }) {
  const [demoData, setDemoData] = useState(null);
  const [status, setStatus] = useState('');

  async function handleRunDemo() {
    setLoading(true);
    setError(null);
    setStatus('Starting 5 threads (Alice, Bob, Carol, Dave, Eve)…');
    setDemoData(null);
    try {
      const data = await runDemo();
      setDemoData(data);
      setStatus(
        `Done in parallel — ${data.results.filter((r) => r.success).length} succeeded, `
        + `${data.results.filter((r) => !r.success).length} failed. Lock: ${data.lockStrategy}`,
      );
      onDemoComplete(data);
    } catch (err) {
      setError(err.message);
      setStatus('');
    } finally {
      setLoading(false);
    }
  }

  return (
    <>
      <section className="card demo-section">
        <h2>Multi-threaded demo</h2>
        <p className="muted">
          Runs five withdrawals concurrently against your account using a thread pool on the server.
        </p>
        <button type="button" className="primary" onClick={handleRunDemo} disabled={loading}>
          {loading ? 'Running demo…' : 'Run demo'}
        </button>
        {status && <p className="demo-status">{status}</p>}
        {demoData && (
          <p className="demo-summary">
            Balance: ${demoData.initialBalance.toFixed(2)} → ${demoData.finalBalance.toFixed(2)}
          </p>
        )}
      </section>
      {demoData && (
        <>
          <ThreadTimeline timeline={demoData.timeline} />
          <ExecutionOrderList timeline={demoData.timeline} />
          <ResultsTable results={demoData.results} title="Demo results" />
        </>
      )}
    </>
  );
}
