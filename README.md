![BIOS Work](images/portada.PNG)

# BIOS Work

Sistema de gestión de intermediación laboral desarrollado como aplicación web en el marco de la carrera Analista de Sistemas del Instituto BIOS.

El proyecto permite centralizar y administrar los procesos relacionados con clientes, consultores, postulantes, áreas laborales, ofertas de trabajo y postulaciones, facilitando la gestión de la información y las operaciones involucradas en el proceso de intermediación laboral.

## Funcionalidades

### Gestión de usuarios y autenticación

- Autenticación de usuarios para acceder al sistema.
- Administración de roles y permisos.
- Control de acceso a las funcionalidades según el perfil del usuario.

### Gestión de clientes

- Registro y administración de clientes.
- Consulta, búsqueda y modificación de información.
- Gestión de postulantes asociados a los clientes.

### Gestión de consultores

- Registro y administración de consultores.
- Consulta y búsqueda de información.
- Modificación y eliminación de registros.

### Gestión de postulantes

- Registro y administración de postulantes.
- Gestión de información personal y laboral.
- Administración de departamentos y datos asociados.
- Gestión de documentación de los postulantes.
- Consulta y seguimiento de postulaciones.

### Gestión de áreas laborales

- Registro y administración de áreas.
- Consulta y búsqueda de áreas existentes.
- Modificación y eliminación de registros.

### Gestión de ofertas de trabajo

- Creación y administración de ofertas laborales.
- Modificación de información de las ofertas.
- Consulta y filtrado de ofertas.
- Administración de estados y disponibilidad de las ofertas.
- Asociación de ofertas con clientes y áreas laborales.

### Gestión de postulaciones

- Registro de postulaciones a ofertas de trabajo.
- Consulta de postulaciones.
- Administración de la información relacionada con cada postulación.
- Asociación de postulantes con las ofertas laborales correspondientes.

## Tecnologías utilizadas

- **Java 17:** lenguaje de programación utilizado para el desarrollo del sistema.
- **Spring Boot 3.5.6:** framework para el desarrollo de la aplicación web.
- **Spring MVC:** gestión de solicitudes y controladores.
- **Spring Data JPA:** persistencia y acceso a datos.
- **Spring Security:** autenticación y seguridad.
- **Thymeleaf:** motor de plantillas para la generación de vistas.
- **MySQL:** sistema de gestión de bases de datos.
- **Maven:** gestión de dependencias y construcción del proyecto.

## Arquitectura del sistema

La aplicación utiliza una arquitectura en capas, separando las responsabilidades de los distintos componentes para favorecer la organización, el mantenimiento y la escalabilidad del software.

Las principales capas del sistema son:

- **Controladores:** reciben y gestionan las solicitudes provenientes de la interfaz web.
- **Interfaces de servicios:** definen los contratos de las operaciones disponibles.
- **Servicios:** implementan la lógica de negocio.
- **Repositorios:** gestionan el acceso y la persistencia de los datos.
- **Entidades:** representan los principales objetos y estructuras del dominio.

## Diagramas

### Diagrama de clases

Representa la estructura del software, incluyendo las clases, sus atributos, operaciones y relaciones. Se organiza de acuerdo con las diferentes capas de la arquitectura del sistema.

![Diagrama de clases de BIOS Work](images/Diagrama_Clases.jpg)

### Modelo Entidad-Relación y RNE

Representación de la estructura de datos del sistema y la documentación asociada a su modelado.

![MER y RNE de BIOS Work](images/MER%20Y%20RNE.jpg)

### Modelo conceptual con restricciones

Representa las principales entidades del sistema, sus atributos, relaciones y restricciones, estableciendo las reglas necesarias para mantener la consistencia de la información.

![Modelo conceptual con restricciones de BIOS Work](images/Modelo%20Conceptual%20con%20Restricciones.jpg)

### Pasaje de tablas

Representación del pasaje del modelo conceptual a las estructuras de tablas del modelo relacional.

![Pasaje de tablas de BIOS Work](images/Pasaje-Tablas.PNG)

## Autor

**Mauricio Rodriguez**

GitHub: [@MauriRodMal](https://github.com/MauriRodMal)

Repositorio: [BIOS Work](https://github.com/MauriRodMal/BIOS-Work)

---

<p align="center">
  <img src="images/portada.PNG" alt="BIOS Work - Sistema de gestión de intermediación laboral" width="100%">
</p>
