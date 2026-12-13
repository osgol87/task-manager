import { cleanup, render, screen } from '@testing-library/react'
import { afterEach, expect, test, vi } from 'vitest'

import TareaList from './TareaList'

afterEach(() => {
  cleanup()
})

test('muestra el estado vacío', () => {
  render(
    <TareaList
      tareas={[]}
      onEditar={vi.fn()}
      onCambiarEstado={vi.fn()}
      onEliminar={vi.fn()}
    />,
  )

  expect(screen.getByText('No hay tareas que mostrar.')).toBeTruthy()
})

test('renderiza una tarjeta por tarea', () => {
  render(
    <TareaList
      tareas={[{
        id: 2,
        titulo: 'Probar la aplicación',
        estado: 'EN_PROGRESO',
        prioridad: 'MEDIA',
      }]}
      onEditar={vi.fn()}
      onCambiarEstado={vi.fn()}
      onEliminar={vi.fn()}
    />,
  )

  expect(screen.getByRole('heading', { name: 'Probar la aplicación' })).toBeTruthy()
})
