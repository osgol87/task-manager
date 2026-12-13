function TareaItem({ tarea, onEditar, onCambiarEstado, onEliminar }) {
  return (
    <article className={`tarea-item prioridad-${tarea.prioridad.toLowerCase()}`}>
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
        <button type="button" className="boton-peligro" onClick={() => onEliminar(tarea.id)}>
          Eliminar
        </button>
      </div>
    </article>
  )
}

export default TareaItem
