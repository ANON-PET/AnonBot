import { Card } from '@/components/ui/Card'
import type { StatisticMetric } from '@/pages/analytics/functions/buildStatisticMetrics'

export function StatisticMetrics({ metrics }: { metrics: StatisticMetric[] }) {
  return <div className="grid gap-4 sm:grid-cols-3">{metrics.map(({ label, value, note, icon: Icon }) => <Card key={label} className="p-5"><div className="flex items-start justify-between"><div><p className="text-sm text-slate-500">{label}</p><p className="mt-3 text-3xl font-semibold text-white">{value}</p></div><span className="grid size-10 place-items-center rounded-xl bg-teal-300/10 text-teal-200"><Icon className="size-5" /></span></div><p className="mt-4 text-xs text-slate-600">{note}</p></Card>)}</div>
}
