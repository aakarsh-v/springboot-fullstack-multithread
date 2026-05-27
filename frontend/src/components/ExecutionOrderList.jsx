export default function ExecutionOrderList({ timeline }) {
  if (!timeline?.length) return null;

  const sorted = [...timeline].sort((a, b) => a.executionOrder - b.executionOrder);

  return (
    <section className="card">
      <h2>Database execution order</h2>
      <p className="muted">
        Order in which withdrawals acquired the account row lock (1 = first to complete at DB).
      </p>
      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Order</th>
              <th>Customer</th>
              <th>Thread</th>
              <th>Duration</th>
              <th>Status</th>
            </tr>
          </thead>
          <tbody>
            {sorted.map((row) => (
              <tr key={`order-${row.executionOrder}-${row.customerName}`}>
                <td>{row.executionOrder}</td>
                <td>{row.customerName}</td>
                <td className="mono">{row.threadName}</td>
                <td>{row.durationMs} ms</td>
                <td>
                  <span className={row.success ? 'badge success' : 'badge failed'}>
                    {row.success ? 'Success' : 'Failed'}
                  </span>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  );
}
