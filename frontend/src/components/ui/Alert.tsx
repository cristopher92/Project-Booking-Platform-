import type { ReactNode } from 'react'

import {
  CircleAlert,
  CircleCheck,
  Info,
  TriangleAlert,
  X,
} from 'lucide-react'

type AlertType =
  | 'success'
  | 'error'
  | 'warning'
  | 'info'

interface AlertProps {
  children: ReactNode
  type?: AlertType
  variant?: 'light' | 'dark'
  onClose?: () => void
  className?: string
}

const icons = {
  success: CircleCheck,
  error: CircleAlert,
  warning: TriangleAlert,
  info: Info,
}

const styles = {
  light: {
    success: 'alert-success',
    error: 'alert-error',
    warning: 'alert-warning',
    info: 'alert-info',
  },

  dark: {
    success: 'alert-success-dark',
    error: 'alert-error-dark',
    warning: 'alert-warning-dark',
    info: 'alert-info-dark',
  },
}

function Alert({
  children,
  type = 'info',
  variant = 'light',
  onClose,
  className = '',
}: AlertProps) {
  const Icon = icons[type]

  return (
    <div
      role={type === 'error' ? 'alert' : 'status'}
      className={`
        alert
        flex items-start gap-3
        ${styles[variant][type]}
        ${className}
      `}
    >
      <Icon
        size={20}
        className="mt-0.5 shrink-0"
        aria-hidden="true"
      />

      <div className="flex-1">
        {children}
      </div>

      {onClose && (
        <button
          type="button"
          onClick={onClose}
          aria-label="Chiudi messaggio"
        >
          <X size={18} />
        </button>
      )}
    </div>
  )
}

export default Alert