import { LogOut } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../features/auth/stores/AuthContext';

export function LogoutButton() {
  const { logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    // 1. Xóa token và reset AuthContext
    logout();

    // 2. Điều hướng về trang đăng nhập và xóa lịch sử trang cũ (replace: true)
    // để người dùng không bấm nút Back trên trình duyệt quay lại trang bảo mật được
    navigate('/login', { replace: true });
  };

  return (
    <button
      onClick={handleLogout}
      aria-label="Đăng xuất"
      title="Đăng xuất"
      className="flex shrink-0 items-center gap-2 rounded-lg px-2 py-2 text-sm font-medium text-red-600 transition hover:bg-red-50 sm:px-3"
    >
      <LogOut className="w-4 h-4" />
      <span className="hidden sm:inline">Đăng xuất</span>
    </button>
  );
}