import { useEffect, useState, type FormEvent } from 'react';
import { ArrowLeftRight, CheckCircle2, Search } from 'lucide-react';
import { bankingApi } from '../api/bankingApi';
import type { AccountLookupResponse, AccountResponse, TransactionTransferResponse } from '../types/banking.types';

const money = (value: number) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);

export default function TransferPage() {
  const [account, setAccount] = useState<AccountResponse | null>(null);
  const [toAccount, setToAccount] = useState('');
  const [amount, setAmount] = useState('');
  const [description, setDescription] = useState('');
  const [transferPin, setTransferPin] = useState('');
  const [recipient, setRecipient] = useState<AccountLookupResponse | null>(null);
  const [loadingLookup, setLoadingLookup] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [result, setResult] = useState<TransactionTransferResponse | null>(null);

  useEffect(() => { bankingApi.getMyAccount().then(setAccount).catch((err) => setError(err.response?.data?.message || 'Không thể tải tài khoản')); }, []);

  const lookup = async () => {
    setRecipient(null); setError('');
    if (!toAccount.trim()) return;
    setLoadingLookup(true);
    try { setRecipient(await bankingApi.lookupAccount(toAccount.trim())); }
    catch (err: any) { setError(err.response?.data?.message || 'Không tìm thấy tài khoản đích'); }
    finally { setLoadingLookup(false); }
  };

  const submit = async (event: FormEvent) => {
    event.preventDefault();
    if (!account) return;
    setLoading(true); setError(''); setResult(null);
    try {
      const value = Number(amount);
      if (!Number.isFinite(value) || value <= 0) throw new Error('Số tiền chuyển không hợp lệ');
      if (!recipient) throw new Error('Vui lòng tra cứu tài khoản nhận');
      if (!/^\d{4,6}$/.test(transferPin)) throw new Error('PIN phải gồm 4 đến 6 chữ số');
      const response = await bankingApi.transfer({ fromAccountNumber: account.accountNumber, toAccountNumber: recipient.accountNumber, amount: value, description, transferPin });
      setResult(response);
      setAccount(await bankingApi.getMyAccount());
      setAmount(''); setDescription(''); setToAccount(''); setRecipient(null); setTransferPin('');
    } catch (err: any) { setError(err.response?.data?.message || err.message || 'Chuyển tiền thất bại'); }
    finally { setLoading(false); }
  };

  return (
    <div className="mx-auto max-w-4xl p-4 md:p-8">
      <div className="mb-6"><p className="text-sm font-medium text-blue-600">Giao dịch</p><h1 className="mt-1 text-2xl font-bold text-slate-900">Chuyển tiền</h1></div>
      <form onSubmit={submit} className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
        {error && <div className="mb-5 rounded-lg bg-red-50 p-3 text-sm text-red-700">{error}</div>}
        {result && <div className="mb-5 rounded-xl border border-emerald-200 bg-emerald-50 p-4 text-emerald-800"><div className="flex items-center gap-2 font-semibold"><CheckCircle2 className="h-5 w-5" />Chuyển tiền thành công</div><p className="mt-2 text-sm">{money(result.amount)} • Mã GD: <span className="font-mono">{result.transactionCode}</span></p></div>}
        <div className="grid gap-6 md:grid-cols-2">
          <div>
            <label className="text-sm font-medium text-slate-700">Tài khoản nguồn</label>
            <div className="mt-2 rounded-xl bg-slate-50 p-4"><p className="font-semibold text-slate-900">{account?.ownerFullName}</p><p className="mt-1 font-mono text-sm text-slate-600">{account?.accountNumber}</p><p className="mt-3 text-sm text-blue-700">Số dư: {money(account?.balance ?? 0)}</p></div>
          </div>
          <div>
            <label className="text-sm font-medium text-slate-700">Tài khoản nhận</label>
            <div className="mt-2 flex gap-2"><input value={toAccount} onChange={(e) => { setToAccount(e.target.value); setRecipient(null); }} placeholder="Nhập số tài khoản" className="min-w-0 flex-1 rounded-xl border border-slate-300 px-3 py-2.5 outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-100" /><button type="button" onClick={lookup} disabled={loadingLookup} className="rounded-xl border border-slate-300 px-3 text-slate-600 hover:bg-slate-50"><Search className="h-5 w-5" /></button></div>
            {recipient && <div className="mt-2 rounded-lg border border-emerald-200 bg-emerald-50 px-3 py-2 text-sm"><span className="text-slate-500">Người nhận: </span><strong className="text-emerald-700">{recipient.fullName}</strong></div>}
          </div>
        </div>
        <div className="mt-6 grid gap-5 md:grid-cols-2">
          <div><label className="text-sm font-medium text-slate-700">Số tiền</label><div className="mt-2 flex rounded-xl border border-slate-300 px-4 focus-within:border-blue-500 focus-within:ring-2 focus-within:ring-blue-100"><input type="number" min="1" step="1000" required value={amount} onChange={(e) => setAmount(e.target.value)} placeholder="0" className="w-full py-3 font-semibold outline-none" /><span className="flex items-center text-sm font-semibold text-slate-500">VND</span></div></div>
          <div><label className="text-sm font-medium text-slate-700">Nội dung chuyển khoản</label><input value={description} onChange={(e) => setDescription(e.target.value)} placeholder="Ví dụ: Chuyển tiền học phí" className="mt-2 w-full rounded-xl border border-slate-300 px-4 py-3 outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-100" /></div>
          <div><label className="text-sm font-medium text-slate-700">PIN chuyển khoản</label><input type="password" inputMode="numeric" autoComplete="off" required minLength={4} maxLength={6} pattern="[0-9]{4,6}" value={transferPin} onChange={(event) => setTransferPin(event.target.value)} placeholder="4 đến 6 chữ số" className="mt-2 w-full rounded-xl border border-slate-300 px-4 py-3 outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-100" /></div>
        </div>
        <button disabled={loading || !recipient} className="mt-6 flex w-full items-center justify-center gap-2 rounded-xl bg-blue-600 py-3 font-semibold text-white hover:bg-blue-700 disabled:opacity-50"><ArrowLeftRight className="h-5 w-5" />{loading ? 'Đang xử lý...' : 'Xác nhận chuyển tiền'}</button>
      </form>
    </div>
  );
}
