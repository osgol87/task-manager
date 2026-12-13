function TareaItem({ tarea, onEditar, onCambiarEstado, onEliminar }) {
  const hoy = new Date().toISOString().slice(0, 10)
  const estaVencida = tarea.fechaLimite
    && tarea.fechaLimite < hoy
    && tarea.estado !== 'COMPLETADA'

  function confirmarEliminacion() {
    if (window.confirm(`¿Eliminar la tarea "${tarea.titulo}"?`)) {
      onEliminar(tarea.id)
    }
  }

  return (
    <article
      className={[
        'tarea-item',
        `prioridad-${tarea.prioridad.toLowerCase()}`,
        estaVencida ? 'tarea-vencida' : '',
      ].filter(Boolean).join(' ')}
    >
      <div className="tarea-contenido">
        <div className="tarea-cabecera">
          <h3>{tarea.titulo}</h3>
          <span className={`estado estado-${tarea.estado.toLowerCase()}`}>
            {tarea.estado.replaceAll('_', ' ').toLowerCase()}
          </span>
        </div>

        {tarea.descripcion && <p>{tarea.descripcion}</p>}

        <div className="tarea-detalles">
          <span>Prioridad: {tarea.prioridad.toLowerCase()}</span>
          {tarea.fechaLimite && <span>Fecha límite: {tarea.fechaLimite}</span>}
        </div>
      </div>

      <div className="tarea-acciones">
        <label htmlFor={`estado-${tarea.id}`}>
          Estado
          <select
            id={`estado-${tarea.id}`}
            value={tarea.estado}
            onChange={(evento) => onCambiarEstado(tarea.id, evento.target.value)}
          >
            <option value="PENDIENTE">Pendiente</option>
            <option value="EN_PROGRESO">En progreso</option>
            <option value="COMPLETADA">Completada</option>
          </select>
        </label>
        <button type="button" className="boton-secundario" onClick={() => onEditar(tarea)}>
          Editar
        </button>
        <button type="button" className="boton-peligro" onClick={confirmarEliminacion}>
          Eliminar
        </button>
      </div>
    </article>
  )
}

export default TareaItem
