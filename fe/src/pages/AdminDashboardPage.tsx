import { useEffect, useMemo, useState, type PointerEvent, type WheelEvent } from 'react';
import { Activity, AlertTriangle, ArrowDownToLine, ArrowUpRight, Database, LoaderCircle, Network, Play, RefreshCw, ShieldAlert, X } from 'lucide-react';
import { adminApi, type AmlGraph, type AmlNode, type AdminStats } from '../api/adminApi';

const money = (value: number) => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND', maximumFractionDigits: 0 }).format(value ?? 0);
const riskLabels: Record<AmlNode['riskLabel'], string> = {
  CENTRAL_HUB: 'CENTRAL_HUB',
  LAYERING_MULE: 'LAYERING_MULE',
  CYCLE_SUSPECT: 'CYCLE_SUSPECT',
  NORMAL: 'NORMAL',
};
const riskColors: Record<AmlNode['riskLabel'], string> = {
  CENTRAL_HUB: '#ef4444',
  LAYERING_MULE: '#f59e0b',
  CYCLE_SUSPECT: '#fbbf24',
  NORMAL: '#38bdf8',
};

function NetworkGraph({ graph, focus, onFocus }: { graph: AmlGraph; focus: number | null; onFocus: (id: number) => void }) {
  const [positions, setPositions] = useState<Record<number, { x: number; y: number }>>({});
  const [zoom, setZoom] = useState(1);
  const [dragging, setDragging] = useState<number | null>(null);
  const [hovered, setHovered] = useState<number | null>(null);

  useEffect(() => {
    const centerX = 440;
    const centerY = 230;
    const radius = Math.min(175, 45 + graph.nodes.length * 3);
    setPositions(Object.fromEntries(graph.nodes.map((node, index) => {
      const angle = (index / Math.max(graph.nodes.length, 1)) * Math.PI * 2 - Math.PI / 2;
      return [node.accountId, { x: centerX + Math.cos(angle) * radius, y: centerY + Math.sin(angle) * radius }];
    })));
  }, [graph.nodes]);

  const visible = useMemo(() => {
    if (focus === null) return { nodes: graph.nodes, edges: graph.edges };
    const visited = new Set([focus]);
    let frontier = new Set([focus]);
    for (let depth = 0; depth < 2; depth++) {
      const next = new Set<number>();
      graph.edges.forEach((edge) => {
        if (frontier.has(edge.source)) next.add(edge.target);
        if (frontier.has(edge.target)) next.add(edge.source);
      });
      next.forEach((id) => visited.add(id));
      frontier = next;
    }
    return {
      nodes: graph.nodes.filter((node) => visited.has(node.accountId)),
      edges: graph.edges.filter((edge) => visited.has(edge.source) && visited.has(edge.target)),
    };
  }, [focus, graph]);

  const maxScore = Math.max(...visible.nodes.map((node) => node.pagerankScore), 0.0001);
  const moveNode = (event: PointerEvent<SVGSVGElement>) => {
    if (dragging === null) return;
    const bounds = event.currentTarget.getBoundingClientRect();
    const x = ((event.clientX - bounds.left) / bounds.width) * 880;
    const y = ((event.clientY - bounds.top) / bounds.height) * 460;
    setPositions((previous) => ({ ...previous, [dragging]: { x, y } }));
  };
  const handleWheel = (event: WheelEvent<SVGSVGElement>) => {
    event.preventDefault();
    setZoom((current) => Math.min(1.7, Math.max(0.75, current + (event.deltaY < 0 ? 0.08 : -0.08))));
  };

  return (
    <div className="relative overflow-hidden border border-slate-700 bg-[#101820]">
      <div className="absolute left-3 top-3 z-10 flex gap-1 rounded border border-slate-700 bg-[#17232d] p-1">
        <button aria-label="Thu nhỏ đồ thị" title="Thu nhỏ" onClick={() => setZoom((value) => Math.max(0.75, value - 0.1))} className="h-8 w-8 text-slate-300 hover:bg-slate-700">−</button>
        <button aria-label="Phóng to đồ thị" title="Phóng to" onClick={() => setZoom((value) => Math.min(1.7, value + 0.1))} className="h-8 w-8 text-slate-300 hover:bg-slate-700">+</button>
        <button aria-label="Bỏ lọc nút" title="Hiện toàn đồ thị" onClick={() => onFocus(-1)} className="h-8 w-8 text-slate-300 hover:bg-slate-700"><RefreshCw className="mx-auto h-4 w-4" /></button>
      </div>
      <svg viewBox={`0 0 ${880 / zoom} ${460 / zoom}`} className="h-[420px] w-full touch-none md:h-[500px]" onPointerMove={moveNode} onPointerUp={() => setDragging(null)} onPointerLeave={() => setDragging(null)} onWheel={handleWheel} role="img" aria-label="Đồ thị dòng tiền">
        <defs>
          <marker id="cash-arrow" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse"><path d="M 0 0 L 10 5 L 0 10 z" fill="#718096" /></marker>
        </defs>
        <g>
          {visible.edges.map((edge) => {
            const source = positions[edge.source];
            const target = positions[edge.target];
            if (!source || !target) return null;
            return <line key={`${edge.source}-${edge.target}`} x1={source.x} y1={source.y} x2={target.x} y2={target.y} stroke="#718096" strokeOpacity="0.55" strokeWidth={Math.min(4, 1 + Math.log10(edge.transactionCount + 1))} markerEnd="url(#cash-arrow)"><title>{money(edge.amount)} · {edge.transactionCount} giao dịch</title></line>;
          })}
          {visible.nodes.map((node) => {
            const position = positions[node.accountId];
            if (!position) return null;
            const radius = 7 + 19 * Math.sqrt(node.pagerankScore / maxScore);
            return (
              <g key={node.accountId} transform={`translate(${position.x} ${position.y})`} onPointerDown={(event) => { event.stopPropagation(); setDragging(node.accountId); event.currentTarget.setPointerCapture(event.pointerId); }} onPointerEnter={() => setHovered(node.accountId)} onPointerLeave={() => setHovered(null)} onClick={() => onFocus(node.accountId)} className="cursor-grab active:cursor-grabbing">
                <circle r={radius + (focus === node.accountId ? 5 : 0)} fill={riskColors[node.riskLabel]} fillOpacity={focus === node.accountId ? 0.27 : 0.14} />
                <circle r={radius} fill={riskColors[node.riskLabel]} stroke={hovered === node.accountId ? '#f8fafc' : '#0f172a'} strokeWidth="2" />
                <text y={radius + 15} textAnchor="middle" fill="#cbd5e1" fontSize="10">{node.accountNumber.slice(-4)}</text>
                <title>{node.fullName} · {riskLabels[node.riskLabel]} · PageRank {node.pagerankScore.toFixed(5)}</title>
              </g>
            );
          })}
        </g>
      </svg>
      <div className="flex flex-wrap gap-x-5 gap-y-2 border-t border-slate-700 px-4 py-3 text-xs text-slate-300">
        {Object.entries(riskColors).map(([label, color]) => <span key={label} className="flex items-center gap-2"><i className="h-2.5 w-2.5 rounded-full" style={{ backgroundColor: color }} />{riskLabels[label as AmlNode['riskLabel']]}</span>)}
        <span className="ml-auto text-slate-500">Nút {visible.nodes.length} · Cạnh {visible.edges.length}</span>
      </div>
    </div>
  );
}

