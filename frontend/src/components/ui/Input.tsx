import { useId } from 'react'

import type {
  ComponentPropsWithRef,
  ReactNode,
} from 'react'

export interface InputProps
  extends ComponentPropsWithRef<'input'> {
  label: string
  error?: string
  helperText?: string
  variant?: 'light' | 'dark'
  rightElement?: ReactNode
}

function Input({
  label,
  error,
  helperText,
  variant = 'light',
  rightElement,
  className = '',
  id,
  ref,
  ...props
}: InputProps) {
  const generatedId = useId()

  const inputId = id ?? generatedId

  const isDark = variant === 'dark'

  const inputClasses = [
    'form-input',
    isDark && 'form-input-dark',
    rightElement && 'pr-12',
    className,
  ]
    .filter(Boolean)
    .join(' ')

  const describedBy = [
    props['aria-describedby'],
    error && `${inputId}-error`,
    helperText && !error && `${inputId}-helper`,
  ]
    .filter(Boolean)
    .join(' ') || undefined

  return (
    <div className="form-group">
      <label
        htmlFor={inputId}
        className={`form-label ${
          isDark ? 'text-white' : ''
        }`}
      >
        {label}
      </label>

      <div className="relative">
        <input
          {...props}
          ref={ref}
          id={inputId}
          className={inputClasses}
          aria-invalid={Boolean(error)}
          aria-describedby={describedBy}
        />

        {rightElement && (
          <div className="absolute inset-y-0 right-0 flex-center">
            {rightElement}
          </div>
        )}
      </div>

      {error && (
        <p
          id={`${inputId}-error`}
          className={
            isDark ? 'form-error-dark' : 'form-error'
          }
        >
          {error}
        </p>
      )}

      {helperText && !error && (
        <p
          id={`${inputId}-helper`}
          className={`text-sm ${
            isDark ? 'text-slate-300' : 'text-muted'
          }`}
        >
          {helperText}
        </p>
      )}
    </div>
  )
}

export default Input