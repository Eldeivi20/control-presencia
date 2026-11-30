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

## Decisiones tecnológicas

| Aspecto | Elección |
|---|---|
| Lenguaje | Java, compilado con `release 25` |
| JDK | 25 o superior (desarrollado con OpenJDK 27) |
| Construcción | Maven multimódulo |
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
| `domain.model.attendance` | Fichajes, línea temporal de fichajes, jornadas registradas, estado diario e incidencias |
| `domain.service` | Servicios de dominio que calculan la presencia |
| `domain.exceptions` | Errores de dominio |

| Concepto | Clase | Descripción |
|---|---|---|
| Persona | `Employee`, `EmployeeId` | Persona de prueba identificada por un código, con un nombre visible y su centro de trabajo |
| Tramo horario | `TimeSlot` | Hora de inicio y duración. Permite tramos que cruzan la medianoche y guardias de 24 horas |
| Intervalo concreto | `TimeInterval`, `TimeIntervals` | Tramo situado en una fecha. Calcula duración, pertenencia y solapamiento con otros intervalos |
| Periodo | `DateRange` | Rango de fechas con ambos extremos incluidos |
| Horario | `Schedule` | Interfaz sellada que implementan los cuatro tipos de horario |
| Jornada esperada | `ExpectedWorkday` | Intervalos que un horario espera que se trabajen en una fecha. Está vacía en los días de descanso |
| Semana laboral | `WorkingDays`, `WeeklyTimetable` | Días laborables de la semana y tramos diarios que se repiten en ellos |
| Turno | `Shift`, `RestDay`, `RotationDay` | Turno con nombre o día de descanso dentro de una rotación |
| Guardia | `Guard` | Tramo de guardia que empieza en una fecha concreta |
| Asignación | `ScheduleAssignment` | Horario (`ScheduleId`) asignado a una persona durante un periodo |
| Fichaje | `ClockEvent` | Entrada o salida (`ClockEventType`) con fecha, hora, persona y origen (`ClockEventOrigin`) |
| Incidencia | `Incident`, `IncidentType` | Retraso, salida temprana, ausencia, salida pendiente o trabajo fuera de horario, con su desviación |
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
| `WITH_INCIDENTS` (con incidencias) | Ha trabajado y tiene alguna incidencia |
| `REST_DAY` (descanso) | No se esperaba trabajo y no ha trabajado |
| `ABSENT` (ausente) | Se esperaba trabajo, ya debía haber empezado y no ha fichado |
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

- Un fichaje olvidado bloquea el siguiente: si una persona no fichó la salida, no puede fichar una nueva entrada hasta que esa salida se registre con un fichaje de corrección.
- La salida temprana solo se juzga cuando termina el tramo, porque hasta entonces la persona puede volver.
- La tolerancia es la misma para todos los horarios y todas las personas.
- Las horas extra de un periodo que se solapa con la jornada no generan incidencia: solo aumentan la desviación.

## Cómo compilar

```
mvn clean verify
```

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

- El código no contiene comentarios: clases, métodos y variables deben explicarse por su nombre.
- El dominio no depende de Javalin, Gson, JDBC ni Swing.
- No se suben datos personales reales, credenciales, bases de datos ni artefactos de compilación.
