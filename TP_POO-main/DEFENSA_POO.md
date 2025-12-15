# 📚 GUÍA DE DEFENSA - PILARES FUNDAMENTALES DE POO

## Preparación para la Defensa del Proyecto

---

## 🎯 LOS 4 PILARES FUNDAMENTALES DE POO

---

## 1️⃣ ENCAPSULAMIENTO (Encapsulation)

### **Definición:**
Ocultar los detalles internos de implementación de una clase y exponer solo lo necesario mediante métodos públicos (getters/setters). Protege los datos y controla el acceso a ellos.

### **Ejemplos en el Proyecto:**

#### ✅ **Ejemplo 1: Clase Cliente**
```3:73:proyectFinal/src/main/java/com/mycompany/proyectfinal/modelo/Cliente.java
public class Cliente {
    // Atributos PRIVADOS - encapsulados
    private int id;
    private String nombre;
    private String apellido;
    private int dni;
    private String direccion;
    private long telefono;
    
    // Acceso controlado mediante GETTERS y SETTERS públicos
    public int getId(){
        return id;
    }
    
    public void setId(int id){
        this.id = id;
    }
    
    public String getNombre(){
        return nombre;
    }
    
    public void setNombre(String nombre){
        this.nombre = nombre; 
    }
    // ... más getters y setters
}
```

**¿Por qué es encapsulamiento?**
- Los atributos son `private`, no se pueden acceder directamente desde fuera
- Solo se accede mediante métodos públicos (`getNombre()`, `setNombre()`)
- Protege la integridad de los datos

#### ✅ **Ejemplo 2: Clase Medicamento**
```6:56:proyectFinal/src/main/java/com/mycompany/proyectfinal/modelo/Medicamento.java
public class Medicamento {
    // Atributos privados
    private int id;
    private String nombre;
    private BigDecimal precio;  // Protegido - no se puede modificar directamente
    private int stock;
    
    // Métodos públicos para acceso controlado
    public BigDecimal getPrecio(){
        return precio;
    }
    
    public void setPrecio(BigDecimal precio){
        this.precio = precio;
    }
}
```

#### ✅ **Ejemplo 3: Clase Venta - Encapsulamiento Avanzado**
```16:180:proyectFinal/src/main/java/com/mycompany/proyectfinal/modelo/Venta.java
public class Venta {
    // Atributos privados
    private int id;
    private Timestamp fecha;
    private int clienteId;
    private BigDecimal subtotalBruto; 
    private BigDecimal impuestoTotal;
    private BigDecimal descuentoTotal; 
    private BigDecimal totalFinal; 
    private List<DetalleVenta> detalles = new ArrayList<>();
    
    // Método público que encapsula la lógica de agregar detalles
    public void agregarDetalle(DetalleVenta detalles){
        if(detalles != null){
            this.detalles.add(detalles);
            recalcularTotales();  // Lógica interna oculta
        }
    }
    
    // Método privado - solo se usa internamente
    private void recalcularTotales(){
        // Lógica de cálculo encapsulada
    }
}
```

**Puntos clave para mencionar:**
- ✅ Todos los atributos son `private`
- ✅ Acceso controlado mediante métodos públicos
- ✅ Lógica interna oculta (como `recalcularTotales()`)
- ✅ Validaciones dentro de los setters

---

## 2️⃣ HERENCIA (Inheritance)

### **Definición:**
Mecanismo que permite crear nuevas clases basadas en clases existentes, heredando sus atributos y métodos. En Java se implementa con `extends` (clases) o `implements` (interfaces).

### **Ejemplos en el Proyecto:**

#### ✅ **Ejemplo 1: Implementación de Interfaces (Herencia de Contrato)**

**Interfaz ICliente:**
```9:15:proyectFinal/src/main/java/com/mycompany/proyectfinal/modelo/interfaces/ICliente.java
public interface ICliente {
    public boolean insert(Cliente c) throws ErrorAccesoDatosExceptions;
    public boolean update(Cliente c) throws ErrorAccesoDatosExceptions;
    public boolean delete(int id) throws ErrorAccesoDatosExceptions;
    public Cliente buscarPorId(int id) throws ErrorAccesoDatosExceptions;
    public List<Cliente> listaDeClientes() throws ErrorAccesoDatosExceptions;
}
```

