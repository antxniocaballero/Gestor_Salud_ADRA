# Product Backlog - ADRA

**Proyecto Intermodular (0492) · 2º DAM · Sesión 7 · Práctica 3.1**

* **Equipo:** ADRA (Antonio José Caballero Muñoz, David Enrique Fenor Martínez, Raúl Ros Morote, Alejandro Belando Marmol)
* **Fecha:** 05/12/2026
* **Product Owner:** Antonio José Caballero Muñoz
* **Acuerdos de trabajo y Definición de Hecho (DoD):** https://github.com/antxniocaballero/Gestor_Salud_ADRA

> *Las historias se ordenan de mayor a menor prioridad siguiendo la escala MoSCoW y la secuencia Fibonacci para puntos de historia*

---

## 1) Resumen del backlog

| ID | Historia | Prioridad (MoSCoW) | Puntos | Origen (caso de uso / requisito) |
| :--- | :--- | :---: | :---: | :--- |
| **HU-01** | Inicio de sesión y autenticación por rol | Must | 5 | CU-00 (Iniciar sesión) |
| **HU-02** | Escaneo de código de barras con consulta a CIMA | Must | 8 | CU-02 (Escanear medicamento) / API CIMA |
| **HU-03** | Registro manual alternativo de medicamento | Must | 3 | CU-02 (Flujo alternativo) |
| **HU-04** | Configuración y disparo de alarma persistente | Must | 8 | CU-01 (Registrar toma de medicación) |
| **HU-05** | Confirmación accesible de toma de medicación | Must | 3 | CU-01 (Registrar toma) / Req. Accesibilidad |
| **HU-06** | Consulta del calendario de tratamientos | Must | 5 | CU-03 (Consultar calendario) |
| **HU-07** | Vinculación de cuidador con perfil de paciente | Must | 5 | CU-05 (Vincular perfil con paciente) |
| **HU-08** | Alerta automática al cuidador por omisión de toma | Must | 8 | CU-01 (`<<extend>>` Alerta de omisión) |
| **HU-09** | Consulta del estado diario del paciente (cuidador) | Should | 3 | CU-06 (Consultar estado diario) |
| **HU-10** | Modo offline con caché local de horarios | Should | 5 | CU-03 (Flujo alternativo sin red) |
| **HU-11** | Búsqueda de perfiles de paciente (panel escritorio) | Should | 3 | CU-04 (Buscar perfil de paciente) |
| **HU-12** | Visualización de dashboard de adherencia (panel) | Could | 5 | CU-07 (Visualizar dashboard cumplimiento) |
| **HU-13** | Exportación de informe de adherencia en PDF | Could | 5 | CU-08 (Generar informe en PDF) |
| **HU-14** | Integración con Historia Clínica del SNS y videollamadas | Won't | — | Fuera de alcance v1.0 |

---

## 2) Historias de usuario

### HU-01 — Inicio de sesión y autenticación por rol
**Como** usuario registrado (paciente, cuidador o médico/administrador), **quiero** iniciar sesión con mi correo electrónico y contraseña **para** acceder de forma segura a las funcionalidades y datos correspondientes a mi rol

**Criterios de aceptación:**
* **Dado que** introduzco un correo con formato inválido o dejo un campo vacío, **cuando** intento pulsar el botón de acceso, **entonces** el formulario (`TextInputLayout`) muestra un mensaje de error descriptivo bajo el campo antes de enviar la petición a la API
* **Dado que** introduzco unas credenciales válidas registradas en MySQL, **cuando** la API REST en Flask valida el acceso, **entonces** se inicia la sesión y se redirige a la pantalla principal correspondiente a mi rol (paciente, cuidador o panel de escritorio)
* **Dado que** introduzco credenciales incorrectas, **cuando** el servidor responde con error de autenticación, **entonces** se muestra una alerta clara sin revelar qué campo concreto ha fallado

**Prioridad:** Must | **Puntos:** 5 | **Origen:** CU-00 / RF-01

---

### HU-02 — Escaneo de código de barras con consulta a CIMA
**Como** paciente, **quiero** escanear el código de barras de la caja de un medicamento con la cámara del móvil **para** cargar automáticamente su nombre oficial, imagen y prospecto sin tener que escribirlos a mano

