# task-manager

## Dependencias y ejecución

- Backend: desde `backend/`, ejecuta `./gradlew bootRun` en Linux/macOS o
  `gradlew.bat bootRun` en Windows.
- Pruebas del backend: desde `backend/`, ejecuta `./gradlew test`.
- Frontend: desde `frontend/`, ejecuta `npm install` y después `npm run dev`.
- Backend local: http://localhost:8080
- Frontend local: http://localhost:5173

Consulta [docs/DEPENDENCIAS.md](docs/DEPENDENCIAS.md) para ver las
dependencias reales, las versiones resueltas y los requisitos del entorno.

## Pruebas

Desde la raíz del repositorio, ejecuta:

```bash
./scripts/ejecutar-pruebas.sh
```

El script instala las dependencias del frontend y de E2E, instala Chromium
para Playwright, ejecuta las pruebas del backend con cobertura, las pruebas
del frontend con cobertura y las pruebas E2E. Detiene la ejecución al primer
error y devuelve un código distinto de cero.

Los logs, los informes de cobertura y los resultados E2E se guardan en
`test-output/`. El archivo `test-output/resumen.txt` contiene el resumen
final de los pasos ejecutados.
