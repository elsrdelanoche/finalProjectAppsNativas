# Sistema de Reporte Ciudadano y Directorio de Instituciones (CDMX)

## 1. Descripcion General
Esta aplicacion movil, desarrollada para la plataforma Android, ofrece una solucion integral para la gestion de reportes ciudadanos y la consulta de instituciones de apoyo en la Ciudad de Mexico. Integra herramientas de geolocalizacion, servicios en la nube y visualizacion de datos espaciales para mejorar la interaccion entre el ciudadano y su entorno urbano.

## 2. Arquitectura del Sistema
El proyecto implementa el patron de arquitectura MVVM (Model-View-ViewModel), asegurando una separacion de responsabilidades que facilita el mantenimiento y la escalabilidad.

- **Capa de Modelo (Model):** Define las estructuras de datos para 'Report' e 'Institution', incluyendo el mapeo necesario para la persistencia en Firebase.
- **Capa de Vista (View):** Implementada mediante Fragments y Actividades, utiliza ViewBinding para una interaccion segura con los componentes de la interfaz de usuario.
- **Capa de ViewModel:** Gestiona el estado de la UI y coordina las operaciones asincronas mediante Corrutinas de Kotlin, exponiendo datos a traves de LiveData.
- **Capa de Repositorio (Repository):** Actua como una fuente unica de verdad, abstrayendo la complejidad de las llamadas a la API de Firebase Firestore y Storage.

## 3. Especificaciones Tecnicas
- **Lenguaje:** Kotlin 1.9+.
- **Servicios Cloud:** Firebase (Firestore para base de datos NoSQL y Storage para almacenamiento de archivos).
- **Cartografia:** osmdroid (OpenStreetMap para Android) para la renderizacion de mapas sin dependencia de Google Maps API.
- **Carga de Multimedia:** Glide para la gestion eficiente de cache y visualizacion de imagenes remotas.
- **Inyeccion de Dependencias:** Gestion manual de dependencias centrada en la eficiencia de memoria.

## 4. Modulos Principales

### 4.1. Mapa de Calor y Marcadores
Utiliza un algoritmo de agrupamiento geografico para generar zonas de calor (poligonos circulares) que representan la densidad de reportes:
- **Verde:** Baja densidad (1 reporte).
- **Amarillo:** Densidad media (2-4 reportes).
- **Rojo:** Alta densidad (5 o mas reportes).
Ademas, permite la inspeccion individual de incidentes mediante marcadores interactivos que despliegan informacion detallada y evidencia fotografica.

### 4.2. Directorio de Instituciones
Un catalogo categorizado que permite localizar centros de apoyo. Cada entrada incluye metadatos como direccion, contacto y coordenadas para su visualizacion en el mapa.

### 4.3. Gestion de Reportes
Permite la creacion de nuevos incidentes incluyendo:
- Clasificacion por tipo de incidencia.
- Descripcion detallada.
- Ubicacion automatica via GPS.
- Captura y optimizacion de imagenes (compresion automatica para optimizar cuotas de red).

## 5. Soluciones a Desafios Tecnicos
Durante el desarrollo se implementaron soluciones especificas para problemas comunes de integracion:
- **Sincronizacion de Storage:** Uso de 'continueWithTask' para garantizar la existencia de objetos antes de la generacion de URLs publicas.
- **Permisos de Firestore:** Configuracion de reglas de seguridad para modo desarrollo y produccion.
- **Optimizacion de Mapa:** Implementacion de User-Agent personalizado y gestion de Overlays para asegurar un rendimiento fluido en dispositivos de gama media.

## 6. Configuracion e Instalacion
1. Clonar el repositorio.
2. Integrar el archivo `google-services.json` en el directorio `/app`.
3. Configurar los permisos de Ubicacion e Internet en el dispositivo de prueba.
4. Sincronizar el proyecto con Gradle para descargar las dependencias de osmdroid y Firebase.
