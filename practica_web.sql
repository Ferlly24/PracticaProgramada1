-- Sección de administración (Limpieza inicial)
drop database if exists practica_web;
drop user if exists usuario_web;

-- Creación del esquema
CREATE database practica_web
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

-- Creación de usuario
create user 'usuario_web'@'%' identified by 'la_Clave';

-- Asignación de permisos (Se otorgan permisos específicos como en el ejemplo)
grant select, insert, update, delete on practica_web.* to 'usuario_web'@'%';
flush privileges;

use practica_web;

-- --- Sección de Creación de Tablas ---

-- Tabla de cursos
create table curso (
  id_curso INT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(100) NOT NULL,
  descripcion text,
  creditos int,
  estado varchar(50), 
  imagen varchar(1024),
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_curso),
  unique (nombre),
  index ndx_nombre (nombre)
) ENGINE = InnoDB;

-- Tabla de estudiantes
create table estudiante (
  id_estudiante INT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(100) NOT NULL,
  correo VARCHAR(75) NULL UNIQUE,
  edad int,
  id_curso INT NOT NULL,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_estudiante),
  CHECK (correo REGEXP '^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$'),
  index ndx_id_curso (id_curso),
  foreign key fk_estudiante_curso (id_curso) references curso(id_curso)
) ENGINE = InnoDB;