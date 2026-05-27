import { useState } from 'react';
import { createWithdrawal, deleteWithdrawal, updateWithdrawal } from '../api/atmClient';
import WithdrawForm from './WithdrawForm';

export default function WithdrawalsCrud({ withdrawals, loading, onChanged, setLoading, setError }) {
  const [editingId, setEditingId] = useState(null);
  const [editName, setEditName] = useState('');

  async function handleWithdraw(customerName, amount) {
    setLoading(true);
    setError(null);
    try {
      await createWithdrawal(customerName, amount);
      await onChanged();
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  async function handleDelete(id) {
    if (!window.confirm('Delete this withdrawal record?')) return;
    setLoading(true);
    setError(null);
    try {
      await deleteWithdrawal(id);
      await onChanged();
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  async function handleSaveEdit(id) {
    setLoading(true);
    setError(null);
    try {
      await updateWithdrawal(id, editName);
      setEditingId(null);
      await onChanged();
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <>
      <WithdrawForm loading={loading} onSubmit={handleWithdraw} />
      <section className="card">
        <h2>Withdrawals (CRUD)</h2>
        {!withdrawals.length ? (
          <p className="muted">No withdrawals yet.</p>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Customer</th>
                  <th>Amount</th>
                  <th>Status</th>
                  <th>Thread</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {withdrawals.map((row) => (
                  <tr key={row.id}>
                    <td>{row.id}</td>
                    <td>
                      {editingId === row.id ? (
                        <input
                          value={editName}
                          onChange={(e) => setEditName(e.target.value)}
                          className="inline-input"
                        />
                      ) : (
                        row.customerName
                      )}
                    </td>
                    <td>${row.amount.toFixed(2)}</td>
                    <td>
                      <span className={row.success ? 'badge success' : 'badge failed'}>
                        {row.success ? 'Success' : 'Failed'}
                      </span>
                    </td>
                    <td className="mono">{row.threadName}</td>
                    <td className="actions-cell">
                      {editingId === row.id ? (
                        <>
                          <button type="button" onClick={() => handleSaveEdit(row.id)} disabled={loading}>Save</button>
                          <button type="button" className="secondary" onClick={() => setEditingId(null)}>Cancel</button>
                        </>
                      ) : (
                        <>
                          <button
                            type="button"
                            className="secondary"
                            onClick={() => { setEditingId(row.id); setEditName(row.customerName); }}
                          >
                            Edit
                          </button>
                          <button type="button" className="danger" onClick={() => handleDelete(row.id)} disabled={loading}>
                            Delete
                          </button>
                        </>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </>
  );
}
