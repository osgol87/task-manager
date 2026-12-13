import { cleanup, fireEvent, render, screen } from '@testing-library/react'
import { afterEach, expect, test, vi } from 'vitest'

import FiltroTareas from './FiltroTareas'

afterEach(() => {
  cleanup()
})

test('notifica los cambios de filtros', () => {
  const onCambiar = vi.fn()
  const filtros = {
    q: '',
    estado: '',
    prioridad: '',
    orden: '',
  }
  render(<FiltroTareas filtros={filtros} onCambiar={onCambiar} />)

  fireEvent.change(screen.getByLabelText('Buscar'), {
    target: { name: 'q', value: 'documentación' },
  })

  expect(onCambiar).toHaveBeenCalledWith({
    ...filtros,
    q: 'documentación',
  })
})
