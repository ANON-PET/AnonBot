import { Card } from '@/components/ui/Card'
import type { DashboardMetric } from '@/pages/dashboard/functions/buildDashboardMetrics'

export function DashboardMetrics({ metrics }: { metrics: DashboardMetric[] }) {
  return (
    <section className="grid gap-4 sm:grid-cols-3">
      {metrics.map(({ label, value, icon: Icon, note }) => (
        <Card key={label} className="p-5">
          <div className="flex items-start justify-between"><div><p className="text-sm text-slate-500">{label}</p><p className="mt-3 text-3xl font-semibold text-white">{value}</p></div><span className="grid size-10 place-items-center rounded-xl bg-indigo-400/10 text-indigo-200"><Icon className="size-5" /></span></div>
          <p className="mt-4 text-xs text-slate-600">{note}</p>
        </Card>
      ))}
    </section>
  )
}
