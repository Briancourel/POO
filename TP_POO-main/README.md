# TP_POO
Tema: Desarrollar un programa que permita gestionar datos básico de una farmacia

# 🏥 Sistema de Gestión de Ventas de Farmacia

Sistema de gestión desarrollado en Java con Swing para administrar ventas, inventario de medicamentos y clientes de una farmacia. Implementa el patrón MVC (Modelo-Vista-Controlador) y una capa de servicios para la lógica de negocio.

---
## ✨ Características

### Gestión de Ventas
- ✅ Registro de ventas con múltiples productos
- ✅ Cálculo automático de subtotales, impuestos (21% IVA) y descuentos
- ✅ Aplicación de descuento automático del 10% en compras superiores a $10,000
- ✅ Actualización automática de stock de medicamentos
- ✅ Validación de stock disponible antes de confirmar venta
- ✅ Registro de fecha y hora de cada transacción

### Gestión de Medicamentos
- ✅ Búsqueda rápida de medicamentos
- ✅ Visualización de precio y stock disponible
- ✅ Actualización automática de inventario post-venta

### Gestión de Clientes
- ✅ Selección de clientes registrados
- ✅ Asociación de ventas con clientes

### Reportes e Informes
- ✅ Historial completo de ventas realizadas
- ✅ Filtrado de ventas por fecha
- ✅ Visualización detallada de cada transacción
- ✅ Estadísticas de ventas (cantidad total y monto acumulado)
- ✅ Visualización de impuestos y descuentos aplicados

---

## 🛠️ Tecnologías Utilizadas

| Tecnología | Versión | Propósito |
|------------|---------|-----------|
| Java | JDK 21 | Lenguaje de programación principal |
| Swing | Built-in | Interfaz gráfica de usuario |
| MySQL | 8.0+ | Sistema de gestión de base de datos |
| MySQL Connector/J | 8.0.33 | Driver JDBC para conexión a MySQL |
| Maven | 3.x | Gestión de dependencias y construcción |
| NetBeans | 25 | IDE de desarrollo |

---

## 📋 Requisitos Previos

Antes de instalar el proyecto, asegúrate de tener instalado:

