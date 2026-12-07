export const validateNombre = (nombre: string): string => {
  if (!nombre || !nombre.trim()) {
    return 'El nombre de usuario es obligatorio.'
  }

  if (nombre.trim().length < 4 || nombre.trim().length > 16) {
    return 'El nombre debe tener entre 4 y 16 caracteres.'
  }

  if (/\s/.test(nombre)) {
    return 'El nombre no puede contener espacios.'
  }

  return ''
}

export const validatePassword = (password: string): string => {
  if (!password || !password.trim()) {
    return 'La contraseña es obligatoria.'
  }

  if (password.length < 4 || password.length > 16) {
    return 'La contraseña debe tener entre 4 y 16 caracteres.'
  }

  return ''
}

export const validateEmail = (email: string): string => {
  if (!email || !email.trim()) {
    return 'El correo electrónico es obligatorio.'
  }

  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim())) {
    return 'El correo electrónico no tiene un formato válido.'
  }

  return ''
}

interface Credentials {
  nombre: string
  password: string
}

export const validateCredentials = ({ nombre, password }: Credentials) => {
  return {
    nombre: validateNombre(nombre),
    password: validatePassword(password),
  }
}
