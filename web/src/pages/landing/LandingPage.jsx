import { MotionConfig } from 'framer-motion'
import Navbar from './shared/Navbar'
import Hero from './sections/Hero'
import Context from './sections/Context'
import Architecture from './sections/Architecture'
import HardwarePillar from './sections/HardwarePillar'
import MobilePillar from './sections/MobilePillar'
import LabCatalog from './sections/LabCatalog'
import { LAB_ENABLED } from '../../features'
import WebPillar from './sections/WebPillar'
import UseCase from './sections/UseCase'
import Team from './sections/Team'
import Footer from './sections/Footer'

// Trang giới thiệu đồ án: các mục nối tiếp nhau, nền trắng / xám nhạt xen kẽ, không hiệu ứng trang trí.
export default function LandingPage() {
  return (
    <MotionConfig reducedMotion="user">
      <div className="landing-root">
        <Navbar />
        <Hero />
        <Context />
        <Architecture />
        <HardwarePillar />
        <MobilePillar />
        {LAB_ENABLED && <WebPillar />}
        <LabCatalog />
        {LAB_ENABLED && <UseCase />}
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
