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
})
