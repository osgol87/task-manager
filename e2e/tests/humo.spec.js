import { expect, test } from '@playwright/test'

import { limpiarTareas } from '../utils/limpiarTareas.js'

test.beforeEach(async ({ request }) => {
  await limpiarTareas(request)
})

test('la página carga con el listado vacío', async ({ page }) => {
  await page.goto('/')

  await expect(page.getByRole('heading', { name: 'Gestor de tareas' })).toBeVisible()
  await expect(page.getByText('No hay tareas que mostrar.')).toBeVisible()
})
