import { useEffect, useState } from 'react';
import { ArrowDownLeft, ArrowUpRight, ChevronLeft, ChevronRight, RefreshCw } from 'lucide-react';
import { bankingApi } from '../api/bankingApi';
import type { SpringPageResponse, TransactionHistoryItem } from '../types/banking.types';

const money = (value: number) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);
const dateFormat = (value: string) => new Date(value).toLocaleString('vi-VN', { dateStyle: 'medium', timeStyle: 'short' });

export default function TransactionHistoryPage() {
  const [data, setData] = useState<SpringPageResponse<TransactionHistoryItem> | null>(null);
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const load = async () => {
    setLoading(true); setError('');
    try { setData(await bankingApi.getHistory(page, 10)); }
    catch (err: any) { setError(err.response?.data?.message || 'Không thể tải lịch sử giao dịch'); }
    finally { setLoading(false); }
  };

  useEffect(() => { load(); }, [page]);

  return (
    <div className="mx-auto max-w-6xl p-4 md:p-8">
      <div className="mb-6 flex items-end justify-between">
        <div><p className="text-sm font-medium text-blue-600">Tài khoản</p><h1 className="mt-1 text-2xl font-bold text-slate-900">Lịch sử giao dịch</h1></div>
        <button onClick={load} className="flex items-center gap-2 rounded-lg border border-slate-200 bg-white px-3 py-2 text-sm font-medium text-slate-600 hover:bg-slate-50"><RefreshCw className="h-4 w-4" />Làm mới</button>
      </div>
      {error && <div className="mb-4 rounded-lg border border-red-200 bg-red-50 p-4 text-sm text-red-700">{error}</div>}
      <div className="overflow-hidden rounded-2xl border border-slate-200 bg-white shadow-sm">
        <div className="overflow-x-auto">
          <table className="min-w-full text-sm">
            <thead className="border-b border-slate-200 bg-slate-50 text-left text-xs uppercase tracking-wide text-slate-500"><tr><th className="px-5 py-3">Giao dịch</th><th className="px-5 py-3">Tài khoản</th><th className="px-5 py-3">Thời gian</th><th className="px-5 py-3">Trạng thái</th><th className="px-5 py-3 text-right">Số tiền</th></tr></thead>
            <tbody className="divide-y divide-slate-100">
              {loading ? <tr><td colSpan={5} className="px-5 py-12 text-center text-slate-500">Đang tải dữ liệu...</td></tr> : data?.content.map((item) => {
                const incoming = item.direction === 'IN';
                return <tr key={item.id} className="hover:bg-slate-50"><td className="px-5 py-4"><div className="flex items-center gap-3"><span className={`rounded-lg p-2 ${incoming ? 'bg-emerald-50 text-emerald-600' : 'bg-blue-50 text-blue-600'}`}>{incoming ? <ArrowDownLeft className="h-4 w-4" /> : <ArrowUpRight className="h-4 w-4" />}</span><span className="font-semibold text-slate-800">{incoming ? 'Tiền vào' : 'Tiền ra'}</span></div></td><td className="px-5 py-4 font-mono text-xs text-slate-600">{incoming ? item.fromAccountNumber : item.toAccountNumber}</td><td className="px-5 py-4 text-slate-600">{dateFormat(item.createdAt)}</td><td className="px-5 py-4"><span className={`rounded-full px-2.5 py-1 text-xs font-semibold ${item.status === 'SUCCESS' ? 'bg-emerald-50 text-emerald-700' : 'bg-amber-50 text-amber-700'}`}>{item.status}</span></td><td className={`px-5 py-4 text-right font-bold ${incoming ? 'text-emerald-600' : 'text-slate-900'}`}>{incoming ? '+' : '-'}{money(item.amount)}</td></tr>;
              })}
              {!loading && data?.content.length === 0 && <tr><td colSpan={5} className="px-5 py-12 text-center text-slate-500">Chưa có giao dịch nào</td></tr>}
            </tbody>
          </table>
        </div>
        <div className="flex items-center justify-between border-t border-slate-200 px-5 py-3"><span className="text-sm text-slate-500">Tổng: {data?.totalElements ?? 0} giao dịch</span><div className="flex items-center gap-2"><button disabled={data?.first} onClick={() => setPage((p) => p - 1)} className="rounded-lg border border-slate-200 p-2 text-slate-600 disabled:opacity-40"><ChevronLeft className="h-4 w-4" /></button><span className="text-sm font-medium text-slate-600">{page + 1}/{Math.max(data?.totalPages ?? 1, 1)}</span><button disabled={data?.last} onClick={() => setPage((p) => p + 1)} className="rounded-lg border border-slate-200 p-2 text-slate-600 disabled:opacity-40"><ChevronRight className="h-4 w-4" /></button></div></div>
      </div>
    </div>
  );
}
