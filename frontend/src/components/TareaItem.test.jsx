import { cleanup, fireEvent, render, screen } from '@testing-library/react'
import { afterEach, expect, test, vi } from 'vitest'

import TareaItem from './TareaItem'

afterEach(() => {
  cleanup()
  vi.restoreAllMocks()
})

test('muestra los datos y ejecuta las acciones', () => {
  vi.spyOn(window, 'confirm').mockReturnValue(true)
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

test('pide confirmación antes de eliminar', () => {
  const confirmar = vi.spyOn(window, 'confirm').mockReturnValue(false)
  const onEliminar = vi.fn()

  render(
    <TareaItem
      tarea={{
        id: 1,
        titulo: 'Tarea',
        estado: 'PENDIENTE',
        prioridad: 'MEDIA',
      }}
      onEditar={vi.fn()}
      onCambiarEstado={vi.fn()}
      onEliminar={onEliminar}
    />,
  )

  fireEvent.click(screen.getByRole('button', { name: 'Eliminar' }))

  expect(confirmar).toHaveBeenCalled()
  expect(onEliminar).not.toHaveBeenCalled()
})

test('resalta una tarea vencida', () => {
  render(
    <TareaItem
      tarea={{
        id: 1,
        titulo: 'Tarea vencida',
        estado: 'PENDIENTE',
        prioridad: 'MEDIA',
        fechaLimite: '2000-01-01',
      }}
      onEditar={vi.fn()}
      onCambiarEstado={vi.fn()}
      onEliminar={vi.fn()}
    />,
  )

  expect(screen.getByRole('article').classList.contains('tarea-vencida')).toBe(true)
})

test('no resalta una tarea vencida que está completada', () => {
  render(
    <TareaItem
      tarea={{
        id: 1,
        titulo: 'Tarea completada',
        estado: 'COMPLETADA',
        prioridad: 'MEDIA',
        fechaLimite: '2000-01-01',
      }}
      onEditar={vi.fn()}
      onCambiarEstado={vi.fn()}
      onEliminar={vi.fn()}
    />,
  )

  expect(screen.getByRole('article').classList.contains('tarea-vencida')).toBe(false)
})
