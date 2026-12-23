import { z } from 'zod'

export const loginSchema = z.object({
  email: z
    .string()
    .trim()
    .min(1, 'Inserisci la tua email')
    .pipe(z.email('Inserisci un indirizzo email valido')),

  password: z
    .string()
    .min(1, 'Inserisci la tua password'),
})

export type LoginFormData = z.infer<typeof loginSchema>