import { Navigate, createBrowserRouter } from 'react-router-dom'
import { AppShell } from '@/shared/components/AppShell'
import AnalyticsPage from '@/pages/analytics'
import BotDetailPage from '@/pages/botDetail'
import CreateBotPage from '@/pages/createBot'
import DashboardPage from '@/pages/dashboard'
import DeploymentPage from '@/pages/deployment'
import OnboardingPage from '@/pages/onboarding'
import PersonaStudioPage from '@/pages/personaStudio'
import SandboxPage from '@/pages/sandbox'
import SkillsStudioPage from '@/pages/skillsStudio'
import TemplatesPage from '@/pages/templates'
import MemoriesPage from '@/pages/memories'
import ResearchPage from '@/pages/research'
import PublishingPage from '@/pages/publishing'
import ConnectionsPage from '@/pages/connections'

export const router = createBrowserRouter([
  { path: '/welcome', element: <OnboardingPage /> },
  {
    element: <AppShell />,
    children: [
      { path: '/', element: <Navigate replace to="/dashboard" /> },
      { path: '/dashboard', element: <DashboardPage /> },
      { path: '/templates', element: <TemplatesPage /> },
      { path: '/research', element: <ResearchPage /> },
      { path: '/publishing', element: <PublishingPage /> },
      { path: '/connections', element: <ConnectionsPage /> },
      { path: '/bots/new', element: <CreateBotPage /> },
      { path: '/bots/:botId', element: <BotDetailPage /> },
      { path: '/bots/:botId/persona', element: <PersonaStudioPage /> },
      { path: '/bots/:botId/skills', element: <SkillsStudioPage /> },
      { path: '/bots/:botId/sandbox', element: <SandboxPage /> },
      { path: '/bots/:botId/deploy', element: <DeploymentPage /> },
      { path: '/bots/:botId/analytics', element: <AnalyticsPage /> },
      { path: '/bots/:botId/memories', element: <MemoriesPage /> },
    ],
  },
  { path: '*', element: <Navigate replace to="/" /> },
])
