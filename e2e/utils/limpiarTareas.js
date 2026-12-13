export async function limpiarTareas(request) {
  const respuesta = await request.get('/api/tareas')

  if (!respuesta.ok()) {
    throw new Error(`No se pudo listar las tareas: ${respuesta.status()}`)
  }

  const tareas = await respuesta.json()

  for (const tarea of tareas) {
    const eliminacion = await request.delete(`/api/tareas/${tarea.id}`)

    if (!eliminacion.ok()) {
      throw new Error(`No se pudo eliminar la tarea ${tarea.id}: ${eliminacion.status()}`)
    }
  }
}
