package com.gestortareas.tareas.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.gestortareas.tareas.model.Estado;
import com.gestortareas.tareas.model.Prioridad;
import com.gestortareas.tareas.model.Tarea;

public interface TareaRepository extends JpaRepository<Tarea, Long> {

	List<Tarea> findByEstado(Estado estado);

	List<Tarea> findByPrioridad(Prioridad prioridad);

	List<Tarea> findByEstadoAndPrioridad(Estado estado, Prioridad prioridad);

	@Query("""
			SELECT t FROM Tarea t
			WHERE LOWER(t.titulo) LIKE LOWER(CONCAT('%', :texto, '%'))
			   OR LOWER(t.descripcion) LIKE LOWER(CONCAT('%', :texto, '%'))
			""")
	List<Tarea> buscarPorTexto(@Param("texto") String texto);
}
