import { useCallback, useEffect, useState } from 'react';
import { getMyAccount, getWithdrawals, updateMyAccount } from '../api/atmClient';
import { useAuth } from '../context/AuthContext';
import BalanceCard from '../components/BalanceCard';
import ConcurrencyExplainer from '../components/ConcurrencyExplainer';
import DemoRunner from '../components/DemoRunner';
import WithdrawalsCrud from '../components/WithdrawalsCrud';
import UsersAdminPanel from '../components/UsersAdminPanel';

export default function Dashboard() {
  const { user, logout, isAdmin } = useAuth();
  const [balance, setBalance] = useState(null);
  const [withdrawals, setWithdrawals] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const loadData = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const [account, list] = await Promise.all([getMyAccount(), getWithdrawals()]);
      setBalance(account.balance);
      setWithdrawals(list);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadData();
  }, [loadData]);

  async function handleReset() {
    setLoading(true);
    setError(null);
    try {
      const account = await updateMyAccount(10000);
      setBalance(account.balance);
      await loadData();
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  function handleDemoComplete(data) {
    setBalance(data.finalBalance);
    loadData();
  }

  return (
    <div className="app">
      <header className="app-header">
        <div>
          <h1>ATM Withdrawal</h1>
          <p className="subtitle">
            Logged in as <strong>{user.username}</strong> ({user.role}) — per-user account in MySQL with JWT security.
          </p>
        </div>
        <button type="button" className="secondary" onClick={logout}>Log out</button>
      </header>

      {error && <div className="error-banner" role="alert">{error}</div>}

      <BalanceCard balance={balance} loading={loading} onRefresh={loadData} onReset={handleReset} />

      <ConcurrencyExplainer />

      <DemoRunner
        onDemoComplete={handleDemoComplete}
        loading={loading}
        setLoading={setLoading}
        setError={setError}
      />

      <WithdrawalsCrud
        withdrawals={withdrawals}
        loading={loading}
        onChanged={loadData}
        setLoading={setLoading}
        setError={setError}
      />

      {isAdmin && <UsersAdminPanel setError={setError} />}
    </div>
  );
}
