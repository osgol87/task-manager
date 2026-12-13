User: Contexto: lee .github/copilot-instructions.md y backend/build.gradle. El backend usa Spring Boot 4.2, Java 21, Gradle (Groovy) y SQLite. Los starters de test ya están declarados: no añadas otros salvo que sea imprescindible, y fija versiones exactas en cualquier dependencia o plugin nuevo.
Configura el entorno de pruebas del backend:
1. Añade JaCoCo y la configuración necesaria para generar el informe HTML y XML con ./gradlew test jacocoTestReport.
2. Crea el perfil "test" (src/test/resources/application-test.yaml) con una base SQLite independiente de data/tareas.db, que se cree desde schema.sql y se recree en cada ejecución. Explica la solución elegida y por qué.
3. Haz que TareasApplicationTests y las futuras pruebas que arranquen el contexto usen ese perfil: ninguna prueba debe leer ni escribir backend/data/tareas.db.
4. Usa imports y anotaciones de Spring Boot 4 (por ejemplo @MockitoBean en lugar de @MockBean).
No modifiques código de producción. Ejecuta ./gradlew test jacocoTestReport, comprueba que data/tareas.db no cambia y muéstrame el resultado.

Copilot: Voy a revisar las instrucciones del repositorio, la configuración Gradle y las pruebas existentes antes de modificar solo la configuración de test.

Read 
Completed with input: {
  "path": "/Users/osgol/repo/task-manager/.github/copilot-instructions.md"
}

Read 
Completed with input: {
  "path": "/Users/osgol/repo/task-manager/backend/build.gradle"
}

Find files matching `backend/src/test/**/*`

Read 
Completed with input: {
  "path": "/Users/osgol/repo/task-manager/backend/src/main/resources/application.yaml"
}

Read 
Completed with input: {
  "path": "/Users/osgol/repo/task-manager/backend/src/main/resources/schema.sql"
}

Read 
Completed with input: {
  "path": "/Users/osgol/repo/task-manager/backend/src/test/java/com/gestortareas/tareas/TareasApplicationTests.java"
}

Read 
Completed with input: {
  "path": "/Users/osgol/repo/task-manager/backend/src/test/java/com/gestortareas/tareas/service/TareaServiceTest.java"
}

Find files matching `backend/src/test/resources/**/*`

Ran terminal command: git --no-pager status --short && sha256sum backend/data/tareas.db

La solución será una base SQLite en memoria con URL única por contexto, `schema.sql` explícito y un único hilo de conexión; así cada ejecución obtiene una base nueva sin tocar el fichero de desarrollo. Añadiré JaCoCo con versión de herramienta fija y activaré el perfil en la prueba de contexto.

Edit , , 

Ran terminal command: cd backend && ./gradlew test jacocoTestReport && sha256sum data/tareas.db

Las pruebas y el informe finalizaron correctamente; ahora voy a verificar los artefactos XML/HTML, el total de pruebas y que el diff no introduce problemas de formato.

Find files matching `backend/build/reports/jacoco/test/**/*`

Search for `<testsuite`

Ran terminal command: git --no-pager diff --check && git --no-pager diff -- backend/build.gradle backend/src/test/java/com/gestortareas/tareas/TareasApplicationTests.java backend/src/test/resources/application-test.yaml

Read 
Completed with input: {
  "path": "/Users/osgol/repo/task-manager/backend/build/reports/jacoco/test"
}

Read 
Completed with input: {
  "path": "/Users/osgol/repo/task-manager/backend/build/reports/jacoco/test/html"
}

Read , lines 1 to 20
Completed with input: {
  "path": "/Users/osgol/repo/task-manager/backend/build/reports/jacoco/test/jacocoTestReport.xml",
  "view_range": [
    1,
    20
  ]
}

Read , lines 1 to 40
Completed with input: {
  "path": "/Users/osgol/repo/task-manager/backend/build/reports/jacoco/test/html/index.html",
  "view_range": [
    1,
    40
  ]
}

Read 
Completed with input: {
  "path": "/Users/osgol/repo/task-manager/backend/src/test/resources/application-test.yaml"
}

Edit 

Ran terminal command: cd backend && ./gradlew test jacocoTestReport && sha256sum data/tareas.db

Configuración completada.

- JaCoCo añadido con herramienta fija `0.8.13`; genera XML y HTML.
- Perfil test creado en `application-test.yaml`.
- SQLite en memoria con UUID aleatorio: cada contexto obtiene una base nueva.
- `schema.sql` se ejecuta siempre y Hibernate no modifica el esquema.
- Pool limitado a una conexión para compartir correctamente la base SQLite en memoria.
- `application.yaml` activa `test` globalmente para futuras pruebas de contexto.
- `TareasApplicationTests` usa explícitamente `@ActiveProfiles("test")`.
- No se modificó código de producción.

