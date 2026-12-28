import { z } from 'zod'

export const registerSchema = z
  .object({
    firstName: z
      .string()
      .trim()
      .min(1, 'Il nome è obbligatorio')
      .max(100, 'Il nome può contenere massimo 100 caratteri'),

    lastName: z
      .string()
      .trim()
      .min(1, 'Il cognome è obbligatorio')
      .max(100, 'Il cognome può contenere massimo 100 caratteri'),

    email: z
      .string()
      .trim()
      .min(1, "L'email è obbligatoria")
      .max(255, 'Email troppo lunga')
      .email('Inserisci un indirizzo email valido'),

    phone: z
      .string()
      .trim()
      .max(30, 'Il telefono può contenere massimo 30 caratteri'),

    password: z
      .string()
      .max(255, 'Password troppo lunga')
      .refine(
        (value) => value.trim().length > 0,
        'La password è obbligatoria'
      ),

    confirmPassword: z
      .string()
      .min(1, 'Conferma la password'),
  })
  .refine(
    (data) => data.password === data.confirmPassword,
    {
      message: 'Le password non coincidono',
      path: ['confirmPassword'],
    }
  )

export type RegisterFormData = z.infer<typeof registerSchema>