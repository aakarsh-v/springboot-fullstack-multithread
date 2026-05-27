import { useState } from 'react';

export default function WithdrawForm({ loading, onSubmit }) {
  const [customerName, setCustomerName] = useState('');
  const [amount, setAmount] = useState('');

  function handleSubmit(e) {
    e.preventDefault();
    if (!customerName.trim() || !amount) return;
    onSubmit(customerName.trim(), amount);
    setAmount('');
  }

  return (
    <section className="card">
      <h2>Manual Withdrawal</h2>
      <form className="withdraw-form" onSubmit={handleSubmit}>
        <label>
          Customer name
          <input
            type="text"
            value={customerName}
            onChange={(e) => setCustomerName(e.target.value)}
            placeholder="e.g. Frank"
            disabled={loading}
          />
        </label>
        <label>
          Amount
          <input
            type="number"
            min="0.01"
            step="0.01"
            value={amount}
            onChange={(e) => setAmount(e.target.value)}
            placeholder="e.g. 500"
            disabled={loading}
          />
        </label>
        <button type="submit" disabled={loading || !customerName.trim() || !amount}>
          Withdraw
        </button>
      </form>
    </section>
  );
}
