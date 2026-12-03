import { Sparkles } from 'lucide-react'
import { capabilities } from '@/pages/onboarding/constants/capabilities'

export function OnboardingHero() {
  return (
    <section className="liquid-hero-panel relative flex min-h-[48vh] flex-col justify-between overflow-hidden rounded-[2rem] p-7 sm:p-10 lg:min-h-[calc(100vh-4rem)] lg:p-14">
      <img className="onboarding-maid" src="/assets/maid-atelier/hostess.webp" alt="鲸鱼女仆工坊引导员" />
      <div className="relative z-10 flex items-center gap-3">
        <span className="grid size-11 place-items-center rounded-2xl bg-indigo-500 shadow-xl shadow-indigo-500/20"><Sparkles className="size-5" /></span>
        <div><p className="font-semibold text-white">群星工坊</p><p className="text-xs text-slate-500">QQ 群数字成员控制台</p></div>
      </div>
      <div className="relative z-10 my-16 max-w-3xl lg:max-w-[68%]">
        <p className="mb-5 text-xs font-semibold uppercase tracking-[0.28em] text-teal-300">Your group, your bot.</p>
        <h1 className="text-4xl font-semibold leading-[1.02] tracking-[-0.045em] text-white sm:text-6xl">
          <span className="artistic-display-title">Anon’s Bot</span>
          <span className="mt-3 block bg-gradient-to-r from-indigo-300 via-violet-200 to-teal-200 bg-clip-text text-2xl leading-tight text-transparent sm:text-5xl">Give it a life of its own.</span>
        </h1>
        <p className="mt-6 max-w-2xl text-base leading-7 text-slate-300/80 sm:text-lg">从零开始部署你的QQ鲸鱼娘o(^▽^)o</p>
      </div>
      <div className="relative z-10 grid gap-4 sm:grid-cols-3">
        {capabilities.map(({ icon: Icon, title, text }) => <div key={title} className="liquid-hero-card rounded-2xl p-4"><Icon className="size-5 text-indigo-200" /><h2 className="mt-4 text-sm font-semibold text-white">{title}</h2><p className="mt-2 text-xs leading-5 text-slate-300/75">{text}</p></div>)}
      </div>
    </section>
  )
}
