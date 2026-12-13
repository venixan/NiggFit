
DROP DATABASE IF EXISTS niggfit;
CREATE DATABASE niggfit CHARACTER SET utf8mb4;

USE niggfit;


CREATE TABLE cliente(
    rut INT PRIMARY KEY,
    dv_rut CHAR(1) NOT NULL,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono INT NOT NULL,
    correo VARCHAR(100) NOT NULL
);

-- Una sola tabla para los tres tipos de plan (MENSUAL, TRIMESTRAL, ANUAL):
-- las columnas propias de cada tipo quedan en NULL cuando no corresponden.
-- dias_congelamiento es un dato común a los tres tipos (0 a 30) y alarga la fecha de término.
CREATE TABLE plan(
    id_plan VARCHAR(8) PRIMARY KEY,
    nombre_plan VARCHAR(20) NOT NULL,
    precio_base DOUBLE NOT NULL,
    fecha_inicio DATE NOT NULL,
    estado VARCHAR(20) NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    rut_cliente INT NOT NULL,
    renovacion_automatica VARCHAR(2) NULL,
    costo_matricula DOUBLE NULL,
    porcentaje_descuento DOUBLE NULL,
    sesiones_evaluacion INT NULL,
    cuotas_sin_interes INT NULL,
    pases_invitado INT NULL,
    dias_congelamiento INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_plan_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente(rut)
);

INSERT INTO cliente VALUES(12345678,'5','Ana Pérez Soto',912345678,'ana.perez@correo.cl');
INSERT INTO cliente VALUES(7654321,'6','Bruno Díaz Rojas',998765432,'bruno.diaz@correo.cl');
INSERT INTO cliente VALUES(18234567,'9','Carla Muñoz Vega',976543210,'carla.munoz@correo.cl');

INSERT INTO plan VALUES('PLN-0001','Plan Base',34990,'2026-11-20','Activo','MENSUAL',12345678,'Sí',14990,NULL,NULL,NULL,NULL,0);
INSERT INTO plan VALUES('PLN-0002','Plan Full',32990,'2026-10-15','Activo','TRIMESTRAL',7654321,NULL,NULL,15,2,NULL,NULL,0);
INSERT INTO plan VALUES('PLN-0003','Plan Black',29990,'2026-12-01','Pendiente de Pago','ANUAL',18234567,NULL,NULL,NULL,NULL,12,3,0);
INSERT INTO plan VALUES('PLN-0004','Plan Base',34990,'2026-01-10','Finalizado','MENSUAL',12345678,'No',0,NULL,NULL,NULL,NULL,0);