**Criterios de aceptación:**
* **Dado que** he concedido permisos de cámara y tengo conexión a internet, **cuando** enfoco el código nacional (EAN) de una caja válida, **entonces** la app consulta la API de CIMA (AEMPS) a través del backend y muestra los datos del fármaco en una `MaterialCardView`
* **Dado que** se muestran los datos recuperados de CIMA, **cuando** confirmo que el medicamento es correcto y defino su pauta horaria, **entonces** el tratamiento queda guardado en la base de datos MySQL asociado a mi perfil
* **Dado que** el código de barras está dañado o no existe en CIMA, **cuando** falla la lectura o la consulta, **entonces** se muestra un mensaje informativo y se ofrece el paso directo al registro manual

**Prioridad:** Must | **Puntos:** 8 | **Origen:** CU-02 / RF-02

---

### HU-03 — Registro manual alternativo de medicamento
**Como** paciente, **quiero** poder introducir el nombre y la dosis de un medicamento de forma manual **para** añadirlo a mi tratamiento aunque la caja no tenga código de barras legible o no haya respuesta de CIMA

**Criterios de aceptación:**
* **Dado que** estoy en la pantalla de añadir medicamento y selecciono la opción manual, **cuando** relleno nombre, dosis y horario con campos válidos, **entonces** el sistema almacena el fármaco en mi perfil y programa sus recordatorios.
* **Dado que** intento guardar el formulario dejando vacío el nombre o la hora de toma, **cuando** pulso guardar, **entonces** se bloquea el envío y se señala el campo obligatorio

**Prioridad:** Must | **Puntos:** 3 | **Origen:** CU-02 (Excepción) / RF-03

---

### HU-04 — Configuración y disparo de alarma persistente
**Como** paciente, **quiero** que el móvil dispare una alarma sonora y visual persistente a la hora exacta de cada toma **para** no olvidar mi medicación aunque tenga la pantalla bloqueada o esté usando otra aplicación

**Criterios de aceptación:**
* **Dado que** tengo un tratamiento activo con una hora programada, **cuando** llega el momento de la toma, **entonces** Android lanza una alarma persistente de alta prioridad con el nombre del medicamento y la dosis
* **Dado que** la alarma está sonando en pantalla, **cuando** intento ignorarla o cerrarla deslizando, **entonces** la notificación permanece activa o vuelve a insistir hasta que pulse explícitamente una acción (confirmar o posponer)

**Prioridad:** Must | **Puntos:** 8 | **Origen:** CU-01 / RF-04

---

### HU-05 — Confirmación accesible de toma de medicación
**Como** paciente mayor o con dificultades visuales/motrices, **quiero** confirmar que me he tomado la pastilla pulsando un botón grande y de alto contraste en máximo dos toques **para** registrar la toma sin esfuerzo ni confusiones

**Criterios de aceptación:**
* **Dado que** visualizo la pantalla de alarma o el menú principal, **cuando** consulto los controles, **entonces** los textos tienen un tamaño mínimo de `16sp` (`24sp` en títulos), alto contraste sobre fondo claro (`#F8F9FA`) y el botón de confirmación mide al menos `56dp` de alto con `contentDescription`
* **Dado que** pulso el botón de confirmar toma, **cuando** se procesa la acción, **entonces** se registra la fecha y hora exacta en MySQL, se actualiza el estado a "Tomada" y se muestra un mensaje `Toast` de confirmación

**Prioridad:** Must | **Puntos:** 3 | **Origen:** CU-01 / RNF-01 (Accesibilidad)

---

### HU-06 — Consulta del calendario de tratamientos
**Como** paciente, **quiero** consultar un calendario organizado por días y horas con mis medicamentos pautados **para** saber qué pastillas me tocan hoy y cuáles ya he tomado

**Criterios de aceptación:**
* **Dado que** tengo tratamientos activos y accedo a "Calendario", **cuando** se cargan los datos desde la API, **entonces** visualizo cronológicamente cada toma con su hora, nombre del fármaco y estado (pendiente, tomada u omitida)
* **Dado que** aún no he registrado ningún medicamento, **cuando** entro al calendario, **entonces** se muestra un mensaje claro indicando que no hay tratamientos y un botón directo para añadir el primero

**Prioridad:** Must | **Puntos:** 5 | **Origen:** CU-03 / RF-05

---

### HU-07 — Vinculación de cuidador con perfil de paciente
**Como** familiar o cuidador, **quiero** vincular mi cuenta con la de mi familiar mediante un código único, correo o código QR **para** poder supervisar el cumplimiento de su tratamiento desde mi propio móvil

**Criterios de aceptación:**
* **Dado que** ambos usuarios tienen cuenta activa y estoy autenticado como cuidador, **cuando** introduzco un código de vinculación válido o escaneo el QR del paciente, **entonces** la API guarda la relación en MySQL y muestra confirmación de vínculo exitoso
* **Dado que** introduzco un código inexistente, caducado o ya vinculado, **cuando** confirmo la operación, **entonces** el sistema muestra un error descriptivo y permite reintentarlo