Resultado:

```text
BUILD SUCCESSFUL
8 pruebas ejecutadas: 0 fallos, 0 errores
Cobertura JaCoCo: 59% instrucciones, 44% ramas
```

Informes generados:

- `XML`
- `HTML`

El checksum de `backend/data/tareas.db` fue idéntico antes y después:

```text
ab2a1a52f5d61230e3f99519f2cbe09e2b7936b6b30d1dec13844c66a8267b68
```

User: #attachment:copilot-instructions.md Objetivo: medir la cobertura de los componentes y del cliente de la API.
Contexto: lee .github/copilot-instructions.md y frontend/package.json. El
frontend usa React con Vite; las pruebas del cliente de la API usan node:test y las de los componentes usan Vitest con jsdom.
1. Añade cobertura con Vitest (proveedor v8), con versión exacta en package.json, un script "test:coverage" y un informe HTML en frontend/coverage/.
2. Si es posible, unifica todas las pruebas del frontend bajo Vitest para que un único comando las ejecute y mida. Si migrar las de node:test supone un riesgo, indícalo y mantén ambos comandos.
3. No modifiques código de producción ni elimines pruebas existentes.
Ejecuta npm run test:coverage y muéstrame el resultado.

Copilot: Voy a revisar las instrucciones, la configuración npm/Vitest y las pruebas existentes para decidir si la migración de `node:test` es segura sin tocar código de producción.

Read 
Completed with input: {
  "path": "/Users/osgol/repo/task-manager/.github/copilot-instructions.md"
}

Read 
Completed with input: {
  "path": "/Users/osgol/repo/task-manager/frontend/package.json"
}

Read 
Completed with input: {
  "path": "/Users/osgol/repo/task-manager/frontend/vitest.config.js"
}

Find files matching `frontend/src/**/*.test.{js,jsx}`

Search for `node:test|describe\(|test\(|it\(`

Read 
Completed with input: {
  "path": "/Users/osgol/repo/task-manager/frontend/src/api/tareasApi.test.js"
}

Read 
Completed with input: {
  "path": "/Users/osgol/repo/task-manager/frontend/src/components/TareaForm.test.jsx"
}

Read 
Completed with input: {
  "path": "/Users/osgol/repo/task-manager/frontend/src/components/TareaList.test.jsx"
}

Find files matching `frontend/package-lock.json`

Search for `from 'vitest'|from "vitest"`

El único test `node:test` usa APIs compatibles con Vitest y no necesita mocks especiales. Lo migraré al mismo runner, ampliaré el include a API+componentes y configuraré cobertura V8 con reporte HTML en `frontend/coverage/`.

Edit , , 

Edit 

Ran terminal command: cd frontend && npm install --save-dev --save-exact @vitest/[coverage-v8@5.1.2](mailto:coverage-v8@5.1.2)

Ran terminal command: cd frontend && npm run test:coverage

El comando único ejecutó las 5 suites y las 14 pruebas con cobertura V8. Verificaré el informe HTML, la versión exacta instalada y el diff final antes de mostrar el resultado.

Read 
Completed with input: {
  "path": "/Users/osgol/repo/task-manager/frontend/package.json"
}

Read , lines 1 to 60
Completed with input: {
  "path": "/Users/osgol/repo/task-manager/frontend/coverage/index.html",
  "view_range": [
    1,
    60
  ]
}

Ran terminal command: git --no-pager diff --check && git --no-pager diff -- frontend/package.json frontend/vitest.config.js frontend/src/api/tareasApi.test.js

Ran terminal command: cd frontend && npm test

Search for `@vitest/coverage-v8`

Ran terminal command: git --no-pager status --short && git --no-pager diff --stat

Search for `node:test`

Configuración completada:

- Añadido `@vitest/coverage-v8` con versión exacta `5.1.2`.
- Añadido script `test:coverage`.
- Configurado proveedor V8 y reporte HTML en `frontend/coverage/`.
- Migradas las pruebas de `node:test` a Vitest.
- `npm test` ahora ejecuta todas las pruebas mediante Vitest.
- No se modificó código de producción.

Resultado de `npm run test:coverage`:

```text
Test Files  5 passed (5)
Tests      14 passed (14)
Coverage enabled with v8
```

Cobertura global:

```text
Statements: 93.75%  60/64
Branches:   66%     33/50
Functions:  100%    20/20
Lines:      93.1%   54/58
```

Informe HTML: `frontend/coverage/index.html`

También se verificó `npm test`: las mismas 5 suites y 14 pruebas pasan bajo el único runner Vitest.
