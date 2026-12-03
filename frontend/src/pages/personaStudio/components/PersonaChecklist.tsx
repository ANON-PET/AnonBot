import { CheckCircle2, Circle } from 'lucide-react'
import { Card } from '@/components/ui/Card'
import type { PersonaCheck } from '@/pages/personaStudio/functions/buildPersonaChecks'

export function PersonaChecklist({ checks }: { checks: PersonaCheck[] }) {
  const progress = checks.filter((check) => check.passed).length / checks.length * 100
  return (
    <aside>
      <Card className="sticky top-8 p-6">
        <p className="text-xs font-semibold uppercase tracking-[0.18em] text-indigo-300">Persona check</p><h2 className="mt-3 text-lg font-semibold text-white">人设完整度</h2>
        <div className="mt-6 grid gap-4">{checks.map(({ label, passed }) => <div key={label} className="flex items-center gap-3 text-sm">{passed ? <CheckCircle2 className="size-4 text-emerald-300" /> : <Circle className="size-4 text-slate-700" />}<span className={passed ? 'text-slate-200' : 'text-slate-600'}>{label}</span></div>)}</div>
        <div className="mt-7 h-1.5 overflow-hidden rounded-full bg-white/[0.05]"><div className="h-full rounded-full bg-gradient-to-r from-indigo-400 to-teal-300 transition-all" style={{ width: `${progress}%` }} /></div>
        <p className="mt-3 text-xs leading-5 text-slate-600">这是前端纯函数检查，用来辅助编辑，不替代后端值类型校验。</p>
      </Card>
    </aside>
  )
}
