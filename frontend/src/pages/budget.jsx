import { useCallback, useEffect, useState } from 'react';
import ApiErrorAlert from '../components/ApiErrorAlert.jsx';
import { getMyTrips } from '../api/trips.js';
import { createBudget, getBudgetByTripId, updateBudget } from '../api/budget.js';
import { createExpense, deleteExpense, getExpensesByTripId, updateExpense } from '../api/expenses.js';
import '../styles/PlannerModules.css';

const today = () => new Date().toISOString().slice(0, 10);
const emptyExpense = () => ({ title: '', category: 'FOOD', amount: '', date: today(), notes: '' });
const money = (value) => `₹${Number(value || 0).toLocaleString('en-IN', { maximumFractionDigits: 2 })}`;

export default function BudgetPage() {
  const [trips, setTrips] = useState([]); const [tripId, setTripId] = useState(''); const [budget, setBudget] = useState(null); const [expenses, setExpenses] = useState([]);
  const [loading, setLoading] = useState(true); const [error, setError] = useState(null); const [saving, setSaving] = useState(false); const [notice, setNotice] = useState('');
  const [budgetAmount, setBudgetAmount] = useState(''); const [expense, setExpense] = useState(emptyExpense()); const [editingId, setEditingId] = useState(null);

  const loadTripData = useCallback(async (selectedTripId) => {
    if (!selectedTripId) { setBudget(null); setExpenses([]); return; }
    setLoading(true); setError(null);
    const [budgetResult, expensesResult] = await Promise.allSettled([getBudgetByTripId(selectedTripId), getExpensesByTripId(selectedTripId)]);
    if (budgetResult.status === 'fulfilled') { setBudget(budgetResult.value); setBudgetAmount(String(budgetResult.value.totalBudget)); } else { setBudget(null); setBudgetAmount(''); if (budgetResult.reason?.status !== 404) setError(budgetResult.reason); }
    if (expensesResult.status === 'fulfilled') setExpenses(expensesResult.value); else { setExpenses([]); setError(expensesResult.reason); }
    setLoading(false);
  }, []);
  const loadTrips = useCallback(async () => { setLoading(true); try { const data = await getMyTrips(); setTrips(data); const firstId = data[0]?.id; setTripId(firstId ? String(firstId) : ''); if (firstId) await loadTripData(firstId); else setLoading(false); } catch (requestError) { setError(requestError); setLoading(false); } }, [loadTripData]);
  useEffect(() => { void loadTrips(); }, [loadTrips]);

  const selectTrip = (value) => { setTripId(value); setNotice(''); setEditingId(null); setExpense(emptyExpense()); void loadTripData(value); };
  const saveBudget = async (event) => { event.preventDefault(); const totalBudget = Number(budgetAmount); if (!(totalBudget > 0)) return setError({ message: 'Budget must be greater than zero.' }); setSaving(true); setError(null); try { const next = budget ? await updateBudget(budget.id, { totalBudget }) : await createBudget({ tripId: Number(tripId), totalBudget }); setBudget(next); setBudgetAmount(String(next.totalBudget)); setNotice(`Budget ${budget ? 'updated' : 'created'} successfully.`); } catch (requestError) { setError(requestError); } finally { setSaving(false); } };
  const saveExpense = async (event) => { event.preventDefault(); const amount = Number(expense.amount); if (!expense.title.trim() || !(amount > 0) || !expense.date) return setError({ message: 'Enter a title, a positive amount, and a date.' }); setSaving(true); setError(null); try { const payload = { ...expense, tripId: Number(tripId), amount, notes: expense.notes || null }; await (editingId ? updateExpense(editingId, payload) : createExpense(payload)); setExpense(emptyExpense()); setEditingId(null); setNotice(`Expense ${editingId ? 'updated' : 'added'} successfully.`); await loadTripData(tripId); } catch (requestError) { setError(requestError); } finally { setSaving(false); } };
  const editExpense = (item) => { setEditingId(item.id); setExpense({ title: item.title, category: item.category, amount: String(item.amount), date: item.date, notes: item.notes || '' }); };
  const removeExpense = async (id) => { if (!window.confirm('Delete this expense?')) return; setSaving(true); setError(null); try { await deleteExpense(id); setNotice('Expense deleted successfully.'); await loadTripData(tripId); } catch (requestError) { setError(requestError); } finally { setSaving(false); } };
  const status = !budget ? 'Not set' : Number(budget.remainingBudget) < 0 ? 'Over budget' : Number(budget.totalSpent) === 0 ? 'Ready to spend' : 'On track';

  return <main className="planner-page"><header className="planner-header"><div><p>Trip budget planner</p><h1>Budget & Expenses</h1></div><label>Trip <select value={tripId} onChange={(e) => selectTrip(e.target.value)} disabled={!trips.length}><option value="">{trips.length ? 'Select a trip' : 'No trips available'}</option>{trips.map((trip) => <option key={trip.id} value={trip.id}>{trip.tripName} — {trip.destinationName}</option>)}</select></label></header>
    {error && <><ApiErrorAlert error={error} className="planner-error" /><button className="planner-button secondary" type="button" onClick={() => void (tripId ? loadTripData(tripId) : loadTrips())}>Retry</button></>}{notice && <p className="planner-success">{notice}</p>}
    {loading ? <div className="planner-state">Loading budget details…</div> : !tripId ? <div className="planner-state">Create a trip first to manage its budget and expenses.</div> : <>
      <section className="planner-grid"><article className="planner-card"><span>Total Budget</span><strong>{money(budget?.totalBudget)}</strong></article><article className="planner-card"><span>Total Expenses</span><strong>{money(budget?.totalSpent)}</strong></article><article className={`planner-card ${Number(budget?.remainingBudget) < 0 ? 'status-over' : 'status-good'}`}><span>Remaining · {status}</span><strong>{money(budget?.remainingBudget)}</strong></article></section>
      <form className="planner-form" onSubmit={saveBudget}><label className="wide">{budget ? 'Update Budget' : 'Create Budget'}<input type="number" min="0.01" step="0.01" value={budgetAmount} onChange={(e) => setBudgetAmount(e.target.value)} placeholder="Enter total budget" required /></label><button className="planner-button" disabled={saving}>{saving ? 'Saving…' : budget ? 'Update Budget' : 'Create Budget'}</button></form>
      <section className="planner-section"><h2>{editingId ? 'Edit Expense' : 'Add Expense'}</h2><form className="planner-form" onSubmit={saveExpense}><label>Title<input value={expense.title} onChange={(e) => setExpense({ ...expense, title: e.target.value })} required /></label><label>Category<select value={expense.category} onChange={(e) => setExpense({ ...expense, category: e.target.value })}>{['TRANSPORT','HOTEL','FOOD','SHOPPING','ACTIVITIES','MISCELLANEOUS'].map((category) => <option key={category}>{category}</option>)}</select></label><label>Amount<input type="number" min="0.01" step="0.01" value={expense.amount} onChange={(e) => setExpense({ ...expense, amount: e.target.value })} required /></label><label>Date<input type="date" value={expense.date} onChange={(e) => setExpense({ ...expense, date: e.target.value })} required /></label><label className="wide">Description<input value={expense.notes} onChange={(e) => setExpense({ ...expense, notes: e.target.value })} maxLength="500" /></label><div className="planner-actions"><button className="planner-button" disabled={saving}>{saving ? 'Saving…' : editingId ? 'Save Expense' : 'Add Expense'}</button>{editingId && <button className="planner-button secondary" type="button" onClick={() => { setEditingId(null); setExpense(emptyExpense()); }}>Cancel</button>}</div></form></section>
      <section className="planner-section planner-list"><h2>Expenses</h2>{expenses.length ? <table className="expense-table"><thead><tr><th>Category</th><th>Amount</th><th>Date</th><th>Description</th><th>Actions</th></tr></thead><tbody>{expenses.map((item) => <tr key={item.id}><td>{item.category}</td><td>{money(item.amount)}</td><td>{item.date}</td><td>{item.title}{item.notes ? ` — ${item.notes}` : ''}</td><td><div className="planner-actions"><button className="planner-button secondary" onClick={() => editExpense(item)} disabled={saving}>Edit</button><button className="planner-button danger" onClick={() => void removeExpense(item.id)} disabled={saving}>Delete</button></div></td></tr>)}</tbody></table> : <div className="planner-state">No expenses yet. Add your first expense above.</div>}</section>
    </>}</main>;
}
