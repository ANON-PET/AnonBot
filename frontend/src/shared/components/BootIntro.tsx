import { useState } from 'react'

const sessionKey = 'qqbot-workshop-boot-seen'

function shouldShowBoot(): boolean {
  return !window.matchMedia('(prefers-reduced-motion: reduce)').matches
    && sessionStorage.getItem(sessionKey) !== 'true'
}

export function BootIntro() {
  const [visible, setVisible] = useState(shouldShowBoot)

  function dismiss() {
    sessionStorage.setItem(sessionKey, 'true')
    setVisible(false)
  }

  if (!visible) return null

  return (
    <div className="boot-intro" role="dialog" aria-label="群星工坊启动动画">
      <video
        className="boot-intro__video"
        autoPlay
        muted
        playsInline
        preload="auto"
        poster="/assets/maid-atelier/palace-night.webp"
        onEnded={dismiss}
      >
        <source src="/assets/video-skin/boot.mp4" type="video/mp4" />
      </video>
      <div className="boot-intro__veil" />
      <div className="boot-intro__brand">
        <img src="/assets/maid-atelier/plugin-icon.png" alt="" />
        <div><strong>群星工坊</strong><span>正在准备数字成员工作区</span></div>
      </div>
      <button type="button" className="boot-intro__skip" onClick={dismiss}>点击跳过</button>
    </div>
  )
}
