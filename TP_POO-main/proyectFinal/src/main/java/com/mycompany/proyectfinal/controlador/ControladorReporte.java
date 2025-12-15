package com.mycompany.proyectfinal.controlador;

import com.mycompany.proyectfinal.modelo.Venta;
import com.mycompany.proyectfinal.modelo.DetalleVenta;
import com.mycompany.proyectfinal.modelo.Cliente;
import com.mycompany.proyectfinal.modelo.Medicamento;
import com.mycompany.proyectfinal.modelo.dao.ClienteDAO;
import com.mycompany.proyectfinal.modelo.dao.DetalleVentaDAO;
import com.mycompany.proyectfinal.modelo.dao.MedicamentoDAO;
import com.mycompany.proyectfinal.modelo.dao.VentaDAO;
import com.mycompany.proyectfinal.modelo.excepciones.ErrorAccesoDatosExceptions;
import com.mycompany.proyectfinal.vista.FrmReportes;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Controlador para la gestión de reportes e historial de ventas.
 * Muestra todas las ventas realizadas con sus detalles
 * permitiendo filtrar por fechas.
 * 
 * @author Gomez Marco, Courel Brian, Lairana Rocio
 */
public class ControladorReporte implements ActionListener {
    
    private FrmReportes vistaReporte;
    private VentaDAO ventaDAO;
    private DetalleVentaDAO detalleDAO;
    private ClienteDAO clienteDAO;
    private MedicamentoDAO medicamentoDAO;
    private DefaultTableModel modelo;
    private ControladorMenu ctMenu;
    
    private DateTimeFormatter formatoFechaHora = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Map<String, List<Venta>> ventasPorFecha = new LinkedHashMap<>();
    private List<Venta> todasLasVentas = new ArrayList<>();
    
    /**
     * Constructor del controlador de reportes.
     * 
     * @param vista Vista de reportes
     * @param ctMenu
     * @throws ErrorAccesoDatosExceptions
     */
    public ControladorReporte(FrmReportes vista, ControladorMenu ctMenu) throws ErrorAccesoDatosExceptions{
        this.vistaReporte = vista;
        this.ventaDAO = new VentaDAO();
        this.detalleDAO = new DetalleVentaDAO();
        this.clienteDAO = new ClienteDAO();
        this.medicamentoDAO = new MedicamentoDAO();
        this.ctMenu = ctMenu;
        
        inicializarVista();
        registrarEventos();
        cargarFechasDisponibles();
        cargarHistorialCompleto();
    }

    /**
     * Configuración inicial de la vistaReporte.
     */
    private void inicializarVista() {
      
        ajustarAnchoColumnas();
        
        // Configurar tabla como no editable
        vistaReporte.getTblHistorialVentas().setEnabled(true);
        vistaReporte.getTblHistorialVentas().setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
    }

    /**
     * Método que ajusta el anocho de la tabla.
     */
     private void ajustarAnchoColumnas() {
        vistaReporte.getTblHistorialVentas().getColumnModel().getColumn(0).setPreferredWidth(80);   // venta_id
        vistaReporte.getTblHistorialVentas().getColumnModel().getColumn(1).setPreferredWidth(150);  // fecha_hora
        vistaReporte.getTblHistorialVentas().getColumnModel().getColumn(2).setPreferredWidth(180);  // cliente
        vistaReporte.getTblHistorialVentas().getColumnModel().getColumn(3).setPreferredWidth(180);  // medicamento
        vistaReporte.getTblHistorialVentas().getColumnModel().getColumn(4).setPreferredWidth(120);  // precio_unitario
        vistaReporte.getTblHistorialVentas().getColumnModel().getColumn(5).setPreferredWidth(80);   // cantidad
        vistaReporte.getTblHistorialVentas().getColumnModel().getColumn(6).setPreferredWidth(100);  // subtotal
        vistaReporte.getTblHistorialVentas().getColumnModel().getColumn(7).setPreferredWidth(100);  // impuesto
        vistaReporte.getTblHistorialVentas().getColumnModel().getColumn(8).setPreferredWidth(100);  // descuento
        vistaReporte.getTblHistorialVentas().getColumnModel().getColumn(9).setPreferredWidth(110);  // total_final
    }

