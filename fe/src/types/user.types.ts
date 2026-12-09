export interface UserListItem {
  id: number;
  username: string;
  fullName: string;
  email: string;
  phone: string;
  role: 'ADMIN' | 'USER';
  status: string;
  createdAt: string;
  pinFailCount: number;
  transferLocked: boolean;
  accountId: number | null;
  accountNumber: string | null;
  balance: number | null;
  accountStatus: string | null;
}

export interface SpringPageResponse<T> {
  content: T[];
  totalPages: number;
  totalElements: number;
  size: number;
  number: number; // Trang hiện tại (bắt đầu từ 0 giống Spring Boot)
  first: boolean;
  last: boolean;
}