**Prioridad:** Must | **Puntos:** 5 | **Origen:** CU-05 / RF-06

---

### HU-08 — Alerta automática al cuidador por omisión de toma
**Como** cuidador vinculado, **quiero** recibir una alerta automática en mi dispositivo si el paciente no confirma una toma pasado el tiempo de margen **para** poder llamarle o ayudarle a tiempo

**Criterios de aceptación:**
* **Dado que** un paciente tiene una toma programada y un cuidador vinculado, **cuando** transcurre el margen de cortesía sin que el paciente confirme la toma, **entonces** el sistema marca la toma como "Omitida" y envía una notificación de alerta al cuidador con el detalle del fármaco y la hora
* **Dado que** el paciente confirma la toma dentro del margen establecido, **cuando** se registra la confirmación, **entonces** no se dispara ninguna alerta de omisión al cuidador

**Prioridad:** Must | **Puntos:** 8 | **Origen:** CU-01 (`<<extend>>`) / RF-07

---

### HU-09 — Consulta del estado diario del paciente (cuidador)
**Como** cuidador vinculado, **quiero** ver un resumen diario en tiempo real con las tomas confirmadas, pendientes y omitidas del paciente **para** comprobar su adherencia sin tener que interrumpirle con llamadas

**Criterios de aceptación:**
* **Dado que** estoy vinculado a un paciente y accedo a su ficha en mi app, **cuando** se consultan los registros del día en curso, **entonces** visualizo el listado actualizado de tomas diferenciando visualmente las completadas de las omitidas

**Prioridad:** Should | **Puntos:** 3 | **Origen:** CU-06 / RF-08

---

### HU-10 — Modo offline con caché local de horarios
**Como** paciente, **quiero** poder consultar mis horarios y que sigan sonando mis alarmas aunque pierda la conexión a internet **para** no quedarme sin control de medicación en zonas sin cobertura

**Criterios de aceptación:**
* **Dado que** el dispositivo pierde conexión con la API REST de Flask, **cuando** abro la aplicación o llega la hora de una alarma, **entonces** la app carga la última programación guardada en la caché local (SQLite/Room) y muestra un aviso discreto de modo sin conexión
* **Dado que** he confirmado una toma estando sin conexión, **cuando** el teléfono recupera acceso a internet, **entonces** la app sincroniza automáticamente el registro pendiente con el servidor MySQL

**Prioridad:** Should | **Puntos:** 5 | **Origen:** CU-03 (Excepción) / RNF-02

---

### HU-11 — Búsqueda de perfiles de paciente (panel escritorio)
**Como** médico o administrador del centro, **quiero** buscar pacientes por nombre, apellidos o identificador en el panel de escritorio **para** localizar rápidamente su expediente de seguimiento

**Criterios de aceptación:**
* **Dado que** he iniciado sesión en el panel de escritorio, **cuando** introduzco un criterio de búsqueda y ejecuto la consulta, **entonces** se muestra un listado con los pacientes coincidentes desde MySQL
* **Dado que** no existen coincidencias para el texto buscado, **cuando** finaliza la consulta, **entonces** se muestra el mensaje *"No se han encontrado pacientes con esos datos"* y la opción de limpiar el filtro

**Prioridad:** Should | **Puntos:** 3 | **Origen:** CU-04 / RF-09

---

### HU-12 — Visualización de dashboard de adherencia (panel)
**Como** médico o administrador, **quiero** visualizar gráficas y porcentajes de cumplimiento terapéutico de un paciente seleccionado **para** evaluar si está siguiendo correctamente la pauta prescrita

**Criterios de aceptación:**
* **Dado que** he seleccionado el perfil de un paciente en el panel de escritorio, **cuando** accedo a su dashboard, **entonces** se muestran el porcentaje global de adherencia y el desglose visual de tomas realizadas frente a omitidas

**Prioridad:** Could | **Puntos:** 5 | **Origen:** CU-07 / RF-10

---

### HU-13 — Exportación de informe de adherencia en PDF
**Como** médico o administrador, **quiero** seleccionar un rango de fechas y descargar un informe de adherencia en formato PDF **para** adjuntarlo al historial de seguimiento o entregárselo al paciente

**Criterios de aceptación:**
* **Dado que** estoy en el perfil de un paciente y elijo un periodo válido, **cuando** pulso "Generar informe PDF", **entonces** el sistema genera y descarga un documento PDF con los datos del paciente, la medicación pautada y su tasa de cumplimiento

