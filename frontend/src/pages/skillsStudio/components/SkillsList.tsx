import { Power, Puzzle } from 'lucide-react'
import type { BotSkill } from '@/apis/skills/objects'
import { Button } from '@/components/ui/Button'
import { Card } from '@/components/ui/Card'
import { skillLabels } from '@/pages/skillsStudio/constants/skillLabels'

interface SkillsListProps {
  skills: BotSkill[]
  changingSkillId: number | null
  onToggle: (skillId: number, enabled: boolean) => void
}

export function SkillsList({ skills, changingSkillId, onToggle }: SkillsListProps) {
  if (skills.length === 0) return <Card className="grid min-h-56 place-items-center p-7 text-center"><div><Puzzle className="mx-auto text-slate-600" /><h2 className="mt-4 font-semibold text-white">还没有技能</h2><p className="mt-2 text-sm text-slate-500">从右侧定义第一项能力。</p></div></Card>

  return skills.map((skill) => (
    <Card key={skill.id} className="flex items-start gap-4 p-5">
      <span className="grid size-10 shrink-0 place-items-center rounded-xl bg-violet-400/10 text-violet-200"><Puzzle className="size-5" /></span>
      <div className="min-w-0 flex-1"><div className="flex flex-wrap items-center gap-3"><h2 className="font-semibold text-white">{skill.name}</h2><span className="rounded-full border border-white/[0.08] px-2 py-0.5 text-[11px] text-slate-500">{skillLabels[skill.skillType]}</span></div><p className="mt-2 text-sm leading-6 text-slate-500">{skill.instructions}</p></div>
      <Button disabled={changingSkillId === skill.id} variant={skill.enabled ? 'secondary' : 'ghost'} onClick={() => onToggle(skill.id, !skill.enabled)}><Power className="size-4" />{changingSkillId === skill.id ? '处理中…' : skill.enabled ? '停用' : '启用'}</Button>
    </Card>
  ))
}
