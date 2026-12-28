import { LoaderCircle } from 'lucide-react'

interface SpinnerProps {
  size?: number
  className?: string
  label?: string
}

function Spinner({
  size = 24,
  className = '',
  label,
}: SpinnerProps) {
  return (
    <LoaderCircle
      size={size}
      className={`motion-safe:animate-spin ${className}`}
      aria-hidden={label ? undefined : true}
      aria-label={label}
      role={label ? 'status' : undefined}
    />
  )
}

export default Spinner