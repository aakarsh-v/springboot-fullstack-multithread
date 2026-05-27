export default function ResultsTable({ results, title = 'Withdrawal results' }) {
  if (!results?.length) {
    return (
      <section className="card">
        <h2>{title}</h2>
        <p className="muted">No results to display.</p>
      </section>
    );
  }

  return (
    <section className="card">
      <h2>{title}</h2>
      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Customer</th>
              <th>Amount</th>
              <th>Status</th>
              <th>Message</th>
              <th>Thread</th>
              <th>Balance after</th>
            </tr>
          </thead>
          <tbody>
            {results.map((row, index) => (
              <tr key={row.id ?? `${row.customerName}-${index}`}>
                <td>{row.id ?? '—'}</td>
                <td>{row.customerName}</td>
                <td>${row.amount.toFixed(2)}</td>
                <td>
                  <span className={row.success ? 'badge success' : 'badge failed'}>
                    {row.success ? 'Success' : 'Failed'}
                  </span>
                </td>
                <td className="message-cell">{row.message}</td>
                <td className="mono">{row.threadName}</td>
                <td>${row.balanceAfter.toFixed(2)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </section>
  );
}
