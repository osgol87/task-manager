# Dependencias y ejecución

Este documento se basa en `backend/build.gradle`, `frontend/package.json` y
`frontend/package-lock.json`, y en las versiones resueltas con
`./gradlew dependencies --configuration runtimeClasspath` y `npm ls --depth=0`.

## Requisitos del entorno

| Herramienta | Versión mínima o exigida |
| --- | --- |
| JDK | Java 21. `backend/build.gradle` exige el toolchain de Java 21. |
| Node.js | `^20.19.0`, `^22.13.0` o `>=24`, según el requisito de ESLint 10.17.0. |
| npm | 9.0.0 como mínimo para trabajar con `package-lock.json` con `lockfileVersion: 3`. |
| Git | No se fija una versión mínima en los archivos revisados. |

## Dependencias del backend

Las versiones sin número explícito en `build.gradle` se resuelven mediante el
gestionador de dependencias de Spring Boot.

| Dependencia | Versión resuelta | Ámbito | Uso |
| --- | --- | --- | --- |
| `org.springframework.boot:spring-boot-starter-data-jpa` | 4.2.0 | `implementation` | Persistencia JPA, repositorios Spring Data y acceso a SQLite. |
| `org.springframework.boot:spring-boot-starter-validation` | 4.2.0 | `implementation` | Validación de entradas con Jakarta Bean Validation. |
| `org.hibernate.orm:hibernate-community-dialects` | 7.4.15.Final | `implementation` | Proporciona el dialecto SQLite para Hibernate. |
| `org.springframework.boot:spring-boot-starter-webmvc` | 4.2.0 | `implementation` | API REST MVC, JSON y configuración web. |
| `org.xerial:sqlite-jdbc` | 3.53.4.0 | `runtimeOnly` | Driver JDBC para `backend/data/tareas.db`. |
| `org.springframework.boot:spring-boot-starter-data-jpa-test` | 4.2.0 | `testImplementation` | Soporte de pruebas para JPA y el contexto Spring. |
| `org.springframework.boot:spring-boot-starter-validation-test` | 4.2.0 | `testImplementation` | Soporte de pruebas para validación. |
| `org.springframework.boot:spring-boot-starter-webmvc-test` | 4.2.0 | `testImplementation` | Soporte de pruebas para controladores y MVC. |
| `org.junit.platform:junit-platform-launcher` | 6.1.3 | `testRuntimeOnly` | Ejecución de pruebas JUnit Platform. |

## Dependencias del frontend

Las versiones siguientes son las resueltas por `npm ls --depth=0`.

| Paquete | Versión | Tipo | Uso |
| --- | --- | --- | --- |
| `react` | 19.3.1 | Ejecución | Biblioteca principal de interfaz. |
| `react-dom` | 19.3.1 | Ejecución | Renderizado de React en el navegador. |
| `@babel/core` | 7.29.19 | Desarrollo | Procesamiento de JavaScript mediante Babel. |
| `@eslint/js` | 10.0.1 | Desarrollo | Configuración base recomendada de ESLint. |
| `@rolldown/plugin-babel` | 0.3.2 | Desarrollo | Integración de Babel con el proceso de Vite. |
| `@testing-library/react` | 16.3.3 | Desarrollo | Renderizado y interacción de componentes en pruebas. |
| `@types/react` | 19.3.3 | Desarrollo | Tipos de React para herramientas de análisis. |
| `@types/react-dom` | 19.3.0 | Desarrollo | Tipos de React DOM para herramientas de análisis. |
| `@vitejs/devtools` | 0.8.3 | Desarrollo | Integración de DevTools con Vite. |
| `@vitejs/devtools-rolldown` | 0.8.3 | Desarrollo | Adaptador de DevTools para Rolldown. |
| `@vitejs/devtools-vite` | 0.8.3 | Desarrollo | Integración de DevTools específica de Vite. |
| `@vitejs/plugin-react` | 6.3.1 | Desarrollo | Soporte de React y Fast Refresh en Vite. |
| `babel-plugin-react-compiler` | 1.0.0 | Desarrollo | Compilación de React con el plugin configurado. |
| `eslint` | 10.17.0 | Desarrollo | Análisis estático del código JavaScript y JSX. |
| `eslint-plugin-react-hooks` | 7.1.1 | Desarrollo | Reglas de ESLint para hooks de React. |
| `eslint-plugin-react-refresh` | 0.5.8 | Desarrollo | Reglas de ESLint para componentes con React Refresh. |
| `globals` | 17.15.0 | Desarrollo | Definiciones de variables globales para ESLint. |
| `jsdom` | 31.2.0 | Desarrollo | Entorno DOM para las pruebas de componentes. |
| `vite` | 8.4.2 | Desarrollo | Servidor de desarrollo y compilación del frontend. |
| `vitest` | 5.1.2 | Desarrollo | Ejecución de pruebas unitarias de componentes. |

## Instalar y ejecutar

### Backend

Desde `backend/`:

```bash
./gradlew bootRun
```

En Windows:

```bat
gradlew.bat bootRun
```

Para ejecutar las pruebas del backend:

```bash
./gradlew test
```

### Frontend

Desde `frontend/`:

```bash
npm install
npm run dev
```

## URLs locales

- Backend: http://localhost:8080
- Frontend: http://localhost:5173

## Nota sobre versiones

- Todas las dependencias directas de `backend/build.gradle` llevan una versión
  exacta escrita.
- Todas las dependencias directas de `frontend/package.json` llevan una versión
  exacta escrita. `package-lock.json` registra la resolución concreta.
- No se declara una versión mínima de Git en los archivos revisados.
- No se declara una versión mínima de npm en `package.json`; el mínimo de
  9.0.0 se indica por la compatibilidad de `lockfileVersion: 3`.
