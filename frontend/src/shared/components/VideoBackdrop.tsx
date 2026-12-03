import { useEffect, useRef } from 'react'

interface VideoBackdropProps {
  variant?: 'default' | 'welcome'
}

export function VideoBackdrop({ variant = 'default' }: VideoBackdropProps) {
  const videoRef = useRef<HTMLVideoElement>(null)

  useEffect(() => {
    const mediaQuery = window.matchMedia('(prefers-reduced-motion: reduce)')

    function applyMotionPreference() {
      const video = videoRef.current
      if (!video) return

      if (mediaQuery.matches) {
        video.pause()
      } else {
        void video.play().catch(() => undefined)
      }
    }

    applyMotionPreference()
    mediaQuery.addEventListener('change', applyMotionPreference)
    return () => mediaQuery.removeEventListener('change', applyMotionPreference)
  }, [])

  return (
    <div className={`video-backdrop video-backdrop--${variant}`} aria-hidden="true">
      <video
        ref={videoRef}
        className="video-backdrop__media"
        autoPlay
        loop
        muted
        playsInline
        preload="auto"
        poster="/assets/maid-atelier/palace-night.webp"
        disablePictureInPicture
      >
        <source src="/assets/video-skin/background.mp4" type="video/mp4" />
      </video>
      <div className="video-backdrop__veil" />
    </div>
  )
}
