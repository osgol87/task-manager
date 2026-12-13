import TareaItem from './TareaItem'

function TareaList({ tareas, onEditar, onCambiarEstado, onEliminar }) {
  if (tareas.length === 0) {
    return <p className="sin-tareas">No hay tareas que mostrar.</p>
  }

  return (
    <div className="tarea-list">
      {tareas.map((tarea) => (
        <TareaItem
          key={tarea.id}
          tarea={tarea}
          onEditar={onEditar}
          onCambiarEstado={onCambiarEstado}
          onEliminar={onEliminar}
        />
      ))}
    </div>
  )
}

export default TareaList
