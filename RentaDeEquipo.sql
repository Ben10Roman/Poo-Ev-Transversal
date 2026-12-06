
CREATE DATABASE rentadequipos;

USE rentadequipos;


CREATE TABLE cliente(
    codigo_cliente INT PRIMARY KEY,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono VARCHAR(20) NOT NULL,
    correo VARCHAR(100) NOT NULL
);


CREATE TABLE arriendo(
    codigo_arriendo VARCHAR(10) PRIMARY KEY,
    codigo_cliente INT NOT NULL,
    tipo_arriendo VARCHAR(20) NOT NULL,
    fecha_inicio DATE NOT NULL,
    fecha_termino DATE NOT NULL,
    estado VARCHAR(20) NOT NULL,
    marca VARCHAR(50) NOT NULL,
    modelo VARCHAR(50) NOT NULL,

    talla_marco VARCHAR(20),
    tipo_bicicleta VARCHAR(50),

    capacidad INT,
    tipo_kayak VARCHAR(50),

    capacidad_carpa INT,
    cantidad_sacos INT,
    clasificacion VARCHAR(50),

    FOREIGN KEY (codigo_cliente)
        REFERENCES cliente(codigo_cliente)
);