**Clase ClienteDAO implementa ICliente:**
```16:121:proyectFinal/src/main/java/com/mycompany/proyectfinal/modelo/dao/ClienteDAO.java
public class ClienteDAO implements ICliente{
    
    @Override
    public boolean insert(Cliente c) throws ErrorAccesoDatosExceptions {
        // Implementación específica
    }

    @Override
    public boolean update(Cliente c) throws ErrorAccesoDatosExceptions {
        // Implementación específica
    }
    
    @Override
    public boolean delete(int id) throws ErrorAccesoDatosExceptions{
        // Implementación específica
    }
    
    @Override
    public Cliente buscarPorId(int id) throws ErrorAccesoDatosExceptions{
        // Implementación específica
    }
    
    @Override
    public List<Cliente> listaDeClientes() throws ErrorAccesoDatosExceptions{
        // Implementación específica
    }
}
```

**¿Por qué es herencia?**
- `ClienteDAO` **hereda el contrato** de `ICliente`
- Debe implementar TODOS los métodos definidos en la interfaz
- Garantiza que todas las clases DAO tengan la misma estructura

#### ✅ **Ejemplo 2: Patrón Similar en Otras Entidades**

**IVenta → VentaDAO:**
```9:13:proyectFinal/src/main/java/com/mycompany/proyectfinal/modelo/interfaces/IVenta.java
public interface IVenta {
    public int insert(Venta v) throws ErrorAccesoDatosExceptions;
    public Venta buscarVentaPorId(int id) throws ErrorAccesoDatosExceptions;
    public List<Venta> listaDeVentas() throws ErrorAccesoDatosExceptions;
}
```

```20:141:proyectFinal/src/main/java/com/mycompany/proyectfinal/modelo/dao/VentaDAO.java
public class VentaDAO implements IVenta{
    
    @Override
    public int insert(Venta v) throws ErrorAccesoDatosExceptions {
        // Implementación
    }
    
    @Override
    public Venta buscarVentaPorId(int id) throws ErrorAccesoDatosExceptions{
        // Implementación
    }
    
    @Override
    public List<Venta> listaDeVentas()throws ErrorAccesoDatosExceptions{
        // Implementación
    }
}
```

**Puntos clave para mencionar:**
- ✅ Todas las clases DAO implementan interfaces
- ✅ Garantiza consistencia en el acceso a datos
- ✅ Facilita el mantenimiento y extensibilidad
- ✅ Permite cambiar implementaciones sin afectar el resto del código

---

## 3️⃣ POLIMORFISMO (Polymorphism)

### **Definición:**
Capacidad de objetos de diferentes clases de responder al mismo mensaje de manera diferente. "Una interfaz, múltiples implementaciones".

### **Ejemplos en el Proyecto:**

#### ✅ **Ejemplo 1: Polimorfismo con Interfaces**

**Múltiples implementaciones de la misma interfaz:**

```java
// Todas estas clases implementan el mismo patrón de interfaz
ICliente clienteDAO = new ClienteDAO();
IMedicamento medicamentoDAO = new MedicamentoDAO();
IVenta ventaDAO = new VentaDAO();
IDetalleVenta detalleDAO = new DetalleVentaDAO();
```

**Aunque son clases diferentes, todas:**
- Tienen métodos `insert()`, `update()`, `delete()`, `buscarPorId()`
- Se pueden tratar de manera uniforme
- Cada una implementa estos métodos de forma específica

#### ✅ **Ejemplo 2: Polimorfismo en el Controlador**

En `ControladorVenta`, se pueden usar diferentes DAOs de manera polimórfica:

```java
// El controlador puede trabajar con cualquier DAO que implemente la interfaz
private ClienteDAO clienteDAO;      // Implementa ICliente
private MedicamentoDAO medicamentoDAO; // Implementa IMedicamento
private VentaDAO ventaDAO;            // Implementa IVenta
```

Todos responden a métodos similares (`insert()`, `buscarPorId()`, etc.) pero con comportamientos específicos.

#### ✅ **Ejemplo 3: Polimorfismo en Métodos de Cálculo**

