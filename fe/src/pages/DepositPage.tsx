import { useEffect, useState, type FormEvent } from 'react';
import { ArrowDownToLine, CheckCircle2 } from 'lucide-react';
import { bankingApi } from '../api/bankingApi';
import type { AccountResponse } from '../types/banking.types';

const money = (value: number) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);

export default function DepositPage() {
  const [account, setAccount] = useState<AccountResponse | null>(null);
  const [amount, setAmount] = useState('');
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  useEffect(() => {
    bankingApi.getMyAccount().then(setAccount).catch((err) => setError(err.response?.data?.message || 'Không thể tải tài khoản'));
  }, []);

  const submit = async (event: FormEvent) => {
    event.preventDefault();
    if (!account) return;
    setLoading(true); setError(''); setMessage('');
    try {
      const value = Number(amount);
      if (!Number.isFinite(value) || value <= 0) throw new Error('Số tiền nạp không hợp lệ');
      await bankingApi.deposit({ accountNumber: account.accountNumber, amount: value });
      setMessage(`Nạp thành công ${money(value)} vào tài khoản.`);
      setAmount('');
      setAccount(await bankingApi.getMyAccount());
    } catch (err: any) {
      setError(err.response?.data?.message || err.message || 'Nạp tiền thất bại');
    } finally { setLoading(false); }
  };

  return (
    <div className="mx-auto max-w-3xl p-4 md:p-8">
      <div className="mb-6"><p className="text-sm font-medium text-blue-600">Giao dịch</p><h1 className="mt-1 text-2xl font-bold text-slate-900">Nạp tiền</h1></div>
      <div className="grid gap-5 md:grid-cols-[1fr_280px]">
        <form onSubmit={submit} className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
          {message && <div className="mb-4 flex items-center gap-2 rounded-lg bg-emerald-50 p-3 text-sm text-emerald-700"><CheckCircle2 className="h-4 w-4" />{message}</div>}
          {error && <div className="mb-4 rounded-lg bg-red-50 p-3 text-sm text-red-700">{error}</div>}
          <label className="block text-sm font-medium text-slate-700">Số tiền nạp</label>
          <div className="mt-2 flex items-center rounded-xl border border-slate-300 px-4 focus-within:border-blue-500 focus-within:ring-2 focus-within:ring-blue-100">
            <input type="number" min="1" step="1000" required value={amount} onChange={(e) => setAmount(e.target.value)} placeholder="0" className="w-full py-3 text-lg font-semibold outline-none" />
            <span className="text-sm font-semibold text-slate-500">VND</span>
          </div>
          <div className="mt-3 flex gap-2">{[100000, 500000, 1000000].map((value) => <button type="button" key={value} onClick={() => setAmount(String(value))} className="rounded-lg border border-slate-200 px-3 py-2 text-xs font-medium text-slate-600 hover:border-blue-300 hover:text-blue-600">{money(value)}</button>)}</div>
          <button disabled={loading || !account} className="mt-6 flex w-full items-center justify-center gap-2 rounded-xl bg-blue-600 py-3 font-semibold text-white hover:bg-blue-700 disabled:opacity-50"><ArrowDownToLine className="h-5 w-5" />{loading ? 'Đang nạp...' : 'Xác nhận nạp tiền'}</button>
        </form>
        <aside className="h-fit rounded-2xl border border-slate-200 bg-slate-50 p-5"><p className="text-sm text-slate-500">Tài khoản nhận</p><p className="mt-2 font-bold text-slate-900">{account?.ownerFullName}</p><p className="mt-1 font-mono text-sm text-slate-600">{account?.accountNumber}</p><div className="mt-5 border-t border-slate-200 pt-4"><p className="text-sm text-slate-500">Số dư hiện tại</p><p className="mt-1 text-lg font-bold text-blue-700">{money(account?.balance ?? 0)}</p></div></aside>
      </div>
    </div>
  );
}
