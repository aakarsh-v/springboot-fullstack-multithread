export default function BalanceCard({ balance, loading, onRefresh, onReset }) {
  return (
    <section className="card balance-card">
      <h2>Account Balance</h2>
      <p className="balance-amount">
        {loading ? '…' : `$${balance != null ? balance.toLocaleString(undefined, { minimumFractionDigits: 2, maximumFractionDigits: 2 }) : '—'}`}
      </p>
      <div className="button-row">
        <button type="button" onClick={onRefresh} disabled={loading}>
          Refresh
        </button>
        <button type="button" className="secondary" onClick={onReset} disabled={loading}>
          Reset to 10,000
        </button>
      </div>
    </section>
  );
}
