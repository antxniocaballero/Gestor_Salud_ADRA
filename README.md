# Gestor_Salud_ADRA

Aplicación móvil nativa para Android desarrollada en Java y XML enfocada en el control y seguimiento de tratamientos médicos para pacientes y cuidadores

## Qué hace la aplicación

* **Acceso por roles desde una misma pantalla:** permite entrar como **Paciente** o como **Cuidador** mediante un selector visual redondeado y mantiene la sesión guardada en el dispositivo
* **Inicio limpio desde cero:** la aplicación arranca sin medicamentos inventados ni datos precargados para que cada usuario registre su propia pauta real desde el primer momento
* **Registro flexible de tomas:** permite programar un medicamento con varias horas dentro del mismo día, elegir los días concretos de la semana y definir las semanas de duración
* **Calendario semanal interactivo:** muestra las tomas organizadas por día de la semana con opciones directas para marcar cada dosis como **Tomada**, **Editar** sus datos o **Eliminar** el registro
* **Consulta oficial con CIMA (AEMPS):** integra conexión HTTP en segundo plano con la API pública de la Agencia Española de Medicamentos y Productos Sanitarios para buscar fármacos por su Código Nacional
* **Alarmas con sonido y vibración real:** avisa al paciente cuando llega la hora de la toma con reloj en pantalla grande y botones para confirmar, posponer o marcar como omitida
* **Seguimiento para el cuidador:** genera un código único de vinculación por paciente para que el cuidador pueda comprobar el estado diario de las tomas y llamar directamente en caso de omisión

## Diseño e interfaz

* **Estética limpia tipo iOS:** tarjetas blancas con esquinas redondeadas, fondo claro de alto contraste y jerarquía visual pensada para personas mayores o con poca experiencia tecnológica
* **Paleta de colores coherente:** todos los botones de navegación y acción utilizan tonos azules, reservando únicamente el rojo para el botón de cerrar sesión
* **Cero iconos innecesarios:** interfaz basada en tipografía clara, botones amplios y texto directo sin iconos ni emojis que distraigan o recarguen la pantalla

## Estructura del proyecto

```text
app/src/main/java/com/example/gestor_salud_adra/
├── data/          # Persistencia local en JSON, gestión de sesión y cliente HTTP de CIMA
├── model/         # Clases modelo Usuario y Medicamento
└── ui/
    ├── auth/      # Pantalla de inicio de sesión y selección de rol
    ├── caregiver/ # Panel de seguimiento y alertas para el cuidador
    └── patient/   # Panel del paciente, alta de tomas, calendario, escáner CIMA y alarma

docs_practicas/    # Documentación, entregables y recursos organizados del proyecto intermodular
```

## Tecnologías utilizadas

* **Lenguaje y UI:** Java y layouts XML
* **Almacenamiento local:** SharedPreferences con serialización en formato JSON (De momento) sin necesidad de servidor externo para funcionar
* **Red y APIs:** `HttpURLConnection` con hilos secundarios (`ExecutorService`) para consultar la API REST oficial de CIMA AEMPS
* **Hardware del dispositivo:** `RingtoneManager` y `Vibrator` para notificaciones sonoras y vibración en las alarmas de medicación

## Equipo de desarrollo (2º DAM)

* **Antonio José Caballero Muñoz**
* **Alejandro Belando Marmol**
* **David Enrique Fenor Martínez**
* **Raúl Ros Morote**

## Flujo de trabajo en Git

* La rama `main` contiene siempre la versión estable y probada del proyecto
* Cada integrante trabaja en su propia rama personal (`Antonio`, `Alex`, `David`, `Raul`) y sube sus avances mediante Pull Request hacia `main`
* Antes de empezar una nueva tarea se actualiza la rama local con `git pull origin main`
