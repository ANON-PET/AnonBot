import type { ReactNode } from 'react'

interface PageHeaderProps {
  eyebrow?: string
  title: string
  description: string
  actions?: ReactNode
}

export function PageHeader({ eyebrow, title, description, actions }: PageHeaderProps) {
  return (
    <header className="page-header flex flex-col gap-5 border-b pb-7 lg:flex-row lg:items-end lg:justify-between">
      <div className="page-header__copy max-w-3xl">
        {eyebrow ? <p className="page-header__eyebrow mb-2 text-xs font-semibold uppercase tracking-[0.22em] text-indigo-300">{eyebrow}</p> : null}
        <h1 className="page-header__title text-3xl font-semibold tracking-[-0.035em] text-white sm:text-4xl">{title}</h1>
        <p className="page-header__description mt-3 max-w-2xl text-sm leading-6 text-slate-400 sm:text-base">{description}</p>
      </div>
      {actions ? <div className="page-header__actions flex flex-wrap gap-3">{actions}</div> : null}
    </header>
  )
}
