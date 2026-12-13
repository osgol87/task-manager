import { useCallback, useEffect, useState } from 'react'

import {
  actualizarTarea,
  cambiarEstadoTarea,
  crearTarea,
  eliminarTarea,
  listarTareas,
} from './api/tareasApi'
import FiltroTareas from './components/FiltroTareas'
import TareaForm from './components/TareaForm'
import TareaList from './components/TareaList'
import './App.css'

const filtrosIniciales = {
  estado: '',
  prioridad: '',
  q: '',
  orden: '',
}

function App() {
  const [tareas, setTareas] = useState([])
  const [filtros, setFiltros] = useState(filtrosIniciales)
  const [tareaEnEdicion, setTareaEnEdicion] = useState(null)
  const [error, setError] = useState('')
  const [cargando, setCargando] = useState(true)

  const cargarTareas = useCallback(async () => {
    setCargando(true)
    setError('')

    try {
      const resultado = await listarTareas(filtros)
      setTareas(resultado)
    } catch (excepcion) {
      setError(excepcion.message)
    } finally {
      setCargando(false)
    }
  }, [filtros])

  useEffect(() => {
    let activo = true

    listarTareas(filtros)
      .then((resultado) => {
        if (activo) setTareas(resultado)
      })
      .catch((excepcion) => {
        if (activo) setError(excepcion.message)
      })
      .finally(() => {
        if (activo) setCargando(false)
      })

    return () => {
      activo = false
    }
  }, [filtros])

  function actualizarFiltros(nuevosFiltros) {
    setCargando(true)
    setFiltros(nuevosFiltros)
  }

  async function guardarTarea(solicitud) {
    if (tareaEnEdicion) {
      await actualizarTarea(tareaEnEdicion.id, solicitud)
      setTareaEnEdicion(null)
    } else {
      await crearTarea(solicitud)
    }
    await cargarTareas()
  }

  async function cambiarEstado(id, estado) {
    setError('')
    try {
      await cambiarEstadoTarea(id, estado)
      await cargarTareas()
    } catch (excepcion) {
      setError(excepcion.message)
    }
  }

  async function borrarTarea(id) {
    setError('')
    try {
      await eliminarTarea(id)
      await cargarTareas()
    } catch (excepcion) {
      setError(excepcion.message)
    }
  }

  return (
    <main className="app">
      <header>
        <h1>Gestor de tareas</h1>
        <p>Organiza tus tareas pendientes y sus fechas límite.</p>
      </header>

      {error && <p className="mensaje-error" role="alert">{error}</p>}

      <section className="panel">
        <TareaForm
          key={tareaEnEdicion?.id || 'nueva'}
          tarea={tareaEnEdicion}
          onGuardar={guardarTarea}
          onCancelar={tareaEnEdicion ? () => setTareaEnEdicion(null) : null}
        />
      </section>

      <section className="panel">
        <FiltroTareas filtros={filtros} onCambiar={actualizarFiltros} />

        {cargando ? (
          <p className="estado-carga">Cargando tareas...</p>
        ) : (
          <TareaList
            tareas={tareas}
            onEditar={setTareaEnEdicion}
            onCambiarEstado={cambiarEstado}
            onEliminar={borrarTarea}
          />
        )}
      </section>
    </main>
  )
}

export default App
