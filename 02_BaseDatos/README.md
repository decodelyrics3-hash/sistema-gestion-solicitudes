# Base de datos
El proyecto utiliza PostgreSQL. Crear una base denominada `solicitudes`; Hibernate genera las tablas mediante `ddl-auto=update` en desarrollo. Para producción se recomienda migración Flyway y `ddl-auto=validate`.
