import { cleanup, fireEvent, render, screen, waitFor } from '@testing-library/react'
import { afterEach, beforeEach, expect, test, vi } from 'vitest'

const apiMocks = vi.hoisted(() => ({
  actualizarTarea: vi.fn(),
  cambiarEstadoTarea: vi.fn(),
  crearTarea: vi.fn(),
  eliminarTarea: vi.fn(),
  listarTareas: vi.fn(),
}))

vi.mock('./api/tareasApi', () => apiMocks)

import App from './App'

beforeEach(() => {
  vi.clearAllMocks()
})

afterEach(() => {
  cleanup()
})

test('muestra el estado vacío después de cargar las tareas', async () => {
  apiMocks.listarTareas.mockResolvedValue([])

  render(<App />)

  await waitFor(() => {
    expect(screen.getByText('No hay tareas que mostrar.')).toBeTruthy()
  })
})

test('muestra el error cuando falla la API de listado', async () => {
  apiMocks.listarTareas.mockRejectedValue(new Error('No se pudo cargar'))

  render(<App />)

  await waitFor(() => {
    expect(screen.getByRole('alert').textContent).toBe('No se pudo cargar')
  })
})

test('combina filtros y búsqueda en la solicitud', async () => {
  apiMocks.listarTareas.mockResolvedValue([])

  render(<App />)

  await waitFor(() => {
    expect(apiMocks.listarTareas).toHaveBeenCalledWith({
      estado: '',
      prioridad: '',
      q: '',
      orden: '',
    })
  })

  fireEvent.change(screen.getByLabelText('Buscar'), {
    target: { name: 'q', value: 'documentación' },
  })
  await waitFor(() => {
    expect(apiMocks.listarTareas).toHaveBeenCalledWith({
      estado: '',
      prioridad: '',
      q: 'documentación',
      orden: '',
    })
  })

  fireEvent.change(screen.getByLabelText('Estado', {
    selector: '#filtro-estado',
  }), {
    target: { name: 'estado', value: 'PENDIENTE' },
  })
  await waitFor(() => {
    expect(apiMocks.listarTareas).toHaveBeenCalledWith({
      estado: 'PENDIENTE',
      prioridad: '',
      q: 'documentación',
      orden: '',
    })
  })

  fireEvent.change(screen.getByLabelText('Prioridad', {
    selector: '#filtro-prioridad',
  }), {
    target: { name: 'prioridad', value: 'ALTA' },
  })
  await waitFor(() => {
    expect(apiMocks.listarTareas).toHaveBeenCalledWith({
      estado: 'PENDIENTE',
      prioridad: 'ALTA',
      q: 'documentación',
      orden: '',
    })
  })

  fireEvent.change(screen.getByLabelText('Ordenar por'), {
    target: { name: 'orden', value: 'titulo' },
  })
  await waitFor(() => {
    expect(apiMocks.listarTareas).toHaveBeenLastCalledWith({
      estado: 'PENDIENTE',
      prioridad: 'ALTA',
      q: 'documentación',
      orden: 'titulo',
    })
  })
})