**Prioridad:** Could | **Puntos:** 5 | **Origen:** CU-08 / RF-11

---

### HU-14 — Integración con Historia Clínica del SNS y videollamadas
**Como** usuario del sistema, **quiero** conectar la app con la Historia Clínica Electrónica del Sistema Nacional de Salud o realizar videollamadas médicas **para** centralizar consultas clínicas

**Criterios de aceptación:**
* **Dado que** el alcance de la primera versión (v1.0) excluye explícitamente prescripciones médicas, pasarelas de pago, integración con el SNS y videollamadas en tiempo real, **cuando** se planifique el desarrollo del MVP, **entonces** esta funcionalidad queda descartada para la entrega actual

**Prioridad:** Won't | **Puntos:** — | **Origen:** Ficha de Requisitos (Fuera de alcance)

---

## 3) Registro de la estimación (Planning Poker)

| ID | Estimaciones iniciales | Estimación final | Qué se descubrió en la discusión |
| :--- | :---: | :---: | :--- |
| **HU-02** | 3, 5, 8, 13 | **8** | El frontend pensaba que leer el código de barras era rápido con librería estándar, pero backend advirtió que normalizar el Código Nacional (CN) español, consultar la API externa de CIMA y mapear los datos/prospecto en Flask requiere gestión de errores y timeouts |
| **HU-04** | 5, 5, 8, 13 | **8** | Se detectó que en versiones recientes de Android (Android 12+) las restricciones de ahorro de batería y permisos de alarmas exactas (`SCHEDULE_EXACT_ALARM`) y notificaciones a pantalla completa exigen pruebas reales en dispositivo físico |
| **HU-08** | 3, 5, 8, 8 | **8** | Inicialmente se vio como una simple notificación, pero al analizarlo se vio que implica una tarea programada o comprobación periódica en backend/cliente tras vencer el margen de cortesía y la entrega fiable al dispositivo del cuidador |
| **HU-10** | 3, 3, 5, 8 | **5** | Surgió la duda de si habría conflictos al sincronizar tomas confirmadas offline con el servidor MySQL; se acordó guardar la marca de tiempo (`timestamp`) local de confirmación para resolverlo de forma sencilla |

---

## 4) Historias divididas

| Épica o historia original | Se divide en |
| :--- | :--- |
| **Épica: Gestión y alta de medicamentos en el perfil** *(estimación inicial > 13 puntos, demasiado grande para un solo sprint)* | **HU-02** (Escaneo de código de barras con consulta a CIMA) y **HU-03** (Registro manual alternativo de medicamento) |
| **Épica: Control de tomas y supervisión del cuidador** *(mezclaba acciones del paciente, temporizadores y avisos al cuidador)* | **HU-04** (Configuración y disparo de alarma persistente), **HU-05** (Confirmación accesible de toma), **HU-08** (Alerta automática al cuidador por omisión) y **HU-09** (Consulta del estado diario del paciente) |
| **Épica: Seguimiento clínico desde panel de escritorio** *(englobaba búsqueda, analítica y generación de documentos)* | **HU-11** (Búsqueda de perfiles de paciente), **HU-12** (Visualización de dashboard de adherencia) y **HU-13** (Exportación de informe de adherencia en PDF) |

---

## 5) Comprobación INVEST

| Criterio | ¿Se cumple en todas las historias? | Historias que hay que revisar |
| :--- | :---: | :--- |
| **Independiente** | Sí (salvo dependencia base de login) | Ninguna crítica; todas requieren autenticación previa (`HU-01`), pero pueden desarrollarse y probarse de forma aislada usando usuarios de prueba en MySQL |
| **Negociable** | Sí | Ninguna; los detalles de interfaz o canales de notificación (push/SMS) permiten ajustes durante los sprints sin alterar el objetivo de cada historia |
| **Valiosa** | Sí | Ninguna; cada historia aporta un beneficio directo y verificable al paciente, al cuidador o al profesional sanitario |
| **Estimable** | Sí | Ninguna; todas cuentan con puntuación consensuada mediante Planning Poker (excepto `HU-14` marcada como *Won't*) |
| **Pequeña** | Sí | **HU-02**, **HU-04** y **HU-08** tienen 8 puntos (límite superior recomendado); conviene vigilarlas durante el sprint y, si se complican, separar la parte de API/backend de la interfaz Android |
| **Comprobable** | Sí | Ninguna; todas incluyen criterios de aceptación estructurados en formato *Dado que / Cuando / Entonces* verificables por QA |