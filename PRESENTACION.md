# Servicios técnicos · Taller de bicicletas
**DSY1102 · Evaluación Final Transversal · Caso 03**
Kel Flores Monje · Repositorio: github.com/LekGili06/servicios-tecnicos

---

## 1. ¿Qué hace la aplicación?

- Mantenedor de servicios de un **taller de bicicletas**: registrar, listar, editar, filtrar y eliminar.
- Dos tipos de servicio en **la misma tabla**:
  - **Diagnóstico** → precio fijo (ej: `$12.000 fijo`)
  - **Reparación** → tarifa por hora (ej: `$8.000/h`)
- **Recepción de la bicicleta**: cliente, correo, teléfono y fecha de recepción.
- Tecnologías: **Java 21 · JavaFX · SQLite (JDBC) · Maven · JUnit 5 · Git**.

---

## 2. Arquitectura (MVC + Repository + DAO)

```
Vista (servicios.fxml + estilos.css)
   ↓ eventos (@FXML, onAction)
Controlador (ServicioController)
   ↓ solo conoce al Repository
Repository (ServicioRepository)  ← reglas de negocio y validaciones
   ↓ depende de la INTERFAZ
DAO (ServicioDAO → ServicioDAOSQLite)  ← SQL parametrizado
   ↓
ConexionBD  →  servicios_tecnicos.db (SQLite)
```

**Idea clave:** cada capa conoce solo a la de abajo. La vista no sabe de SQL; el DAO no sabe de JavaFX.

---

## 3. Modelo POO

| Clase | Qué es | Aporta |
|---|---|---|
| `Cotizable` | **interfaz** | `obtenerResultado()`, `obtenerMonto()` |
| `ServicioTecnico` | **clase abstracta** | id, código, nombre, cliente, correo, teléfono, fecha |
| `Diagnostico` | subclase | `precioFijo : BigDecimal` |
| `Reparacion` | subclase | `tarifaHora : BigDecimal` |
| `TipoServicio` | enum | DIAGNOSTICO / REPARACION |

- **Abstracta** porque no existe un "servicio" genérico: siempre es uno de los dos tipos.
- **Encapsulamiento:** atributos `private` + getters/setters + constructores sobrecargados.
- **BigDecimal** para dinero (`double` tiene errores de redondeo).

---

## 4. Polimorfismo, sobrecarga y excepciones

**Polimorfismo:** el mismo método da resultados distintos según la clase real.
```java
// Diagnostico                         // Reparacion
return formatearPesos(precioFijo) + " fijo";   return formatearPesos(tarifaHora) + "/h";
```
Se usa en la **columna Resultado** de la tabla y en `DemoPolimorfismo` (recorre una `List<ServicioTecnico>` con ambos tipos).

**Sobrecarga:** `buscar(String)` y `buscar(String, TipoServicio)` en el Repository.

**Excepciones propias (checked):**
- `ValidacionException` → error del usuario (campo vacío, monto ≤ 0, código duplicado, correo/teléfono inválido, fecha futura).
- `PersistenciaException` → error de base de datos; envuelve la `SQLException`.

---

## 5. Persistencia: una sola tabla

| Columna | Detalle |
|---|---|
| `id` | PRIMARY KEY AUTOINCREMENT |
| `codigo` | NOT NULL, **UNIQUE** |
| `nombre` | NOT NULL |
| `tipo` | CHECK IN ('DIAGNOSTICO','REPARACION') → **reconstruye la subclase** |
| `precio_fijo` / `tarifa_hora` | NULL según el tipo, CHECK > 0 |
| `cliente_*`, `fecha_recepcion` | datos de recepción |

**¿Por qué una tabla?** Cada tipo agrega solo una columna → sin JOIN, CRUD simple. Los NULL se controlan con `CHECK`.

Ver MER: [`docs/MER.png`](docs/MER.png)

---

## 6. DAO y JDBC

- `ConexionBD`: declara el driver (`Class.forName`), **centraliza** la URL, crea y migra la tabla.
- `PreparedStatement` con `?` → **evita inyección SQL**.
- **try-with-resources** → cierra Connection, Statement y ResultSet siempre.
- **Filas afectadas verificadas:** si `executeUpdate()` ≠ 1 → `PersistenciaException`.
- `mapear()`: lee la columna `tipo` y con un `switch` crea `Diagnostico` o `Reparacion`.

---

## 7. Repository: reglas de negocio

- Recibe el DAO **por el constructor** → depende de la interfaz, no de SQLite.
- `guardar()`: valida → revisa código único → inserta (id = 0) o actualiza.
- Validaciones: código y nombre obligatorios, montos positivos, **fecha requerida y no futura**, correo y teléfono con expresiones regulares.

---

## 8. Vista JavaFX

- **Un solo FXML**: buscador arriba, tabla a la izquierda, formulario a la derecha.
- `TableView` con `ObservableList → FilteredList → SortedList`.
- **Filtra al escribir** (listener en el buscador).
- Al elegir el tipo se muestran **solo sus campos**.
- Seleccionar una fila **carga sus datos**.
- **Guardar** valida · **Cancelar** limpia · **Eliminar** confirma **en la misma vista**.
- Extras: asistente "Bielo" con consejos, datos de ejemplo, franja de marcas.

---

## 9. Pruebas y Git

- **4 pruebas JUnit** contra una base SQLite temporal (`@TempDir`): CRUD, búsqueda sobrecargada, validaciones, recepción. Resultado: **4/4 OK**.
- `module-info.java`: `requires javafx.controls, javafx.fxml, java.sql, sqlite` + `opens controller to javafx.fxml`.
- **19 commits** descriptivos en `main`, construidos por capas.

---

## 10. Cierre

**Cumple la pauta:** POO (abstracta, interfaz, polimorfismo, sobrecarga, excepciones) · JavaFX + MVC · SQLite + DAO + Repository · Git.

**Mejoras futuras:** tabla de clientes separada (1 cliente → N bicicletas), estados de la reparación, total estimado, exportar a PDF.

**¡Gracias! ¿Preguntas?**
