import { cleanup, fireEvent, render, screen } from '@testing-library/react'
import { afterEach, expect, test, vi } from 'vitest'

import TareaItem from './TareaItem'

afterEach(() => {
  cleanup()
})

test('muestra los datos y ejecuta las acciones', () => {
  const tarea = {
    id: 1,
    titulo: 'Escribir documentación',
    descripcion: 'Actualizar la guía',
    estado: 'PENDIENTE',
    prioridad: 'ALTA',
    fechaLimite: '2026-12-31',
  }
  const onEditar = vi.fn()
  const onCambiarEstado = vi.fn()
  const onEliminar = vi.fn()

  render(
    <TareaItem
      tarea={tarea}
      onEditar={onEditar}
      onCambiarEstado={onCambiarEstado}
      onEliminar={onEliminar}
    />,
  )

  expect(screen.getByRole('heading', { name: 'Escribir documentación' })).toBeTruthy()
  expect(screen.getByText('Actualizar la guía')).toBeTruthy()

  fireEvent.click(screen.getByRole('button', { name: 'Editar' }))
  expect(onEditar).toHaveBeenCalledWith(tarea)

  fireEvent.change(screen.getByLabelText('Estado'), {
    target: { value: 'COMPLETADA' },
  })
  expect(onCambiarEstado).toHaveBeenCalledWith(1, 'COMPLETADA')

  fireEvent.click(screen.getByRole('button', { name: 'Eliminar' }))
  expect(onEliminar).toHaveBeenCalledWith(1)
})
