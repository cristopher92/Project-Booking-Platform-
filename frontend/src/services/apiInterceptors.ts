import axios from 'axios'

import type { AxiosInstance } from 'axios'

interface AuthInterceptorOptions {
  accessToken: string
  onUnauthorized: () => void
  onForbidden: () => void
}

export function registerAuthInterceptors(
  client: AxiosInstance,
  options: AuthInterceptorOptions,
): () => void {
  const {
    accessToken,
    onUnauthorized,
    onForbidden,
  } = options

  const apiUrl = new URL(
    client.defaults.baseURL ?? '/api',
    window.location.origin,
  )

  const apiPath = apiUrl.pathname.replace(/\/+$/, '')

  const requestInterceptor =
    client.interceptors.request.use((config) => {
      const requestUrl = new URL(
        client.getUri(config),
        window.location.origin,
      )

      const isAllowedOrigin =
        requestUrl.origin === apiUrl.origin

      const isAllowedPath =
        requestUrl.pathname === apiPath ||
        requestUrl.pathname.startsWith(`${apiPath}/`)

      if (!isAllowedOrigin || !isAllowedPath) {
        throw new Error(
          'Authenticated request outside the configured API',
        )
      }

      config.headers.set(
        'Authorization',
        `Bearer ${accessToken}`,
      )

      return config
    })

  const responseInterceptor =
    client.interceptors.response.use(
      (response) => response,

      (error: unknown) => {
        if (axios.isAxiosError(error)) {
          const status = error.response?.status

          switch (status) {
            case 401:
              onUnauthorized()
              break

            case 403:
              onForbidden()
              break
          }
        }

        return Promise.reject(error)
      },
    )

  return () => {
    client.interceptors.request.eject(
      requestInterceptor,
    )

    client.interceptors.response.eject(
      responseInterceptor,
    )
  }
}