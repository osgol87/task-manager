import { expect, test } from '@playwright/test'

import { limpiarTareas } from '../utils/limpiarTareas.js'

test.beforeEach(async ({ page, request }) => {
  await limpiarTareas(request)
  await page.goto('/')
})

test('crea una tarea y la muestra en el listado', async ({ page }) => {
  await crearTarea(page, {
    titulo: 'Preparar presentación',
    descripcion: 'Revisar los resultados',
    prioridad: 'ALTA',
  })

  const tarjeta = tareaCard(page, 'Preparar presentación')
  await expect(tarjeta).toBeVisible()
  await expect(tarjeta.getByText('Revisar los resultados')).toBeVisible()
  await expect(tarjeta.getByText('Prioridad: alta')).toBeVisible()
})

test('bloquea el envío nativo cuando el título está vacío', async ({ page }) => {
  const solicitudesPost = []
  page.on('request', solicitud => {
    if (solicitud.method() === 'POST'
        && solicitud.url().includes('/api/tareas')) {
      solicitudesPost.push(solicitud.url())
    }
  })

  await page.getByRole('button', { name: 'Guardar' }).click()
  await page.waitForLoadState('networkidle')

  const titulo = page.getByLabel('Título')
  const validez = await titulo.evaluate(input => ({
    valueMissing: input.validity.valueMissing,
    valid: input.validity.valid,
  }))
  expect(validez).toEqual({
    valueMissing: true,
    valid: false,
  })
  expect(solicitudesPost).toHaveLength(0)
  await expect(page.getByRole('article')).toHaveCount(0)
})

test('edita una tarea y muestra los cambios', async ({ page }) => {
  await crearTarea(page, {
    titulo: 'Tarea original',
    descripcion: 'Descripción original',
  })

  await tareaCard(page, 'Tarea original').getByRole('button', { name: 'Editar' }).click()
  await page.getByRole('heading', { name: 'Editar tarea' }).waitFor()
  const formulario = page.locator('form.tarea-form')
  await formulario.getByLabel('Título').fill('Tarea editada')
  await formulario.getByLabel('Descripción').fill('Descripción editada')
  await formulario.getByLabel('Estado').selectOption('EN_PROGRESO')
  await formulario.getByLabel('Prioridad').selectOption('BAJA')
  await page.getByRole('button', { name: 'Guardar' }).click()

  const tarjeta = tareaCard(page, 'Tarea editada')
  await expect(tarjeta).toBeVisible()
  await expect(tarjeta.getByText('Descripción editada')).toBeVisible()
  await expect(tarjeta.getByText('en progreso', { exact: true })).toBeVisible()
  await expect(tarjeta.getByText('Prioridad: baja')).toBeVisible()
})

test('cambia el estado de una tarea hasta completarla', async ({ page }) => {
  await crearTarea(page, { titulo: 'Cambiar estado' })

  const tarjeta = tareaCard(page, 'Cambiar estado')
  const estado = tarjeta.getByLabel('Estado')
  await estado.selectOption('EN_PROGRESO')
  await expect(tarjeta.getByText('en progreso', { exact: true })).toBeVisible()
  await estado.selectOption('COMPLETADA')
  await expect(tarjeta.getByText('completada', { exact: true })).toBeVisible()
})

test('cancela y acepta la confirmación al eliminar una tarea', async ({ page }) => {
  await crearTarea(page, { titulo: 'Eliminar con confirmación' })

  const tarjeta = tareaCard(page, 'Eliminar con confirmación')
  page.once('dialog', async dialog => {
    await dialog.dismiss()
  })
  await tarjeta.getByRole('button', { name: 'Eliminar' }).click()
  await expect(tarjeta).toBeVisible()

  page.once('dialog', async dialog => {
    await dialog.accept()
  })
  await tarjeta.getByRole('button', { name: 'Eliminar' }).click()
  await expect(tarjeta).toHaveCount(0)
})

test('filtra por estado y prioridad y busca por texto', async ({ page }) => {
  await crearTarea(page, {
    titulo: 'Informe pendiente',
    descripcion: 'Documento de pruebas',
    estado: 'PENDIENTE',
    prioridad: 'ALTA',
  })
  await crearTarea(page, {
    titulo: 'Informe completado',
    descripcion: 'Documento final',
    estado: 'COMPLETADA',
    prioridad: 'ALTA',
  })
  await crearTarea(page, {
    titulo: 'Informe pendiente baja',
    descripcion: 'Documento auxiliar',
    estado: 'PENDIENTE',
    prioridad: 'BAJA',
  })

  const filtros = page.getByRole('region', { name: 'Filtros de tareas' })
  await filtros.getByLabel('Estado').selectOption('PENDIENTE')
  await filtros.getByLabel('Prioridad').selectOption('ALTA')
  await filtros.getByLabel('Buscar').fill('Informe')

  await expect(tareaCard(page, 'Informe pendiente')).toBeVisible()
  await expect(tareaCard(page, 'Informe completado')).toHaveCount(0)
  await expect(tareaCard(page, 'Informe pendiente baja')).toHaveCount(0)
})

test('recarga la página y conserva los datos', async ({ page }) => {
  await crearTarea(page, { titulo: 'Persistencia comprobada' })

  await page.reload()

  await expect(tareaCard(page, 'Persistencia comprobada')).toBeVisible()
})

async function crearTarea(page, {
  titulo,
  descripcion = '',
  estado = 'PENDIENTE',
  prioridad = 'MEDIA',
}) {
  const formulario = page.locator('form.tarea-form')
  await formulario.getByLabel('Título').fill(titulo)
  await formulario.getByLabel('Descripción').fill(descripcion)
  await formulario.getByLabel('Estado').selectOption(estado)
  await formulario.getByLabel('Prioridad').selectOption(prioridad)
  await page.getByRole('button', { name: 'Guardar' }).click()
  await expect(tareaCard(page, titulo)).toBeVisible()
}

function tareaCard(page, titulo) {
  return page.getByRole('article').filter({
    has: page.getByRole('heading', { name: titulo }),
  })
}
