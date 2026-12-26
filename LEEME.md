# Clinexa · Sesión 03 resuelta

**Objetivo de la HU-03**. Consultar cuántas citas confirmadas tiene un médico en una fecha y un turno. Se incluye la solución anterior de horarios disponibles. El sistema usa datos ficticios y conserva los ocho bloques de cada turno.

## Para empezar

Abre **Clinexa_Codigo_Explicado.html** con tu navegador. La guía funciona sin Internet ni servidor y usa resultados guardados de las consultas a esta versión. Dentro de ella puedes recorrer los ocho bloques, cambiar el turno y leer las clases completas. Si editas los archivos Java, consulta la API local para ver tus cambios.

## Ejecuta la API en Windows

1. Extrae todo el ZIP en una carpeta nueva para conservar tus ejercicios previos.
2. En IntelliJ IDEA, abre la carpeta donde están `pom.xml`, `mvnw.cmd` y `src`. Selecciona JDK 21 y carga el proyecto Maven. La primera ejecución puede necesitar Internet para descargar Maven y las dependencias.
3. Ejecuta la clase `pe.clinexa.ClinexaApplication` o usa PowerShell en la misma carpeta. Elige una de las dos formas para dejar libre el puerto 8088.

```powershell
java -version
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

Cuando aparezca `Started ClinexaApplication`, abre el [total de citas del día](http://127.0.0.1:8088/api/medicos/9/horarios/total-reservados?fecha=2026-12-22&turno=DIA). La respuesta esperada es el número **2**.
Para detener el proceso pulsa Ctrl+C en PowerShell o el botón rojo en IntelliJ. En macOS y Linux se puede usar `sh mvnw test` y `sh mvnw spring-boot:run`.

## El ejemplo que explica el resultado

El 22 de diciembre de 2026, la Dra. Diana Peña (ID 9) tiene dos citas confirmadas, una retención temporal, dos pausas y tres horas libres por la mañana. Las otras fechas y médicos de este ejemplo tienen todos los cupos libres.

| Hora | Estado | Total de confirmadas al llegar a esa hora |
|---|---|---|
| 08:00 | RESERVADO | 1 |
| 08:30 | RESERVADO | 2 |
| 09:00 | DISPONIBLE | 2 |
| 09:30 | SIN_ATENCION | 2 |
| 10:00 | SIN_ATENCION | 2 |
| 10:30 | DISPONIBLE | 2 |
| 11:00 | EN_RESERVA | 2 |
| 11:30 | DISPONIBLE | 2 |

**La diferencia decisiva**. A las 11:00 el sistema retiene el cupo mientras espera una confirmación. Por eso esa hora queda fuera tanto de las confirmadas como de las disponibles. Para este ejemplo una cita ocupa exactamente un bloque de 30 minutos.

## Cinco consultas GET

Cada enlace funciona después de iniciar la API local. Los parámetros de fecha y turno se aplican a las tres consultas de agenda.

| Enlace | Qué devuelve |
| --- | --- |
| [Especialidades](http://127.0.0.1:8088/api/especialidades) | Seis especialidades |
| [Médicos de Ginecología](http://127.0.0.1:8088/api/especialidades/5/medicos) | Dos médicos |
| [Agenda del turno](http://127.0.0.1:8088/api/medicos/9/horarios?fecha=2026-12-22&turno=DIA) | Los ocho bloques, incluidos los ocupados |
| [Cupos libres](http://127.0.0.1:8088/api/medicos/9/horarios/total-disponibles?fecha=2026-12-22&turno=DIA) | 3 |
| [Citas confirmadas](http://127.0.0.1:8088/api/medicos/9/horarios/total-reservados?fecha=2026-12-22&turno=DIA) | 2 |

En las dos últimas consultas, cambiar el valor de `turno` a `TARDE` da 8 libres y 0 confirmadas. Si se omite el turno, se usa `DIA`. La fecha es obligatoria. Un ID inexistente produce HTTP 404. Una fecha inválida o un turno desconocido produce HTTP 400.

## Sigue el código en IntelliJ

Dentro de `src/main/java/pe/clinexa` lee las clases en este orden.

1. **ClinexaApplication** inicia Spring Boot y el servidor local.
2. **AgendaController.totalReservados** recibe el ID de la ruta y la fecha y el turno de la consulta. `validarMedico` detiene la solicitud con 404 si el médico no existe.
3. **AgendaService.contarReservados** pide a `horarios` los ocho bloques. El método `horarios` calcula cada hora y llama a `ReglaHorario.decidir` para determinar su estado.
4. **ReglaHorario.decidir** revisa en orden si el médico atiende, si hay cita y si existe retención. Cada `return` termina el método para ese bloque.
5. **AgendaService.contarPorEstado** recibe los bloques y el estado buscado. Inicia `total` en cero. Cada vuelta del `for` compara los valores del enum con `==`. Solo si coinciden, `total++` suma uno. El `return` va después del recorrido para contar las ocho horas.
6. El controlador devuelve el entero al navegador. `contarDisponibles` utiliza el mismo recorrido con `DISPONIBLE`.

Para observarlo en IntelliJ, pon un punto de interrupción en la línea `if (horario.estado() == buscado)` y ejecuta ClinexaApplication en modo Debug. Abre la consulta de reservas. Revisa `horario`, `buscado` y `total`. Con F8 avanzas una línea y con F9 continúas hasta la siguiente parada. Quita el punto y pulsa F9 para terminar la respuesta.

## Pruebas incluidas

- `src/test/java/pe/clinexa` contiene 15 pruebas JUnit. Cubren la regla, el catálogo, la agenda, los totales y el controlador.
- Importa `Clinexa_Sesion03.postman_collection.json` en Postman de escritorio y ejecuta la colección con la API en marcha. Sus 18 consultas tienen 34 comprobaciones, incluidos los errores esperados. La carpeta 03 se centra en las citas confirmadas.
- `consultas.http` contiene las mismas peticiones para un cliente HTTP del editor.
- `Clinexa01.java` conserva el ejemplo independiente sobre cruces de citas. Para ver los seis casos resueltos puedes usar `java Clinexa01.java`. El comando `java src/main/java/pe/clinexa/ReglaHorario.java` muestra cinco ejemplos de estados.

## Alcance

Este proyecto local enseña a consultar y contar horarios con datos de ejemplo en memoria. El servidor solo escucha en este equipo. El prototipo web, las reservas persistentes, el acceso por usuarios, los pagos reales y MySQL quedan fuera de esta sesión.
