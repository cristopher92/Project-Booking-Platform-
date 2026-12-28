import type { ReactNode } from 'react'

import { MapPin } from 'lucide-react'

import Logo from '../shared/Logo'

import dolomiti from '../../assets/images/dolomiti.png'

interface AuthLayoutProps {
  children: ReactNode
  backgroundImage?: string
  title?: string
  location?: string
}

function AuthLayout({
  children,
  backgroundImage = dolomiti,
  title = 'Svegliati altrove.',
  location = 'Dolomiti, Italia',
}: AuthLayoutProps) {
  return (
    <main
      className="
        relative
        min-h-svh
        bg-primary
        bg-cover
        bg-center
        bg-no-repeat
      "
      style={{
        backgroundImage: `url(${backgroundImage})`,
      }}
    >
      {/* Background overlay */}

      <div
        aria-hidden="true"
        className="
          absolute inset-0
          bg-linear-to-t
          from-black/50
          via-black/10
          to-black/20
        "
      />

      {/* Page content */}

      <div
        className="
          relative z-10
          flex min-h-svh flex-col
          justify-center gap-8
          p-5 md:p-10
          lg:flex-row
          lg:items-center
          lg:justify-between
          lg:px-14
        "
      >
        {/* Brand and hero */}

        <div
          className="
            flex flex-col
            justify-between
            text-white
            lg:min-h-[85svh]
          "
        >
          <Logo variant="light" />

          <div className="hidden lg:block">
            <h2
              className="
                text-shadow-hero
                text-5xl font-bold
                tracking-tight
                xl:text-hero
              "
            >
              {title}
            </h2>

            <div className="mt-5 flex items-center gap-3">
              <MapPin
                size={28}
                aria-hidden="true"
              />

              <span className="text-2xl font-semibold">
                {location}
              </span>
            </div>
          </div>
        </div>

        {/* Authentication panel */}

        <section className="auth-card mx-auto lg:mx-0">
          {children}
        </section>

      </div>
    </main>
  )
}

export default AuthLayout