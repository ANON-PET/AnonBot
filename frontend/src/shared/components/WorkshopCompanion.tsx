import { ChevronDown, MessageCircle } from 'lucide-react'
import { useState } from 'react'
import { useLocation } from 'react-router-dom'

type CompanionMood = 'delighted' | 'determined' | 'sleepy'

interface CompanionScene {
  mood: CompanionMood
  eyebrow: string
  message: string
}

const defaultScene: CompanionScene = {
  mood: 'delighted',
  eyebrow: '工坊助手',
  message: '按页面顺序完成设置，所有改动都可以稍后再回来调整。',
}

const scenes: Array<{ pattern: RegExp; scene: CompanionScene }> = [
  {
    pattern: /^\/dashboard/,
    scene: { mood: 'delighted', eyebrow: '下一步建议', message: '第一次制作时，从模板图鉴开始最轻松。' },
  },
  {
    pattern: /^\/templates/,
    scene: { mood: 'determined', eyebrow: '挑选模板', message: '模板只是起点，创建后仍能完整重写人设。' },
  },
  {
    pattern: /^\/bots\/new/,
    scene: { mood: 'delighted', eyebrow: '创建成员', message: '先确定一个容易识别的名字，头像以后仍可替换。' },
  },
  {
    pattern: /^\/bots\/\d+\/persona/,
    scene: { mood: 'determined', eyebrow: '定义人设', message: '背景、性格、说话方式和群内职责越具体，角色越稳定。' },
  },
  {
    pattern: /^\/bots\/\d+\/skills/,
    scene: { mood: 'determined', eyebrow: '组合技能', message: '只添加真正需要的能力，保持这个数字成员职责清楚。' },
  },
  {
    pattern: /^\/bots\/\d+\/sandbox/,
    scene: { mood: 'sleepy', eyebrow: '沙盒边界', message: '当前版只读取真实对话记录；模型试聊会在下一阶段接入。' },
  },
  {
    pattern: /^\/bots\/\d+\/deploy/,
    scene: { mood: 'determined', eyebrow: '部署提示', message: '创建 Pending 配置不等于已经上线，状态页会如实显示。' },
  },
  {
    pattern: /^\/bots\/\d+\/analytics/,
    scene: { mood: 'delighted', eyebrow: '观察表现', message: '统计来自已有记录，不会用演示数据伪造运行效果。' },
  },
]

function findScene(pathname: string): CompanionScene {
  return scenes.find(({ pattern }) => pattern.test(pathname))?.scene ?? defaultScene
}

export function WorkshopCompanion() {
  const { pathname } = useLocation()
  const [expanded, setExpanded] = useState(true)
  const scene = findScene(pathname)

  if (/^\/bots\/\d+\/sandbox/.test(pathname)) return null

  return (
    <aside className={`workshop-companion ${expanded ? 'workshop-companion--expanded' : ''}`} aria-label="工坊助手">
      {expanded ? (
        <div className="workshop-companion__bubble" role="status">
          <div>
            <p className="workshop-companion__eyebrow">{scene.eyebrow}</p>
            <p className="workshop-companion__message">{scene.message}</p>
          </div>
          <button
            type="button"
            aria-label="收起工坊助手"
            className="workshop-companion__close"
            onClick={() => setExpanded(false)}
          >
            <ChevronDown className="size-4" />
          </button>
        </div>
      ) : null}
      <button
        type="button"
        aria-expanded={expanded}
        aria-label={expanded ? '工坊助手已展开' : '展开工坊助手'}
        className="workshop-companion__character"
        onClick={() => setExpanded((value) => !value)}
      >
        <span className="workshop-companion__signal"><MessageCircle className="size-3.5" /></span>
        <img src={`/assets/companion/${scene.mood}.webp`} alt="鲸鱼少女工坊助手" />
      </button>
    </aside>
  )
}