En `ServiceVenta`, el método puede trabajar con diferentes tipos de detalles:

```41:57:proyectFinal/src/main/java/com/mycompany/proyectfinal/modelo/servicio/ServiceVenta.java
public DetalleVenta calcularDetalleConImpuesto(DetalleVenta dv, BigDecimal porcImp){
    if(dv == null){
        throw new IllegalArgumentException("¡ATENCION! El detalle de venta no puede ser nulo.");
    }
    
    dv.calcularSubtotal();  // Método polimórfico - cada detalle calcula su subtotal
    BigDecimal st = dv.getSubtotal();
    
    BigDecimal imp = st.multiply(porcImp)
            .setScale(ESCALA_MONETARIA, MODO_REDONDEO);
    
    dv.setImpuesto(imp);
    
    dv.calcularPrecioFinal();  // Método polimórfico
    
    return dv;
}
```

**Puntos clave para mencionar:**
- ✅ Múltiples clases implementan la misma interfaz
- ✅ Se pueden tratar de manera uniforme
- ✅ Cada implementación tiene su comportamiento específico
- ✅ Facilita la extensibilidad (agregar nuevos DAOs sin cambiar el código existente)

---

## 4️⃣ ABSTRACCIÓN (Abstraction)

### **Definición:**
Ocultar la complejidad y mostrar solo los aspectos esenciales. Definir qué debe hacer una clase sin especificar cómo lo hace.

### **Ejemplos en el Proyecto:**

#### ✅ **Ejemplo 1: Interfaces como Abstracciones**

**ICliente define QUÉ debe hacer, no CÓMO:**
```9:15:proyectFinal/src/main/java/com/mycompany/proyectfinal/modelo/interfaces/ICliente.java
public interface ICliente {
    public boolean insert(Cliente c) throws ErrorAccesoDatosExceptions;
    public boolean update(Cliente c) throws ErrorAccesoDatosExceptions;
    public boolean delete(int id) throws ErrorAccesoDatosExceptions;
    public Cliente buscarPorId(int id) throws ErrorAccesoDatosExceptions;
    public List<Cliente> listaDeClientes() throws ErrorAccesoDatosExceptions;
}
```

**Características:**
- ✅ Define el **contrato** (qué métodos debe tener)
- ✅ No define la **implementación** (cómo se hace)
- ✅ Abstrae la complejidad del acceso a datos
- ✅ Las clases que la implementan deben proporcionar la implementación concreta

#### ✅ **Ejemplo 2: Abstracción en la Capa de Servicio**

`ServiceVenta` abstrae la lógica de negocio:

```20:283:proyectFinal/src/main/java/com/mycompany/proyectfinal/modelo/servicio/ServiceVenta.java
public class ServiceVenta {
    
    private static final BigDecimal IVA_DEFAULT = new BigDecimal("0.21");
    private static final BigDecimal MONTO_MINIMO_DESCUENTO = new BigDecimal("10000");
    private static final BigDecimal DESCUENTO_DEFAULT = new BigDecimal("0.10");
    
    // Método que abstrae el cálculo de impuestos
    public DetalleVenta calcularDetalleConImpuesto(DetalleVenta dv, BigDecimal porcImp){
        // Lógica compleja oculta
    }
    
    // Método que abstrae la validación
    public boolean validarDetalles(DetalleVenta detalle, Medicamento medicamento){
        // Validaciones complejas ocultas
    }
}
```

**¿Por qué es abstracción?**
- ✅ Oculta la complejidad de los cálculos
- ✅ Expone métodos simples (`calcularDetalleConImpuesto()`)
- ✅ El controlador no necesita saber cómo se calcula el IVA
- ✅ Si cambia la lógica, solo se modifica el servicio

#### ✅ **Ejemplo 3: Abstracción en el Modelo de Datos**

La clase `Venta` abstrae el concepto de una venta:

```16:51:proyectFinal/src/main/java/com/mycompany/proyectfinal/modelo/Venta.java
public class Venta {
    private int id;
    private Timestamp fecha;
    private int clienteId;
    private BigDecimal subtotalBruto; 
    private BigDecimal impuestoTotal;
    private BigDecimal descuentoTotal; 
    private BigDecimal totalFinal; 
    private List<DetalleVenta> detalles = new ArrayList<>();
    
    // Método que abstrae la complejidad de agregar detalles
    public void agregarDetalle(DetalleVenta detalles){
        if(detalles != null){
            this.detalles.add(detalles);
            recalcularTotales();  // La complejidad está oculta
        }
    }
}
```

