
# NiggFit - Gestión de Planes

Aplicación de escritorio para registrar y administrar los planes de un gimnasio.

## Integrantes
- Millaray Elgueta
- Venecia Bermudez

## Tecnologías
Java, JavaFX, MySQL y Maven.

## Funcionalidades
- Registrar, modificar, eliminar y listar planes
- Buscar un plan por su ID
- Tipos de plan: Mensual, Trimestral y Anual
- Cálculo del monto total según el tipo de plan
- Días de congelamiento (0 a 30), que extienden la fecha de término

## Regla de negocio (R2)
Cada cliente puede tener como máximo 3 planes.

## Requisito de interfaz (I2)
Cada fila de la tabla se distingue por el estado del plan:
amarillo (Pendiente de Pago), verde (Activo) y gris (Finalizado).

## Cómo ejecutar
Primero ejecutar `niggfit.sql` en MySQL y revisar la contraseña en `Conexion.java`. 
Después abrir el proyecto en IntelliJ y correr `App`. :) 

## Modelo de datos
![MER](src/main/java/cl/duoc/niggfit/database/MerNiggFit.png)

## Modelo del caso
- **Plan** (clase abstracta): ID, nombre, precio base, fecha de inicio, estado y días de congelamiento.
- **Cliente:** puede tener hasta 3 planes.
- **Interfaz `Gestionable`:** calcula la fecha de término y los días restantes.
- **Estados:** Pendiente de Pago, Activo y Finalizado.

| Tipo | Duración | Datos propios | Monto total |
|---|---|---|---|
| Mensual | 30 días | Renovación automática, matrícula | Precio base + matrícula |
| Trimestral | 90 días | Descuento, sesiones de evaluación | Precio base × 3, menos el descuento |
| Anual | 365 días | Cuotas sin interés, pases de invitado | Precio base × 12 × 0,80 |
