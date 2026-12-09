import { Building2, LayoutDashboard, ArrowDownToLine, ArrowLeftRight, Clock3, Users, ShieldCheck, User, Network } from 'lucide-react';
import { NavLink, Outlet } from 'react-router-dom';
import { useAuth } from '../features/auth/stores/AuthContext';
import { LogoutButton } from './LogoutBtn';

const userLinks = [
  { to: '/dashboard', label: 'Tổng quan', icon: LayoutDashboard },
  { to: '/deposit', label: 'Nạp tiền', icon: ArrowDownToLine },
  { to: '/transfer', label: 'Chuyển tiền', icon: ArrowLeftRight },
  { to: '/transactions', label: 'Lịch sử', icon: Clock3 },
];

export function MainLayout() {
  const { username, role } = useAuth();
  const homePath = role === 'ADMIN' ? '/admin' : '/dashboard';

  return (
    <div className="min-h-screen bg-slate-50">
      {/* Thanh Header cố định */}
      <header className="sticky top-0 z-30 border-b border-slate-200 bg-white/95 px-4 backdrop-blur md:px-6">
        <div className="mx-auto flex h-16 max-w-7xl items-center justify-between">
          <NavLink to={homePath} className="flex items-center gap-2.5">
            <div className="flex h-9 w-9 items-center justify-center rounded-lg bg-blue-600 text-white">
              <Building2 className="h-5 w-5" />
            </div>
            <span className="whitespace-nowrap text-base font-bold text-slate-800 md:text-lg">Digital Banking</span>
          </NavLink>
          <div className="flex items-center gap-3">
            <div className="hidden items-center gap-2 rounded-full bg-slate-100 px-3 py-1.5 text-sm text-slate-600 sm:flex">
              {role === 'ADMIN' ? (
                <ShieldCheck className="h-4 w-4 text-purple-600" />
              ) : (
                <User className="h-4 w-4 text-blue-600" />
              )}
              <span className="font-semibold text-slate-800">{username}</span>
              <span className="rounded bg-white px-1.5 py-0.5 text-xs font-semibold text-slate-500">
                {role}
              </span>
            </div>

            <LogoutButton />
          </div>
        </div>
      </header>

      <div className="mx-auto flex max-w-7xl">
        {/* Menu điều hướng bên trái cho desktop */}
        <aside className="sticky top-16 hidden h-[calc(100vh-4rem)] w-56 shrink-0 border-r border-slate-200 bg-white p-4 md:block">
          <nav className="space-y-1">
            {role !== 'ADMIN' &&
              userLinks.map(({ to, label, icon: Icon }) => (
                <NavLink
                  key={to}
                  to={to}
                  className={({ isActive }) =>
                    `flex items-center gap-3 rounded-lg px-3 py-2.5 text-sm font-medium transition ${
                      isActive
                        ? 'bg-blue-50 text-blue-700'
                        : 'text-slate-600 hover:bg-slate-50 hover:text-slate-900'
                    }`
                  }
                >
                  <Icon className="h-4 w-4" />
                  {label}
                </NavLink>
              ))}
            {role === 'ADMIN' && (
              <>
                <NavLink to="/admin" end className={({ isActive }) => `flex items-center gap-3 rounded-lg px-3 py-2.5 text-sm font-medium transition ${isActive ? 'bg-slate-800 text-white' : 'text-slate-600 hover:bg-slate-50 hover:text-slate-900'}`}>
                  <Network className="h-4 w-4" />AML Dashboard
                </NavLink>
                <NavLink to="/admin/users" className={({ isActive }) => `flex items-center gap-3 rounded-lg px-3 py-2.5 text-sm font-medium transition ${isActive ? 'bg-slate-800 text-white' : 'text-slate-600 hover:bg-slate-50 hover:text-slate-900'}`}>
                  <Users className="h-4 w-4" />Quản lý người dùng
                </NavLink>
              </>
            )}
          </nav>
        </aside>
        {/* Nội dung các trang con (Dashboard, Admin Users...) sẽ render ở đây */}
        <main className="min-w-0 flex-1">
          <Outlet />
        </main>
      </div>

      {/* Thanh điều hướng cho mobile */}
      {role !== 'ADMIN' && (
        <nav className="fixed bottom-0 left-0 right-0 z-30 grid grid-cols-4 border-t border-slate-200 bg-white px-2 py-1 md:hidden">
          {userLinks.map(({ to, label, icon: Icon }) => (
            <NavLink
              key={to}
              to={to}
              className={({ isActive }) =>
                `flex flex-col items-center gap-1 py-2 text-[10px] ${
                  isActive ? 'text-blue-700' : 'text-slate-500'
                }`
              }
            >
              <Icon className="h-5 w-5" />
              {label}
            </NavLink>
          ))}
        </nav>
      )}
      {role === 'ADMIN' && (
        <nav className="fixed bottom-0 left-0 right-0 z-30 grid grid-cols-2 border-t border-slate-700 bg-[#111820] px-2 py-1 md:hidden">
          <NavLink to="/admin" end className={({ isActive }) => `flex flex-col items-center gap-1 py-2 text-[10px] ${isActive ? 'text-cyan-300' : 'text-slate-400'}`}><Network className="h-5 w-5" />AML Dashboard</NavLink>
          <NavLink to="/admin/users" className={({ isActive }) => `flex flex-col items-center gap-1 py-2 text-[10px] ${isActive ? 'text-cyan-300' : 'text-slate-400'}`}><Users className="h-5 w-5" />Người dùng</NavLink>
        </nav>
      )}
    </div>
  );
}
