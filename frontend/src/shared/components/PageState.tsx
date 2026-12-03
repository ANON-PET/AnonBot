import { AlertCircle, LoaderCircle, RefreshCw } from 'lucide-react'
import { Button } from '@/components/ui/Button'

export function LoadingState({ label = '正在读取工作区…' }: { label?: string }) {
  return (
    <div className="grid min-h-72 place-items-center rounded-2xl border border-white/[0.07] bg-white/[0.025]">
      <div className="flex items-center gap-3 text-sm text-slate-400"><LoaderCircle className="size-5 animate-spin text-indigo-300" />{label}</div>
    </div>
  )
}

export function ErrorState({ message, onRetry }: { message: string; onRetry?: () => void }) {
  return (
    <div className="grid min-h-72 place-items-center rounded-2xl border border-rose-400/15 bg-rose-400/[0.04] p-6 text-center">
      <div className="max-w-md">
        <AlertCircle className="mx-auto size-8 text-rose-300" />
        <h2 className="mt-4 font-semibold text-white">这一步没有完成</h2>
        <p className="mt-2 text-sm leading-6 text-slate-400">{message}</p>
        {onRetry ? <Button className="mt-5" variant="secondary" onClick={onRetry}><RefreshCw className="size-4" />重新加载</Button> : null}
      </div>
    </div>
  )
}
