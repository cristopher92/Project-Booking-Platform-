import { useState } from 'react'

import { Eye, EyeOff } from 'lucide-react'

import Input from './Input'

import type { InputProps } from './Input'

type PasswordInputProps = Omit<
  InputProps,
  'type' | 'rightElement'
>

function PasswordInput({
  label,
  variant = 'light',
  ...props
}: PasswordInputProps) {
  const [isVisible, setIsVisible] = useState(false)

  const toggleVisibility = () => {
    setIsVisible((previous) => !previous)
  }

  return (
    <Input
      {...props}
      label={label}
      variant={variant}
      type={isVisible ? 'text' : 'password'}
      rightElement={
        <button
          type="button"
          disabled={props.disabled}
          onClick={toggleVisibility}
          aria-label={
            isVisible
              ? `Nascondi ${label.toLowerCase()}`
              : `Mostra ${label.toLowerCase()}`
          }
          className={`
            flex-center
            h-full
            px-4
            transition-colors
            ${
              variant === 'dark'
                ? 'text-white hover:text-secondary'
                : 'text-muted hover:text-primary'
            }
          `}
        >
          {isVisible ? (
            <EyeOff size={22} />
          ) : (
            <Eye size={22} />
          )}
        </button>
      }
    />
  )
}

export default PasswordInput