import { afterEach, expect, test } from 'vitest'

import {
  actualizarTarea,
  cambiarEstadoTarea,
  crearTarea,
  eliminarTarea,
  listarTareas,
  obtenerTarea,
} from './tareasApi.js'

const fetchOriginal = globalThis.fetch

afterEach(() => {
  globalThis.fetch = fetchOriginal
})

function respuestaJson(cuerpo, opciones = {}) {
  return {
    ok: opciones.ok ?? true,
    status: opciones.status ?? 200,
    json: async () => cuerpo,
  }
}

test('listarTareas construye los parámetros de consulta', async () => {
  let solicitud
  globalThis.fetch = async (url, opciones) => {
    solicitud = { url, opciones }
    return respuestaJson([])
  }

  await listarTareas({
    estado: 'PENDIENTE',
    prioridad: 'ALTA',
    q: 'documentación',
    orden: 'titulo',
  })

  expect(
    solicitud.url,
  ).toBe('/api/tareas?estado=PENDIENTE&prioridad=ALTA&q=documentaci%C3%B3n&orden=titulo')
  expect(solicitud.opciones.method).toBeUndefined()
})

test('crearTarea envía el JSON mediante POST', async () => {
  let solicitud
  globalThis.fetch = async (url, opciones) => {
    solicitud = { url, opciones }
    return respuestaJson({ id: 1 })
  }

  await crearTarea({ titulo: 'Nueva tarea' })

  expect(solicitud.url).toBe('/api/tareas')
  expect(solicitud.opciones.method).toBe('POST')
  expect(solicitud.opciones.body).toBe('{"titulo":"Nueva tarea"}')
  expect(solicitud.opciones.headers['Content-Type']).toBe('application/json')
})

test('actualizarTarea usa PUT con el identificador', async () => {
  globalThis.fetch = async (url, opciones) => {
    expect(url).toBe('/api/tareas/4')
    expect(opciones.method).toBe('PUT')
    return respuestaJson({ id: 4 })
  }

  await actualizarTarea(4, { titulo: 'Actualizada' })
})

test('cambiarEstadoTarea usa PATCH con el estado', async () => {
  globalThis.fetch = async (url, opciones) => {
    expect(url).toBe('/api/tareas/4/estado')
    expect(opciones.method).toBe('PATCH')
    expect(opciones.body).toBe('{"estado":"COMPLETADA"}')
    return respuestaJson({ id: 4, estado: 'COMPLETADA' })
  }

  await cambiarEstadoTarea(4, 'COMPLETADA')
})

test('obtenerTarea usa el identificador en la URL', async () => {
  globalThis.fetch = async (url) => {
    expect(url).toBe('/api/tareas/7')
    return respuestaJson({ id: 7 })
  }

  await obtenerTarea(7)
})

test('eliminarTarea devuelve null ante una respuesta 204', async () => {
  globalThis.fetch = async (url, opciones) => {
    expect(url).toBe('/api/tareas/9')
    expect(opciones.method).toBe('DELETE')
    return respuestaJson(null, { status: 204 })
  }

  expect(await eliminarTarea(9)).toBeNull()
})

test('solicitar lanza el mensaje del backend', async () => {
  globalThis.fetch = async () => respuestaJson(
    { mensaje: 'No se encontró la tarea' },
    { ok: false, status: 404 },
  )

  await expect(obtenerTarea(99)).rejects.toThrow('No se encontró la tarea')
})
