import { ArrowRight, KeyRound, UserPlus } from 'lucide-react'
import type { FormEvent } from 'react'
import { Button } from '@/components/ui/Button'
import { Field, Input } from '@/components/ui/Field'
import type { AccountAccessMode } from '@/pages/onboarding/objects/AccountAccessMode'

interface AccountAccessPanelProps {
  mode: AccountAccessMode
  username: string
  displayName: string
  password: string
  confirmPassword: string
  submitting: boolean
  error: string | null
  onModeChange: (mode: AccountAccessMode) => void
  onUsernameChange: (value: string) => void
  onDisplayNameChange: (value: string) => void
  onPasswordChange: (value: string) => void
  onConfirmPasswordChange: (value: string) => void
  onSubmit: (event: FormEvent<HTMLFormElement>) => void
}

export function AccountAccessPanel(props: AccountAccessPanelProps) {
  const registering = props.mode === 'register'
  const formIncomplete = !props.username
    || !props.password
    || (registering && (!props.displayName || !props.confirmPassword))

  return (
    <section className="relative flex items-center justify-center py-12 lg:py-0">
      <form onSubmit={props.onSubmit} className="liquid-auth-panel w-full max-w-md rounded-[2rem] p-7 sm:p-9">
        <div className="liquid-auth-tabs" role="tablist" aria-label="账户入口">
          <button type="button" role="tab" aria-selected={!registering} className={!registering ? 'is-active' : ''} onClick={() => props.onModeChange('login')}><KeyRound className="size-4" />登录</button>
          <button type="button" role="tab" aria-selected={registering} className={registering ? 'is-active' : ''} onClick={() => props.onModeChange('register')}><UserPlus className="size-4" />注册</button>
        </div>

        <h2 className="mt-7 text-2xl font-semibold tracking-tight text-white">{registering ? '建立你的工作区' : '欢迎回到群星工坊'}</h2>
        <p className="mt-2 text-sm leading-6 text-slate-400">{registering ? '创建者账户使用密码保护；成功后建立七天本地会话。' : '使用注册时的用户名和密码重新建立可信会话。'}</p>

        <div className="mt-7 grid gap-5">
          <Field label="用户名" hint={registering ? '3–40 位，仅小写字母、数字和下划线' : undefined}><Input className="liquid-control" value={props.username} onChange={(event) => props.onUsernameChange(event.target.value)} placeholder="stellar_creator" autoComplete="username" /></Field>
          {registering ? <Field label="显示名称"><Input className="liquid-control" value={props.displayName} onChange={(event) => props.onDisplayNameChange(event.target.value)} placeholder="例如：小林" autoComplete="name" /></Field> : null}
          <Field label="密码" hint={registering ? '8–128 个字符；服务器只保存加盐哈希' : undefined}><Input className="liquid-control" type="password" value={props.password} onChange={(event) => props.onPasswordChange(event.target.value)} placeholder="输入密码" autoComplete={registering ? 'new-password' : 'current-password'} /></Field>
          {registering ? <Field label="确认密码"><Input className="liquid-control" type="password" value={props.confirmPassword} onChange={(event) => props.onConfirmPasswordChange(event.target.value)} placeholder="再次输入密码" autoComplete="new-password" /></Field> : null}
        </div>

        {props.error ? <p className="mt-5 rounded-xl border border-rose-300/20 bg-rose-400/[0.08] px-3 py-2 text-sm text-rose-100 backdrop-blur">{props.error}</p> : null}
        <Button className="liquid-submit mt-7 w-full" disabled={props.submitting || formIncomplete}>{props.submitting ? (registering ? '正在创建…' : '正在登录…') : (registering ? '创建并进入工坊' : '进入群星工坊')}<ArrowRight className="size-4" /></Button>
        <p className="mt-5 text-center text-xs leading-5 text-slate-500">会话 token 只在认证成功时返回，并由当前浏览器保存。</p>
      </form>
    </section>
  )
}
