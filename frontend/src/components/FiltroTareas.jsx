function FiltroTareas({ filtros, onCambiar }) {
  function actualizarFiltro(evento) {
    onCambiar({
      ...filtros,
      [evento.target.name]: evento.target.value,
    })
  }

  return (
    <section className="filtros" aria-label="Filtros de tareas">
      <div>
        <label htmlFor="filtro-q">Buscar</label>
        <input
          id="filtro-q"
          name="q"
          type="search"
          value={filtros.q}
          onChange={actualizarFiltro}
          placeholder="Título o descripción"
        />
      </div>

      <div>
        <label htmlFor="filtro-estado">Estado</label>
        <select
          id="filtro-estado"
          name="estado"
          value={filtros.estado}
          onChange={actualizarFiltro}
        >
          <option value="">Todos</option>
          <option value="PENDIENTE">Pendiente</option>
          <option value="EN_PROGRESO">En progreso</option>
          <option value="COMPLETADA">Completada</option>
        </select>
      </div>

      <div>
        <label htmlFor="filtro-prioridad">Prioridad</label>
        <select
          id="filtro-prioridad"
          name="prioridad"
          value={filtros.prioridad}
          onChange={actualizarFiltro}
        >
          <option value="">Todas</option>
          <option value="BAJA">Baja</option>
          <option value="MEDIA">Media</option>
          <option value="ALTA">Alta</option>
        </select>
      </div>

      <div>
        <label htmlFor="filtro-orden">Ordenar por</label>
        <select
          id="filtro-orden"
          name="orden"
          value={filtros.orden}
          onChange={actualizarFiltro}
        >
          <option value="">Fecha de creación</option>
          <option value="titulo">Título</option>
          <option value="fechaLimite">Fecha límite</option>
          <option value="fechaActualizacion">Última actualización</option>
        </select>
      </div>
    </section>
  )
}

export default FiltroTareas
