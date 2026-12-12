# Examen Final Arquitectura de Software
## Requisitos
Java 17, Maven 3.9+, PostgreSQL 14+.

## Ejecución
1. Crear la base `solicitudes` en PostgreSQL.
2. Configurar variables de entorno `DATABASE_URL`, `DB_USER`, `DB_PASSWORD`.
3. Entrar en `01_Proyecto`.
4. Ejecutar `mvn clean test` y después `mvn spring-boot:run`.
5. Abrir `http://localhost:8080` y `http://localhost:8080/api/dashboard`.

## Estructura
`01_Proyecto`: aplicación Spring Boot; `02_BaseDatos`: instrucciones; `03_Diagramas`: PlantUML; `04_Pruebas`: JUnit y Postman; `05_Hosting`: Docker y despliegue.

## Importante
Este paquete es una base funcional de desarrollo. La publicación pública, la evidencia de pruebas de producción, la carga de 60 solicitudes y algunas condiciones avanzadas de idempotencia/concurrencia aún requieren completar y verificar antes de entregar como examen final.
