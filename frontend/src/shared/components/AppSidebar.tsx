import { Boxes, CalendarClock, ChevronRight, Library, LayoutDashboard, LogOut, Plus, PlugZap } from 'lucide-react'
import { Link, NavLink } from 'react-router-dom'
import { Button } from '@/components/ui/Button'
import type { UserAccount } from '@/apis/accounts/objects'

const mainNavigation = [
  { to: '/dashboard', label: '我的工作台', icon: LayoutDashboard },
  { to: '/templates', label: '模板图鉴', icon: Boxes },
  { to: '/research', label: '资料侦察站', icon: Library },
  { to: '/publishing', label: 'QQ 空间发布台', icon: CalendarClock },
  { to: '/connections', label: '连接与设置', icon: PlugZap },
  { to: '/bots/new', label: '创建数字成员', icon: Plus },
]

interface AppSidebarProps {
  botId?: string
  user: UserAccount | null
  onNavigate: () => void
  onLogout: () => void
}

export function AppSidebar({ botId, user, onNavigate, onLogout }: AppSidebarProps) {
  const botNavigation = botId ? [
    { to: `/bots/${botId}`, label: '总览' },
    { to: `/bots/${botId}/persona`, label: '人设' },
    { to: `/bots/${botId}/skills`, label: '技能' },
    { to: `/bots/${botId}/sandbox`, label: '沙盒与记录' },
    { to: `/bots/${botId}/deploy`, label: '部署与状态' },
    { to: `/bots/${botId}/analytics`, label: '运行统计' },
  ] : []

  return (
    <div className="flex h-full flex-col">
      <Link to="/dashboard" className="flex items-center gap-3 px-2 py-2">
        <span className="grid size-10 place-items-center overflow-hidden rounded-xl bg-indigo-500 text-white shadow-lg shadow-indigo-500/20"><img className="size-full object-cover" src="/assets/maid-atelier/plugin-icon.png" alt="" /></span>
        <span><strong className="block text-sm text-white">群星工坊</strong><span className="text-xs text-slate-500">QQ 数字成员控制台</span></span>
      </Link>
      <nav className="mt-8 grid gap-1.5">
        {mainNavigation.map(({ to, label, icon: Icon }) => <NavLink key={to} to={to} onClick={onNavigate} className={({ isActive }) => `flex items-center gap-3 rounded-xl px-3 py-2.5 text-sm transition ${isActive ? 'bg-indigo-400/12 text-indigo-200' : 'text-slate-400 hover:bg-white/[0.04] hover:text-white'}`}><Icon className="size-4" />{label}</NavLink>)}
      </nav>
      {botNavigation.length ? <div className="mt-8 border-t border-white/[0.07] pt-6"><p className="px-3 text-[11px] font-semibold uppercase tracking-[0.18em] text-slate-600">当前数字成员</p><nav className="mt-3 grid gap-1">{botNavigation.map(({ to, label }) => <NavLink key={to} end={label === '总览'} to={to} onClick={onNavigate} className={({ isActive }) => `flex items-center justify-between rounded-lg px-3 py-2 text-sm transition ${isActive ? 'bg-white/[0.07] text-white' : 'text-slate-500 hover:text-slate-200'}`}>{label}<ChevronRight className="size-3.5" /></NavLink>)}</nav></div> : null}
      <div className="mt-auto"><img className="mx-auto mb-2 w-28 opacity-45" src="/assets/maid-atelier/bottom-crest.webp" alt="" /><div className="border-t border-white/[0.07] pt-5"><div className="mb-4 flex items-center gap-3 px-2"><span className="grid size-9 place-items-center rounded-full bg-teal-400/15 text-sm font-semibold text-teal-200">{user?.displayName.slice(0, 1) ?? '·'}</span><div className="min-w-0"><p className="truncate text-sm text-white">{user?.displayName ?? '正在确认身份'}</p><p className="truncate text-xs text-slate-600">@{user?.username ?? 'creator'}</p></div></div><Button variant="ghost" className="w-full justify-start" onClick={onLogout}><LogOut className="size-4" />退出当前会话</Button></div></div>
    </div>
  )
}