- **Java Development Kit (JDK) 21** o superior
  - Verificar: `java -version`
  - Descargar: [Oracle JDK](https://www.oracle.com/java/technologies/downloads/)

- **MySQL Server 8.0** o superior
  - Verificar: `mysql --version`
  - Descargar: [MySQL Community Server](https://dev.mysql.com/downloads/mysql/)

- **Apache Maven 3.x**
  - Verificar: `mvn -version`
  - Descargar: [Maven](https://maven.apache.org/download.cgi)

- **NetBeans IDE 25** (opcional pero recomendado)
  - Descargar: [NetBeans](https://netbeans.apache.org/download/)

---

## 💿 Instalación

### 1️⃣ Clonar el Repositorio
```bash
git clone https://github.com/marcosz-96/TP_POO.git
cd TP_POO/proyectFinal
```

### 2️⃣ Configurar MySQL

Asegúrate de que MySQL esté ejecutándose:
```bash
# En Windows (CMD como Administrador)
net start MySQL80

# En Linux/Mac
sudo systemctl start mysql
```

### 3️⃣ Crear la Base de Datos

Ejecuta el script SQL proporcionado en `database/schema.sql`:
```bash
mysql -u root -p < database/schema.sql
```

O manualmente desde MySQL Workbench o phpMyAdmin.

### 4️⃣ Configurar la Conexión

Edita el archivo de configuración de conexión en:
```
src/main/java/com/mycompany/proyectfinal/modelo/conexionDB/Conexion.java
```

Ajusta los siguientes parámetros según tu configuración:
```java
private static final String URL = "jdbc:mysql://localhost:3306/farmacia";
private static final String USER = "tu_usuario";
private static final String PASSWORD = "tu_contraseña";
```

### 5️⃣ Compilar el Proyecto
```bash
mvn clean install
```

### 6️⃣ Ejecutar la Aplicación

**Opción A: Desde NetBeans**
1. Abrir el proyecto en NetBeans
2. Clic derecho en el proyecto → Run

**Opción B: Desde Maven**
```bash
mvn exec:java -Dexec.mainClass="com.mycompany.proyectfinal.main.Main"
```

**Opción C: Ejecutar JAR**
```bash
java -jar target/proyectFinal-1.0-SNAPSHOT.jar
```

---

## 🗄️ Configuración de la Base de Datos

### Script SQL Completo
```sql
-- Crear base de datos
CREATE DATABASE IF NOT EXISTS farmacia;
USE farmacia;

-- Tabla de Clientes
CREATE TABLE cliente (
    id INT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    dni VARCHAR(20) UNIQUE NOT NULL,
    telefono VARCHAR(20),
    direccion VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabla de Medicamentos
CREATE TABLE medicamento (
    id INT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    descripcion VARCHAR(255),
    precio DECIMAL(12,2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabla de Ventas
CREATE TABLE venta (
    id INT PRIMARY KEY AUTO_INCREMENT,
    fecha DATETIME NOT NULL,
    cliente_id INT NOT NULL,
    subtotal DECIMAL(15,2),
    impuesto_total DECIMAL(15,2),
    descuento_total DECIMAL(15,2),
    total DECIMAL(15,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ventas_cliente 
        FOREIGN KEY (cliente_id) 
        REFERENCES cliente(id) 
        ON UPDATE CASCADE 
        ON DELETE RESTRICT
);

-- Tabla de Detalles de Venta
CREATE TABLE detalle_venta (
    id INT PRIMARY KEY AUTO_INCREMENT,
    venta_id INT NOT NULL,
    medicamento_id INT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(12,2),
    subtotal DECIMAL(12,2),
    impuesto DECIMAL(12,2),
    descuento DECIMAL(12,2),
    precio_final DECIMAL(12,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_detalle_venta 
        FOREIGN KEY (venta_id) 
        REFERENCES venta(id) 
        ON UPDATE CASCADE 
        ON DELETE CASCADE,
    CONSTRAINT fk_detalle_medicamento 
        FOREIGN KEY (medicamento_id) 
        REFERENCES medicamento(id) 
        ON UPDATE CASCADE 
        ON DELETE RESTRICT
);

-- Índices para mejorar rendimiento
CREATE INDEX idx_venta_fecha ON venta(fecha);
CREATE INDEX idx_venta_cliente ON venta(cliente_id);
CREATE INDEX idx_detalle_venta ON detalle_venta(venta_id);
CREATE INDEX idx_detalle_medicamento ON detalle_venta(medicamento_id);
```

### Datos de Prueba
```sql
-- Insertar clientes de ejemplo
INSERT INTO cliente (nombre, apellido, dni, telefono, direccion) VALUES
('Juan', 'Pérez', '12345678', '2234567890', 'Calle Falsa 123'),
('María', 'González', '87654321', '2234567891', 'Av. Siempre Viva 742'),
('Carlos', 'Rodríguez', '11223344', '2234567892', 'Calle 50 N° 456');

-- Insertar medicamentos de ejemplo
INSERT INTO medicamento (nombre, descripcion, precio, stock) VALUES
('Paracetamol 500mg', 'Analgésico y antipirético', 150.50, 100),
('Ibuprofeno 400mg', 'Antiinflamatorio no esteroideo', 200.00, 80),
('Amoxicilina 500mg', 'Antibiótico de amplio espectro', 450.00, 50),
('Omeprazol 20mg', 'Inhibidor de la bomba de protones', 300.00, 60);
```

---

## 📁 Estructura del Proyecto
```
proyectFinal/
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── mycompany/
│                   └── proyectfinal/
│                       ├── main/
│                       │   └── Main.java                 # Clase principal
│                       ├── modelo/
│                       │   ├── Venta.java               # Entidad Venta
│                       │   ├── DetalleVenta.java        # Entidad DetalleVenta
│                       │   ├── Cliente.java             # Entidad Cliente
│                       │   ├── Medicamento.java         # Entidad Medicamento
│                       │   ├── dao/
│                       │   │   ├── VentaDAO.java        # DAO de Ventas
│                       │   │   ├── DetalleVentaDAO.java # DAO de Detalles
│                       │   │   ├── ClienteDAO.java      # DAO de Clientes
│                       │   │   └── MedicamentoDAO.java  # DAO de Medicamentos
│                       │   ├── conexionDB/
│                       │   │   └── Conexion.java        # Gestor de conexiones
│                       │   ├── excepciones/
│                       │   │   └── ErrorAccesoDatosExceptions.java
│                       │   └── interfaces/
│                       │       ├── IVenta.java
│                       │       └── IDetalleVenta.java
|                       |       └── ICliente.java
|                       |       └── IMedicamento.java
│                       ├── servicio/
│                       │   └── VentaService.java        # Lógica de negocio
│                       ├── controlador/
│                       │   ├── ControladorMenu.java     # Controlador del menú
│                       │   ├── ControladorVenta.java    # Controlador de ventas
│                       │   └── ControladorReporte.java  # Controlador de reportes
|                       |   └── ControlaCliente.java     # Controlador de clientes
|                       |   └── ControladorMedicamento.java # Controlador de medicamentos
│                       └── vista/
│                           ├── FrmMenu.java             # Vista del menú
│                           ├── FrmVentas.java           # Vista de ventas
│                           └── FrmReportes.java         # Vista de reportes
|                           └── FrmCliente.java
|                           └── FrmInventario.java
├── pom.xml                                              # Configuración Maven
└── README.md                                            # Este archivo
```

---

## 🚀 Uso del Sistema

### 1️⃣ Menú Principal

Al iniciar la aplicación, se presenta un menú con las siguientes opciones:

- **Gestión de Ventas**: Acceder al módulo de registro de ventas
- **Informes y Reportes**: Ver historial de ventas
- **Gestion de Clientes e Inventario**: CRUD clientes e inventario
- **Salir**: Cerrar la aplicación

### 2️⃣ Registrar una Venta

1. Seleccionar **Gestión de Ventas** desde el menú
2. Seleccionar un **cliente** del desplegable
3. Seleccionar un **medicamento** (el precio se carga automáticamente)
4. Ingresar la **cantidad** deseada
5. Hacer clic en **Agregar Detalle**
6. Repetir pasos 3-5 para agregar más productos
7. Verificar el **subtotal**, **impuesto** y **total**
8. Hacer clic en **Confirmar Venta**
9. El sistema mostrará un resumen y solicitará confirmación
10. Una vez confirmado, se genera el ID de venta y se actualiza el stock

#### Reglas de Negocio:
- **IVA**: Se aplica automáticamente el 21% sobre el subtotal
- **Descuento**: Si el subtotal ≥ $10,000 → se aplica 10% de descuento
- **Stock**: Se valida disponibilidad antes de confirmar
- **Cálculo**: Total = (Subtotal + IVA) - Descuento

### 3️⃣ Consultar Reportes

1. Seleccionar **Informes y Reportes** desde el menú
2. Ver todas las ventas en la tabla principal
3. **Filtrar por fecha**:
   - Seleccionar una fecha del desplegable
   - Hacer clic en **Buscar Ventas**
4. Para ver todas las ventas nuevamente:
   - Seleccionar **Todas las fechas**
   - Hacer clic en **Buscar Ventas**

#### Información Mostrada:
- ID de venta
- Fecha y hora
- Cliente (Apellido, Nombre)
- Medicamento
- Precio unitario
- Cantidad
- Subtotal
- Impuesto aplicado
- Descuento aplicado
- Total final

#### Estadísticas:
- **Cantidad de Ventas Realizadas**: Total de transacciones
- **Total Generado en Ventas**: Suma de todos los totales

---

## 🏗️ Arquitectura

### Patrón MVC (Modelo-Vista-Controlador)
```
┌─────────────┐         ┌──────────────┐         ┌─────────────┐
│             │         │              │         │             │
│    VISTA    │ ◄─────► │ CONTROLADOR  │ ◄─────► │   MODELO    │
│   (Swing)   │         │              │         │  (Entities) │
│             │         │              │         │             │
└─────────────┘         └──────────────┘         └─────────────┘
                               │                        │
                               │                        │
                               ▼                        ▼
                        ┌──────────────┐         ┌─────────────┐
                        │   SERVICIO   │         │     DAO     │
                        │   (Business  │         │(Data Access)│
                        │    Logic)    │         │             │
                        └──────────────┘         └─────────────┘
                                                        │
                                                        ▼
                                                 ┌─────────────┐
                                                 │   MySQL     │
                                                 │  Database   │
                                                 └─────────────┘
```

### Capas del Sistema

#### 1. **Capa de Presentación (Vista)**
- Interfaces gráficas Swing (JFrame)
- Componentes visuales (tablas, botones, campos de texto)
- **Responsabilidad**: Mostrar datos y capturar eventos del usuario

#### 2. **Capa de Control (Controlador)**
- Coordinación entre Vista y Modelo
- Manejo de eventos de usuario
- Validaciones de entrada
- **Responsabilidad**: Orquestar el flujo de la aplicación

#### 3. **Capa de Servicio (Service)**
- Lógica de negocio compleja
- Cálculos de impuestos, descuentos
- Validaciones de reglas de negocio
- **Responsabilidad**: Implementar las reglas del dominio

#### 4. **Capa de Acceso a Datos (DAO)**
- Operaciones CRUD en la base de datos
- Gestión de conexiones
- Mapeo de ResultSet a objetos
- **Responsabilidad**: Persistencia de datos

#### 5. **Capa de Modelo (Entities)**
- Clases POJO (Plain Old Java Objects)
- Representación de entidades del dominio
- **Responsabilidad**: Encapsular datos del negocio

---

## 🔧 Características Técnicas

### Gestión de Conexiones
- **Patrón Singleton** para la clase `Conexion`
- **Try-with-resources** para cierre automático de recursos
- **Manejo de excepciones personalizadas** (`ErrorAccesoDatosExceptions`)

### Precisión Monetaria
- Uso de **BigDecimal** para todos los cálculos monetarios
- Evita errores de redondeo de punto flotante
- Escala de 2 decimales con redondeo `HALF_UP`

### Validaciones
- **Stock disponible** antes de confirmar venta
- **Cantidad positiva** en todos los detalles
- **Cliente seleccionado** obligatorio
- **Al menos un producto** en la venta

### Integridad Referencial
- **Foreign Keys** configuradas correctamente
- **ON UPDATE CASCADE**: Actualización en cascada
- **ON DELETE RESTRICT**: Prevención de eliminación con referencias

### Cálculos Automáticos
```java
// Fórmula de cálculo de totales
Subtotal = Precio Unitario × Cantidad
Impuesto = Subtotal × 21%
Descuento = Subtotal × 10% (si Subtotal ≥ $10,000)
Total = Subtotal + Impuesto - Descuento
```

### Actualización de Stock
```java
Nuevo Stock = Stock Actual - Cantidad Vendida
```

---

## 📸 Capturas de Pantalla

### Menú Principal
```
┌─────────────────────────────────┐
│      SISTEMA DE FARMACIA        │
├─────────────────────────────────┤
│                                 │
│  [ Gestión de Ventas ]          │
|                                 |
│  [ Gestión de Clientes ]        │
|                                 |
│  [ Gestión de Inventario ]      │
│                                 │
│  [ Informes y Reportes ]        │
│                                 │
│  [ Salir ]                      │
│                                 │
└─────────────────────────────────┘
```

### Módulo de Ventas
```
┌────────────────────────────────────────────┐
│  Gestión de Ventas                         │
├────────────────────────────────────────────┤
│  Fecha: 03/11/2025 14:30:45                │
│  Cliente: [▼ González, María           ]   │
│  Medicamento: [▼ Ibuprofeno 400mg      ]   │
│  Precio: $200.00  Cantidad: [___]          │
│                    [ Agregar Detalle ]     │
├────────────────────────────────────────────┤
│  Detalle de Venta:                         │
│  ┌─────────────────────────────────────┐   │
│  │ Medicamento  │ Cant │ Precio │ Subt │   │
│  ├─────────────────────────────────────┤   │
│  │ Paracetamol  │  2   │ 150.50│ 301   │   │
│  │ Ibuprofeno   │  3   │ 200.00│ 600   │   │
│  └─────────────────────────────────────┘   │
│                                            │
│  Subtotal: $901.00                         │
│  IVA (21%): $189.21                        │
│  Descuento: $0.00                          │
│  TOTAL: $1,090.21                          │
│                                            │
│  [ Confirmar Venta ]  [ Cancelar ]         │
└────────────────────────────────────────────┘
```

### Módulo de Reportes
```
┌──────────────────────────────────────────────────────────────┐
│  Gestión de Informes                                         │
├──────────────────────────────────────────────────────────────┤
│  Buscar por Fecha: [▼ 03/11/2025 (2 ventas) ] [ Buscar ]     │
├──────────────────────────────────────────────────────────────┤
│  Historial de Ventas:                                        │
│  ┌────────────────────────────────────────────────────────┐  │
│  │ID│Fecha      │Cliente  │Medicamento│Cant│Precio│Total│ │  |
│  ├────────────────────────────────────────────────────────┤  │
│  │6 │03/11 14:30│González │Ibuprofeno │ 3  │200.00│600  │ │  |
│  │5 │03/11 10:15│Pérez    │Paracetamol│ 5  │150.50│752 │  │  |
│  └────────────────────────────────────────────────────────┘  │
│                                                              │
│  Cantidad de Ventas: 2    Total Generado: $1,352.00          │
│                                                              │
│  [ Menú Principal ]                                          │
└──────────────────────────────────────────────────────────────┘
```

---

## 🐛 Solución de Problemas

### Error: "Cannot connect to database"
```
Solución:
1. Verificar que MySQL esté ejecutándose
2. Revisar usuario y contraseña en Conexion.java
3. Confirmar que la base de datos 'farmacia' existe
4. Verificar el puerto (por defecto 3306)
```

### Error: "Foreign key constraint fails"
```
Solución:
1. Verificar que existan registros en tabla 'cliente'
2. Ejecutar el script de creación de foreign keys proporcionado
3. Asegurarse de que las columnas tengan el mismo tipo de dato
```

### Error: "Out of range value for column"
```
Solución:
Ejecutar:
ALTER TABLE venta 
MODIFY COLUMN subtotal DECIMAL(15,2),
MODIFY COLUMN impuesto_total DECIMAL(15,2),
MODIFY COLUMN descuento_total DECIMAL(15,2),
MODIFY COLUMN total DECIMAL(15,2);
```

### La tabla de reportes no muestra datos
```
Solución:
1. Verificar que existan ventas en la base de datos
2. Confirmar que las ventas tienen detalles asociados
3. Revisar que la columna 'venta_id' en detalle_venta no sea 0
```

---

## 📚 Dependencias del Proyecto
```xml
<dependencies>
    <!-- MySQL Connector -->
    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
        <version>8.0.33</version>
    </dependency>
</dependencies>
```

---

## 🔐 Seguridad

### Recomendaciones Implementadas:
- ✅ Uso de PreparedStatement para prevenir SQL Injection
- ✅ Validación de datos de entrada
- ✅ Manejo de excepciones personalizado
- ✅ Cierre automático de recursos (try-with-resources)

### Recomendaciones Futuras:
- 🔜 Encriptación de contraseñas de usuarios
- 🔜 Sistema de autenticación y autorización
- 🔜 Logs de auditoría de operaciones
- 🔜 Backup automático de base de datos

---

## 🚧 Mejoras Futuras

### Funcionalidades Planificadas:
- [ ] Exportación de reportes a Excel/PDF
- [ ] Gráficos de ventas (JFreeChart)
- [ ] Sistema de usuarios con roles
- [ ] Gestión de proveedores
- [ ] Control de vencimiento de medicamentos
- [ ] Alertas de stock bajo
- [ ] Dashboard con estadísticas
- [ ] Impresión de tickets/facturas
- [ ] Sistema de devoluciones
- [ ] Búsqueda avanzada con múltiples filtros

### Optimizaciones Técnicas:
- [ ] Implementación de Pool de Conexiones (HikariCP)
- [ ] Transacciones para operaciones críticas
- [ ] Tests unitarios con JUnit
- [ ] Logging con Log4j
- [ ] Caché de datos frecuentes

---

## 👨‍💻 Autor

**Gomez Marco, Courel Brian, Lairana Rocio**

- GitHub: [@marcosz-96](https://github.com/marcosz-96)
- Proyecto: [TP_POO](https://github.com/marcosz-96/TP_POO)

---

## 📄 Licencia

Este proyecto fue desarrollado como Trabajo Práctico para la materia **Programación Orientada a Objetos**.

**Institución**: IDRA  
**Año**: 2025  
**Materia**: Programación Orientada a Objetos

---

## 🙏 Agradecimientos

- A los profesores de POO por la guía durante el desarrollo
- A la comunidad de Stack Overflow por la resolución de dudas técnicas
- A la documentación oficial de Java y MySQL

---

## 📞 Soporte

Si encuentras algún problema o tienes sugerencias:

1. **Revisa** la sección de [Solución de Problemas](#-solución-de-problemas)
2. **Consulta** la documentación del código (JavaDoc)
3. **Abre un issue** en el repositorio de GitHub
4. **Contacta** al autor mediante GitHub

---

## 📊 Estadísticas del Proyecto

- **Lenguaje Principal**: Java
- **Líneas de Código**: ~3,000+
- **Clases Principales**: 15+
- **Patrones de Diseño**: MVC, DAO, Singleton, Service Layer
- **Cobertura de JavaDoc**: 100%

---

## 🎓 Conceptos de POO Aplicados

Este proyecto demuestra la aplicación de los siguientes conceptos:

### Pilares de la POO:
- ✅ **Encapsulamiento**: Atributos privados con getters/setters
- ✅ **Herencia**: Implementación de interfaces
- ✅ **Polimorfismo**: Sobrescritura de métodos
- ✅ **Abstracción**: Interfaces y clases abstractas

### Patrones de Diseño:
- ✅ **MVC**: Separación de responsabilidades
- ✅ **DAO**: Acceso a datos desacoplado
- ✅ **Singleton**: Gestión única de conexiones
- ✅ **Service Layer**: Lógica de negocio centralizada

### Buenas Prácticas:
- ✅ Nomenclatura consistente
- ✅ Documentación completa (JavaDoc)
- ✅ Manejo de excepciones
- ✅ Try-with-resources
- ✅ Uso de BigDecimal para precisión monetaria
- ✅ Validaciones robustas
- ✅ Código limpio y mantenible

---

**¡Gracias por utilizar el Sistema de Gestión de Ventas de Farmacia!** 🏥💊

Para más información, visita el [repositorio del proyecto](https://github.com/marcosz-96/TP_POO).

---

*Última actualización: Noviembre 2025*
