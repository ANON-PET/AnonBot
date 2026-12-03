import { Navigate } from 'react-router-dom'
import { OnboardingHero } from '@/pages/onboarding/components/OnboardingHero'
import { AccountAccessPanel } from '@/pages/onboarding/components/AccountAccessPanel'
import { useOnboardingPage } from '@/pages/onboarding/hooks/useOnboardingPage'
import { BootIntro } from '@/shared/components/BootIntro'
import { VideoBackdrop } from '@/shared/components/VideoBackdrop'

export default function OnboardingPage() {
  const page = useOnboardingPage()
  if (page.token) return <Navigate replace to="/dashboard" />

  return (
    <>
      <BootIntro />
      <VideoBackdrop variant="welcome" />
      <main className="relative z-10 min-h-screen overflow-hidden px-5 py-8 sm:px-8 lg:grid lg:grid-cols-[1.15fr_.85fr] lg:gap-8 lg:px-10">
        <OnboardingHero />
        <AccountAccessPanel
          {...page.form}
          {...page.status}
          onModeChange={page.actions.setMode}
          onUsernameChange={page.actions.setUsername}
          onDisplayNameChange={page.actions.setDisplayName}
          onPasswordChange={page.actions.setPassword}
          onConfirmPasswordChange={page.actions.setConfirmPassword}
          onSubmit={page.actions.submit}
        />
      </main>
    </>
  )
}
