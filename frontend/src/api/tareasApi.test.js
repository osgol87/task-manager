import assert from 'node:assert/strict'
import { afterEach, test } from 'node:test'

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

  assert.equal(
    solicitud.url,
    '/api/tareas?estado=PENDIENTE&prioridad=ALTA&q=documentaci%C3%B3n&orden=titulo',
  )
  assert.equal(solicitud.opciones.method, undefined)
})

test('crearTarea envía el JSON mediante POST', async () => {
  let solicitud
  globalThis.fetch = async (url, opciones) => {
    solicitud = { url, opciones }
    return respuestaJson({ id: 1 })
  }

  await crearTarea({ titulo: 'Nueva tarea' })

  assert.equal(solicitud.url, '/api/tareas')
  assert.equal(solicitud.opciones.method, 'POST')
  assert.equal(solicitud.opciones.body, '{"titulo":"Nueva tarea"}')
  assert.equal(solicitud.opciones.headers['Content-Type'], 'application/json')
})

test('actualizarTarea usa PUT con el identificador', async () => {
  globalThis.fetch = async (url, opciones) => {
    assert.equal(url, '/api/tareas/4')
    assert.equal(opciones.method, 'PUT')
    return respuestaJson({ id: 4 })
  }

  await actualizarTarea(4, { titulo: 'Actualizada' })
})

test('cambiarEstadoTarea usa PATCH con el estado', async () => {
  globalThis.fetch = async (url, opciones) => {
    assert.equal(url, '/api/tareas/4/estado')
    assert.equal(opciones.method, 'PATCH')
    assert.equal(opciones.body, '{"estado":"COMPLETADA"}')
    return respuestaJson({ id: 4, estado: 'COMPLETADA' })
  }

  await cambiarEstadoTarea(4, 'COMPLETADA')
})

test('obtenerTarea usa el identificador en la URL', async () => {
  globalThis.fetch = async (url) => {
    assert.equal(url, '/api/tareas/7')
    return respuestaJson({ id: 7 })
  }

  await obtenerTarea(7)
})

test('eliminarTarea devuelve null ante una respuesta 204', async () => {
  globalThis.fetch = async (url, opciones) => {
    assert.equal(url, '/api/tareas/9')
    assert.equal(opciones.method, 'DELETE')
    return respuestaJson(null, { status: 204 })
  }

  assert.equal(await eliminarTarea(9), null)
})

test('solicitar lanza el mensaje del backend', async () => {
  globalThis.fetch = async () => respuestaJson(
    { mensaje: 'No se encontró la tarea' },
    { ok: false, status: 404 },
  )

  await assert.rejects(
    obtenerTarea(99),
    /No se encontró la tarea/,
  )
})
