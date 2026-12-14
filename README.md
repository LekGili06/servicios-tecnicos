# Servicios técnicos — DSY1102 Evaluación Final Transversal (Caso 03)

Mantenedor JavaFX (MVC) para registrar, listar, editar y eliminar servicios de un **taller de bicicletas**:
**Diagnóstico** (precio fijo) y **Reparación** (tarifa por hora), guardados en la misma tabla SQLite.

## Requisitos

- JDK 21 (o 17+; si usas 17 cambia `maven.compiler.release` en `pom.xml`)
- Maven 3.8+ (o el Maven integrado de NetBeans / IntelliJ)
- No necesitas instalar SQLite: el controlador JDBC viene como dependencia y la base
  `servicios_tecnicos.db` se crea sola la primera vez que se ejecuta la app.

## Ejecutar

```bash
mvn clean javafx:run                       # abre la aplicación
mvn test                                   # pruebas del CRUD contra una BD temporal
mvn compile exec:java -Dexec.mainClass=cl.duoc.taller.DemoPolimorfismo   # demo de polimorfismo por consola
```

La primera vez que se abre (base vacía) la app carga 6 servicios de ejemplo del taller de bicicletas.
También puedes cargarlos a mano: `sqlite3 servicios_tecnicos.db < sql/script.sql`
(o abre el script en DB Browser for SQLite y ejecútalo).

## Logos de marcas autorizadas (opcional)

Crea una carpeta `marcas/` junto al proyecto (donde está `pom.xml`) y copia ahí los logos oficiales
en PNG o JPG. La app los muestra en la barra superior bajo "Servicio autorizado". Si la carpeta no
existe, ese espacio no aparece. La carpeta está en `.gitignore`: los logos son de sus marcas y no se suben al repo.

## Estructura

```
src/main/java/
├── module-info.java                      descriptor de módulo (JavaFX + java.sql + sqlite)
└── cl/duoc/taller/
    ├── App.java                          inicia JavaFX y crea la tabla
    ├── DemoPolimorfismo.java             recorrido polimórfico por consola
    ├── model/                            MODELO
    │   ├── Cotizable.java                interfaz de comportamiento (obtenerResultado)
    │   ├── ServicioTecnico.java          clase abstracta (id, codigo, nombre)
    │   ├── Diagnostico.java              + precioFijo  -> "$12.000 fijo"
    │   ├── Reparacion.java               + tarifaHora  -> "$8.000/h"
    │   └── TipoServicio.java             enum guardado en la columna tipo
    ├── exception/                        excepciones específicas
    │   ├── ValidacionException.java
    │   └── PersistenciaException.java
    ├── db/ConexionBD.java                conexión centralizada + driver JDBC
    ├── dao/ServicioDAO.java              interfaz DAO
    ├── dao/ServicioDAOSQLite.java        implementación JDBC (PreparedStatement)
    ├── repository/ServicioRepository.java  reglas de negocio; depende de ServicioDAO
    └── controller/ServicioController.java  CONTROLADOR (solo usa el Repository)
src/main/resources/cl/duoc/taller/view/
    ├── servicios.fxml                    VISTA (única pantalla, editable en Scene Builder)
    └── estilos.css
sql/script.sql                            script de creación + datos de ejemplo
docs/MER.png / MER.svg                    modelo entidad-relación
```

Flujo MVC: **Vista (FXML) → Controller → Repository → DAO (interfaz) → ServicioDAOSQLite → SQLite**.

## Cómo cumple la pauta

### EA1 — POO
| Requisito | Dónde |
|---|---|
| Clase abstracta + 2 subclases, atributos privados, tipos explícitos, constructores, get/set | `model/` |
| Interfaz de comportamiento | `Cotizable.obtenerResultado()` / `obtenerMonto()` |
| Polimorfismo con colección tipada de ambos subtipos | `DemoPolimorfismo` (`List<ServicioTecnico>`) y la columna *Resultado* de la tabla |
| Condiciones y ciclos | `ServicioRepository.filtrar`, `validar`, `DemoPolimorfismo` |
| Sobrecarga funcional | `buscar(String)` y `buscar(String, TipoServicio)`; constructores sobrecargados |
| Excepciones específicas | `ValidacionException`, `PersistenciaException` (envuelve `SQLException`), `NumberFormatException` en `parsearMonto` |

