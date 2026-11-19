
CREATE PROCEDURE IF NOT EXISTS cargar_datos_iniciales()
BEGIN
    DECLARE clave_inicial VARCHAR(60) DEFAULT '$2a$12$/iBxIS7wQnXZcM9vcHN1W.lriRoDonPiUXEHnFIHVVk2EyeHAE2h2';

    IF NOT EXISTS (
        SELECT 1
        FROM roles
    ) THEN

        INSERT INTO bios_work.roles (rol)
        VALUES
        ('Cliente'),
        ('Consultor'),
        ('Postulante');

        INSERT INTO bios_work.usuarios (nombre_usu, activo, clave_usu, rol)
        VALUES
        ('PosJuan', 1, clave_inicial, 'Postulante'),
        ('PosMaria', 1, clave_inicial, 'Postulante'),
        ('PosAndrea', 1, clave_inicial, 'Postulante'),
        ('ConPedro', 1, clave_inicial, 'Consultor'),
        ('CliAndres', 1, clave_inicial, 'Cliente'),
        ('CliErnesto', 1, clave_inicial, 'Cliente'),
        ('CliNoel', 1, clave_inicial, 'Cliente');

        INSERT INTO bios_work.consultor (nombre_usu) VALUES ('ConPedro');

        INSERT INTO bios_work.area (codigo_area, nombre)
        VALUES
        (1, 'Administracion'),
        (2, 'Finanzas'),
        (3, 'Gerente');

        INSERT INTO bios_work.cliente (nombre, rut, url_web, nombre_usu)
        VALUES
        ('TecnoSolutions S.A.', '211234560018', 'https://www.tecnosolutions.com.uy', 'CliAndres'),
        ('Comercial Rodríguez Ltda.', '214567890012', 'https://www.comercialrodriguez.com', 'CliErnesto'),
        ('Innova Tech Uruguay', '216789012345', 'https://www.innovatech.uy', 'CliNoel');

        INSERT INTO bios_work.postulante(cedula, departamento_residencia, fecha_nacimiento, nombre_completo, nombre_cv, nombre_foto, nombre_usu)
        VALUES
        ('45678901', 'Montevideo', '1995-03-15', 'María Fernanda Rodríguez García', '', '', 'PosMaria'),
        ('52341678', 'Canelones', '1992-07-22', 'Carlos Alberto Pérez Suárez', '', '', 'PosAndrea'),
        ('48765432', 'Maldonado', '1998-11-08', 'Ana Lucía Martínez Silva', '', '', 'PosJuan');

        INSERT INTO bios_work.ofertatrabajo(activo, desc_detallada, fecha_cierre, fecha_publicacion, puesto_vacante, titulo, codigo_area, nombre_usu)
        VALUES
        (1, 'Buscamos desarrollador Full Stack con experiencia en Spring Boot y React para proyecto de e-commerce. Se requiere mínimo 2 años de experiencia.', '2027-02-15', '2026-10-15 09:00:00', 3, 'Desarrollador Full Stack', 1, 'CliAndres'),
        (1, 'Empresa líder busca analista de sistemas para implementación de ERP. Conocimiento en procesos empresariales y bases de datos requerido.', '2027-03-01', '2026-10-20 10:30:00', 2, 'Analista de Sistemas', 2, 'CliAndres'),
        (1, 'Vacante para ingeniero de DevOps con experiencia en AWS, Docker y Kubernetes. Ambiente ágil, trabajo remoto disponible.', '2027-02-28', '2026-10-18 14:15:00', 1, 'Ingeniero DevOps', 3, 'CliAndres'),
        (1, 'Se requiere diseñador UX/UI con portfolio demostrable. Trabajo en equipo multidisciplinario, conocimiento de Figma y Adobe XD.', '2027-03-10', '2026-10-22 11:45:00', 2, 'Diseñador UX/UI', 1, 'CliErnesto'),
        (1, 'Administrador de bases de datos SQL Server y MySQL. Experiencia en optimización de queries y mantenimiento de servidores.', '2027-02-20', '2026-10-16 08:00:00', 1, 'DBA Senior', 2, 'CliErnesto'),
        (0, 'Desarrollador móvil para aplicaciones iOS y Android. Conocimiento en Swift, Kotlin y React Native. Proyecto de salud.', '2027-01-31', '2026-10-10 13:20:00', 3, 'Desarrollador Móvil', 1, 'CliErnesto'),
        (1, 'Especialista en ciberseguridad para auditorías e implementación de medidas de seguridad. Certificaciones serán valoradas.', '2027-03-05', '2026-10-25 16:10:00', 1, 'Especialista Cybersecurity', 3, 'CliNoel'),
        (1, 'Project Manager con experiencia en metodologías ágiles. Manejo de equipos de desarrollo y comunicación con clientes.', '2027-03-15', '2026-10-28 09:30:00', 1, 'Project Manager TI', 2, 'CliNoel'),
        (1, 'Soporte técnico nivel 2 con conocimiento en redes y sistemas operativos. Atención a usuarios internos y externos.', '2027-02-25', '2026-10-19 12:00:00', 4, 'Técnico de Soporte', 3, 'CliNoel'),
        (1, 'Arquitecto de software para diseño de soluciones empresariales. Experiencia en microservicios y arquitecturas cloud.', '2027-03-20', '2026-10-30 15:45:00', 1, 'Arquitecto de Software', 1, 'CliNoel');

    END IF;
END^;

CALL cargar_datos_iniciales()^;
