package com.mycompany.proyectfinal.modelo.dao;

import com.mycompany.proyectfinal.modelo.conexionDB.Conexion;
import com.mycompany.proyectfinal.modelo.Medicamento;
import com.mycompany.proyectfinal.modelo.excepciones.ErrorAccesoDatosExceptions;

import java.sql.*;
import java.util.*;
import com.mycompany.proyectfinal.modelo.interfaces.IMedicamento;

/**
 * Clase DAO que realiza las operaciones en la Base de Datos
 * @author Gomez Marco, Courel Brian, Lairana Rocío
 */

public class MedicamentoDAO implements IMedicamento {
    
    @Override
    public boolean insert(Medicamento m) throws ErrorAccesoDatosExceptions{
        String sql = "INSERT INTO medicamentos (nombre, precio, stock) VALUES (?,?,?)";
        try(Connection con = Conexion.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)){
            
            ps.setString(1, m.getNombre());
            ps.setBigDecimal(2, m.getPrecio());
            ps.setInt(3, m.getStock());
            
            return ps.executeUpdate() > 0;
        }catch(SQLException e){
            throw new ErrorAccesoDatosExceptions("¡ALERTA! Hubo un error al insertar datos de medicamento.", e);
        }
    }
    
    /**
     * Método que actualiza los datos de los medicamentos en la base de datos.
     * @param m
     * @return
     * @throws ErrorAccesoDatosExceptions 
     */
    
    @Override
    public boolean update(Medicamento m)throws ErrorAccesoDatosExceptions{
        String sql = "UPDATE medicamentos SET nombre = ?, precio = ?, stock = ? WHERE id = ?";
        try(Connection con = Conexion.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)){
            
            ps.setString(1, m.getNombre());
            ps.setBigDecimal(2, m.getPrecio());
            ps.setInt(3, m.getStock());
            ps.setInt(4, m.getId());
            
            int filasAfectadas = ps.executeUpdate(); 
            
            return filasAfectadas > 0;
        }catch(SQLException e){
            throw new ErrorAccesoDatosExceptions("¡ATENCION! Hubo un error al actualizar datos del medicamento.", e);
        }
    }
    
    @Override
    public boolean delete(int id) throws ErrorAccesoDatosExceptions{
        String sql = "DELETE FROM medicamentos WHERE id=?";
        try(Connection con = Conexion.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)){
            
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
            
        }catch(SQLException e){
            throw new ErrorAccesoDatosExceptions("¡ATENCION! Hubo un error al tratar de eliminar datos del medicamento.", e);
        }
    }
    
    @Override
    public Medicamento buscarPorId(int id) throws ErrorAccesoDatosExceptions{
        String sql = "SELECT * FROM medicamentos WHERE id=?";
        try(Connection con = Conexion.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)){
            
            ps.setInt(1, id);
            
            try(ResultSet rs = ps.executeQuery()){
            
                if(rs.next()){
                    return new Medicamento(
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getBigDecimal("precio"),
                            rs.getInt("stock")
                    );
                }
            }
            
        }catch(SQLException e){
            throw new ErrorAccesoDatosExceptions("¡ATENCION! Hubo un error al buscar datos del medicamento.", e);
        }
        return null;
    }
    
    @Override
    public List<Medicamento> listarMedicamentos() throws ErrorAccesoDatosExceptions{
        List<Medicamento> listaM = new ArrayList<>(); // listaM = Lista de Medicamentos
        String sql = "SELECT * FROM medicamentos";
        try(Connection con = Conexion.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)){
            
            ResultSet rs = ps.executeQuery();
            
            while(rs.next()){
                listaM.add(new Medicamento(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getBigDecimal("precio"),
                        rs.getInt("stock")
                ));
            }
        }catch(SQLException e){
            throw new ErrorAccesoDatosExceptions("¡ATENCION! Hubo un error al listar datos de los medicamentos.", e);
        }
        return listaM;
    }
}
