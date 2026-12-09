export interface AccountResponse {
  id: number;
  accountNumber: string;
  balance: number;
  status: string;
  ownerFullName: string;
  username: string;
  createdAt: string;
}

export interface AccountLookupResponse {
  accountNumber: string;
  fullName: string;
}

export type TransactionStatus = 'SUCCESS' | 'COMPLETED' | 'PENDING' | 'FAILED';

export interface TransactionHistoryItem {
  id: number;
  direction: 'IN' | 'OUT';
  fromAccountNumber: string | null;
  toAccountNumber: string | null;
  amount: number;
  status: TransactionStatus;
  createdAt: string;
}

export interface TransactionDepositRequest {
  accountNumber: string;
  amount: number;
}

export interface TransactionDepositResponse {
  status: TransactionStatus;
  ownerFullName: string;
  amount: number;
}

export interface TransactionTransferRequest {
  fromAccountNumber: string;
  toAccountNumber: string;
  amount: number;
  description: string;
  transferPin: string;
}

export interface TransactionTransferResponse {
  status: TransactionStatus;
  transactionCode: string;
  createAt: string;
  fromAccount: string;
  toAccount: string;
  amount: number;
  description: string;
}

export interface SpringPageResponse<T> {
  content: T[];
  totalPages: number;
  totalElements: number;
  size: number;
  number: number;
  first: boolean;
  last: boolean;
}
