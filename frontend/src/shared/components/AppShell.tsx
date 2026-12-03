import { useEffect, useState } from 'react'
import { Bot, Menu, X } from 'lucide-react'
import { Navigate, Outlet, useLocation } from 'react-router-dom'
import { GetCurrentUserMessage } from '@/apis/accounts/GetCurrentUserMessage'
import { AppSidebar } from '@/shared/components/AppSidebar'
import { BootIntro } from '@/shared/components/BootIntro'
import { VideoBackdrop } from '@/shared/components/VideoBackdrop'
import { WorkshopCompanion } from '@/shared/components/WorkshopCompanion'
import { clearSession, setCurrentUser, useCurrentUser, useSessionToken } from '@/stores/sessionStore'

export function AppShell() {
  const location = useLocation()
  const token = useSessionToken()
  const user = useCurrentUser()
  const [mobileOpen, setMobileOpen] = useState(false)
  const botId = location.pathname.match(/^\/bots\/(\d+)/)?.[1]

  useEffect(() => {
    if (token && !user) {
      new GetCurrentUserMessage().send().then((response) => setCurrentUser(response.user)).catch(clearSession)
    }
  }, [token, user])

  if (!token) return <Navigate replace to="/welcome" />

  const sidebar = <AppSidebar botId={botId} user={user} onNavigate={() => setMobileOpen(false)} onLogout={clearSession} />

  return (
    <>
      <BootIntro />
      <VideoBackdrop />
      <div className="app-shell relative z-10 min-h-screen">
        <div className="app-backdrop" aria-hidden="true" />
        <aside className="app-sidebar fixed inset-y-0 left-0 z-30 hidden w-64 border-r border-white/[0.07] bg-[#090e19]/82 p-5 backdrop-blur-xl lg:block">{sidebar}</aside>
        {mobileOpen ? <div className="fixed inset-0 z-50 lg:hidden"><button aria-label="关闭导航" className="absolute inset-0 bg-black/70" onClick={() => setMobileOpen(false)} /><aside className="relative h-full w-72 border-r border-white/10 bg-[#090e19]/90 p-5 backdrop-blur-xl"><button aria-label="关闭导航" className="absolute right-4 top-4 text-slate-400" onClick={() => setMobileOpen(false)}><X /></button>{sidebar}</aside></div> : null}
        <main className="lg:pl-64">
          <div className="sticky top-0 z-20 flex h-16 items-center justify-between border-b border-white/[0.06] bg-[#070b14]/76 px-5 backdrop-blur-xl lg:hidden"><button aria-label="打开导航" className="text-slate-300" onClick={() => setMobileOpen(true)}><Menu /></button><span className="flex items-center gap-2 text-sm font-semibold"><Bot className="size-4 text-indigo-300" />群星工坊</span><span className="size-6" /></div>
          <div className="app-page"><Outlet /></div>
        </main>
        <WorkshopCompanion />
      </div>
    </>
  )
}
