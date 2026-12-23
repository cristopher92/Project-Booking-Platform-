import { Link } from 'react-router-dom'
import { Compass } from 'lucide-react'

interface LogoProps {
  variant?: 'light' | 'dark'
  size?: number
  showText?: boolean
  className?: string
}

function Logo({
  variant = 'dark',
  size = 52,
  showText = true,
  className = '',
}: LogoProps) {
  return (
    <Link
      to="/"
      aria-label="Booking Platform - Homepage"
      className={`
        flex w-fit items-center gap-3
        ${variant === 'light' ? 'text-white' : 'text-primary'}
        ${className}
      `}
    >
      <Compass
        size={size}
        strokeWidth={1.5}
        aria-hidden="true"
      />

      {showText && (
        <span className="text-2xl font-bold md:text-3xl">
          Booking Platform
        </span>
      )}
    </Link>
  )
}

export default Logo