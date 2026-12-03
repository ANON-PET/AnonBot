interface StatusBadgeProps {
  value: string
}

const labels: Record<string, string> = {
  draft: '草稿', ready: '已就绪', running: '运行中', stopped: '已停止', failed: '失败',
  pending: '待部署', starting: '启动中', enabled: '已启用', disabled: '已停用',
}

export function StatusBadge({ value }: StatusBadgeProps) {
  const tone = value === 'running' || value === 'ready' || value === 'enabled'
    ? 'border-emerald-400/20 bg-emerald-400/10 text-emerald-200'
    : value === 'failed'
      ? 'border-rose-400/20 bg-rose-400/10 text-rose-200'
      : 'border-amber-300/20 bg-amber-300/10 text-amber-100'

  return <span className={`inline-flex rounded-full border px-2.5 py-1 text-xs font-medium ${tone}`}>{labels[value] ?? value}</span>
}
