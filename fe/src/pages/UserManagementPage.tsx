import { useEffect, useState, type FormEvent } from 'react';
import { Search, ShieldCheck, UnlockKeyhole, UserRoundCog } from 'lucide-react';
import { adminApi } from '../api/adminApi';
import type { SpringPageResponse, UserListItem } from '../types/user.types';

export default function UserManagementPage() {
  const [data, setData] = useState<SpringPageResponse<UserListItem> | null>(null);
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [query, setQuery] = useState('');
  const [appliedQuery, setAppliedQuery] = useState('');
  const [actionUser, setActionUser] = useState<number | null>(null);
  const [notice, setNotice] = useState('');
  const [reloadKey, setReloadKey] = useState(0);

  useEffect(() => {
    const fetchUsers = async () => {
      try {
        setLoading(true);
        setError('');
        const res = await adminApi.getUsers(page, 10, appliedQuery);
        setData(res);
      } catch (err: any) {
        setError(err.response?.status === 403 
          ? 'Bạn không có quyền ADMIN để xem danh sách này.' 
          : 'Không thể tải danh sách người dùng.');
      } finally {
        setLoading(false);
      }
    };
    fetchUsers();
  }, [page, appliedQuery, reloadKey]);

  const search = (event: FormEvent) => {
    event.preventDefault();
    setPage(0);
    setAppliedQuery(query.trim());
  };

  const toggleStatus = async (id: number, status: string) => {
    setActionUser(id); setNotice(''); setError('');
    try {
      await adminApi.updateStatus(id, status === 'ACTIVE' ? 'LOCKED' : 'ACTIVE');
      setNotice(status === 'ACTIVE' ? 'Đã khóa tài khoản người dùng.' : 'Đã mở khóa tài khoản người dùng.');
      setReloadKey((key) => key + 1);
    } catch (cause) {
      const err = cause as { response?: { data?: { message?: string } } };
      setError(err.response?.data?.message || 'Không thể cập nhật trạng thái người dùng.');
    } finally { setActionUser(null); }
  };

  const unlockTransfer = async (id: number) => {
    setActionUser(id); setNotice(''); setError('');
    try {
      await adminApi.unlockTransfer(id);
      setNotice('Đã mở khóa chuyển khoản và đặt lại số lần nhập PIN sai.');
      setReloadKey((key) => key + 1);
    } catch (cause) {
      const err = cause as { response?: { data?: { message?: string } } };
      setError(err.response?.data?.message || 'Không thể mở khóa chuyển khoản.');
    } finally { setActionUser(null); }
  };

  if (loading) return <div className="p-6">Đang tải dữ liệu...</div>;
  if (error) return <div className="p-6 text-red-600">{error}</div>;

  return (
    <div className="mx-auto max-w-[1500px] p-4 text-slate-100 md:p-8">
      <div className="flex flex-wrap items-end justify-between gap-4 border-b border-slate-700 pb-5">
        <div><p className="text-xs font-semibold uppercase tracking-wider text-cyan-400">Operations</p><h1 className="mt-2 text-2xl font-semibold text-white">Quản lý người dùng</h1></div>
        <span className="text-sm text-slate-400">{data?.totalElements ?? 0} hồ sơ</span>
      </div>

      <form onSubmit={search} className="my-5 flex max-w-xl gap-2">
        <div className="flex min-w-0 flex-1 items-center gap-2 border border-slate-600 bg-[#17212a] px-3"><Search className="h-4 w-4 shrink-0 text-slate-400" /><input aria-label="Tìm người dùng" value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Username, họ tên, điện thoại, số tài khoản" className="min-w-0 flex-1 bg-transparent py-2.5 text-sm text-white outline-none placeholder:text-slate-500" /></div>
        <button className="bg-cyan-500 px-4 text-sm font-semibold text-slate-950 hover:bg-cyan-400">Tìm</button>
      </form>
      {notice && <p role="status" className="mb-4 border border-emerald-900 bg-emerald-950/40 px-4 py-3 text-sm text-emerald-200">{notice}</p>}
      {error && <p role="alert" className="mb-4 border border-red-900 bg-red-950/40 px-4 py-3 text-sm text-red-200">{error}</p>}

      <div className="overflow-x-auto border border-slate-700">
        <table className="min-w-[1100px] w-full divide-y divide-slate-800 text-sm">
          <thead className="bg-[#1b2731]">
            <tr>
              <th className="px-4 py-3 text-left font-medium text-slate-400">Tài khoản / Họ tên</th>
              <th className="px-4 py-3 text-left font-medium text-slate-400">Email / Điện thoại</th>
              <th className="px-4 py-3 text-left font-medium text-slate-400">Vai trò</th>
              <th className="px-4 py-3 text-left font-medium text-slate-400">Ngân hàng</th>
              <th className="px-4 py-3 text-left font-medium text-slate-400">PIN chuyển tiền</th>
              <th className="px-4 py-3 text-left font-medium text-slate-400">Trạng thái</th>
              <th className="px-4 py-3 text-left font-medium text-slate-400">Thao tác</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-800 bg-[#141e27]">
            {data?.content.map((user) => (
              <tr key={user.id} className="hover:bg-slate-800/50">
                <td className="px-4 py-3"><p className="font-medium text-white">{user.username}</p><p className="mt-1 text-xs text-slate-400">{user.fullName}</p></td>
                <td className="px-4 py-3 text-slate-300">
                  <div>{user.email || '—'}</div>
                  <div className="mt-1 text-xs text-slate-500">{user.phone}</div>
                </td>
                <td className="px-4 py-3">
                  <span className={`inline-flex items-center gap-1 px-2 py-1 text-xs font-semibold ${
                    user.role === 'ADMIN' ? 'bg-amber-400/10 text-amber-300' : 'bg-cyan-400/10 text-cyan-300'
                  }`}>
                    {user.role === 'ADMIN' && <ShieldCheck className="h-3 w-3" />}
                    {user.role}
                  </span>
                </td>
                <td className="px-4 py-3 text-xs">
                  {user.accountNumber ? <><p className="font-mono text-slate-200">{user.accountNumber}</p><p className="mt-1 text-slate-400">{new Intl.NumberFormat('vi-VN').format(user.balance ?? 0)} VND</p></> : <span className="text-slate-500">Không có tài khoản ngân hàng</span>}
                </td>
                <td className="px-4 py-3 text-xs">
                  {user.transferLocked ? (
                    <span className="font-medium text-red-300">Đang khóa · {user.pinFailCount} lần sai</span>
                  ) : (
                    <span className="text-emerald-300">Bình thường · {user.pinFailCount} lần sai</span>
                  )}
                </td>
                <td className="px-4 py-3"><span className={`text-xs ${user.status === 'ACTIVE' ? 'text-emerald-300' : 'text-red-300'}`}>{user.status}</span></td>
                <td className="px-4 py-3"><div className="flex flex-wrap gap-2">
                  {user.transferLocked && <button disabled={actionUser === user.id} onClick={() => unlockTransfer(user.id)} className="inline-flex items-center gap-1 border border-amber-700 px-2.5 py-1.5 text-xs text-amber-200 hover:bg-amber-950/40 disabled:opacity-50"><UnlockKeyhole className="h-3.5 w-3.5" />Mở khóa chuyển</button>}
                  {user.role !== 'ADMIN' && <button disabled={actionUser === user.id} onClick={() => toggleStatus(user.id, user.status)} className="inline-flex items-center gap-1 border border-slate-600 px-2.5 py-1.5 text-xs text-slate-200 hover:bg-slate-700 disabled:opacity-50"><UserRoundCog className="h-3.5 w-3.5" />{user.status === 'ACTIVE' ? 'Khóa user' : 'Mở khóa user'}</button>}
                </div></td>
              </tr>
            ))}
            {!data?.content.length && <tr><td colSpan={7} className="px-4 py-10 text-center text-slate-500">Không tìm thấy người dùng phù hợp.</td></tr>}
          </tbody>
        </table>
      </div>

      {/* Điều hướng phân trang */}
      <div className="flex items-center justify-between mt-4">
        <span className="text-sm text-slate-400">
          Trang {(data?.number ?? 0) + 1} / {data?.totalPages ?? 1}
        </span>
        <div className="space-x-2">
          <button
            disabled={data?.first}
            onClick={() => setPage((p) => p - 1)}
            className="border border-slate-600 px-3 py-1.5 text-slate-300 disabled:opacity-40"
          >
            Trước
          </button>
          <button
            disabled={data?.last}
            onClick={() => setPage((p) => p + 1)}
            className="border border-slate-600 px-3 py-1.5 text-slate-300 disabled:opacity-40"
          >
            Sau
          </button>
        </div>
      </div>
    </div>
  );
}