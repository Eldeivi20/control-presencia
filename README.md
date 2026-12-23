# control-presencia

Sistema de control de presencia para registrar fichajes, definir horarios y consultar el cumplimiento horario de personas. Proyecto extraordinario de Ingeniería del Software II (EII, ULPGC).

## Objetivo de la entrega

Construir un backend y tres aplicaciones frontend diferenciadas que permitan:

- Registrar entradas y salidas de una persona.
- Definir horarios de distintos tipos y asignarlos a personas durante un periodo.
- Evaluar los fichajes contra el horario asignado y consultar el estado resultante: presencia actual, ausencias, retrasos, salidas tempranas, horas trabajadas e incidencias.

El sistema soporta las tres familias de horario exigidas, modeladas con cuatro tipos:

| Tipo | Ejemplo |
|---|---|
| Horario corrido | Oficina de lunes a viernes de 08:00 a 15:00 |
| Horario partido | Restaurante de martes a domingo de 12:00 a 16:00 y de 20:00 a 24:00 |
| Turnos rotatorios | Planta de hospital con dos mañanas, dos tardes, dos noches y dos días de descanso |
| Guardias | Urgencias de hospital con guardias de 24 horas en fin de semana y de 17 horas entre semana |

Como idea propia, el sistema añade un calendario de festivos por centro de trabajo y la justificación de incidencias, explicados en [Idea propia: festivos e incidencias justificadas](#idea-propia-festivos-e-incidencias-justificadas).

## Decisiones tecnológicas

| Aspecto | Elección |
|---|---|
| Lenguaje | Java, compilado con `release 25` |
| JDK | 25 o superior (desarrollado con OpenJDK 27) |
| Construcción | Maven multimódulo con Maven Wrapper |
| Backend HTTP | Javalin |
| JSON | Gson |
| Persistencia | SQLite mediante JDBC |
| Frontends | Aplicaciones de escritorio Swing |
| Pruebas | JUnit 5 |

## Estructura de la entrega

| Módulo | Responsabilidad |
|---|---|
| `presence-backend` | Backend ejecutable de forma independiente con arquitectura hexagonal |
| `presence-client` | Adaptador de comunicación HTTP sustituible compartido por los frontends |
| `presence-desktop` | Piezas de escritorio comunes a los frontends: comandos, textos en español y componentes Swing |
| `attendance-app` | Frontend de registro de asistencia |
| `presence-query-app` | Frontend de consulta de presencia e incidencias |
| `schedule-admin-app` | Frontend de definición y asignación de horarios |

## Modelo de dominio

El dominio vive en `presence-backend`, en el paquete `software.ulpgc.presence.domain`, y no depende de ninguna librería externa. El modelo se organiza en subpaquetes por concepto:

| Paquete | Contenido |
|---|---|
| `domain.model.time` | Tramos, intervalos y periodos de fechas |
| `domain.model.employee` | Personas |
| `domain.model.schedule` | Horarios, turnos, guardias, jornadas esperadas y asignaciones |
| `domain.model.attendance` | Fichajes, línea temporal de fichajes, jornadas registradas, estado diario, incidencias y sus justificaciones |
| `domain.model.calendar` | Festivos y calendario de festivos |
| `domain.service` | Servicios de dominio que calculan la presencia |
| `domain.exceptions` | Errores de dominio |

| Concepto | Clase | Descripción |
|---|---|---|
| Persona | `Employee`, `EmployeeId` | Persona de prueba identificada por un código, con un nombre visible y su centro de trabajo |
| Tramo horario | `TimeSlot` | Hora de inicio y duración. Permite tramos que cruzan la medianoche y guardias de 24 horas |
| Intervalo concreto | `TimeInterval`, `TimeIntervals` | Tramo situado en una fecha. Calcula duración, pertenencia y solapamiento con otros intervalos |
| Periodo | `DateRange` | Rango de fechas con ambos extremos incluidos |
| Horario | `Schedule` | Interfaz sellada que implementan los cuatro tipos de horario |
| Jornada esperada | `ExpectedWorkday`, `ExpectedWorkdays` | Intervalos que un horario espera que se trabajen en una fecha. Está vacía en los días de descanso y en los festivos, que además indican de qué festivo se trata |
| Semana laboral | `WorkingDays`, `WeeklyTimetable` | Días laborables de la semana y tramos diarios que se repiten en ellos |
| Turno | `Shift`, `RestDay`, `RotationDay` | Turno con nombre o día de descanso dentro de una rotación |
| Guardia | `Guard` | Tramo de guardia que empieza en una fecha concreta |
| Asignación | `ScheduleAssignment` | Horario (`ScheduleId`) asignado a una persona durante un periodo |
| Plan de horarios | `SchedulePlan` | Asignaciones de una persona con sus horarios. Indica qué jornada se espera cada día, con o sin los festivos de su centro, y garantiza que las asignaciones no se solapan |
| Festivo | `Holiday` | Día no laborable con nombre, para todos los centros de trabajo o para uno solo |
| Calendario de festivos | `HolidayCalendar` | Festivos ordenados por fecha. Indica si un día es festivo en un centro y garantiza que no se declaran dos festivos que coinciden |
| Fichaje | `ClockEvent` | Entrada o salida (`ClockEventType`) con fecha, hora, persona y origen (`ClockEventOrigin`) |
| Incidencia | `Incident`, `IncidentType` | Retraso, salida temprana, ausencia, salida pendiente o trabajo fuera de horario, con su desviación y, si está justificada, el motivo |
| Justificación | `Justification`, `IncidentJustifications` | Motivo que justifica las incidencias de una persona durante un periodo, las de un tipo o todas. Las justificaciones de una persona nunca cubren dos veces la misma incidencia |
| Línea temporal | `AttendanceTimeline`, `ClockingRules` | Fichajes de una persona en orden cronológico y siempre coherentes. Empareja entradas con salidas y sabe si hay una entrada abierta |
| Jornada registrada | `WorkdayRecord` | Jornada esperada de una fecha junto con los periodos trabajados y la entrada abierta que le corresponden |
| Resultado diario | `DailyAttendance`, `DailyStatus` | Estado del día, incidencias, horas trabajadas y desviación |
| Tolerancia | `PunctualityTolerance` | Margen de puntualidad que se concede en entradas y salidas |

Las reglas de validación se aplican en el propio constructor de cada objeto, de modo que un objeto de dominio nunca existe en un estado inválido. Los errores se expresan con excepciones que heredan de `DomainException`:

| Excepción | Cuándo se produce |
|---|---|
| `MissingRequiredValueException` | Falta un dato obligatorio o está en blanco |
| `InvalidTimeSlotException` | El tramo dura cero horas o más de 24 horas |
| `InvalidTimeIntervalException` | El intervalo no empieza antes de terminar |
| `InvalidDateRangeException` | El periodo termina antes de empezar |
| `NegativeDeviationException` | La desviación de una incidencia es negativa |
| `InvalidScheduleException` | Clase base de los errores al definir un horario |
| `NoWorkingDaysException` | Un horario semanal no tiene ningún día laborable |
| `OverlappingTimeSlotsException` | Los tramos diarios se solapan entre sí o con el primer tramo del día siguiente |
| `ContinuousScheduleNeedsOneSlotException` | Un horario corrido no tiene exactamente un tramo diario |
| `SplitScheduleNeedsTwoSlotsException` | Un horario partido tiene menos de dos tramos diarios |
| `RotationWithoutShiftsException` | Una rotación no contiene ningún turno de trabajo |
| `OverlappingShiftsException` | Un turno empieza antes de que termine el del día anterior |
| `OnCallScheduleWithoutGuardsException` | Un calendario de guardias no contiene ninguna guardia |
| `OverlappingGuardsException` | Dos guardias se solapan |
| `InvalidClockEventException` | Clase base de los fichajes incoherentes |
| `DuplicateClockInException` | Se ficha una entrada teniendo ya una entrada abierta |
| `ClockOutWithoutClockInException` | Se ficha una salida sin una entrada previa abierta |
| `ClockEventOutOfOrderException` | El fichaje no es posterior al último registrado |
| `ClockEventOfAnotherEmployeeException` | Un fichaje de otra persona se mezcla en una línea temporal |
| `NegativeToleranceException` | La tolerancia de puntualidad es negativa |
| `ClockEventInTheFutureException` | Se intenta registrar un fichaje con una hora posterior a la actual |
| `OverlappingAssignmentException` | Se asigna un horario en un periodo que se solapa con otra asignación de la misma persona |
| `ScheduleNotAssignedException` | La persona no tiene ningún horario asignado |
| `DateOutsideAssignmentPeriodException` | La fecha queda fuera de todos los periodos asignados a la persona |
| `HolidayAlreadyDeclaredException` | Se declara un festivo el mismo día que otro del mismo centro, o el mismo día que uno de todos los centros |
| `OverlappingJustificationException` | Se justifican incidencias que ya están justificadas durante parte del periodo |

## Tipos de horario soportados

Todos los horarios implementan la interfaz sellada `Schedule`, que responde a una única pregunta: qué jornada se espera en una fecha (`expectedWorkdayOn(LocalDate)`). Cada tipo la responde con sus propias reglas. Así, el resto de la aplicación no necesita saber de qué tipo es un horario, y las reglas de horario corrido, partido, turno y guardia quedan cada una en su clase en lugar de repartidas en condicionales.

```mermaid
classDiagram
    class Schedule {
        <<sealed interface>>
        id() ScheduleId
        name() String
        expectedWorkdayOn(LocalDate) ExpectedWorkday
    }
    class RotationDay {
        <<sealed interface>>
        isWorkingDay() boolean
        expectedWorkdayOn(LocalDate) ExpectedWorkday
    }
    Schedule <|.. ContinuousSchedule
    Schedule <|.. SplitSchedule
    Schedule <|.. RotatingShiftSchedule
    Schedule <|.. OnCallSchedule
    ContinuousSchedule *-- WeeklyTimetable
    SplitSchedule *-- WeeklyTimetable
    WeeklyTimetable *-- WorkingDays
    WeeklyTimetable *-- TimeSlot
    RotatingShiftSchedule *-- RotationDay
    RotationDay <|.. Shift
    RotationDay <|.. RestDay
    Shift *-- TimeSlot
    OnCallSchedule *-- Guard
    Guard *-- TimeSlot
```

La interfaz es sellada para que el compilador conozca todos los tipos de horario. Los adaptadores que traduzcan horarios a JSON o a SQLite podrán usar un `switch` exhaustivo, y si en el futuro se añade un tipo nuevo, el proyecto no compilará hasta que todos los adaptadores lo soporten. El horario corrido y el partido comparten su comportamiento por composición, a través de `WeeklyTimetable`, y no por herencia.

### Horario corrido: `ContinuousSchedule`

Un único tramo diario que se repite los días laborables de la semana.

- **Ejemplo:** oficina de lunes a viernes de 08:00 a 15:00. El lunes se esperan 7 horas seguidas y el sábado es día de descanso.
- **Regla:** exactamente un tramo diario.

### Horario partido: `SplitSchedule`

Dos o más tramos diarios que se repiten los días laborables de la semana. Comparte `WeeklyTimetable` con el horario corrido. Lo único que cambia es la regla sobre el número de tramos.

- **Ejemplo:** restaurante de martes a domingo, con comidas de 12:00 a 16:00 y cenas de 20:00 a 24:00. Se esperan 8 horas en dos intervalos, y los lunes está cerrado.
- **Reglas:** al menos dos tramos, ordenados por hora de inicio, que no pueden solaparse entre sí ni invadir el primer tramo del día siguiente.

### Turnos rotatorios: `RotatingShiftSchedule`

Un ciclo de días (`RotationDay`) que se repite a partir de una fecha de inicio. Cada día del ciclo es un turno con nombre (`Shift`) o un descanso (`RestDay`). La posición de una fecha en el ciclo son los días transcurridos desde el inicio, módulo la longitud del ciclo, así que también funciona con fechas anteriores al inicio.

- **Ejemplo:** planta de hospital desde el lunes 2 de noviembre de 2026 con el ciclo mañana (07:00 a 15:00), mañana, tarde (15:00 a 23:00), tarde, noche (23:00 a 07:00), noche, descanso y descanso. El 6 de noviembre toca noche, de 23:00 a 07:00 del día 7. El 10 de noviembre el ciclo vuelve a empezar.
- **Reglas:** al menos un turno de trabajo, y ningún turno puede empezar antes de que termine el del día anterior.

### Guardias: `OnCallSchedule`

Calendario de guardias (`Guard`) en fechas concretas, cada una con su propio tramo, que puede durar 24 horas o cruzar la medianoche.

- **Ejemplo:** urgencias de hospital en noviembre de 2026, con guardias de 24 horas los sábados 7 y 28 (de 08:00 a 08:00 del día siguiente) y una guardia de 17 horas el miércoles 18 (de 15:00 a 08:00 del día siguiente).
- **Reglas:** al menos una guardia, y las guardias no pueden solaparse.

### Reglas comunes a todos los tipos

- Una jornada pertenece a la fecha en la que empieza. El turno de noche del 6 de noviembre y la guardia del sábado 7 cuentan en esos días aunque terminen al día siguiente.
- Un tramo dura más de cero horas y como máximo 24. Si la hora de fin es anterior o igual a la de inicio, el tramo termina al día siguiente.
- Los cuatro ejemplos están en `ExampleSchedules`, dentro de los tests. `ScheduleTypesTest` comprueba que, en una misma fecha, cada tipo aplica sus propias reglas: el sábado 7 de noviembre se esperan 0, 8, 8 y 24 horas respectivamente.

## Reglas de fichaje y cálculo de presencia

El cálculo vive en el paquete `domain.service` y se reparte entre tres servicios de dominio, cada uno con una única responsabilidad:

| Servicio | Responsabilidad |
|---|---|
| `WorkdayAttribution` | Decide a qué jornada pertenece cada periodo trabajado |
| `WorkdayEvaluator` | Evalúa una jornada: sus incidencias y su estado |
| `PresenceEvaluator` | Evalúa a una persona día a día durante un periodo, combinando los dos anteriores |

Ninguno de ellos conoce la base de datos ni el reloj del sistema. Reciben los fichajes, las jornadas esperadas y el instante de la evaluación, lo que los hace deterministas y fáciles de probar.

### Secuencia de fichajes

`ClockingRules` define cuándo un fichaje puede seguir al anterior, y `AttendanceTimeline` garantiza que la secuencia completa de una persona cumple siempre esas reglas:

| Situación | Resultado |
|---|---|
| Entrada sin ninguna entrada abierta | Se acepta |
| Salida con una entrada abierta | Se acepta y cierra el periodo trabajado |
| Entrada teniendo ya una entrada abierta | `DuplicateClockInException` (fichaje duplicado) |
| Salida sin una entrada previa abierta | `ClockOutWithoutClockInException` |
| Fichaje anterior o simultáneo al último registrado | `ClockEventOutOfOrderException` |

Los fichajes solo se añaden al final de la secuencia y nunca se modifican, de modo que el historial es auditable. Cada entrada con su salida forma un periodo trabajado, y una entrada sin salida es la entrada abierta que indica que la persona está presente.

### A qué jornada pertenece un periodo trabajado

Cada periodo trabajado se asigna a la jornada esperada con la que más se solapa, de entre la del día de la entrada, la del día anterior y la del día siguiente. Si no se solapa con ninguna, pertenece al día en que se fichó la entrada. Así, la enfermera que entra a las 00:10 para el turno de noche que empezó a las 23:00 del día anterior tiene un retraso de 70 minutos en esa noche, y no un trabajo fuera de horario al día siguiente. Una entrada abierta se asigna del mismo modo, considerando lo trabajado hasta el momento de la evaluación, con un máximo de 24 horas.

### Tolerancia de puntualidad

`PunctualityTolerance` define el margen que se concede en las entradas y en las salidas. En los ejemplos es de 5 minutos: entrar a las 08:04 en un horario de 08:00 no es un retraso, y entrar a las 08:20 es un retraso de 20 minutos.

### Incidencias

Las incidencias se calculan a partir de los fichajes cada vez que se evalúa una jornada, y no se almacenan. Cada tramo esperado se evalúa por separado, por lo que en un horario partido también cuenta el retraso al volver de la pausa.

| Incidencia | Cuándo aparece | Desviación |
|---|---|---|
| `LATE_ARRIVAL` (retraso) | La primera entrada de un tramo es posterior a su inicio más la tolerancia | Tiempo de retraso |
| `EARLY_DEPARTURE` (salida temprana) | Terminado el tramo, la última salida fue anterior a su fin menos la tolerancia | Tiempo que faltó |
| `ABSENCE` (ausencia) | Pasado el inicio de un tramo más la tolerancia, no hay ninguna entrada en él | Duración del tramo |
| `MISSING_CLOCK_OUT` (salida pendiente) | La persona sigue dentro después del fin de su jornada más la tolerancia | Ninguna |
| `WORK_OUTSIDE_SCHEDULE` (trabajo fuera de horario) | Un periodo trabajado no se solapa con ningún tramo esperado | Duración del periodo |

### Estado diario

`DailyStatus` resume cada jornada con un único estado. Se comprueban en este orden:

| Estado | Significado |
|---|---|
| `PRESENT` (presente) | Tiene una entrada abierta y su jornada no ha terminado |
| `PENDING_CLOCK_OUT` (salida pendiente) | Tiene una entrada abierta y su jornada ya terminó |
| `COMPLIANT` (conforme) | Ha trabajado y no tiene incidencias |
| `WITH_INCIDENTS` (con incidencias) | Ha trabajado y tiene alguna incidencia sin justificar |
| `JUSTIFIED` (justificada) | Ha trabajado, o ya debía haber empezado, y todas sus incidencias están justificadas |
| `HOLIDAY` (festivo) | Es festivo en su centro, su horario descansa en festivos y no ha trabajado |
| `REST_DAY` (descanso) | No se esperaba trabajo y no ha trabajado |
| `ABSENT` (ausente) | Se esperaba trabajo, ya debía haber empezado, no ha fichado y la ausencia no está justificada |
| `NOT_STARTED` (sin empezar) | Se espera trabajo más tarde y todavía no ha fichado |

### Horas trabajadas y desviación

Las horas trabajadas son la suma de los periodos cerrados, con entrada y salida, asignados a la jornada. Una entrada abierta no suma hasta que se ficha la salida. La desviación es la diferencia entre lo trabajado y lo esperado: positiva si se ha trabajado de más y negativa si se ha trabajado de menos.

### Casos verificados

`WorkdayEvaluatorTest` y `PresenceEvaluatorTest` recorren los casos principales con los horarios de ejemplo y 5 minutos de tolerancia:

| Caso | Resultado |
|---|---|
| Oficina: entrada a las 07:58 y salida a las 15:02 | Conforme, 7 h 4 min trabajadas y desviación de +4 min |
| Oficina: entrada a las 08:20 y salida a las 15:00 | Retraso de 20 minutos |
| Oficina: ningún fichaje a las 18:00 | Ausente, con una desviación de −7 h |
| Oficina: entrada a las 07:55 y siguen dentro a las 16:00 | Salida pendiente |
| Restaurante: vuelve a las 20:15 para las cenas | Retraso de 15 minutos en el segundo tramo |
| Restaurante: no vuelve para las cenas | Ausencia de 4 horas en ese tramo |
| Hospital: turno de noche de 22:50 a 07:05 | Conforme en el día en que empezó el turno |
| Hospital: entrada a las 00:10 para el turno de noche | Retraso de 70 minutos en la noche anterior |
| Urgencias: guardia de 24 horas cubierta de 07:55 a 08:10 | Conforme, con una desviación de +15 min |

### Límites conocidos de estas reglas

- Un fichaje olvidado bloquea el siguiente: si una persona no fichó la salida, no puede fichar una nueva entrada hasta que esa salida se registre con un fichaje de corrección, indicando su hora real y el origen `MANUAL_CORRECTION`.
- La salida temprana solo se juzga cuando termina el tramo, porque hasta entonces la persona puede volver.
- La tolerancia es la misma para todos los horarios y todas las personas.
- Las horas extra de un periodo que se solapa con la jornada no generan incidencia: solo aumentan la desviación.

## Idea propia: festivos e incidencias justificadas

### Por qué

Con solo los horarios, el sistema daba por ausente a toda la oficina el día de Navidad y no distinguía a quien faltó por una cita médica de quien no se presentó. Son las dos primeras preguntas de quien revisa la consulta de presencia y, sin respuesta, obligan a corregir las cifras a mano fuera del sistema. La idea propia añade lo necesario para que las incidencias reflejen la realidad: un calendario de festivos por centro de trabajo y la justificación de incidencias, ambos auditados como el resto de modificaciones.

### Festivos

- Un festivo (`Holiday`) tiene una fecha, un nombre y, opcionalmente, un centro de trabajo. Sin centro se aplica a todos; con centro, solo a las personas de ese centro, como una fiesta local.
- Los horarios semanales, corrido y partido, descansan en festivo: ese día no se espera trabajo y su estado es `HOLIDAY`. Los turnos rotatorios y las guardias no descansan, porque existen para cubrir el servicio todos los días, festivos incluidos. Cada tipo de horario lo indica con `restsOnHolidays()`, y `SchedulePlan.observing` combina el plan de la persona con el calendario de su centro.
- No se pueden declarar dos festivos que coincidan: el mismo día para el mismo centro, o el mismo día cuando uno de los dos es de todos los centros (`HOLIDAY_ALREADY_DECLARED`).
- Un festivo local solo se puede declarar para un centro en el que trabaje alguien (`WORK_CENTER_NOT_FOUND`), para que una errata en el nombre no cree un festivo que no se aplica a nadie.
- Quien trabaja en un festivo de su horario semanal tiene un trabajo fuera de horario, igual que en un día de descanso.

### Incidencias justificadas

- Una justificación (`Justification`) cubre las incidencias de una persona durante un periodo, las de un tipo o todas, y lleva un motivo: una baja médica de una semana justifica todas sus incidencias, y una cita médica solo la ausencia de ese día.
- Cada incidencia cubierta lleva el motivo de su justificación. Si todas las incidencias de un día están justificadas, el día pasa a `JUSTIFIED`.
- Las mismas incidencias no se pueden justificar dos veces (`OVERLAPPING_JUSTIFICATION`). Sí se pueden justificar tipos distintos en los mismos días y periodos futuros, como unas vacaciones.
- El periodo debe estar cubierto por las asignaciones de la persona (`SCHEDULE_NOT_ASSIGNED` o `DATE_OUTSIDE_ASSIGNMENT_PERIOD`).
- Justificar no cambia las horas: el tiempo trabajado y la desviación siguen siendo los reales, porque se justifica el motivo de la incidencia, no un trabajo que no se hizo.

### Cómo atraviesa la arquitectura

La idea se construyó capa a capa, igual que el resto del sistema, sin cambiar el diseño de ninguna:

| Capa | Piezas |
|---|---|
| Dominio | `Holiday` y `HolidayCalendar` en `domain.model.calendar`; `Justification` e `IncidentJustifications` en `domain.model.attendance`. `WorkdayEvaluator` aplica las justificaciones y decide los estados `HOLIDAY` y `JUSTIFIED` |
| Aplicación | `DeclareHolidayUseCase`, `ListHolidaysUseCase`, `JustifyIncidentsUseCase` y `ListJustificationsUseCase`, los decoradores de auditoría `AuditedHolidayDeclaration` y `AuditedIncidentJustification` y los puertos de salida `HolidayRepository` y `JustificationRepository` |
| Persistencia | Tablas `holidays` y `justifications`, que solo admiten inserciones |
| API HTTP | `GET` y `POST` en `/holidays` y en `/employees/{employeeId}/justifications`. Cada jornada indica su festivo y cada incidencia el motivo de su justificación |
| Cliente | `AdministrationGateway` añade `holidays`, `declareHoliday`, `justificationsOf` y `justifyIncidents` |
| Frontends | Pestañas «Festivos» y «Justificaciones» en la definición de horarios. La consulta y el registro de asistencia muestran el festivo de cada día y el motivo de cada incidencia justificada |

### Verificación

| Prueba | Qué comprueba |
|---|---|
| `HolidayCalendarTest` | Festivos de todos los centros y locales, los que coinciden y se rechazan, los de centros distintos el mismo día y el orden por fecha |
| `IncidentJustificationsTest` | Qué incidencias cubre cada justificación según la persona, el periodo y el tipo, y qué solapes se rechazan |
| `WorkdayEvaluatorTest`, `SchedulePlanTest` y `ScheduleTypesTest` | Los estados `HOLIDAY` y `JUSTIFIED`, y que la oficina y el restaurante descansan en festivo y la planta y las guardias no |
| `HolidayUseCasesTest` y `JustificationUseCasesTest` | Los casos de uso con todos sus errores, y que el informe, las incidencias y el estado diario aplican los festivos y las justificaciones |
| `AuditTrailTest` | Que declarar un festivo y justificar incidencias dejan una entrada de auditoría con los centros, el periodo y el motivo |
| `SqliteHolidayRepositoryTest` y `SqliteJustificationRepositoryTest` | Que se guardan y se recuperan en orden, y que no se pueden modificar ni borrar |
| `InitialDataLoaderTest` | Los festivos iniciales, que no se generan fichajes en festivo y que las justificaciones iniciales cubren incidencias que de verdad ocurrieron |
| `HolidayAndJustificationEndpointsTest` | La API de festivos y justificaciones con el backend real, sus errores, el festivo en el informe y la auditoría |
| `AdministrationGatewayContractTest` y `QueryGatewayContractTest` | Que el cliente declara festivos, justifica incidencias y recibe el festivo de cada jornada y el motivo de cada incidencia |
| `AdministrationCommandsTest`, `HolidaysTableTest`, `JustificationsTableTest` y `ScopeOptionTest` | Las pestañas de festivos y justificaciones, sin abrir ninguna ventana |

También se comprobó con el backend real en marcha, dibujando las ventanas en imágenes. La pestaña «Festivos» lista los festivos iniciales, declara un cierre del restaurante y explica en español el intento de repetirlo. La pestaña «Justificaciones» justifica la salida temprana de la oficinista. El estado del día de Navidad muestra a la oficinista y al camarero en «Festivo (Natividad del Señor)», mientras la enfermera mantiene su turno, y el resumen de la oficinista muestra el festivo de la Inmaculada Concepción, sus dos días justificados con su motivo y «5 incidencias (2 justificadas)».

### Límites conocidos de la idea propia

- Los festivos y las justificaciones no se pueden modificar ni borrar. Como los fichajes, quedan como registro auditable y la base de datos rechaza cualquier cambio, así que corregir uno equivocado exigiría una operación de anulación que no existe.
- Una justificación no cambia las horas ni la desviación: una ausencia justificada sigue restando del tiempo trabajado.
- Una justificación se aplica a días completos, no a un tramo concreto de una jornada partida.
- Los festivos móviles, como el Jueves Santo, hay que declararlos cada año: los datos iniciales solo incluyen los de fecha fija.
- Un festivo afecta igual a todos los horarios semanales de su centro: no se puede indicar que un horario semanal concreto trabaje en festivo.

## Arquitectura de sistemas

El sistema se compone de tres frontends de escritorio, un módulo de comunicación compartido, un backend y una base de datos. Cada pieza solo conoce a la siguiente a través de un contrato explícito. Los frontends comparten además `presence-desktop`, una librería con las piezas de escritorio que tienen en común.

```mermaid
flowchart LR
    subgraph FRONTENDS [Frontends Swing]
        ATTENDANCE[attendance-app<br/>Registro de asistencia]
        QUERY[presence-query-app<br/>Consulta]
        ADMIN[schedule-admin-app<br/>Definición de horarios]
    end
    DESKTOP[presence-desktop<br/>Piezas comunes de escritorio]
    FRONTENDS -. usan .-> DESKTOP
    subgraph CLIENT [presence-client]
        ATTENDANCE_GATEWAY[[AttendanceGateway]]
        QUERY_GATEWAY[[QueryGateway]]
        ADMIN_GATEWAY[[AdministrationGateway]]
        HTTP_GATEWAY[HttpPresenceGateway]
    end
    subgraph BACKEND [presence-backend]
        API[API HTTP con Javalin]
        CORE[Casos de uso y dominio]
        PERSISTENCE[Adaptadores SQLite]
    end
    DATABASE[(SQLite<br/>data/presence.db)]
    ATTENDANCE --> ATTENDANCE_GATEWAY
    QUERY --> QUERY_GATEWAY
    ADMIN --> ADMIN_GATEWAY
    HTTP_GATEWAY -. implementa .-> ATTENDANCE_GATEWAY
    HTTP_GATEWAY -. implementa .-> QUERY_GATEWAY
    HTTP_GATEWAY -. implementa .-> ADMIN_GATEWAY
    HTTP_GATEWAY -- "HTTP + JSON en /api" --> API
    API --> CORE --> PERSISTENCE --> DATABASE
```

| Componente | Responsabilidad | Se comunica con | Contrato |
|---|---|---|---|
| `attendance-app`, `presence-query-app` y `schedule-admin-app` | Interfaces de usuario de fichaje, consulta y definición de horarios (fases 9 a 11) | `presence-client`, a través de su interfaz | `AttendanceGateway`, `QueryGateway` y `AdministrationGateway` |
| `presence-desktop` | Comandos, textos en español y componentes Swing que comparten los frontends | `presence-client`, solo para cargar las personas | `PresenceGateway` |
| `presence-client` | Adaptador de comunicación sustituible: traduce cada operación a una petición HTTP y la respuesta JSON a objetos Java | El backend, por HTTP | [Contrato de comunicación HTTP](#contrato-de-comunicación-http) |
| `presence-backend` | Reglas de horarios y presencia, casos de uso, auditoría y persistencia | La base de datos, mediante sus adaptadores | Puertos de salida de la aplicación |
| SQLite | Almacenamiento de personas, horarios, asignaciones, fichajes, festivos, justificaciones y auditoría | Solo con el backend | [Esquema de la base de datos](#esquema-de-la-base-de-datos) |

Los frontends nunca acceden a la base de datos ni conocen las clases del backend. El backend tampoco depende de ningún componente visual. Ambas reglas se comprueban automáticamente: `ArchitectureRulesTest` en el backend, `ClientIndependenceTest` en el cliente, `DesktopIndependenceTest` en las piezas comunes de escritorio y `FrontendIndependenceTest` en cada frontend.

## Arquitectura interna del backend

El backend sigue una arquitectura hexagonal de puertos y adaptadores. Las dependencias apuntan siempre hacia el dominio: el dominio no conoce la aplicación, y la aplicación solo conoce el dominio y sus propios puertos. Los adaptadores de salida guardan los datos en SQLite, y el adaptador de entrada expone los casos de uso mediante una API HTTP con Javalin. `ArchitectureRulesTest` comprueba estas reglas de dependencia automáticamente, leyendo el código fuente de cada capa.

```mermaid
flowchart LR
    subgraph ENTRADA [Adaptadores de entrada]
        HTTP[API HTTP con Javalin]
    end
    subgraph APLICACION [Aplicación]
        IN[[Puertos de entrada]]
        AUD[Decoradores de auditoría]
        SVC[Servicios de aplicación]
        OUT[[Puertos de salida]]
    end
    subgraph DOMINIO [Dominio]
        MODEL[Modelo: personas, horarios, fichajes e incidencias]
        DS[Servicios de dominio: cálculo de presencia]
    end
    subgraph SALIDA [Adaptadores de salida]
        DB[(SQLite)]
        CLOCK[Reloj del sistema]
    end
    HTTP --> IN
    IN --> AUD --> SVC
    SVC --> MODEL
    SVC --> DS
    SVC --> OUT
    OUT -. implementado por .-> DB
    OUT -. implementado por .-> CLOCK
```

| Capa | Paquete | Contenido |
|---|---|---|
| Dominio | `domain.model.*` | Entidades y objetos valor: personas, horarios, fichajes, incidencias, festivos y justificaciones |
| Dominio | `domain.service` | Cálculo de presencia: `WorkdayAttribution`, `WorkdayEvaluator` y `PresenceEvaluator` |
| Dominio | `domain.exceptions` | Reglas de negocio incumplidas |
| Aplicación | `application.port.in` | Puertos de entrada: una interfaz por caso de uso y los datos que intercambian |
| Aplicación | `application.port.out` | Puertos de salida: lo que la aplicación necesita del exterior |
| Aplicación | `application.service` | Implementación de los casos de uso |
| Aplicación | `application.audit` | Auditoría de las modificaciones mediante decoradores |
| Aplicación | `application.exceptions` | Errores de la aplicación: elementos inexistentes o duplicados |
| Infraestructura | `infrastructure.persistence.sqlite` | Adaptadores de salida que guardan los datos en SQLite |
| Infraestructura | `infrastructure.time` | Adaptador de salida del reloj del sistema |
| Infraestructura | `infrastructure.seed` | Carga de los datos iniciales de prueba |
| Infraestructura | `infrastructure.wiring` | Raíz de composición: crea los adaptadores, los casos de uso y sus decoradores, y los conecta |
| Infraestructura | `infrastructure.http` | Adaptador de entrada HTTP con Javalin: rutas agrupadas por frontend y traducción de errores |
| Infraestructura | `infrastructure.http.json` | Representaciones JSON de las peticiones y respuestas, con Gson |
| Infraestructura | `infrastructure.configuration` | Configuración del backend: puerto, base de datos, zona horaria y tolerancia |
| Infraestructura | `infrastructure` | `Main`, el punto de entrada que arranca el backend |

### Casos de uso

Cada caso de uso es una interfaz (puerto de entrada) con una única implementación, y cada uno lo usará uno de los tres frontends:

| Puerto de entrada | Implementación | Qué hace | Frontend |
|---|---|---|---|
| `RegisterEmployeeUseCase` | `RegisterEmployeeService` | Da de alta una persona de prueba | Definición de horarios |
| `ListEmployeesUseCase` | `ListEmployeesService` | Lista las personas | Los tres |
| `DefineScheduleUseCase` | `DefineScheduleService` | Define un horario corrido, partido, de turnos rotatorios o de guardias | Definición de horarios |
| `ListSchedulesUseCase` | `ListSchedulesService` | Lista los horarios definidos | Definición de horarios |
| `AssignScheduleUseCase` | `AssignScheduleService` | Asigna un horario a una persona durante un periodo | Definición de horarios |
| `ListAssignmentsUseCase` | `ListAssignmentsService` | Lista las asignaciones de una persona | Definición de horarios |
| `RegisterClockEventUseCase` | `RegisterClockEventService` | Registra una entrada o una salida, en el momento actual o como corrección | Registro de asistencia |
| `GetCurrentPresenceUseCase` | `GetCurrentPresenceService` | Indica si la persona está dentro y el estado de su jornada actual | Registro de asistencia |
| `QueryAttendanceUseCase` | `QueryAttendanceService` | Informe de una persona en un periodo: estado de cada día, horas, desviación e incidencias | Consulta |
| `QueryClockEventsUseCase` | `QueryClockEventsService` | Fichajes de una persona en un periodo | Consulta |
| `QueryIncidentsUseCase` | `QueryIncidentsService` | Incidencias de todas las personas en un periodo, con filtro opcional por tipo | Consulta |
| `QueryDailyOverviewUseCase` | `QueryDailyOverviewService` | Estado de todas las personas en un día | Consulta |
| `QueryAuditTrailUseCase` | `QueryAuditTrailService` | Modificaciones registradas en un periodo | Consulta |
| `DeclareHolidayUseCase` | `DeclareHolidayService` | Declara un festivo para todos los centros o para uno | Definición de horarios |
| `ListHolidaysUseCase` | `ListHolidaysService` | Lista los festivos por orden de fecha | Definición de horarios |
| `JustifyIncidentsUseCase` | `JustifyIncidentsService` | Justifica las incidencias de una persona durante un periodo, las de un tipo o todas | Definición de horarios |
| `ListJustificationsUseCase` | `ListJustificationsService` | Lista las justificaciones de una persona | Definición de horarios |

### Puertos de salida

| Puerto de salida | Responsabilidad |
|---|---|
| `EmployeeRepository` | Guardar y buscar personas |
| `ScheduleRepository` | Guardar y buscar horarios |
| `AssignmentRepository` | Guardar y buscar asignaciones de horario |
| `ClockEventStore` | Añadir fichajes y recuperar los de una persona. Nunca los modifica ni los borra |
| `HolidayRepository` | Guardar y listar los festivos. Nunca los modifica ni los borra |
| `JustificationRepository` | Guardar las justificaciones y recuperar las de una persona. Nunca las modifica ni las borra |
| `AuditTrail` | Registrar y consultar las modificaciones |
| `TimeProvider` | Dar la fecha y la hora actuales, para que los casos de uso no dependan del reloj del sistema |

`PersonnelFiles` reúne, a partir de esos puertos, el expediente de cada persona (`PersonnelFile`): sus datos, su línea temporal de fichajes, su plan de horarios (`SchedulePlan`), el calendario de festivos y sus justificaciones. Los casos de uso de consulta trabajan sobre ese expediente y delegan el cálculo en los servicios de dominio.

### Auditoría con el patrón Decorator

Los seis casos de uso que modifican datos se envuelven en un decorador que implementa el mismo puerto de entrada y delega en el caso de uso real. Solo si la operación termina bien, deja una entrada en el `AuditTrail` con el instante, la acción, el sujeto y un detalle:

| Decorador | Acción registrada | Ejemplo de detalle |
|---|---|---|
| `AuditedEmployeeRegistration` | `EMPLOYEE_REGISTERED` | `Shop assistant F in Shop` |
| `AuditedScheduleDefinition` | `SCHEDULE_DEFINED` | Nombre del horario |
| `AuditedScheduleAssignment` | `SCHEDULE_ASSIGNED` | `Schedule office-continuous from 2026-11-01 to 2026-11-30` |
| `AuditedClockEventRegistration` | `CLOCK_EVENT_REGISTERED` | `CLOCK_IN at 2026-11-23T08:00 from ATTENDANCE_APP` |
| `AuditedHolidayDeclaration` | `HOLIDAY_DECLARED` | `Fiesta local for work center Oficina central` |
| `AuditedIncidentJustification` | `INCIDENTS_JUSTIFIED` | `ABSENCE from 2026-11-17 to 2026-11-17: Cita médica` |

Así la auditoría se añade sin modificar ningún caso de uso, siguiendo el principio abierto/cerrado, y cada clase mantiene una única responsabilidad.

### Errores de la aplicación

Las reglas de negocio incumplidas son excepciones del dominio (`DomainException`). Los errores que dependen de lo que hay guardado son excepciones de la aplicación (`ApplicationException`):

| Excepción | Cuándo se produce |
|---|---|
| `EmployeeNotFoundException` | La persona no existe |
| `ScheduleNotFoundException` | El horario no existe |
| `EmployeeAlreadyExistsException` | Ya hay una persona registrada con ese código |
| `ScheduleAlreadyExistsException` | Ya hay un horario definido con ese código |
| `WorkCenterNotFoundException` | No trabaja nadie en el centro de trabajo de un festivo local |

Correspondencia con los errores que exige el enunciado:

| Error del enunciado | Excepción |
|---|---|
| Persona inexistente | `EmployeeNotFoundException` |
| Fichaje duplicado | `DuplicateClockInException` |
| Fichaje incoherente | `ClockOutWithoutClockInException`, `ClockEventOutOfOrderException` y `ClockEventInTheFutureException` |
| Horario no asignado | `ScheduleNotAssignedException` |
| Fecha fuera de periodo | `DateOutsideAssignmentPeriodException` |
| Datos incompletos | `MissingRequiredValueException` |

### Reglas de los casos de uso

- Para fichar una entrada, la persona debe tener un horario asignado en la fecha de esa entrada. La salida se acepta siempre que cierre una entrada abierta, para que un turno de noche que termina después del periodo asignado pueda cerrarse.
- Un fichaje se registra con la hora actual o, como corrección, con una hora anterior indicada y el origen `MANUAL_CORRECTION`. Nunca con una hora futura.
- El informe de asistencia exige que todo el periodo consultado esté cubierto por asignaciones. La consulta de incidencias y el resumen diario recorren a todas las personas y solo evalúan los días que tienen horario.
- La presencia actual evalúa la jornada a la que pertenece la entrada abierta: a las 02:00, la enfermera del turno de noche aparece presente en la jornada que empezó el día anterior.

### Pruebas de la capa de aplicación

Los casos de uso se prueban con implementaciones en memoria de los puertos de salida, en el paquete `application.fakes` de los tests, y con un reloj fijo. `InMemoryPresenceSystem` carga los cuatro horarios de ejemplo asignados durante noviembre de 2026 a cuatro personas de prueba, más una quinta persona sin horario. Las pruebas recorren los flujos principales y todos los errores de la tabla anterior.

### Límites conocidos de la capa de aplicación

- No hay control de concurrencia: dos fichajes simultáneos de la misma persona podrían validarse a la vez.
- Cada consulta carga la línea temporal completa de la persona. Con volúmenes grandes convendría cargar solo una ventana de fechas.
- No hay autenticación ni permisos: cualquier cliente puede usar cualquier caso de uso.

## Persistencia en SQLite

Cada puerto de salida tiene su adaptador en `infrastructure.persistence.sqlite`. Todos comparten `SqliteDatabase`, que abre las conexiones con las claves foráneas activadas y ejecuta cada escritura dentro de una transacción, de modo que si algo falla no queda nada a medias.

| Puerto de salida | Adaptador | Tablas |
|---|---|---|
| `EmployeeRepository` | `SqliteEmployeeRepository` | `employees` |
| `ScheduleRepository` | `SqliteScheduleRepository` | `schedules`, `schedule_daily_slots`, `schedule_rotation_days` y `schedule_guards` |
| `AssignmentRepository` | `SqliteAssignmentRepository` | `schedule_assignments` |
| `ClockEventStore` | `SqliteClockEventStore` | `clock_events` |
| `HolidayRepository` | `SqliteHolidayRepository` | `holidays` |
| `JustificationRepository` | `SqliteJustificationRepository` | `justifications` |
| `AuditTrail` | `SqliteAuditTrail` | `audit_trail` |
| `TimeProvider` | `SystemTimeProvider`, en `infrastructure.time` | Reloj del sistema en la zona horaria configurada |

`SqliteSchema` crea las tablas al arrancar si todavía no existen, así que basta con borrar el fichero de la base de datos para empezar de cero. Por defecto el fichero es `data/presence.db`, dentro de una carpeta que `.gitignore` excluye del repositorio. La ruta se cambia con el ajuste `presence.database`, descrito en [Cómo compilar y ejecutar](#cómo-compilar-y-ejecutar).

`PresenceUseCases`, en `infrastructure.wiring`, es la raíz de composición: crea la base de datos y los adaptadores, construye cada caso de uso con sus dependencias, lo envuelve en su decorador de auditoría cuando modifica datos y expone los diecisiete casos de uso a través de sus puertos de entrada.

### Esquema de la base de datos

```mermaid
erDiagram
    employees ||--o{ schedule_assignments : "tiene asignados"
    schedules ||--o{ schedule_assignments : "se asigna en"
    schedules ||--o{ schedule_daily_slots : "corrido y partido"
    schedules ||--o{ schedule_rotation_days : "turnos rotatorios"
    schedules ||--o{ schedule_guards : "guardias"
    employees ||--o{ clock_events : "ficha"
    employees ||--o{ justifications : "tiene justificadas"
    employees {
        TEXT id PK
        TEXT display_name
        TEXT work_center
    }
    schedules {
        TEXT id PK
        TEXT name
        TEXT type
        TEXT working_days
        TEXT cycle_start
    }
    schedule_daily_slots {
        TEXT schedule_id FK
        INTEGER position
        TEXT start_time
        TEXT length
    }
    schedule_rotation_days {
        TEXT schedule_id FK
        INTEGER position
        TEXT shift_name
        TEXT start_time
        TEXT length
    }
    schedule_guards {
        TEXT schedule_id FK
        TEXT guard_date
        TEXT start_time
        TEXT length
    }
    schedule_assignments {
        TEXT employee_id FK
        TEXT schedule_id FK
        TEXT start_date
        TEXT end_date
    }
    clock_events {
        TEXT id PK
        TEXT employee_id FK
        TEXT occurred_at
        TEXT type
        TEXT origin
    }
    holidays {
        INTEGER id PK
        TEXT holiday_date
        TEXT name
        TEXT work_center
    }
    justifications {
        INTEGER id PK
        TEXT employee_id FK
        TEXT start_date
        TEXT end_date
        TEXT incident_type
        TEXT reason
    }
    audit_trail {
        INTEGER id PK
        TEXT recorded_at
        TEXT action
        TEXT subject
        TEXT detail
    }
```

Un festivo sin `work_center` es de todos los centros, y una justificación sin `incident_type` cubre todas las incidencias. Las fechas se guardan como `2026-11-23`, las horas como `08:00`, las duraciones en formato ISO-8601 (`PT8H`, `PT24H`) y los instantes como `2026-11-23T07:58:00`, un formato que se ordena correctamente como texto y permite consultar por rangos.

### Cómo se guarda cada tipo de horario

| Tipo | Fila en `schedules` | Detalle |
|---|---|---|
| Corrido (`CONTINUOUS`) | Días laborables en `working_days` | Un único tramo en `schedule_daily_slots` |
| Partido (`SPLIT`) | Días laborables en `working_days` | Dos o más tramos en `schedule_daily_slots` |
| Turnos rotatorios (`ROTATING_SHIFTS`) | Inicio del ciclo en `cycle_start` | Una fila por día del ciclo en `schedule_rotation_days`. Los descansos no tienen turno |
| Guardias (`ON_CALL`) | Sin datos adicionales | Una fila por guardia en `schedule_guards` |

`SqliteScheduleRepository` guarda cada tipo con un `switch` exhaustivo sobre la interfaz sellada `Schedule`. Si se añadiera un tipo de horario nuevo, el adaptador no compilaría hasta saber guardarlo.

### Trazabilidad

- Las tablas `clock_events`, `holidays`, `justifications` y `audit_trail` solo admiten inserciones: unos disparadores de la base de datos rechazan cualquier `UPDATE` o `DELETE`, de modo que un fichaje, un festivo o una justificación no se pueden modificar ni borrar, ni siquiera desde fuera de la aplicación. Las correcciones se registran como fichajes nuevos con origen `MANUAL_CORRECTION`.
- Cada fichaje guarda su origen: `ATTENDANCE_APP`, `MANUAL_CORRECTION`, `HTTP_API` o `INITIAL_DATA`.
- Cada alta de persona, definición de horario, asignación, fichaje, festivo y justificación deja una entrada en `audit_trail` con el instante en que se registró.
- Las claves foráneas impiden guardar fichajes, asignaciones o justificaciones de personas u horarios que no existen.

### Verificación de la persistencia

| Prueba | Qué comprueba |
|---|---|
| `SqliteDatabaseTest` | Que el esquema se puede crear varias veces, que los datos siguen tras reabrir el fichero, que una escritura fallida no deja nada a medias, y que funcionan los disparadores y las claves foráneas |
| `SqliteEmployeeRepositoryTest`, `SqliteScheduleRepositoryTest` y `SqliteAssignmentRepositoryTest` | Que cada repositorio guarda y recupera los objetos de dominio sin perder información, incluidos los cuatro tipos de horario |
| `SqliteClockEventStoreTest` y `SqliteAuditTrailTest` | Que los fichajes y la auditoría se guardan completos y se consultan en orden y por periodo |
| `SqliteHolidayRepositoryTest` y `SqliteJustificationRepositoryTest` | Que los festivos y las justificaciones se recuperan en orden, que una justificación de una persona inexistente se rechaza y que ninguno se puede modificar ni borrar |
| `PersistenceAcrossRestartTest` | Que personas, horarios, asignaciones, la entrada abierta y la auditoría siguen ahí al volver a arrancar el backend sobre el mismo fichero |
| `ArchitectureRulesTest` | Que el dominio y la aplicación no dependen de la infraestructura ni de ninguna librería externa |

### Límites conocidos de la persistencia

- No hay migraciones de esquema: las tablas solo se crean si no existen, así que un cambio de esquema obliga a borrar la base de datos.
- SQLite admite un único escritor a la vez. Para muchos fichajes simultáneos convendría un servidor de base de datos.

## Datos iniciales

Al arrancar sobre una base de datos sin personas, `InitialDataLoader` carga unos datos de prueba. Todas las fechas se calculan a partir del día del arranque, por lo que la demostración funciona sea cual sea la fecha. Los datos se cargan a través de los casos de uso, así que pasan las mismas validaciones que cualquier otro dato y quedan auditados. No contienen datos personales reales.

| Código | Persona | Centro | Horario asignado |
|---|---|---|---|
| `EMP-001` | Oficinista de prueba | Oficina central | Oficina: lunes a viernes de 08:00 a 15:00 |
| `EMP-002` | Camarero de prueba | Restaurante | Restaurante: martes a domingo de 12:00 a 16:00 y de 20:00 a 24:00 |
| `EMP-003` | Enfermera de prueba | Hospital: planta | Planta de hospital: dos mañanas, dos tardes, dos noches y dos descansos |
| `EMP-004` | Médico de guardia de prueba | Hospital: urgencias | Urgencias: guardias de 24 horas los sábados y de 17 horas los miércoles |
| `EMP-005` | Persona sin horario asignado | Oficina central | Ninguno, para poder probar el error de horario no asignado |

- Las asignaciones cubren desde 28 días antes del arranque hasta 180 días después.
- Se generan los fichajes de los 14 días anteriores a partir de la jornada esperada de cada persona, con origen `INITIAL_DATA`. Normalmente cada persona entra 3 minutos antes y sale 2 minutos después, pero hace 2 días llegó 18 minutos tarde, hace 5 días salió 45 minutos antes y hace 8 días no vino. Así, la consulta muestra incidencias desde el primer momento. Si alguno de esos días no le tocaba trabajar, esa incidencia no aparece.
- Se declaran los festivos de fecha fija del año del arranque y del siguiente para todos los centros (Año Nuevo, Epifanía del Señor, Fiesta del Trabajo, Día de Canarias, Asunción de la Virgen, Fiesta Nacional de España, Todos los Santos, Día de la Constitución Española, Inmaculada Concepción y Natividad del Señor) y una fiesta local de la oficina central el 24 de junio. Los fichajes de demostración los respetan: nadie con horario semanal ficha en un festivo de su centro.
- Se justifican dos incidencias de la demostración: la ausencia de la oficinista de hace 8 días, por una cita médica, y todas las del camarero el día de su salida temprana, por asuntos propios. El resto quedan sin justificar.
- Si al arrancar todavía no ha terminado un turno de noche o una guardia del día anterior, su entrada queda abierta y la persona aparece como presente.

## Contrato de comunicación HTTP

Los frontends se comunican con el backend mediante HTTP y JSON. Todas las rutas cuelgan de `http://localhost:7070/api`, con el puerto configurable.

- El cuerpo de las peticiones y de las respuestas es JSON en UTF-8.
- Las fechas se escriben como `2026-11-23`, las horas como `08:00` y los instantes como `2026-11-23T07:58:00`, en la zona horaria del backend.
- Las duraciones se expresan en minutos, y una desviación negativa indica que se trabajó menos de lo esperado.
- Los campos sin valor se omiten de la respuesta.

### Operaciones

| Método | Ruta | Qué hace | Respuesta correcta |
|---|---|---|---|
| `GET` | `/health` | Comprueba que el backend está en marcha | `200` con `{"status": "UP"}` |
| `GET` | `/employees` | Lista las personas | `200` con una lista de personas |
| `POST` | `/employees` | Da de alta una persona | `201` con la persona |
| `GET` | `/schedules` | Lista los horarios | `200` con una lista de horarios |
| `POST` | `/schedules` | Define un horario de cualquiera de los cuatro tipos | `201` con el horario |
| `GET` | `/employees/{employeeId}/assignments` | Lista las asignaciones de una persona | `200` con una lista de asignaciones |
| `POST` | `/employees/{employeeId}/assignments` | Asigna un horario a una persona durante un periodo | `201` con la asignación |
| `POST` | `/employees/{employeeId}/clock-events` | Ficha una entrada o una salida | `201` con el fichaje |
| `GET` | `/employees/{employeeId}/presence` | Indica si la persona está dentro y el estado de su jornada actual | `200` con la presencia actual |
| `GET` | `/employees/{employeeId}/attendance?from=&to=` | Informe de una persona en un periodo | `200` con el informe |
| `GET` | `/employees/{employeeId}/clock-events?from=&to=` | Fichajes de una persona en un periodo | `200` con una lista de fichajes |
| `GET` | `/incidents?from=&to=&type=` | Incidencias de todas las personas, con `type` opcional | `200` con una lista de incidencias |
| `GET` | `/presence?date=` | Estado de todas las personas en un día | `200` con una lista de estados diarios |
| `GET` | `/audit?from=&to=` | Modificaciones registradas en un periodo | `200` con una lista de entradas de auditoría |
| `GET` | `/holidays` | Lista los festivos por orden de fecha | `200` con una lista de festivos |
| `POST` | `/holidays` | Declara un festivo | `201` con el festivo |
| `GET` | `/employees/{employeeId}/justifications` | Lista las justificaciones de una persona | `200` con una lista de justificaciones |
| `POST` | `/employees/{employeeId}/justifications` | Justifica las incidencias de una persona durante un periodo | `201` con la justificación |

### Personas

```json
{"id": "EMP-010", "displayName": "Dependienta de prueba", "workCenter": "Tienda"}
```

### Horarios

El campo `type` indica el tipo de horario y qué otros campos lleva. Si la hora de fin es anterior o igual a la de inicio, el tramo termina al día siguiente: `"start": "08:00", "end": "08:00"` es una guardia de 24 horas.

```json
{"id": "office-continuous", "name": "Oficina", "type": "CONTINUOUS",
 "workingDays": ["MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY"],
 "slots": [{"start": "08:00", "end": "15:00"}]}
```

```json
{"id": "restaurant-split", "name": "Restaurante", "type": "SPLIT",
 "workingDays": ["TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"],
 "slots": [{"start": "12:00", "end": "16:00"}, {"start": "20:00", "end": "00:00"}]}
```

```json
{"id": "hospital-rotating-shifts", "name": "Planta de hospital", "type": "ROTATING_SHIFTS", "cycleStart": "2026-11-02",
 "cycle": [{"name": "Mañana", "start": "07:00", "end": "15:00"}, {"name": "Noche", "start": "23:00", "end": "07:00"}, {"rest": true}]}
```

```json
{"id": "emergency-guards", "name": "Urgencias", "type": "ON_CALL",
 "guards": [{"date": "2026-11-07", "start": "08:00", "end": "08:00"}, {"date": "2026-11-18", "start": "15:00", "end": "08:00"}]}
```

### Asignaciones

La petición indica el horario y el periodo. La persona va en la ruta, y la respuesta la incluye como `employeeId`.

```json
{"scheduleId": "office-continuous", "from": "2026-12-01", "to": "2026-12-31"}
```

### Fichajes

`type` es obligatorio y vale `CLOCK_IN` o `CLOCK_OUT`. `origin` es opcional y vale `ATTENDANCE_APP`, `MANUAL_CORRECTION`, `HTTP_API` (el valor por defecto) o `INITIAL_DATA`. `occurredAt` también es opcional: si no se indica se usa la hora actual del backend, y si se indica, nunca puede ser futura. Así se registran las correcciones.

```json
{"type": "CLOCK_IN", "origin": "ATTENDANCE_APP"}
```

```json
{"type": "CLOCK_OUT", "origin": "MANUAL_CORRECTION", "occurredAt": "2026-11-23T15:00:00"}
```

Respuesta:

```json
{"id": "8aaabe94-3ca1-47c9-99d2-399d244f4cf7", "employeeId": "EMP-001", "occurredAt": "2026-12-02T19:31:05",
 "type": "CLOCK_IN", "origin": "ATTENDANCE_APP"}
```

### Festivos

`workCenter` es opcional: sin él, el festivo es de todos los centros.

```json
{"date": "2026-12-07", "name": "Fiesta local", "workCenter": "Oficina central"}
```

### Justificaciones

La petición indica el periodo, el motivo y, opcionalmente, el tipo de incidencia que justifica. Sin `incidentType` se justifican todas. La persona va en la ruta, y la respuesta la incluye como `employeeId`.

```json
{"from": "2026-11-17", "to": "2026-11-17", "incidentType": "ABSENCE", "reason": "Cita médica"}
```

### Jornada diaria

La presencia actual, el informe y el estado diario describen cada jornada con la misma estructura. `clockedInSince` solo aparece si hay una entrada abierta, `holiday` si el día es festivo para la persona y `justification`, dentro de cada incidencia, si está justificada.

```json
{"employeeId": "EMP-001", "date": "2026-11-17", "status": "JUSTIFIED",
 "expected": [{"start": "2026-11-17T08:00:00", "end": "2026-11-17T15:00:00"}], "worked": [],
 "expectedMinutes": 420, "workedMinutes": 0, "deviationMinutes": -420,
 "incidents": [{"employeeId": "EMP-001", "date": "2026-11-17", "type": "ABSENCE", "deviationMinutes": 420, "justification": "Cita médica"}]}
```

```json
{"employeeId": "EMP-001", "date": "2026-12-08", "status": "HOLIDAY", "holiday": "Inmaculada Concepción",
 "expected": [], "worked": [], "expectedMinutes": 0, "workedMinutes": 0, "deviationMinutes": 0, "incidents": []}
```

```json
{"employeeId": "EMP-001", "date": "2026-11-23", "status": "WITH_INCIDENTS",
 "expected": [{"start": "2026-11-23T08:00:00", "end": "2026-11-23T15:00:00"}],
 "worked": [{"start": "2026-11-23T08:18:00", "end": "2026-11-23T15:02:00"}],
 "expectedMinutes": 420, "workedMinutes": 404, "deviationMinutes": -16,
 "incidents": [{"employeeId": "EMP-001", "date": "2026-11-23", "type": "LATE_ARRIVAL", "deviationMinutes": 18}]}
```

| Respuesta | Estructura |
|---|---|
| Presencia actual | `{"employee": {...}, "clockedIn": true, "clockedInSince": "...", "currentWorkday": {jornada diaria}}` |
| Informe de asistencia | `{"employee": {...}, "from": "...", "to": "...", "expectedMinutes": 4200, "workedMinutes": 3757, "deviationMinutes": -443, "days": [jornadas], "incidents": [...]}` |
| Estado diario | `[{"employee": {...}, "scheduleAssigned": true, "attendance": {jornada diaria}}, {"employee": {...}, "scheduleAssigned": false}]` |
| Auditoría | `[{"recordedAt": "...", "action": "CLOCK_EVENT_REGISTERED", "subject": "EMP-001", "detail": "CLOCK_IN at ... from ATTENDANCE_APP"}]` |

### Errores

Todos los errores tienen el mismo formato. `error` es el nombre de la excepción que los produce, en mayúsculas y separado por guiones bajos:

```json
{"error": "DUPLICATE_CLOCK_IN", "message": "Employee EMP-001 is already clocked in since 2026-12-02T19:31:05"}
```

| Código HTTP | Cuándo | Valores de `error` |
|---|---|---|
| `400` | La petición tiene un formato inválido, le faltan datos o incumple una regla del dominio | `INVALID_REQUEST`, `MISSING_REQUIRED_VALUE`, `INVALID_DATE_RANGE`, `INVALID_TIME_SLOT`, `SPLIT_SCHEDULE_NEEDS_TWO_SLOTS`, `OVERLAPPING_TIME_SLOTS` y el resto de reglas de los horarios |
| `404` | La persona, el horario, el centro de trabajo o la ruta no existen | `EMPLOYEE_NOT_FOUND`, `SCHEDULE_NOT_FOUND`, `WORK_CENTER_NOT_FOUND`, `ENDPOINT_NOT_FOUND` |
| `409` | La operación choca con el estado actual | `EMPLOYEE_ALREADY_EXISTS`, `SCHEDULE_ALREADY_EXISTS`, `OVERLAPPING_ASSIGNMENT`, `DUPLICATE_CLOCK_IN`, `CLOCK_OUT_WITHOUT_CLOCK_IN`, `CLOCK_EVENT_OUT_OF_ORDER`, `CLOCK_EVENT_IN_THE_FUTURE`, `HOLIDAY_ALREADY_DECLARED`, `OVERLAPPING_JUSTIFICATION` |
| `422` | No hay horario con el que evaluar la operación | `SCHEDULE_NOT_ASSIGNED`, `DATE_OUTSIDE_ASSIGNMENT_PERIOD` |
| `500` | Error inesperado, que queda registrado en el log del backend | `INTERNAL_ERROR` |

`ErrorResponses` asocia cada familia de excepciones con su código HTTP, y Javalin aplica siempre la asociación más específica. Por eso los casos de uso no conocen HTTP y la API no necesita condicionales para elegir el código.

### Verificación de la API

Las pruebas arrancan el backend de verdad en un puerto libre, sobre una base de datos temporal con los datos iniciales y un reloj fijo (miércoles 25 de noviembre de 2026 a las 10:00), y lo llaman por HTTP:

| Prueba | Qué comprueba |
|---|---|
| `AdministrationEndpointsTest` | Alta de personas, definición de los cuatro tipos de horario, asignaciones, JSON mal formado, rutas inexistentes y sus errores |
| `AttendanceEndpointsTest` | Entrada, origen por defecto, correcciones, presencia actual, fichaje duplicado, salida sin entrada, persona inexistente, horario no asignado y fichajes futuros |
| `QueryEndpointsTest` | Informe con sus totales (4200 minutos esperados, 3757 trabajados y −443 de desviación para la oficinista en las dos últimas semanas), fichajes por periodo, incidencias por tipo, estado diario y auditoría |
| `HolidayAndJustificationEndpointsTest` | Festivos de todos los centros y locales, justificaciones de un tipo y de todos, el estado festivo y justificado en las consultas, sus errores y su auditoría |
| `ScheduleJsonTest` y `ClockEventRequestJsonTest` | Que los cuatro tipos de horario y los fichajes se traducen a JSON y de vuelta sin perder información |
| `BackendConfigurationTest` | Valores por defecto, variables de entorno, propiedades de sistema y valores inválidos |

También se comprobó a mano arrancando el backend con Maven y llamándolo con `curl`:

- `/health` responde `{"status":"UP"}`.
- Una entrada repetida devuelve `409 DUPLICATE_CLOCK_IN`.
- Una persona inexistente devuelve `404 EMPLOYEE_NOT_FOUND`.
- Tras detener y volver a arrancar el backend sobre la misma base de datos, la entrada abierta y su entrada de auditoría siguen ahí, y los datos iniciales no se vuelven a cargar.

## Cliente de comunicación: `presence-client`

Los frontends no construyen peticiones HTTP ni conocen el JSON: usan las interfaces de `presence-client`, que es el adaptador de comunicación sustituible que pide el enunciado. Cada frontend solo ve las operaciones que necesita, siguiendo el principio de segregación de interfaces:

| Interfaz | Frontend | Operaciones |
|---|---|---|
| `PresenceGateway` | Base de las otras tres | `isBackendAvailable()` y `employees()` |
| `AttendanceGateway` | Registro de asistencia | `clock`, `clockAt` para las correcciones y `currentPresenceOf` |
| `QueryGateway` | Consulta | `attendanceOf`, `clockEventsOf`, `incidentsIn`, `dailyOverviewOn` y `auditEntriesIn` |
| `AdministrationGateway` | Definición de horarios | `registerEmployee`, `schedules`, `defineSchedule`, `assignmentsOf`, `assignSchedule`, `holidays`, `declareHoliday`, `justificationsOf` y `justifyIncidents` |

- **Adaptador.** `HttpPresenceGateway` implementa las tres interfaces con `java.net.http` y Gson. Un frontend recibe su interfaz en el constructor, así que puede recibir cualquier otra implementación, por ejemplo una falsa en sus pruebas, sin cambiar nada más.
- **Modelo.** Los records del paquete `client.model` (`Employee`, `Schedule`, `ClockEvent`, `DailyAttendance`, `AttendanceReport`, `Holiday`, `Justification`…) reflejan el contrato con tipos de `java.time` y enumerados. No contienen reglas de negocio: quien valida es el backend.
- **Errores.** `BackendRejectedRequestException` indica que el backend respondió con un error y conserva su código HTTP y su código de error, por ejemplo `409` y `DUPLICATE_CLOCK_IN`. `BackendUnavailableException` indica que el backend no responde.
- **Dirección del backend.** Se configura con la propiedad `presence.backend-url` o con la variable de entorno `PRESENCE_BACKEND_URL`. Por defecto es `http://localhost:7070/api`.
- **Dependencias.** El módulo solo depende de Gson. `ClientIndependenceTest` comprueba que no importa clases del backend, de la base de datos, de Javalin ni de Swing.

### Pruebas de contrato entre frontend y backend

Las pruebas del cliente arrancan el backend real en un puerto libre, sobre una base de datos temporal con los datos iniciales y un reloj fijo. El backend es una dependencia de pruebas, nunca de producción. Así cada operación del cliente se comprueba contra la API de verdad, lo que sirve como evidencia de la comunicación entre frontend y backend:

| Prueba | Qué comprueba |
|---|---|
| `AttendanceGatewayContractTest` | Disponibilidad del backend, personas, entrada con su origen, correcciones, presencia actual con su retraso, fichaje duplicado, horario no asignado y persona inexistente |
| `QueryGatewayContractTest` | Informe con sus totales, fichajes de un día, incidencias por tipo, el motivo de una incidencia justificada, el nombre de un festivo, estado diario, auditoría y periodo fuera de la asignación |
| `AdministrationGatewayContractTest` | Alta de personas, asignaciones y solapes, festivos y justificaciones con sus conflictos, y que los cuatro tipos de horario vuelven del backend idénticos a como se enviaron |
| `ClientJsonTest` | Que el JSON que envía el cliente coincide con el contrato |
| `UnavailableBackendTest` | Que un backend que no responde se detecta sin bloquear al frontend |

## Piezas comunes de escritorio: `presence-desktop`

Los tres frontends eligen personas, informan de los problemas con el backend, escriben fechas y duraciones en español y colorean los estados del mismo modo, y los de consulta y de definición de horarios muestran además tablas de resultados y piden periodos. Para no repetir ese código en cada aplicación, vive en este módulo, que solo depende de `presence-client`. Se extrajo del frontend de registro de asistencia al empezar el de consulta, y al empezar el de definición de horarios recibió las tablas, los campos de fecha y la lista genérica que comparten esos dos.

| Paquete | Contenido |
|---|---|
| `control` | La interfaz `Command`, el decorador `ReportingBackendProblems` y `LoadEmployeesCommand`, que carga la lista de personas |
| `view` | Las interfaces de pantalla comunes (`FeedbackDisplay`, `SuccessDisplay`, `EmployeesDisplay`, `EmployeeSelection` y `PeriodSelection`), el periodo elegido (`DateRange`), las tablas de resultados sin Swing (`ResultTable` y `ResultRow`), los textos en español (`SpanishTexts`) y el tono con el que se muestra cada resultado (`Tone`) |
| `swing` | El aspecto visual (`DesktopLookAndFeel`), la lista genérica (`ItemSelector`) y la de personas (`EmployeeSelector`), los campos de fecha y de periodo (`DateField` y `PeriodFields`), la vista que pinta cualquier `ResultTable` (`ResultTableView`), el indicador de conexión (`BackendAvailabilityLabel`), la línea de mensajes (`MessageLabel`) y los colores de cada tono (`ToneColors`) |

- **Tono.** `Tone` decide qué significa cada resultado (neutro, correcto, requiere atención o problema) sin saber nada de colores: una jornada conforme es correcta, un retraso requiere atención y una ausencia es un problema. Los festivos, los días justificados y las incidencias justificadas son neutros: ya no piden ninguna acción. `ToneColors` decide después el color de cada tono en Swing. Así la decisión se prueba sin abrir ninguna ventana y todas las aplicaciones colorean igual.
- **Textos en español.** `SpanishTexts` traduce los estados, los tipos y orígenes de fichaje, las incidencias, las acciones de auditoría y los códigos de error, incluidos los de las reglas de los horarios, y da formato a fechas («miércoles 25/11/2026»), horas, tramos («12:00 a 16:00 y 20:00 a 00:00») y duraciones («7 h 04 min», «-7 h 23 min»). Un festivo se muestra con su nombre, como «Festivo (Día de Canarias)», y una incidencia justificada con su motivo, como «Ausencia de 7 h 00 min (justificada: Cita médica)».
- **Lista genérica.** `ItemSelector` muestra cualquier lista con el texto que se le indique y, al recargarla, conserva el elemento elegido si sigue en ella. `EmployeeSelector`, la lista de personas, es un `ItemSelector`, y el frontend de definición de horarios usa otros dos: uno para los horarios y otro para sus tipos.
- **Tablas.** `ResultTableView` pinta cualquier `ResultTable` y colorea cada fila con `ToneColors`. Cada columna se ajusta a su contenido y, si no caben todas, la última, que suele ser la del detalle, es la que cede espacio. El texto que queda cortado se ve entero al pasar el ratón por encima.

| Prueba | Qué comprueba |
|---|---|
| `ReportingBackendProblemsTest` | Que un rechazo conocido se explica en español, que uno desconocido muestra el mensaje del backend, que un backend sin conexión se marca como desconectado y que un comando correcto no muestra ningún aviso |
| `LoadEmployeesCommandTest` | Que las personas cargadas llegan a la pantalla |
| `SpanishTextsTest` | Que cada estado, tipo y origen de fichaje, incidencia y acción de auditoría tiene su texto, que las reglas de los horarios rechazadas por el backend se explican en español, y el formato de personas, fechas, horas, tramos, duraciones, festivos, justificaciones y errores |
| `ToneTest` | El tono de cada estado diario, de cada tipo de incidencia y de las incidencias justificadas |
| `DateRangeTest` | Que el periodo por defecto son los catorce días que terminan en el indicado |
| `DesktopIndependenceTest` | Que el módulo no importa clases del backend, de la base de datos ni del transporte HTTP, y que `control` y `view` no importan Swing ni AWT |

## Frontend de registro de asistencia: `attendance-app`

Es la aplicación de escritorio en la que una persona ficha su entrada y su salida. Muestra si está dentro o fuera y cómo va su jornada, y permite registrar una corrección cuando olvidó fichar. Solo conoce la interfaz `AttendanceGateway` de `presence-client`: no sabe que detrás hay HTTP, Javalin o SQLite.

### Qué permite hacer

- **Elegir a la persona** en una lista que se carga del backend.
- **Fichar la entrada o la salida** con dos botones grandes. El fichaje se envía con origen `ATTENDANCE_APP` y sin hora, así que la hora la pone el reloj del backend. La ventana confirma lo registrado, por ejemplo «Entrada registrada el 25/11/2026 a las 10:00».
- **Ver la presencia actual**: si está dentro y desde cuándo, el estado de la jornada de hoy, con el nombre del festivo si lo es, el horario previsto, el tiempo trabajado frente al previsto con su desviación y las incidencias del día, con su motivo si están justificadas.
- **Registrar una corrección**: un fichaje olvidado con su fecha y hora reales, en formato `dd/MM/aaaa HH:mm`. Se envía con origen `MANUAL_CORRECTION`, así que en la auditoría se distingue de un fichaje normal.
- **Saber si hay conexión con el backend.** Si deja de responder, la ventana lo indica y basta con pulsar «Actualizar» cuando vuelva.

### Diseño del frontend

La ventana no toma decisiones: cada botón ejecuta un comando, y cada comando habla con el backend a través del gateway y devuelve el resultado a la pantalla a través de interfaces. Así se ejecuta «Fichar entrada»:

```mermaid
flowchart LR
    FRAME[AttendanceFrame] -- "run(CLOCK_IN)" --> DECORATOR[ReportingBackendProblems]
    DECORATOR -- execute --> COMMAND[ClockCommand]
    COMMAND -- "clock(...)" --> GATEWAY[[AttendanceGateway]]
    COMMAND -- "showSuccess y showPresence" --> DISPLAY[[AttendanceDisplay]]
    DECORATOR -- "showProblem si el backend falla" --> DISPLAY
    FRAME -. implementa .-> DISPLAY
```

| Paquete | Contenido |
|---|---|
| `view` | Lo que los comandos necesitan de la pantalla (`AttendanceDisplay` y `CorrectionForm`) y el resumen de la presencia que se muestra (`PresenceSummary`) |
| `control` | Las acciones del usuario como comandos |
| `swing` | La ventana `AttendanceFrame`, el panel de presencia, el diálogo de corrección y cómo se muestran los tipos de fichaje en las listas |
| raíz | `AttendanceApplication`, que crea la ventana y le conecta los comandos, y `Main`, que la arranca sobre `HttpPresenceGateway` |

Lo que comparte con los otros frontends (la selección de personas, el decorador de errores, los textos en español y los componentes Swing comunes) está en [`presence-desktop`](#piezas-comunes-de-escritorio-presence-desktop). Los paquetes `view` y `control` no importan nada de Swing ni de AWT, así que los comandos se prueban sin abrir ninguna ventana y la interfaz gráfica podría sustituirse sin tocarlos.

| Acción | Comando | Qué hace |
|---|---|---|
| `REFRESH` | `RefreshCommand` | Si no hay ninguna persona elegida, carga la lista con `LoadEmployeesCommand`; si la hay, vuelve a pedir su presencia. Es lo primero que se ejecuta al abrir la ventana |
| `SHOW_PRESENCE` | `ShowPresenceCommand` | Muestra la presencia de la persona elegida cada vez que cambia la selección |
| `CLOCK_IN` y `CLOCK_OUT` | `ClockCommand` | Registra la entrada o la salida, confirma la hora registrada y actualiza la presencia |
| `REGISTER_CORRECTION` | `RegisterCorrectionCommand` | Pide el tipo de fichaje y su fecha y hora reales, los registra como corrección y actualiza la presencia |

- **Command.** La ventana guarda un comando por cada `AttendanceAction` en un `EnumMap`, y cada botón solo ejecuta el suyo. La ventana no sabe qué hace cada acción ni que existe un backend.
- **Decorator.** `ReportingBackendProblems` envuelve cada comando, así que ninguno repite el tratamiento de errores. Si el backend no responde, marca la ventana como desconectada y lo explica. Si rechaza la operación, traduce su código de error a un mensaje en español: `DUPLICATE_CLOCK_IN`, por ejemplo, se muestra como «Ya hay una entrada abierta: ficha antes la salida.». Ante un código desconocido muestra el mensaje del propio backend.
- **Inversión de dependencias.** Los comandos dependen de las interfaces de `view` y de `AttendanceGateway`, nunca de clases concretas. `AttendanceApplication.assembledOver` recibe el gateway desde fuera: `Main` le pasa un `HttpPresenceGateway` con la dirección configurada, y las pruebas construyen los comandos sobre un gateway falso.
- **Textos en español.** `SpanishTexts` traduce los estados, los tipos de fichaje, las incidencias, las duraciones («7 h 04 min», «-7 h 23 min») y los códigos de error. `PresenceSummary` convierte la presencia actual en las líneas que muestra el panel.
- **Aspecto.** `DesktopLookAndFeel` aplica el aspecto del sistema operativo y la fuente Segoe UI, si está instalada, con 13 puntos como mínimo para que todo se lea con comodidad.

### Pruebas del frontend

| Prueba | Qué comprueba |
|---|---|
| `AttendanceCommandsTest` | Con un gateway falso (`FakeAttendanceGateway`) y una pantalla que anota lo que se le muestra (`RecordingScreen`): entrada y salida con su origen, fichar sin persona elegida, corrección con su hora, corrección cancelada, «Actualizar» con y sin persona elegida y el rechazo de una entrada duplicada |
| `PresenceSummaryTest` | Persona dentro y fuera, jornada partida con todos sus tramos, día de descanso, festivo con su nombre, incidencias justificadas y persona sin horario asignado |
| `FrontendIndependenceTest` | Que la aplicación no importa clases del backend, de la base de datos, de Javalin, de `java.net.http` ni de Gson, y que `control` y `view` no importan Swing ni AWT |

La carga de personas, los rechazos desconocidos, el backend sin conexión y los textos en español se prueban en `presence-desktop`.

También se comprobó con el backend real en marcha, dibujando la ventana en una imagen: carga las personas de los datos iniciales, muestra el estado de su jornada, refleja la entrada en cuanto se ficha y explica en rojo el intento de fichar una segunda entrada seguida.

### Límites conocidos del frontend

- Las llamadas al backend se hacen en el hilo de Swing. Con un backend lento, la ventana puede quedarse parada hasta el tiempo de espera del cliente: 3 segundos para conectar y 15 para cada petición.
- La presencia no se refresca sola: se actualiza al elegir a una persona, al fichar y al pulsar «Actualizar».
- No hay identificación: desde la ventana se puede fichar por cualquier persona de la lista. En una instalación real habría que identificarla, por ejemplo con una tarjeta o un PIN.

## Frontend de consulta: `presence-query-app`

Es la aplicación de escritorio para consultar la presencia: el estado de todas las personas en un día, el resumen de una persona en un periodo, sus fichajes, las incidencias detectadas y la auditoría. No modifica ningún dato y solo conoce la interfaz `QueryGateway` de `presence-client`.

### Qué permite hacer

La ventana tiene una pestaña por consulta, cada una con sus filtros y un botón «Consultar». Al abrir una pestaña su consulta se ejecuta sola. Los días empiezan en el de hoy y los periodos en las dos últimas semanas.

| Pestaña | Filtros | Qué muestra |
|---|---|---|
| Estado del día | Día | Una fila por persona con su centro, el estado de la jornada, el horario previsto, los tramos trabajados (incluida la entrada abierta, como «desde 13:00 sin salida»), el tiempo trabajado, la desviación y las incidencias. Quien no tiene horario ese día aparece como «Sin horario asignado» |
| Resumen por persona | Persona y periodo | Las mismas columnas día a día y, debajo, los totales del periodo: tiempo previsto, trabajado, desviación y número de incidencias, indicando cuántas están justificadas |
| Fichajes | Persona y periodo | Cada entrada y salida registrada, con su día, su hora y su origen: aplicación de asistencia, corrección manual, API HTTP o datos iniciales |
| Incidencias | Periodo y tipo | Las incidencias de todas las personas, de todos los tipos o de uno solo, con la persona, la desviación y el motivo de su justificación, si la tiene |
| Auditoría | Periodo | Cada alta de persona, definición o asignación de horario, fichaje, festivo y justificación, con el instante en que se registró, sobre quién y su detalle |

Cada fila se colorea según su tono: verde lo que está en orden, naranja lo que requiere atención (retrasos, salidas tempranas, salidas pendientes, trabajo fuera de horario y correcciones manuales), rojo las ausencias y gris lo demás, como los días de descanso, los festivos y lo justificado. El estado de un festivo lleva su nombre, por ejemplo «Festivo (Natividad del Señor)». «Actualizar» vuelve a cargar las personas y repite la consulta de la pestaña visible. Como en el registro de asistencia, la ventana indica si hay conexión con el backend y explica en español sus rechazos, por ejemplo un periodo que termina antes de empezar, una persona sin horario asignado o un periodo fuera de su asignación.

### Diseño del frontend

Sigue el mismo diseño que el registro de asistencia: la ventana guarda un comando por cada `QueryAction`, y cada comando lee los filtros, habla con el backend a través del gateway y entrega el resultado a la pantalla. Así se ejecuta «Consultar» en la pestaña de incidencias:

```mermaid
flowchart LR
    TAB[IncidentsTab] -- Consultar --> FRAME[QueryFrame]
    FRAME -- "run(SHOW_INCIDENTS)" --> DECORATOR[ReportingBackendProblems]
    DECORATOR -- execute --> COMMAND[ShowIncidentsCommand]
    COMMAND -- "periodo y tipo" --> SELECTION[[PeriodSelection<br/>IncidentTypeSelection]]
    COMMAND -- "incidentsIn y employees" --> GATEWAY[[QueryGateway]]
    COMMAND -- showIncidents --> DISPLAY[[IncidentsDisplay]]
    TAB -. implementa .-> SELECTION
    FRAME -. implementa .-> DISPLAY
```

`QueryFrame` convierte después las incidencias en una tabla con `IncidentsTable` y se la pasa a la pestaña, que solo la pinta.

| Paquete | Contenido |
|---|---|
| `view` | Lo que los comandos leen de la pantalla (`DaySelection` e `IncidentTypeSelection`, además del `PeriodSelection` común), lo que le muestran (una interfaz `Display` por consulta) y las tablas en español que se muestran, construidas por `DailyOverviewTable`, `AttendanceReportSummary`, `ClockEventsTable`, `IncidentsTable` y `AuditTrailTable` |
| `control` | Un comando por consulta y la enumeración `QueryAction` |
| `swing` | La ventana `QueryFrame`, una pestaña por consulta y el selector de tipo de incidencia |
| raíz | `QueryApplication`, que crea la ventana y le conecta los comandos, y `Main`, que la arranca sobre `HttpPresenceGateway` |

| Acción | Comando | Qué hace |
|---|---|---|
| `LOAD_EMPLOYEES` | `LoadEmployeesCommand`, de `presence-desktop` | Carga las personas en las pestañas que las necesitan |
| `SHOW_DAILY_OVERVIEW` | `ShowDailyOverviewCommand` | Pide el estado de todas las personas en el día elegido |
| `SHOW_ATTENDANCE_REPORT` | `ShowAttendanceReportCommand` | Pide el informe de la persona y el periodo elegidos. Si no hay persona elegida, lo indica sin llamar al backend |
| `SHOW_CLOCK_EVENTS` | `ShowClockEventsCommand` | Pide los fichajes de la persona y el periodo elegidos, con la misma comprobación |
| `SHOW_INCIDENTS` | `ShowIncidentsCommand` | Pide las incidencias del periodo, de todos los tipos o del elegido, y las personas para poner nombre a cada incidencia |
| `SHOW_AUDIT_TRAIL` | `ShowAuditTrailCommand` | Pide las entradas de auditoría del periodo |

- **Tablas sin Swing.** Cada resultado se convierte en una `ResultTable`: columnas y filas de textos en español, cada fila con su tono. La conversión vive en `view` y se prueba sin abrir ninguna ventana. `ResultTableView` solo la pinta. Las cinco pestañas usan la misma vista, y tanto la tabla como la vista, los campos de fecha y el periodo están en [`presence-desktop`](#piezas-comunes-de-escritorio-presence-desktop) porque el frontend de definición de horarios también los usa.
- **Una pestaña, una consulta.** `QueryFrame` asocia cada pestaña con su `QueryAction`. Al cambiar de pestaña se ejecuta su consulta, así que lo que se ve está recién pedido, y «Actualizar» recarga las personas antes de repetirla.
- **Interfaces pequeñas.** Cada comando recibe solo las interfaces que usa: `ShowAuditTrailCommand`, por ejemplo, solo ve un `PeriodSelection`, un `AuditTrailDisplay` y el gateway. La ventana implementa todas las interfaces `Display` y entrega cada pestaña como la interfaz de selección que le corresponde, así que los comandos no saben que existen pestañas.
- **Estado de la conexión.** Cuando un resultado llega a la pantalla, la ventana se marca como conectada y borra el aviso anterior. Si el backend falla, `ReportingBackendProblems` lo explica igual que en el registro de asistencia.

### Pruebas del frontend

| Prueba | Qué comprueba |
|---|---|
| `QueryCommandsTest` | Con un gateway falso (`FakeQueryGateway`) que anota cada petición y una pantalla que anota lo que se le muestra (`RecordingScreen`): que cada consulta pide al backend el día, la persona, el periodo y el tipo elegidos y muestra la respuesta, y que el informe y los fichajes piden elegir antes una persona |
| `DailyOverviewTableTest` | Las columnas del estado del día, una jornada con retraso, una persona sin horario, un festivo con su nombre y una entrada abierta detrás de los tramos cerrados |
| `AttendanceReportSummaryTest` | El encabezado con la persona y el periodo, una fila por día con su día de la semana y los totales con y sin incidencias, con las justificadas contadas aparte |
| `ClockEventsTableTest` | El día, la hora, el tipo y el origen de cada fichaje, y que las correcciones manuales destacan |
| `IncidentsTableTest` | Que cada incidencia lleva el nombre de su persona, que se conserva el código de una persona desconocida, que una incidencia sin desviación no muestra ninguna y que una justificada muestra su motivo sin destacar |
| `AuditTrailTableTest` | El instante, la acción traducida, el sujeto y el detalle de cada entrada |
| `FrontendIndependenceTest` | Que la aplicación no importa clases del backend, de la base de datos, de Javalin, de `java.net.http` ni de Gson, y que `control` y `view` no importan Swing ni AWT |

También se comprobó con el backend real en marcha, dibujando cada pestaña en una imagen: el estado del día de las cinco personas de los datos iniciales, el resumen de dos semanas de la oficinista con sus totales, sus fichajes, las incidencias de todas las personas y la auditoría de la carga inicial. Sin backend, la ventana se marca como desconectada y explica qué hacer. Con `curl` se comprobó además que el backend responde con `SCHEDULE_NOT_ASSIGNED`, `INVALID_DATE_RANGE` y `DATE_OUTSIDE_ASSIGNMENT_PERIOD` al informe de la persona sin horario, a un periodo que termina antes de empezar y a un periodo fuera de la asignación, tres códigos que la ventana traduce al español.

### Límites conocidos del frontend

- Las llamadas al backend se hacen en el hilo de Swing, como en el registro de asistencia.
- Los resultados no se refrescan solos: se piden al abrir una pestaña, al pulsar «Consultar» y al pulsar «Actualizar». Si se cambian los filtros sin pulsar «Consultar», la tabla sigue mostrando la consulta anterior.
- El detalle de la auditoría se muestra tal como lo registra el backend, en inglés, por ejemplo `CLOCK_IN at 2026-11-23T07:57 from INITIAL_DATA`.
- Las tablas no se pueden ordenar ni exportar, y los periodos largos se muestran enteros, sin paginar.

## Frontend de definición de horarios: `schedule-admin-app`

Es la aplicación de escritorio de administración: define horarios de los cuatro tipos, los asigna a personas durante un periodo, da de alta a las personas, declara festivos y justifica incidencias. Solo conoce la interfaz `AdministrationGateway` de `presence-client`.

### Qué permite hacer

La ventana tiene una pestaña por tarea. Cada una tiene arriba un formulario y debajo una tabla con lo que ya hay en el backend.

| Pestaña | Formulario | Tabla |
|---|---|---|
| Horarios | Tipo, código y nombre, y los datos propios del tipo: los días de trabajo y los tramos del horario corrido y del partido, el inicio y los días del ciclo de los turnos rotatorios o la lista de guardias | Los horarios definidos con su tipo y un detalle en español, como «De martes a domingo, de 12:00 a 16:00 y de 20:00 a 00:00», «Ciclo de 8 días desde el 09/11/2026: 2 de Mañana (07:00 a 15:00), 2 de Tarde (15:00 a 23:00)…» o «60 guardias del 11/11/2026 al 05/06/2027» |
| Asignaciones | Persona, horario y periodo, que por defecto empieza hoy y dura un año | Los horarios asignados a la persona elegida, con su periodo y si están en vigor, terminados o pendientes de empezar. Se actualiza al elegir otra persona |
| Personas | Código, nombre visible y centro de trabajo | Las personas dadas de alta |
| Festivos | Fecha, nombre y centro de trabajo: «Todos los centros» o uno de los centros de las personas dadas de alta | Los festivos declarados, por fecha, con el centro en el que se aplican |
| Justificaciones | Persona, periodo, incidencias que se justifican («Todas las incidencias» o un tipo) y motivo | Las justificaciones de la persona elegida, con su periodo, las incidencias que cubren y su motivo. Se actualiza al elegir otra persona |

Al elegir el tipo de horario, el formulario muestra solo los campos de ese tipo. Cada operación confirma en verde lo que ha hecho, por ejemplo «Se ha definido el horario «Tienda» con el código shop-split.», y actualiza la tabla y las listas de las otras pestañas: un horario recién definido ya se puede asignar, y una persona recién dada de alta ya se puede elegir. Como en los otros frontends, la ventana indica si hay conexión con el backend y explica en español sus rechazos.

### Cómo se escriben los horarios

Los tramos, los ciclos y las guardias se escriben como texto, con una notación sencilla que el formulario recuerda junto a cada campo:

| Campo | Formato | Ejemplo |
|---|---|---|
| Tramos | Cada tramo como `HH:mm-HH:mm`, separados por comas. Un tramo que acaba antes de empezar cruza la medianoche, y `24:00` equivale a `00:00` | `10:00-14:00, 17:00-21:00` |
| Ciclo | Un día por línea y en orden: un turno con su nombre y su tramo, o `Descanso` | `Mañana 07:00-15:00`, `Noche 23:00-07:00`, `Descanso` |
| Guardias | Una guardia por línea, con su fecha y su tramo. Si empieza y acaba a la misma hora, dura 24 horas | `28/11/2026 08:00-08:00` |

`ScheduleNotation` lee estos textos y `ScheduleDraft` construye con ellos el `Schedule` que se envía al backend. El frontend solo comprueba el formato: si no entiende un tramo, un día del ciclo o una guardia, lo explica sin llamar al backend, por ejemplo «No se entiende el tramo «10-14». Escribe cada tramo como 08:00-15:00 y sepáralos con comas.». Las reglas de cada tipo las aplica el backend, que es quien las conoce, y la ventana traduce sus rechazos: un horario corrido con más o menos de un tramo, un partido con uno solo, ningún día de trabajo marcado, tramos, turnos o guardias que se solapan, un ciclo sin ningún turno, una lista de guardias vacía, un código repetido, una asignación que se solapa con otra de la misma persona, un festivo que coincide con otro o unas incidencias que ya estaban justificadas.

### Diseño del frontend

Sigue el mismo diseño que los otros dos frontends. Así se ejecuta «Definir horario»:

```mermaid
flowchart LR
    TAB[SchedulesTab] -- "Definir horario" --> FRAME[AdministrationFrame]
    FRAME -- "run(DEFINE_SCHEDULE)" --> DECORATOR[ReportingBackendProblems]
    DECORATOR -- execute --> COMMAND[DefineScheduleCommand]
    COMMAND -- scheduleDraft --> FORM[[ScheduleForm]]
    COMMAND -- "toSchedule()" --> DRAFT[ScheduleDraft]
    COMMAND -- "defineSchedule y schedules" --> GATEWAY[[AdministrationGateway]]
    COMMAND -- "showSchedules y showSuccess" --> DISPLAY[[SchedulesDisplay<br/>SuccessDisplay]]
    TAB -. implementa .-> FORM
    FRAME -. implementa .-> DISPLAY
```

| Paquete | Contenido |
|---|---|
| `view` | Los formularios que leen los comandos (`EmployeeForm`, `ScheduleForm`, `ScheduleSelection`, `AssignmentForm`, `HolidayForm` y `JustificationForm`), lo que les muestran (`SchedulesDisplay`, `AssignmentsDisplay`, `HolidaysDisplay` y `JustificationsDisplay`), la notación de los horarios (`ScheduleNotation`, `ScheduleDraft` y `UnreadableScheduleException`), las opciones de «todos los centros» y «todas las incidencias» (`ScopeOption`), las tablas en español (`EmployeesTable`, `SchedulesTable` con el detalle de `ScheduleDetails`, `AssignmentsTable`, `HolidaysTable` y `JustificationsTable`) y sus textos propios (`AdministrationTexts`) |
| `control` | Un comando por acción y la enumeración `AdministrationAction` |
| `swing` | La ventana `AdministrationFrame`, una pestaña por tarea con su formulario y su tabla (`SchedulesTab`, `AssignmentsTab`, `EmployeesTab`, `HolidaysTab` y `JustificationsTab`, sobre `AdministrationTab`) y la rejilla que alinea las etiquetas de los formularios (`FormGrid`) |
| raíz | `AdministrationApplication`, que crea la ventana y le conecta los comandos, y `Main`, que la arranca sobre `HttpPresenceGateway` |

| Acción | Comando | Qué hace |
|---|---|---|
| `LOAD_SCHEDULES` | `LoadSchedulesCommand` | Carga los horarios en su tabla y en la lista de la pestaña de asignaciones |
| `DEFINE_SCHEDULE` | `DefineScheduleCommand` | Lee el horario del formulario. Si no lo entiende, lo explica sin llamar al backend; si lo entiende, lo define, recarga los horarios y lo confirma |
| `SHOW_ASSIGNMENTS` | `ShowAssignmentsCommand` | Muestra las asignaciones de la persona elegida cada vez que cambia la selección |
| `ASSIGN_SCHEDULE` | `AssignScheduleCommand` | Asigna el horario elegido a la persona elegida durante el periodo, recarga sus asignaciones y lo confirma. Si falta la persona o el horario, lo pide sin llamar al backend |
| `LOAD_EMPLOYEES` | `LoadEmployeesCommand`, de `presence-desktop` | Carga las personas en su tabla y en la lista de la pestaña de asignaciones |
| `REGISTER_EMPLOYEE` | `RegisterEmployeeCommand` | Da de alta a la persona del formulario, recarga la lista y lo confirma |
| `LOAD_HOLIDAYS` | `LoadHolidaysCommand` | Carga los festivos en su tabla |
| `DECLARE_HOLIDAY` | `DeclareHolidayCommand` | Declara el festivo del formulario, recarga los festivos y lo confirma |
| `SHOW_JUSTIFICATIONS` | `ShowJustificationsCommand` | Muestra las justificaciones de la persona elegida cada vez que cambia la selección |
| `JUSTIFY_INCIDENTS` | `JustifyIncidentsCommand` | Justifica las incidencias elegidas de la persona durante el periodo, recarga sus justificaciones y lo confirma. Si falta la persona, la pide sin llamar al backend |

- **El backend decide.** El frontend no repite las reglas de los horarios. Los horarios corridos y partidos se envían con el constructor común de `Schedule`, sin elegir el tipo por el número de tramos, para que sea el backend quien rechace un corrido con dos tramos o un partido con uno.
- **Un formulario por tipo.** `SchedulesTab` guarda los campos de cada tipo en un `CardLayout` y muestra solo los del tipo elegido. `FormGrid` alinea las etiquetas de todos, así que al cambiar de tipo los campos no se mueven.
- **La confirmación, lo último.** Cada comando muestra primero los datos recargados, lo que borra el aviso anterior, y después la confirmación. Así lo último que se lee es el resultado de la operación.
- **Todos o uno.** Los centros de un festivo y los tipos de una justificación se eligen de una lista cuya primera opción es «Todos los centros» o «Todas las incidencias». `ScopeOption` asocia cada opción con su valor, vacío en esa primera, así que el formulario no compara textos para saber qué se eligió. Los centros se sacan de las personas dadas de alta, que es donde se definen.
- **Piezas compartidas.** De `presence-desktop` reutiliza la lista genérica `ItemSelector` (para los tipos de horario, los horarios, los centros de trabajo y los tipos de incidencia), la de personas, los campos de fecha, la vista de tablas, el decorador de errores y los textos en español.

### Pruebas del frontend

| Prueba | Qué comprueba |
|---|---|
| `AdministrationCommandsTest` | Con un gateway falso (`FakeAdministrationGateway`) que anota cada petición y una pantalla que anota lo que se le muestra (`RecordingScreen`): el alta de una persona, la carga y la definición de horarios con su confirmación, que un horario que no se entiende no llega al backend, las asignaciones de la persona elegida, que sin persona elegida no se piden, la asignación con su confirmación, que asignar pide elegir antes la persona y el horario, la carga y la declaración de festivos, y las justificaciones de la persona elegida, de un tipo y de todas, con su confirmación |
| `ScheduleNotationTest` | Tramos separados por comas y que acaban a medianoche, un texto vacío sin tramos, ciclos con turnos y descansos, guardias, y la explicación de un tramo mal escrito, un turno sin nombre y una fecha imposible |
| `ScheduleDraftTest` | Que cada tipo de horario se construye con sus propios campos |
| `ScheduleDetailsTest` | Los días de trabajo como rango, uno a uno o «todos los días», todos los tramos, los días seguidos de un ciclo agrupados y el número y las fechas de las guardias |
| `SchedulesTableTest`, `EmployeesTableTest` y `AssignmentsTableTest` | Las columnas de cada tabla, el tipo de horario en español y la situación de cada asignación, que está en vigor también el primer y el último día |
| `HolidaysTableTest` y `JustificationsTableTest` | Los festivos por fecha con su centro o «Todos los centros», y las justificaciones por inicio con las incidencias que cubren y su motivo |
| `ScopeOptionTest` | Que «Todos los centros» va primero y después cada centro de las personas una sola vez y en orden, y lo mismo con «Todas las incidencias» y los tipos |
| `AdministrationTextsTest` | Los nombres de los tipos de horario, de los horarios y de los días de la semana, y la confirmación de un festivo según dónde se aplica |
| `FrontendIndependenceTest` | Que la aplicación no importa clases del backend, de la base de datos, de Javalin, de `java.net.http` ni de Gson, y que `control` y `view` no importan Swing ni AWT |

También se comprobó con el backend real en marcha, dibujando la ventana en una imagen: se definieron un horario partido, unos turnos rotatorios y unas guardias, se dio de alta a una persona y se le asignó el horario partido, que apareció en vigor. La ventana explicó en español un tramo mal escrito, un horario partido con un solo tramo, un código de horario y otro de persona repetidos y una asignación que se solapa con la anterior. Sin backend, se marca como desconectada. Las ventanas de asistencia y de consulta se volvieron a dibujar tras pasar a `presence-desktop` las piezas que comparten.

### Límites conocidos del frontend

- Las llamadas al backend se hacen en el hilo de Swing, como en los otros frontends.
- No se pueden modificar ni borrar horarios, personas, asignaciones, festivos ni justificaciones, porque el backend no ofrece esas operaciones.
- Los días del ciclo y las guardias se escriben como texto: no hay un calendario para elegirlos.
- Los formularios conservan lo escrito después de una operación correcta.
- No hay identificación ni permisos: cualquiera que abra la aplicación puede definir y asignar horarios.

## Cómo compilar y ejecutar

Solo se necesita un JDK 25 o superior; el proyecto se ha desarrollado con OpenJDK 27. No hace falta instalar Maven: el repositorio incluye Maven Wrapper, que la primera vez descarga la versión de Maven del proyecto (3.9.16) en la carpeta `.m2` del usuario y después la reutiliza. En Windows se usa `.\mvnw.cmd` y en Linux o macOS `./mvnw`, con los mismos argumentos.

El wrapper usa el JDK de la variable `JAVA_HOME` o, si no está definida, el `java` del PATH. Si ese JDK es anterior al 25, la compilación falla con `release version 25 not supported`. Basta entonces con apuntar `JAVA_HOME` a un JDK 25 o superior en ese terminal, por ejemplo al OpenJDK 27 que descarga IntelliJ IDEA:

```powershell
$env:JAVA_HOME = "$env:USERPROFILE\.jdks\openjdk-27"
```

Para compilar y ejecutar todas las pruebas, desde la raíz del repositorio:

```powershell
.\mvnw.cmd clean install
```

Para arrancar el backend:

```powershell
.\mvnw.cmd -pl presence-backend exec:exec
```

El backend queda escuchando en `http://localhost:7070/api` y, si la base de datos está vacía, carga los datos iniciales. Para comprobar que responde:

```powershell
Invoke-RestMethod http://localhost:7070/api/health
```

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:7070/api/employees/EMP-001/clock-events -ContentType "application/json" -Body '{"type": "CLOCK_IN", "origin": "ATTENDANCE_APP"}'
```

Desde IntelliJ IDEA basta con ejecutar la clase `software.ulpgc.presence.infrastructure.Main` del módulo `presence-backend`, con la raíz del repositorio como directorio de trabajo. Conviene añadir la opción de máquina virtual `--enable-native-access=ALL-UNNAMED`, que permite al driver de SQLite cargar su librería nativa sin avisos. El comando de Maven ya la incluye.

### Configuración del backend

| Ajuste | Propiedad | Variable de entorno | Valor por defecto |
|---|---|---|---|
| Puerto HTTP | `presence.port` | `PRESENCE_PORT` | `7070` |
| Fichero de la base de datos | `presence.database` | `PRESENCE_DATABASE` | `data/presence.db`, relativo al directorio de trabajo |
| Zona horaria | `presence.zone` | `PRESENCE_ZONE` | `Atlantic/Canary` |
| Tolerancia de puntualidad, en minutos | `presence.tolerance-minutes` | `PRESENCE_TOLERANCE_MINUTES` | `5` |
| Cargar los datos iniciales si la base de datos está vacía | `presence.initial-data` | `PRESENCE_INITIAL_DATA` | `true` |

Los valores por defecto están en `presence-backend/src/main/resources/presence-backend.properties`. Una propiedad de sistema (`-Dpresence.port=8080`) tiene prioridad sobre la variable de entorno, y esta sobre el valor por defecto. Con Maven se usan las variables de entorno, por ejemplo:

```powershell
$env:PRESENCE_PORT = "8080"; .\mvnw.cmd -pl presence-backend exec:exec
```

Para empezar de cero con los datos iniciales basta con detener el backend y borrar `data/presence.db`.

### Frontend de registro de asistencia

Con el backend en marcha, desde otro terminal:

```powershell
.\mvnw.cmd -pl attendance-app exec:exec
```

Antes hay que haber ejecutado `.\mvnw.cmd clean install`, porque el frontend usa los módulos `presence-client` y `presence-desktop` instalados en el repositorio local de Maven. Por defecto se conecta a `http://localhost:7070/api`. Si el backend escucha en otro puerto o en otra máquina:

```powershell
$env:PRESENCE_BACKEND_URL = "http://localhost:8080/api"; .\mvnw.cmd -pl attendance-app exec:exec
```

Desde IntelliJ IDEA basta con ejecutar la clase `software.ulpgc.presence.attendance.Main` del módulo `attendance-app`. La dirección también se puede dar con la opción de máquina virtual `-Dpresence.backend-url=http://localhost:8080/api`, que tiene prioridad sobre la variable de entorno.

### Frontend de consulta

Con el backend en marcha y tras el mismo `.\mvnw.cmd clean install`, desde otro terminal:

```powershell
.\mvnw.cmd -pl presence-query-app exec:exec
```

La dirección del backend se configura igual que en el registro de asistencia, con `PRESENCE_BACKEND_URL` o con `-Dpresence.backend-url`. Desde IntelliJ IDEA basta con ejecutar la clase `software.ulpgc.presence.query.Main` del módulo `presence-query-app`.

### Frontend de definición de horarios

Con el backend en marcha y tras el mismo `.\mvnw.cmd clean install`, desde otro terminal:

```powershell
.\mvnw.cmd -pl schedule-admin-app exec:exec
```

La dirección del backend se configura igual que en los otros frontends. Desde IntelliJ IDEA basta con ejecutar la clase `software.ulpgc.presence.admin.Main` del módulo `schedule-admin-app`.

## Plan de desarrollo

El proyecto se construye de forma progresiva. Cada fase se desarrolla en su propia rama y se integra en `main` mediante un merge sin fast-forward, de modo que el historial muestre el avance real.

| Fase | Rama | Contenido |
|---|---|---|
| 1 | `feature/project-setup` | Repositorio, `.gitignore`, pom padre y README inicial |
| 2 | `feature/domain-model` | Persona, tramo horario, asignación, fichaje e incidencia |
| 3 | `feature/schedule-rules` | Horario corrido, partido, turnos rotatorios y guardias |
| 4 | `feature/presence-evaluation` | Cálculo de estado diario, retrasos, horas trabajadas y desviación |
| 5 | `feature/use-cases` | Casos de uso, puertos de entrada y salida y errores de dominio |
| 6 | `feature/sqlite-persistence` | Adaptadores SQLite, datos iniciales y registro de auditoría |
| 7 | `feature/http-api` | API REST con Javalin y contrato documentado |
| 8 | `feature/presence-client` | Adaptador HTTP sustituible para los frontends |
| 9 | `feature/attendance-app` | Frontend de fichaje |
| 10 | `feature/presence-query-app` | Frontend de consulta |
| 11 | `feature/schedule-admin-app` | Frontend de administración de horarios |
| 12 | `feature/holidays-and-justifications` | Idea propia: calendario de festivos e incidencias justificadas |
| 13 | `docs/final-readme` | Capturas, verificación y límites conocidos |

## Convenciones

- El código no contiene comentarios: clases, métodos y variables deben explicarse por su nombre. Los scripts `mvnw` y `mvnw.cmd` no son código del proyecto: los genera Maven Wrapper y se conservan tal cual, con la cabecera de licencia de Apache.
- El dominio no depende de Javalin, Gson, JDBC ni Swing.
- No se suben datos personales reales, credenciales, bases de datos ni artefactos de compilación.
