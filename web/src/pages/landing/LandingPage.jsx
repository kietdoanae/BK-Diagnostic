import { useState, useCallback } from 'react'
import { MotionConfig } from 'framer-motion'
import Navbar from './shared/Navbar'
import ScrollProgress from './shared/ScrollProgress'
import CursorGlow from './shared/CursorGlow'
import PageLoader from './shared/PageLoader'
import SectionDivider from './shared/SectionDivider'
import CANFrameTicker from './shared/CANFrameTicker'
import Hero from './sections/Hero'
import MetricStrip from './sections/MetricStrip'
import Context from './sections/Context'
import Architecture from './sections/Architecture'
import HardwarePillar from './sections/HardwarePillar'
import MobilePillar from './sections/MobilePillar'
import VehicleSupport from './sections/VehicleSupport'
import WebPillar from './sections/WebPillar'
import LabCatalog from './sections/LabCatalog'
import UseCase from './sections/UseCase'
import TechStack from './sections/TechStack'
import Team from './sections/Team'
import Footer from './sections/Footer'

const PAPER = 'var(--paper)'
const SOFT = 'var(--paper-soft)'

export default function LandingPage() {
  const [, setLoaded] = useState(false)
  const handleLoadComplete = useCallback(() => setLoaded(true), [])

  return (
    <MotionConfig reducedMotion="user">
      <PageLoader onComplete={handleLoadComplete} />
      <ScrollProgress />
      <CursorGlow />
      <div className="landing-root">
        <Navbar />
        <Hero />
        <MetricStrip />
        <CANFrameTicker />
        <Context />
        <SectionDivider variant="curve" from={PAPER} to={SOFT} />
        <Architecture />
        <SectionDivider variant="tilt" from={SOFT} to={PAPER} />
        <HardwarePillar />
        <SectionDivider variant="wave" flip from={PAPER} to={SOFT} />
        <MobilePillar />
        <SectionDivider variant="curve" from={SOFT} to={PAPER} />
        <VehicleSupport />
        {/* Vehicles → Web → Lab đều nền trắng, Lab → UseCase cùng nền xám nhạt: không cần divider */}
        <WebPillar />
        <LabCatalog />
        <UseCase />
        <SectionDivider variant="wave" flip from={SOFT} to={PAPER} />
        <TechStack />
        <SectionDivider variant="curve" flip from={PAPER} to={SOFT} />
        <Team />
        <Footer />
      </div>
      <style>{`
        .landing-root h1, .landing-root h2, .landing-root h3, .landing-root h4 { text-wrap: balance; }
        .landing-root p, .landing-root li { text-wrap: pretty; }
      `}</style>
    </MotionConfig>
  )
}