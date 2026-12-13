import { cleanup, fireEvent, render, screen, waitFor } from '@testing-library/react'
import { afterEach, expect, test, vi } from 'vitest'

import TareaForm from './TareaForm'

afterEach(() => {
  cleanup()
})

test('valida el título vacío', () => {
  const onGuardar = vi.fn()
  render(<TareaForm onGuardar={onGuardar} />)

  fireEvent.submit(screen.getByRole('button', { name: 'Guardar' }).closest('form'))

  expect(screen.getByRole('alert').textContent).toBe('El título es obligatorio')
  expect(onGuardar).not.toHaveBeenCalled()
})

test('rechaza un título de más de 100 caracteres', () => {
  const onGuardar = vi.fn()
  render(<TareaForm onGuardar={onGuardar} />)

  fireEvent.change(screen.getByLabelText('Título'), {
    target: { name: 'titulo', value: 'A'.repeat(101) },
  })
  fireEvent.submit(screen.getByRole('button', { name: 'Guardar' }).closest('form'))

  expect(screen.getByRole('alert').textContent)
    .toBe('El título no puede superar 100 caracteres')
  expect(onGuardar).not.toHaveBeenCalled()
})

test('envía los datos normalizados', async () => {
  const onGuardar = vi.fn().mockResolvedValue(undefined)
  render(<TareaForm onGuardar={onGuardar} />)

  fireEvent.change(screen.getByLabelText('Título'), {
    target: { name: 'titulo', value: '  Preparar reunión  ' },
  })
  fireEvent.change(screen.getByLabelText('Descripción'), {
    target: { name: 'descripcion', value: '  Revisar el informe  ' },
  })
  fireEvent.submit(screen.getByRole('button', { name: 'Guardar' }).closest('form'))

  await waitFor(() => {
    expect(onGuardar).toHaveBeenCalledWith({
      titulo: 'Preparar reunión',
      descripcion: 'Revisar el informe',
      estado: 'PENDIENTE',
      prioridad: 'MEDIA',
      fechaLimite: null,
    })
  })

  expect(screen.getByLabelText('Título').value).toBe('')
  expect(screen.getByLabelText('Descripción').value).toBe('')
})

test('conserva los campos cuando guardar falla', async () => {
  const onGuardar = vi.fn().mockRejectedValue(new Error('No se pudo guardar'))
  render(<TareaForm onGuardar={onGuardar} />)

  fireEvent.change(screen.getByLabelText('Título'), {
    target: { name: 'titulo', value: 'Tarea pendiente' },
  })
  fireEvent.change(screen.getByLabelText('Descripción'), {
    target: { name: 'descripcion', value: 'Descripción pendiente' },
  })
  fireEvent.submit(screen.getByRole('button', { name: 'Guardar' }).closest('form'))

  await waitFor(() => {
    expect(screen.getByRole('alert').textContent).toBe('No se pudo guardar')
  })

  expect(screen.getByLabelText('Título').value).toBe('Tarea pendiente')
  expect(screen.getByLabelText('Descripción').value).toBe('Descripción pendiente')
})
