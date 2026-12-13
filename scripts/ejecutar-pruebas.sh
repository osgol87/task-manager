#!/usr/bin/env bash

set -uo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
OUTPUT_DIR="$ROOT_DIR/test-output"
LOG_DIR="$OUTPUT_DIR/logs"
RESUMEN=()

cd "$ROOT_DIR" || exit 1

rm -rf "$OUTPUT_DIR"
mkdir -p "$LOG_DIR"

registrar_estado() {
	local nombre="$1"
	local estado="$2"
	RESUMEN+=("$nombre: $estado")
}

mostrar_resumen() {
	local resumen_archivo="$OUTPUT_DIR/resumen.txt"

	printf '\nResumen de pruebas\n'
	printf '%s\n' "${RESUMEN[@]}"
	printf '\nResultados guardados en: %s\n' "$OUTPUT_DIR"

	{
		printf 'Resumen de pruebas\n'
		printf '%s\n' "${RESUMEN[@]}"
		printf '\nResultados guardados en: %s\n' "$OUTPUT_DIR"
	} > "$resumen_archivo"
}

fallar() {
	local mensaje="$1"
	local codigo="${2:-1}"

	printf '\nERROR: %s\n' "$mensaje" >&2
	registrar_estado "Ejecución" "ERROR ($codigo)"
	mostrar_resumen
	exit "$codigo"
}

ejecutar_paso() {
	local nombre="$1"
	local archivo_log="$2"
	shift 2

	printf '\n==> %s\n' "$nombre"

	if "$@" 2>&1 | tee "$LOG_DIR/$archivo_log"; then
		registrar_estado "$nombre" "OK"
	else
		local codigo="${PIPESTATUS[0]}"
		registrar_estado "$nombre" "ERROR ($codigo)"
		mostrar_resumen
		exit "$codigo"
	fi
}

copiar_directorio() {
	local origen="$1"
	local destino="$2"

	if [ ! -d "$origen" ]; then
		fallar "No se encontró el directorio esperado: $origen"
	fi

	mkdir -p "$destino" || fallar "No se pudo crear el directorio: $destino"
	cp -R "$origen"/. "$destino"/ || fallar "No se pudo copiar $origen a $destino"
}

ejecutar_paso \
	"Instalar dependencias del frontend" \
	"01-instalar-frontend.log" \
	bash -c 'cd "$1" && npm install' _ "$ROOT_DIR/frontend"

ejecutar_paso \
	"Instalar dependencias de E2E" \
	"02-instalar-e2e.log" \
	bash -c 'cd "$1" && npm install' _ "$ROOT_DIR/e2e"

ejecutar_paso \
	"Instalar navegador Chromium de Playwright" \
	"03-instalar-chromium.log" \
	bash -c 'cd "$1" && npx playwright install chromium' _ "$ROOT_DIR/e2e"

ejecutar_paso \
	"Pruebas del backend con cobertura" \
	"04-backend.log" \
	bash -c 'cd "$1" && ./gradlew test jacocoTestReport' _ "$ROOT_DIR/backend"

copiar_directorio \
	"$ROOT_DIR/backend/build/reports/jacoco/test" \
	"$OUTPUT_DIR/coverage/backend"

ejecutar_paso \
	"Pruebas del frontend con cobertura" \
	"05-frontend.log" \
	bash -c 'cd "$1" && npm run test:coverage' _ "$ROOT_DIR/frontend"

copiar_directorio \
	"$ROOT_DIR/frontend/coverage" \
	"$OUTPUT_DIR/coverage/frontend"

ejecutar_paso \
	"Pruebas E2E" \
	"06-e2e.log" \
	bash -c 'cd "$1" && npm test' _ "$ROOT_DIR/e2e"

copiar_directorio \
	"$ROOT_DIR/e2e/test-results" \
	"$OUTPUT_DIR/e2e-test-results"

registrar_estado "Copiar informes" "OK"
mostrar_resumen
