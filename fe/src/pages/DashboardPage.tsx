import { useEffect, useState } from 'react';
import { ArrowDownToLine, ArrowLeftRight, Clock3, CreditCard, Eye, EyeOff } from 'lucide-react';
import { Link } from 'react-router-dom';
import { bankingApi } from '../api/bankingApi';
import type { AccountResponse } from '../types/banking.types';

const money = (value: number) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);

export default function DashboardPage() {
  const [account, setAccount] = useState<AccountResponse | null>(null);
  const [showBalance, setShowBalance] = useState(true);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    bankingApi.getMyAccount()
      .then(setAccount)
      .catch((err) => setError(err.response?.data?.message || 'Không thể tải thông tin tài khoản'))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <div className="p-8 text-slate-500">Đang tải tài khoản...</div>;
  if (error) return <div className="m-6 rounded-xl border border-red-200 bg-red-50 p-4 text-red-700">{error}</div>;
  if (!account) return <div className="mx-auto max-w-4xl p-8"><p className="text-sm font-medium text-blue-600">Tài khoản ngân hàng</p><h1 className="mt-2 text-2xl font-semibold text-slate-900">Chưa có tài khoản</h1><p className="mt-3 text-slate-600">Tài khoản hiện tại không được liên kết với tài khoản ngân hàng.</p></div>;

  return (
    <div className="mx-auto max-w-6xl p-4 md:p-8">
      <div className="mb-6">
        <p className="text-sm font-medium text-blue-600">Tổng quan tài khoản</p>
        <h1 className="mt-1 text-2xl font-bold text-slate-900">Xin chào, {account?.ownerFullName}</h1>
      </div>

      <div className="grid gap-5 lg:grid-cols-3">
        <section className="relative overflow-hidden rounded-2xl bg-gradient-to-br from-blue-600 to-indigo-700 p-6 text-white shadow-lg lg:col-span-2">
          <div className="absolute -right-12 -top-12 h-44 w-44 rounded-full border-[28px] border-white/10" />
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-2 text-blue-100"><CreditCard className="h-5 w-5" />Tài khoản chính</div>
            <button onClick={() => setShowBalance((value) => !value)} className="rounded-lg p-2 text-blue-100 hover:bg-white/10" aria-label="Ẩn số dư">
              {showBalance ? <EyeOff className="h-5 w-5" /> : <Eye className="h-5 w-5" />}
            </button>
          </div>
          <p className="mt-8 text-sm text-blue-100">Số dư khả dụng</p>
          <p className="mt-1 text-4xl font-bold tracking-tight">{showBalance ? money(account?.balance ?? 0) : '••••••••'}</p>
          <div className="mt-8 flex items-end justify-between">
            <div><p className="text-xs text-blue-200">Số tài khoản</p><p className="mt-1 font-mono text-lg font-semibold">{account?.accountNumber}</p></div>
            <span className="rounded-full bg-emerald-400/20 px-3 py-1 text-xs font-semibold text-emerald-100">{account?.status}</span>
          </div>
        </section>

        <section className="grid gap-3 sm:grid-cols-3 lg:grid-cols-1">
          <Link to="/deposit" className="flex items-center gap-4 rounded-xl border border-slate-200 bg-white p-4 shadow-sm transition hover:-translate-y-0.5 hover:border-blue-200 hover:shadow-md">
            <span className="rounded-lg bg-emerald-50 p-3 text-emerald-600"><ArrowDownToLine className="h-5 w-5" /></span>
            <div><p className="font-semibold text-slate-800">Nạp tiền</p><p className="text-xs text-slate-500">Tăng số dư tài khoản</p></div>
          </Link>
          <Link to="/transfer" className="flex items-center gap-4 rounded-xl border border-slate-200 bg-white p-4 shadow-sm transition hover:-translate-y-0.5 hover:border-blue-200 hover:shadow-md">
            <span className="rounded-lg bg-blue-50 p-3 text-blue-600"><ArrowLeftRight className="h-5 w-5" /></span>
            <div><p className="font-semibold text-slate-800">Chuyển tiền</p><p className="text-xs text-slate-500">Chuyển đến tài khoản khác</p></div>
          </Link>
          <Link to="/transactions" className="flex items-center gap-4 rounded-xl border border-slate-200 bg-white p-4 shadow-sm transition hover:-translate-y-0.5 hover:border-blue-200 hover:shadow-md">
            <span className="rounded-lg bg-violet-50 p-3 text-violet-600"><Clock3 className="h-5 w-5" /></span>
            <div><p className="font-semibold text-slate-800">Lịch sử</p><p className="text-xs text-slate-500">Xem giao dịch gần đây</p></div>
          </Link>
        </section>
      </div>
    </div>
  );
}