**Puntos clave para mencionar:**
- ✅ Las interfaces definen contratos sin implementación
- ✅ La capa de servicio abstrae la lógica de negocio
- ✅ Las entidades abstraen conceptos del dominio
- ✅ Se oculta la complejidad, se expone simplicidad

---

## 🎯 RESUMEN PARA LA DEFENSA

### **Estructura de Respuesta Sugerida:**

1. **ENCAPSULAMIENTO:**
   - "Implementamos encapsulamiento usando atributos `private` en todas nuestras entidades (Cliente, Medicamento, Venta, DetalleVenta)"
   - "El acceso se controla mediante getters y setters públicos"
   - "Ejemplo: En la clase `Venta`, los totales se recalculan automáticamente cuando se agregan detalles, pero esta lógica está encapsulada en métodos privados"

2. **HERENCIA:**
   - "Utilizamos herencia mediante interfaces. Todas nuestras clases DAO (ClienteDAO, VentaDAO, MedicamentoDAO) implementan interfaces (ICliente, IVenta, IMedicamento)"
   - "Esto garantiza que todas tengan la misma estructura y métodos"
   - "Ejemplo: `ClienteDAO implements ICliente` - hereda el contrato de la interfaz"

3. **POLIMORFISMO:**
   - "Aplicamos polimorfismo porque múltiples clases implementan las mismas interfaces pero con comportamientos específicos"
   - "Todas las clases DAO tienen métodos `insert()`, `update()`, `delete()`, pero cada una los implementa de forma diferente según la entidad"
   - "Esto permite tratar diferentes tipos de DAOs de manera uniforme"

4. **ABSTRACCIÓN:**
   - "Usamos abstracción en dos niveles: interfaces que definen contratos sin implementación, y la capa de servicio que abstrae la lógica de negocio"
   - "Ejemplo: La interfaz `ICliente` define QUÉ debe hacer un DAO de clientes, pero no CÓMO lo hace"
   - "El `ServiceVenta` abstrae cálculos complejos como impuestos y descuentos, exponiendo métodos simples"

---

## 💡 PREGUNTAS FRECUENTES Y RESPUESTAS

### **P: ¿Por qué usaron interfaces en lugar de clases abstractas?**
**R:** "Elegimos interfaces porque Java permite múltiple herencia de interfaces, y porque definen contratos que deben cumplirse sin proporcionar implementación. Esto nos da más flexibilidad y cumple con el principio de segregación de interfaces."

### **P: ¿Dónde más aplicaron encapsulamiento?**
**R:** "Además de las entidades, también en la clase `ServiceVenta` donde las constantes como `IVA_DEFAULT` y `MONTO_MINIMO_DESCUENTO` son privadas y solo se acceden mediante getters. También en `Conexion` donde los datos de conexión son privados."

### **P: ¿Cómo demuestran polimorfismo en tiempo de ejecución?**
**R:** "Aunque no usamos herencia de clases, el polimorfismo se demuestra porque podemos tener referencias de tipo interfaz que apuntan a diferentes implementaciones. Por ejemplo, `ICliente dao = new ClienteDAO()` permite cambiar la implementación sin afectar el código que usa la interfaz."

### **P: ¿Qué beneficios obtuvieron con estos pilares?**
**R:** 
- **Encapsulamiento:** Protección de datos y control de acceso
- **Herencia:** Consistencia y reutilización de código
- **Polimorfismo:** Flexibilidad y extensibilidad
- **Abstracción:** Reducción de complejidad y mantenibilidad

---

## 📝 NOTAS ADICIONALES

- ✅ Todos los pilares están aplicados de forma práctica y funcional
- ✅ El código sigue buenas prácticas de POO
- ✅ La arquitectura MVC facilita la aplicación de estos conceptos
- ✅ El proyecto es extensible gracias a estos pilares

---

**¡Éxito en tu defensa! 🎓**