    /**
     * Registra los eventos de los componentes.
     */
    private void registrarEventos() {
        vistaReporte.getBtnVolverAlMenu().addActionListener(this);
        vistaReporte.getBtnBuscarVentas().addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if(e.getSource() == vistaReporte.getBtnBuscarVentas()){
            filtrarPorFecha();
        }
        if (e.getSource() == vistaReporte.getBtnVolverAlMenu()) {
            ctMenu.volverAlMenu();
        }
    }
    
    /**
     * Método que carga las fechas disponibles en el ComboBox
     * Agrupa las ventas por fecha (sin hora).
     */
    private void cargarFechasDisponibles(){
        try{
            vistaReporte.getCbxBuscarPorFecha().removeAllItems();
            ventasPorFecha.clear();
            
            todasLasVentas = ventaDAO.listaDeVentas();
            
            if(todasLasVentas == null || todasLasVentas.isEmpty()){
                vistaReporte.getCbxBuscarPorFecha().addItem("Sin ventas registradas");
                vistaReporte.getBtnBuscarVentas().setEnabled(false);
                return;
            }
            
            for (Venta venta : todasLasVentas) {
                LocalDate fecha = venta.getFecha().toLocalDateTime().toLocalDate();
                String fechaStr = fecha.format(formatoFecha);
                
                if (!ventasPorFecha.containsKey(fechaStr)) {
                    ventasPorFecha.put(fechaStr, new ArrayList<>());
                }
                ventasPorFecha.get(fechaStr).add(venta);
            }
            
            vistaReporte.getCbxBuscarPorFecha().addItem("Seleccione una fecha");
            for (String fecha : ventasPorFecha.keySet()) {
                int cantidadVentas = ventasPorFecha.get(fecha).size();
                vistaReporte.getCbxBuscarPorFecha().addItem(fecha + " (" + cantidadVentas + " ventas)");
            }
            
            vistaReporte.getBtnBuscarVentas().setEnabled(true);
            
        } catch (ErrorAccesoDatosExceptions e) {
            JOptionPane.showMessageDialog(vistaReporte, 
                "Error al cargar fechas de ventas: " + e.getMessage(), 
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Método que filtra las ventas por fecha seleccionada en el ComboBox.
     */
    private void filtrarPorFecha(){
        try{
            String seleccionar = (String) vistaReporte.getCbxBuscarPorFecha().getSelectedItem();
            
            if(seleccionar == null || seleccionar.equals("Sin ventas registradas")){
                JOptionPane.showMessageDialog(vistaReporte, 
                        "No hay ventas para ver",
                        "¡ATENCION!",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            if(seleccionar.equals("Todas las fechas")){
                cargarHistorialCompleto();
                return;
            }
            
            String fechaSeleccionada = seleccionar.split(" \\(")[0];
            
            List<Venta> ventasFiltradas = ventasPorFecha.get(fechaSeleccionada);
            
            if(ventasFiltradas == null || ventasFiltradas.isEmpty()){
                JOptionPane.showMessageDialog(vistaReporte, 
                        "La Fecha no tiene ventas registradas",
                        "¡ATENCION!",
                        JOptionPane.INFORMATION_MESSAGE);
                limpiarTabla();
                actualizarEstadisticas(0, BigDecimal.ZERO);
                return;
            }
            
            cargarVentasEnTabla(ventasFiltradas);
            
        } catch(Exception e){
            JOptionPane.showMessageDialog(vistaReporte,
                    "Hubo un error al filtrar por fecha." + e.getMessage(),
                    "¡ATENCION!",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Carga el historial completo de ventas en la tabla.
     */
    private void cargarHistorialCompleto() {
        try {
            
            System.out.println("==== CARGANDO HISTORIAL ====");
            
            if(todasLasVentas == null || todasLasVentas.isEmpty()){
                todasLasVentas = ventaDAO.listaDeVentas();
            }
            
            System.out.println(" *** TOTAL DE VENTAS ENCONTRADAS: "
                    + (todasLasVentas != null ? todasLasVentas.size() : 0));
            
            if (todasLasVentas == null || todasLasVentas.isEmpty()) {
                JOptionPane.showMessageDialog(vistaReporte,
                    "No hay ventas registradas en el sistema.",
                    "Sin datos",
                    JOptionPane.INFORMATION_MESSAGE);
                actualizarEstadisticas(0, BigDecimal.ZERO);
                return;
            }  
            
            cargarVentasEnTabla(todasLasVentas);
            
            vistaReporte.getCbxBuscarPorFecha().setSelectedItem(0);
            
        } catch (ErrorAccesoDatosExceptions e) {
            
            System.out.println("*** ERROR en cargarHistorialCompleto: " + e.getMessage());
            e.printStackTrace();
            
            JOptionPane.showMessageDialog(vistaReporte, 
                "Error al cargar el historial de ventas: " + e.getMessage(), 
                "Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Método que cara la lista de ventas realizadas en la tabla.
     * @param ventas 
     */
    private void cargarVentasEnTabla(List<Venta> ventas){
        try{
            
            System.out.println("=== CARGANDO VENTAS EN LA TABLA ===");
            System.out.println("Ventas a cargar:" + ventas.size());
            
            modelo = (DefaultTableModel) vistaReporte.getTblHistorialVentas().getModel();
            modelo.setRowCount(0);
            
            int totalVentas = 0;
            BigDecimal totalGenerado = BigDecimal.ZERO;
            
            for (Venta venta : ventas) {
                
                System.out.println("Procesando Venta ID: " + venta.getId());
                
                List<DetalleVenta> detalles = detalleDAO.listaDetallesDeVenta(venta.getId());
                
                System.out.println("- Detalles encontrados: "
                + (detalles != null ? detalles.size() : 0));
                
                if (detalles != null && !detalles.isEmpty()) {
                    Cliente cliente = clienteDAO.buscarPorId(venta.getClienteId());
                    String nombreCliente = (cliente != null) 
                        ? cliente.getApellido() + ", " + cliente.getNombre()
                        : "Cliente desconocido";
                    
                    String fechaFormateada = formatearFechaHora(venta.getFecha());
                    
                    for (DetalleVenta detalle : detalles) {
                        Medicamento medicamento = medicamentoDAO.buscarPorId(detalle.getMedicamentoId());
                        String nombreMedicamento = (medicamento != null) 
                            ? medicamento.getNombre()
                            : "Medicamento desconocido";
                        
                        System.out.println("- Agregando Filas: " + nombreMedicamento);
                        
                        modelo.addRow(new Object[]{
                            venta.getId(),
                            fechaFormateada,
                            nombreCliente,
                            nombreMedicamento,
                            formatearMoneda(detalle.getPrecioUnitario()),
                            detalle.getCantidad(),
                            formatearMoneda(detalle.getSubtotal()),
                            formatearMoneda(detalle.getImpuesto()),
                            formatearMoneda(detalle.getDescuento()),
                            formatearMoneda(detalle.getPrecioFinal())
                        });
                    }
                    
                    totalVentas++;
                    totalGenerado = totalGenerado.add(venta.getTotalFinal());
                }
            }
            
            System.out.println("Total filas agregadas: " + modelo.getRowCount());
            System.out.println("============================================");
            
            actualizarEstadisticas(totalVentas, totalGenerado);
            
        } catch (ErrorAccesoDatosExceptions e) {
            
            System.out.println("ERROR en cargarVentasEntabla: " + e.getMessage());
            e.printStackTrace();
            
            JOptionPane.showMessageDialog(vistaReporte,
                "Error al cargar el historial de ventas en la tabla: " + e.getMessage(),
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Método que limpia la tabla de ventas registradas
     */
    private void limpiarTabla(){
        DefaultTableModel modelo = (DefaultTableModel) vistaReporte.getTblHistorialVentas().getModel();
        modelo.setRowCount(0);
    }

    /**
     * Método que formatea una fecha/hora para mostrar en la tabla.
     * 
     * @param fecha Fecha a formatear
     * @return String con la fecha formateada
     */
    private String formatearFechaHora(Timestamp fecha) {
        if (fecha == null) {
            return "Sin fecha";
        }
        return fecha.toLocalDateTime().format(formatoFechaHora);
    }

    /**
     * Método que formatea un valor monetario para mostrar.
     * 
     * @param valor Valor a formatear
     * @return String con el valor formateado
     */
    private String formatearMoneda(BigDecimal valor) {
        if (valor == null) {
            return "$0.00";
        }
        return "$" + valor.setScale(2, RoundingMode.HALF_UP).toString();
    }

    /**
     * Método que actualiza los campos de estadísticas (cantidad de ventas y total generado).
     * 
     * @param cantidadVentas Cantidad total de ventas
     * @param totalGenerado Total generado en ventas
     */
    private void actualizarEstadisticas(int cantidadVentas, BigDecimal totalGenerado) {
        vistaReporte.getCantidadVentas().setText(String.valueOf(cantidadVentas));
        vistaReporte.getTotalGenerado().setText(formatearMoneda(totalGenerado));
    }
}