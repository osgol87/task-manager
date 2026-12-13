const API_TAREAS = '/api/tareas'

async function solicitar(url, opciones = {}) {
  const respuesta = await fetch(url, {
    ...opciones,
    headers: {
      'Content-Type': 'application/json',
      ...opciones.headers,
    },
  })

  if (!respuesta.ok) {
    let mensaje = `Error al comunicarse con el servidor (${respuesta.status})`

    try {
      const cuerpo = await respuesta.json()
      mensaje = cuerpo.mensaje || mensaje
    } catch {
      // Se conserva el mensaje general cuando la respuesta no contiene JSON.
    }

    throw new Error(mensaje)
  }

  if (respuesta.status === 204) {
    return null
  }

  return respuesta.json()
}

export function listarTareas({ estado, prioridad, q, orden } = {}) {
  const parametros = new URLSearchParams()

  if (estado) parametros.set('estado', estado)
  if (prioridad) parametros.set('prioridad', prioridad)
  if (q) parametros.set('q', q)
  if (orden) parametros.set('orden', orden)

  const consulta = parametros.toString()
  return solicitar(`${API_TAREAS}${consulta ? `?${consulta}` : ''}`)
}

export function obtenerTarea(id) {
  return solicitar(`${API_TAREAS}/${id}`)
}

export function crearTarea(tarea) {
  return solicitar(API_TAREAS, {
    method: 'POST',
    body: JSON.stringify(tarea),
  })
}

export function actualizarTarea(id, tarea) {
  return solicitar(`${API_TAREAS}/${id}`, {
    method: 'PUT',
    body: JSON.stringify(tarea),
  })
}

export function cambiarEstadoTarea(id, estado) {
  return solicitar(`${API_TAREAS}/${id}/estado`, {
    method: 'PATCH',
    body: JSON.stringify({ estado }),
  })
}

export function eliminarTarea(id) {
  return solicitar(`${API_TAREAS}/${id}`, {
    method: 'DELETE',
  })
}
