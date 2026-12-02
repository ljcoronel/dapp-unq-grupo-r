# Modelo de datos: suite de arquitectura

Esta funcionalidad no introduce datos de negocio, persistencia, migraciones ni entidades de aplicación. El objeto inspeccionado es el conjunto de tipos Java cargados desde el bytecode productivo de `com.dappunq`.

## Tipos analizados

| Elemento | Atributos relevantes | Relaciones relevantes |
|---|---|---|
| Tipo productivo | Nombre totalmente cualificado, paquete, nombre simple, clase/interfaz/enum, anotaciones | Dependencias estáticas hacia otros tipos |
| Servicio | Tipo top-level en `com.dappunq.service` o subpaquete | Debe terminar en `Service` o `ServiceImpl` |
| Entidad JPA | Clase con `jakarta.persistence.Entity` | Debe residir en `com.dappunq.persistence` o subpaquete y terminar en `Entity` |
| Controlador raíz | Tipo directamente en `com.dappunq.controller` | Debe terminar en `ControllerRest`; no se incluyen subpaquetes |
| Interfaz de repositorio | Interfaz en `com.dappunq.repository` o `com.dappunq.persistence` o subpaquete | Debe terminar en `Repository` |
| Implementación de repositorio | Clase concreta en `..persistence..` que implementa una interfaz de repositorio | Debe terminar en `RepositoryImpl`; los mappers no son repositorios |

## Invariantes de arquitectura

1. Ningún tipo de `com.dappunq.model` ni sus subpaquetes depende de tipos ubicados en `..controller..`, `..dto..`, `..service..`, `..persistence..`, `..adapter..`, `..security..` o `..config..`.
2. Ningún tipo del dominio depende de `jakarta.persistence..` ni `org.springframework..`.
3. Las excepciones propias del modelo continúan sujetas a las mismas prohibiciones; no hay excepción por tipo.
4. Los subpaquetes auxiliares de controlador, incluidos `handlers` y `mapper`, quedan fuera de la regla de sufijo de los controladores raíz.
5. La importación de la suite excluye clases de `src/test/java`; las utilidades y configuraciones de test no alteran el resultado.

## Alcance y validación

Las reglas operan sobre clases compiladas de producción y no guardan estado. Una infracción se expresa como una dependencia prohibida o una violación de paquete/sufijo; los detalles del tipo afectado y de la condición incumplida forman parte del diagnóstico de prueba.