export default function AdminDashboardPage() {
  const [stats, setStats] = useState<AdminStats | null>(null);
  const [nodes, setNodes] = useState<AmlNode[]>([]);
  const [graph, setGraph] = useState<AmlGraph>({ nodes: [], edges: [] });
  const [focus, setFocus] = useState<number | null>(null);
  const [simulationOpen, setSimulationOpen] = useState(false);
  const [normalTxCount, setNormalTxCount] = useState(2000);
  const [includePatterns, setIncludePatterns] = useState(true);
  const [running, setRunning] = useState(false);
  const [loading, setLoading] = useState(true);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');
  const [updatedAt, setUpdatedAt] = useState<string | null>(null);
  const [lockingUser, setLockingUser] = useState<number | null>(null);

  const refresh = async () => {
    const [statsResult, nodesResult, graphResult] = await Promise.all([
      adminApi.getStats(), adminApi.getTopNodes(20), adminApi.getGraph(20, 2),
    ]);
    setStats(statsResult);
    setNodes(nodesResult);
    setGraph(graphResult);
    if (nodesResult.length) setUpdatedAt(new Date(nodesResult[0].analyzedAt).toLocaleString('vi-VN'));
  };

  useEffect(() => {
    refresh().catch(() => setError('Chưa có dữ liệu phân tích. Hãy chạy PageRank hoặc tạo dữ liệu mô phỏng.'))
      .finally(() => setLoading(false));
  }, []);

  const suspicious = stats?.suspiciousNodes ?? nodes.filter((node) => node.riskLabel !== 'NORMAL').length;
  const runAnalysis = async () => {
    setRunning(true); setError(''); setMessage('');
    try {
      const count = await adminApi.runPageRank();
      await refresh();
      setUpdatedAt(new Date().toLocaleString('vi-VN'));
      setMessage(`Đã phân tích PageRank cho ${count} tài khoản.`);
      setFocus(null);
    } catch (cause) {
      setError((cause as { response?: { data?: { message?: string } } }).response?.data?.message || 'Không thể chạy phân tích PageRank.');
    } finally { setRunning(false); }
  };

  const runSimulation = async () => {
    setRunning(true); setError(''); setMessage('');
    try {
      const result = await adminApi.simulate(normalTxCount, includePatterns);
      setMessage(`${result.message} ${result.generatedTransactions.toLocaleString('vi-VN')} giao dịch, ${result.generatedAccounts} tài khoản demo.`);
      setSimulationOpen(false);
      await refresh();
    } catch (cause) {
      setError((cause as { response?: { data?: { message?: string } } }).response?.data?.message || 'Không thể tạo dữ liệu mô phỏng.');
    } finally { setRunning(false); }
  };

  const selectNode = (accountId: number) => {
    setFocus((current) => current === accountId ? null : accountId);
    document.getElementById('aml-graph')?.scrollIntoView({ behavior: 'smooth', block: 'center' });
  };

  const lockAccount = async (node: AmlNode) => {
    setLockingUser(node.userId); setError(''); setMessage('');
    try {
      await adminApi.updateStatus(node.userId, 'LOCKED');
      setMessage(`Đã khóa tài khoản ${node.accountNumber} của ${node.fullName}.`);
      await refresh();
    } catch (cause) {
      setError((cause as { response?: { data?: { message?: string } } }).response?.data?.message || 'Không thể khóa tài khoản.');
    } finally { setLockingUser(null); }
  };

  if (loading) return <div className="p-8 text-slate-400">Đang tải phân tích AML...</div>;

  return (
    <div className="min-h-screen bg-[#111820] text-slate-100">
      <div className="mx-auto max-w-[1500px] px-4 py-6 md:px-8 md:py-8">
        <div className="flex flex-wrap items-end justify-between gap-4 border-b border-slate-700 pb-5">
          <div><p className="text-xs font-semibold uppercase tracking-[0.16em] text-cyan-400">Financial intelligence / AML</p><h1 className="mt-2 text-2xl font-semibold text-white">Mạng lưới dòng tiền</h1></div>
          <div className="flex items-center gap-2 text-xs text-slate-400"><span className="h-2 w-2 rounded-full bg-emerald-400" />PostgreSQL · Local PageRank</div>
        </div>

        {error && <div role="alert" className="mt-5 flex items-center gap-2 border border-red-900 bg-red-950/50 px-4 py-3 text-sm text-red-200"><AlertTriangle className="h-4 w-4 shrink-0" />{error}</div>}
        {message && <div role="status" className="mt-5 border border-emerald-900 bg-emerald-950/40 px-4 py-3 text-sm text-emerald-200">{message}</div>}

        <section className="mt-6 grid gap-px border border-slate-700 bg-slate-700 sm:grid-cols-2 xl:grid-cols-4" aria-label="Chỉ số tổng quan">
          {[
            { label: 'Tổng tài khoản', value: stats?.totalAccounts ?? 0, icon: Database, detail: `${stats?.totalUsers ?? 0} người dùng` },
            { label: 'Giao dịch hoàn tất', value: stats?.completedTransactions ?? 0, icon: Activity, detail: 'COMPLETED' },
            { label: 'Nút cần rà soát', value: suspicious, icon: ShieldAlert, detail: 'Theo nhãn PageRank' },
            { label: 'Khối lượng luân chuyển', value: money(stats?.totalVolume ?? 0), icon: ArrowUpRight, detail: `${stats?.transferLockedUsers ?? 0} user khóa chuyển tiền` },
          ].map(({ label, value, icon: Icon, detail }) => <article key={label} className="min-w-0 bg-[#17212a] p-5"><div className="flex items-center justify-between text-slate-400"><span className="text-sm">{label}</span><Icon className="h-4 w-4 text-cyan-400" /></div><p className="mt-4 break-words text-2xl font-semibold text-white">{typeof value === 'number' ? value.toLocaleString('vi-VN') : value}</p><p className="mt-1 text-xs text-slate-500">{detail}</p></article>)}
        </section>

        <section className="mt-8 border-y border-slate-700 py-5">
          <div className="flex flex-wrap items-center justify-between gap-4">
            <div className="flex items-center gap-3"><span className="flex h-9 w-9 items-center justify-center border border-slate-600 bg-slate-800"><Network className="h-4 w-4 text-cyan-300" /></span><div><h2 className="text-base font-semibold text-white">AML control panel</h2><p className="text-xs text-slate-400">Sinh dữ liệu kiểm thử và tính điểm trung tâm đồ thị</p></div></div>
            <div className="flex flex-wrap gap-2">
              <button onClick={() => setSimulationOpen(true)} disabled={running} className="inline-flex items-center gap-2 border border-slate-500 px-4 py-2.5 text-sm font-medium text-slate-100 hover:border-cyan-400 hover:text-cyan-200 disabled:opacity-50"><ArrowDownToLine className="h-4 w-4" />Giả lập giao dịch</button>
              <button onClick={runAnalysis} disabled={running} className="inline-flex items-center gap-2 bg-cyan-500 px-4 py-2.5 text-sm font-semibold text-slate-950 hover:bg-cyan-400 disabled:opacity-60">{running ? <LoaderCircle className="h-4 w-4 animate-spin" /> : <Play className="h-4 w-4" />}{running ? 'Đang xử lý...' : 'Chạy PageRank'}</button>
            </div>
          </div>
          <p className="mt-3 text-xs text-slate-500">{updatedAt ? `Cập nhật lần cuối ${updatedAt}` : 'Chưa có lần phân tích nào trong phiên này'}</p>
        </section>

        <section id="aml-graph" className="mt-8">
          <div className="mb-3 flex items-end justify-between gap-3"><div><p className="text-xs uppercase tracking-wider text-slate-500">Network view</p><h2 className="mt-1 text-lg font-semibold text-white">Trực quan hóa dòng tiền</h2></div><span className="text-xs text-slate-500">PageRank quyết định kích thước · Chọn nút để soi vùng lân cận</span></div>
          <NetworkGraph graph={graph} focus={focus} onFocus={(id) => setFocus(id < 0 ? null : id)} />
        </section>

        <section className="mt-8">
          <div className="mb-3 flex flex-wrap items-end justify-between gap-3"><div><p className="text-xs uppercase tracking-wider text-slate-500">Ranked accounts</p><h2 className="mt-1 text-lg font-semibold text-white">Top nút trung tâm</h2></div><span className="text-xs text-slate-500">{nodes.length} tài khoản · sắp xếp PageRank giảm dần</span></div>
          <div className="overflow-x-auto border border-slate-700">
            <table className="min-w-[900px] w-full text-left text-sm">
              <thead className="bg-[#1b2731] text-xs uppercase text-slate-400"><tr><th className="px-4 py-3">Hạng</th><th className="px-4 py-3">Tài khoản / Chủ tài khoản</th><th className="px-4 py-3 text-right">PageRank</th><th className="px-4 py-3 text-right">In-Degree</th><th className="px-4 py-3 text-right">Tổng nhận</th><th className="px-4 py-3">Cảnh báo</th><th className="px-4 py-3">Thao tác</th></tr></thead>
              <tbody className="divide-y divide-slate-800">
                {nodes.map((node, index) => {
                  const lowInHighRank = node.inDegree <= 2 && index < 5;
                  return <tr key={node.accountId} className={`hover:bg-slate-800/60 ${focus === node.accountId ? 'bg-slate-800/70' : ''}`}>
                    <td className="px-4 py-3 font-mono text-slate-500">{String(index + 1).padStart(2, '0')}</td>
                    <td className="px-4 py-3"><p className="font-mono text-slate-100">{node.accountNumber}</p><p className="mt-1 text-xs text-slate-400">{node.fullName} <span className="text-slate-600">· {node.username}</span></p>{lowInHighRank && <span className="mt-1 inline-flex items-center gap-1 text-[11px] text-amber-300"><AlertTriangle className="h-3 w-3" />In thấp / rank cao</span>}</td>
                    <td className="px-4 py-3 text-right font-mono text-cyan-200">{node.pagerankScore.toFixed(6)}</td>
                    <td className="px-4 py-3 text-right tabular-nums">{node.inDegree}</td>
                    <td className="px-4 py-3 text-right tabular-nums">{money(node.totalReceived)}</td>
                    <td className="px-4 py-3"><span className="inline-flex items-center gap-2 text-xs" style={{ color: riskColors[node.riskLabel] }}><i className="h-2 w-2 rounded-full" style={{ backgroundColor: riskColors[node.riskLabel] }} />{riskLabels[node.riskLabel]}</span></td>
                    <td className="px-4 py-3"><div className="flex items-center gap-3"><button onClick={() => selectNode(node.accountId)} className="inline-flex items-center gap-1 text-xs font-medium text-cyan-300 hover:text-cyan-100"><Network className="h-3.5 w-3.5" />Soi mạng</button><button disabled={lockingUser === node.userId} onClick={() => lockAccount(node)} className="text-xs font-medium text-red-300 hover:text-red-100 disabled:opacity-50">{lockingUser === node.userId ? 'Đang khóa...' : 'Khóa tài khoản'}</button></div></td>
                  </tr>;
                })}
                {!nodes.length && <tr><td colSpan={7} className="px-4 py-10 text-center text-slate-500">Chưa có kết quả. Tạo giao dịch mô phỏng rồi chạy PageRank.</td></tr>}
              </tbody>
            </table>
          </div>
        </section>
      </div>

      {simulationOpen && <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/70 p-4" role="presentation" onMouseDown={(event) => { if (event.target === event.currentTarget) setSimulationOpen(false); }}>
        <div role="dialog" aria-modal="true" aria-labelledby="simulate-title" className="w-full max-w-md border border-slate-600 bg-[#17212a] p-6 shadow-2xl">
          <div className="flex items-start justify-between gap-4"><div><p className="text-xs uppercase tracking-wider text-cyan-400">Simulation</p><h2 id="simulate-title" className="mt-1 text-lg font-semibold text-white">Tạo giao dịch thử nghiệm</h2></div><button aria-label="Đóng" onClick={() => setSimulationOpen(false)} className="p-1 text-slate-400 hover:text-white"><X className="h-5 w-5" /></button></div>
          <label className="mt-6 block text-sm text-slate-300" htmlFor="normal-count">Số giao dịch thông thường</label>
          <input id="normal-count" type="number" min="0" max="200000" step="100" value={normalTxCount} onChange={(event) => setNormalTxCount(Number(event.target.value))} className="mt-2 w-full border border-slate-600 bg-[#101820] px-3 py-2.5 text-white outline-none focus:border-cyan-400" />
          <label className="mt-4 flex items-center gap-3 text-sm text-slate-300"><input type="checkbox" checked={includePatterns} onChange={(event) => setIncludePatterns(event.target.checked)} className="h-4 w-4 accent-cyan-400" />Bao gồm layering và cycle</label>
          <div className="mt-7 flex justify-end gap-2"><button onClick={() => setSimulationOpen(false)} className="px-4 py-2 text-sm text-slate-300 hover:bg-slate-700">Hủy</button><button onClick={runSimulation} disabled={running} className="inline-flex items-center gap-2 bg-cyan-500 px-4 py-2 text-sm font-semibold text-slate-950 disabled:opacity-50">{running ? <LoaderCircle className="h-4 w-4 animate-spin" /> : <Play className="h-4 w-4" />}Bắt đầu mô phỏng</button></div>
        </div>
      </div>}
    </div>
  );
}