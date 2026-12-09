import type { SpringPageResponse, UserListItem } from '../types/user.types';
import axiosClient from '../config/axiosClient';

export interface AdminStats {
  totalUsers: number;
  totalAccounts: number;
  completedTransactions: number;
  totalVolume: number;
  transferLockedUsers: number;
  suspiciousNodes: number;
}

export interface AmlNode {
  accountId: number;
  accountNumber: string;
  fullName: string;
  username: string;
  userId: number;
  pagerankScore: number;
  inDegree: number;
  outDegree: number;
  totalReceived: number;
  totalSent: number;
  riskLabel: 'CENTRAL_HUB' | 'LAYERING_MULE' | 'CYCLE_SUSPECT' | 'NORMAL';
  analyzedAt: string;
}

export interface AmlGraph {
  nodes: AmlNode[];
  edges: { source: number; target: number; amount: number; transactionCount: number }[];
}

export const adminApi = {
  getUsers: async (page = 0, size = 10, query = '') => {
    const res = await axiosClient.get<SpringPageResponse<UserListItem>>('/admin/users', {
      params: { page, size, query: query || undefined },
    });
    return res.data;
  },
  getStats: async () => (await axiosClient.get<AdminStats>('/admin/stats')).data,
  unlockTransfer: async (userId: number) => axiosClient.patch(`/admin/users/${userId}/unlock-transfer`),
  updateStatus: async (userId: number, status: 'ACTIVE' | 'LOCKED') =>
    axiosClient.patch(`/admin/users/${userId}/status`, { status }),
  simulate: async (normalTxCount: number, includeLaunderingPatterns: boolean) =>
    (await axiosClient.post<{ generatedTransactions: number; generatedAccounts: number; message: string }>(
      '/admin/aml/simulate', { normalTxCount, includeLaunderingPatterns },
    )).data,
  runPageRank: async () => (await axiosClient.post<number>('/admin/aml/run-pagerank')).data,
  getTopNodes: async (limit = 20) => (await axiosClient.get<AmlNode[]>('/admin/aml/top-nodes', { params: { limit } })).data,
  getGraph: async (topN = 20, depth = 2) =>
    (await axiosClient.get<AmlGraph>('/admin/aml/graph', { params: { topN, depth } })).data,
};