### EA2 — JavaFX y MVC
- Dependencias `javafx-controls` y `javafx-fxml` en `pom.xml`; `module-info.java` con `opens ... to javafx.fxml`.
- Un solo FXML (`servicios.fxml`): buscador arriba, tabla a la izquierda, formulario a la derecha.
- `TableView` sobre `ObservableList` → `FilteredList` → `SortedList`.
- Filtra **mientras se escribe** (código, nombre o cliente) (y por tipo con el combo del buscador).
- Al elegir el tipo se muestran solo sus campos; seleccionar una fila carga el formulario.
- **Guardar** valida, **Cancelar** limpia, **Eliminar** pide confirmación en un panel de la misma vista.
- El listado se recarga después de cada operación exitosa.

### EA3 — Persistencia
- SQLite, una tabla con campos comunes + `tipo` + columnas específicas opcionales; PK `id`, `codigo` único.
- La columna `tipo` permite reconstruir `Diagnostico` o `Reparacion` (`ServicioDAOSQLite.mapear`).
- Driver declarado (`Class.forName("org.sqlite.JDBC")`), conexión centralizada en `ConexionBD`, recursos cerrados con try-with-resources.
- CRUD 100 % parametrizado; se verifican las filas afectadas en insertar/actualizar/eliminar.

### Reglas de negocio
- Recepción de la bicicleta: **fecha de recepción** obligatoria y no futura; **cliente** obligatorio;
  **correo** con formato válido y **teléfono** de 8 a 12 dígitos (acepta `+56 9 1234 5678`).
- Código y nombre obligatorios; código único (sin distinguir mayúsculas).
- Precio fijo / tarifa por hora: obligatorios y positivos (acepta `12000`, `12.000`, `8000,5`).
- La regla de fechas requeridas se cumple con la fecha de recepción.
- Si la base viene de una versión anterior, `ConexionBD.inicializar` agrega las columnas nuevas con `ALTER TABLE`.

## Git (proyecto individual, mínimo 10 commits)

Repositorio público en la cuenta **LekGili06**, rama `main`. Todos los commits van desde esa cuenta.

Configura tu identidad una vez (usa el mismo correo de tu cuenta de GitHub para que los commits queden asociados a tu perfil):
```bash
git config --global user.name "Kel Flores Monje"
git config --global user.email "tu-correo-de-github"
```

Orden sugerido: agrega los archivos por capas, revisando cada parte antes de commitear (así también preparas la defensa):

| # | Archivos | Mensaje |
|---|---|---|
| 1 | `pom.xml`, `module-info.java`, `.gitignore` | `Configura proyecto Maven con JavaFX, SQLite y module-info` |
| 2 | `Cotizable`, `ServicioTecnico`, `TipoServicio` | `Agrega clase abstracta ServicioTecnico e interfaz Cotizable` |
| 3 | `Diagnostico`, `Reparacion` | `Agrega subclases Diagnostico y Reparacion con resultado polimórfico` |
| 4 | `DemoPolimorfismo` | `Agrega demostración de polimorfismo con colección tipada` |
| 5 | `exception/` | `Agrega excepciones de validación y persistencia` |
| 6 | `db/ConexionBD` | `Centraliza la conexión SQLite y crea la tabla al iniciar` |
| 7 | `dao/` | `Implementa interfaz ServicioDAO y su versión SQLite parametrizada` |
| 8 | `repository/` | `Agrega ServicioRepository con validaciones y búsqueda sobrecargada` |
| 9 | `servicios.fxml`, `estilos.css` | `Crea vista única servicios.fxml en Scene Builder` |
| 10 | `controller/`, `App` | `Implementa controlador: tabla, filtro y formulario por tipo` |
| 11 | `src/test/` | `Agrega pruebas del CRUD contra SQLite temporal` |
| 12 | `sql/`, `docs/`, `README.md` | `Agrega script SQL, MER y documentación` |

Ejemplo del primer commit y la subida:
```bash
git init -b main
git add pom.xml src/main/java/module-info.java .gitignore
git commit -m "Configura proyecto Maven con JavaFX, SQLite y module-info"
# ... resto de commits ...
git remote add origin https://github.com/LekGili06/servicios-tecnicos.git
git push -u origin main
```

## Entrega
ZIP con: proyecto + carpeta `.git` (historial) + `sql/script.sql` + `docs/MER.png`, y la URL del repositorio.
