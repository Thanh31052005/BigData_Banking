import axiosClient from '../config/axiosClient';
import type {
  AccountLookupResponse,
  AccountResponse,
  SpringPageResponse,
  TransactionDepositRequest,
  TransactionDepositResponse,
  TransactionHistoryItem,
  TransactionTransferRequest,
  TransactionTransferResponse,
} from '../types/banking.types';

export const bankingApi = {
  getMyAccount: async (): Promise<AccountResponse | null> => {
    const res = await axiosClient.get<AccountResponse>('/account/me');
    return res.data ?? null;
  },

  lookupAccount: async (accountNumber: string): Promise<AccountLookupResponse> => {
    const res = await axiosClient.get<AccountLookupResponse>('/account/lookup', {
      params: { accountNumber },
    });
    return res.data;
  },

  deposit: async (data: TransactionDepositRequest): Promise<TransactionDepositResponse> => {
    const res = await axiosClient.post<TransactionDepositResponse>('/transaction/deposit', data);
    return res.data;
  },

  transfer: async (data: TransactionTransferRequest): Promise<TransactionTransferResponse> => {
    const res = await axiosClient.post<TransactionTransferResponse>('/transaction/transfer', data);
    return res.data;
  },

  getHistory: async (page = 0, size = 10): Promise<SpringPageResponse<TransactionHistoryItem>> => {
    const res = await axiosClient.get<SpringPageResponse<TransactionHistoryItem>>('/transaction/history', {
      params: { page, size, sort: 'createdAt,desc' },
    });
    return res.data;
  },
};
