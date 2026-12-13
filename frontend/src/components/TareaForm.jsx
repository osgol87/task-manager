import { useState } from 'react'

const valoresIniciales = {
  titulo: '',
  descripcion: '',
  estado: 'PENDIENTE',
  prioridad: 'MEDIA',
  fechaLimite: '',
}

function TareaForm({ tarea, onGuardar, onCancelar }) {
  const [formulario, setFormulario] = useState(() => tarea
    ? {
        titulo: tarea.titulo,
        descripcion: tarea.descripcion || '',
        estado: tarea.estado,
        prioridad: tarea.prioridad,
        fechaLimite: tarea.fechaLimite || '',
      }
    : valoresIniciales)
  const [error, setError] = useState('')
  const [guardando, setGuardando] = useState(false)

  function actualizarCampo(evento) {
    const { name, value } = evento.target
    setFormulario((actual) => ({ ...actual, [name]: value }))
  }

  async function enviarFormulario(evento) {
    evento.preventDefault()
    setError('')

    const titulo = formulario.titulo.trim()
    if (!titulo) {
      setError('El título es obligatorio')
      return
    }
    if (titulo.length > 100) {
      setError('El título no puede superar 100 caracteres')
      return
    }
    if (formulario.fechaLimite && formulario.fechaLimite < new Date().toISOString().slice(0, 10)) {
      setError('La fecha límite no puede ser anterior a hoy')
      return
    }

    setGuardando(true)
    try {
      await onGuardar({
        ...formulario,
        titulo,
        descripcion: formulario.descripcion.trim() || null,
        fechaLimite: formulario.fechaLimite || null,
      })
      setFormulario(valoresIniciales)
    } catch (excepcion) {
      setError(excepcion.message)
    } finally {
      setGuardando(false)
    }
  }

  return (
    <form className="tarea-form" onSubmit={enviarFormulario}>
      <h2>{tarea ? 'Editar tarea' : 'Nueva tarea'}</h2>

      <label htmlFor="titulo">Título</label>
      <input
        id="titulo"
        name="titulo"
        type="text"
        value={formulario.titulo}
        onChange={actualizarCampo}
        maxLength={100}
        required
      />

      <label htmlFor="descripcion">Descripción</label>
      <textarea
        id="descripcion"
        name="descripcion"
        value={formulario.descripcion}
        onChange={actualizarCampo}
        rows={3}
      />

      <div className="form-grid">
        <div>
          <label htmlFor="estado">Estado</label>
          <select
            id="estado"
            name="estado"
            value={formulario.estado}
            onChange={actualizarCampo}
          >
            <option value="PENDIENTE">Pendiente</option>
            <option value="EN_PROGRESO">En progreso</option>
            <option value="COMPLETADA">Completada</option>
          </select>
        </div>

        <div>
          <label htmlFor="prioridad">Prioridad</label>
          <select
            id="prioridad"
            name="prioridad"
            value={formulario.prioridad}
            onChange={actualizarCampo}
          >
            <option value="BAJA">Baja</option>
            <option value="MEDIA">Media</option>
            <option value="ALTA">Alta</option>
          </select>
        </div>

        <div>
          <label htmlFor="fechaLimite">Fecha límite</label>
          <input
            id="fechaLimite"
            name="fechaLimite"
            type="date"
            value={formulario.fechaLimite}
            onChange={actualizarCampo}
            min={new Date().toISOString().slice(0, 10)}
          />
        </div>
      </div>

      {error && <p className="mensaje-error" role="alert">{error}</p>}

      <div className="acciones-formulario">
        {onCancelar && (
          <button type="button" className="boton-secundario" onClick={onCancelar}>
            Cancelar
          </button>
        )}
        <button type="submit" disabled={guardando}>
          {guardando ? 'Guardando...' : 'Guardar'}
        </button>
      </div>
    </form>
  )
}

export default TareaForm
