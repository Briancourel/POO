package com.mycompany.proyectfinal.modelo.dao;

import com.mycompany.proyectfinal.modelo.conexionDB.Conexion;
import com.mycompany.proyectfinal.modelo.Cliente;
import com.mycompany.proyectfinal.modelo.excepciones.ErrorAccesoDatosExceptions;

import java.sql.*;
import java.util.*;
import com.mycompany.proyectfinal.modelo.interfaces.ICliente;

/**
 * Clase que realiza las operaciones en la Base de Datos
 * @author Gomez Marco, Courel Brian, Lairana Rocío
 */

public class ClienteDAO implements ICliente{
    
    @Override
    public boolean insert(Cliente c) throws ErrorAccesoDatosExceptions {
        String sql = "INSERT INTO clientes (nombre, apellido, dni, direccion, telefono) VALUES (?,?,?,?,?)";
        try(Connection con = Conexion.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)){
            
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getApellido());
            ps.setInt(3, c.getDni());
            ps.setString(4, c.getDireccion());
            ps.setLong(5, c.getTelefono());
            
            return ps.executeUpdate() > 0;
        } catch(SQLException e) {
            throw new ErrorAccesoDatosExceptions("¡ALERTA! Error al insertar datos del cliente.", e);
        }
    }

    @Override
    public boolean update(Cliente c) throws ErrorAccesoDatosExceptions {
        String sql = "UPDATE clientes SET nombre=?, apellido=?, dni=?, direccion=?, telefono=? WHERE id=?";
        try(Connection con = Conexion.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)){
            
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getApellido());
            ps.setInt(3, c.getDni());
            ps.setString(4, c.getDireccion());
            ps.setLong(5, c.getTelefono());
            ps.setInt(6, c.getId());
            
            return ps.executeUpdate() > 0;
        } catch(SQLException e) {
            throw new ErrorAccesoDatosExceptions("¡ALERTA! Error al actualizar datos del cliente.", e);
        }
    }

    
    @Override
    public boolean delete(int id) throws ErrorAccesoDatosExceptions{
        String sql = "DELETE FROM clientes WHERE id=?";
        try(Connection con = Conexion.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)){
            
            ps.setInt(1, id);
            
            return ps.executeUpdate() > 0;
        }catch(SQLException e){
            throw new ErrorAccesoDatosExceptions("¡ALERTA! Hubo un error al querer eliminar datos del cliente.", e);
        }
    }
    
    @Override
    public Cliente buscarPorId(int id) throws ErrorAccesoDatosExceptions{
        String sql = "SELECT * FROM clientes WHERE id = ?";
        try(Connection con = Conexion.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)){
            
            ps.setInt(1, id);
            
            try(ResultSet rs = ps.executeQuery()){
            
                if(rs.next()){
                    return new Cliente(
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getString("apellido"),
                            rs.getInt("dni"),
                            rs.getString("direccion"),
                            rs.getLong("telefono")
                    );
                }
            }
        }catch(SQLException e){
            throw new ErrorAccesoDatosExceptions("!ALERTA! Hubo un error al buscar datos del cliente.", e);
        }
        return null;
    }
    
    @Override
    public List<Cliente> listaDeClientes() throws ErrorAccesoDatosExceptions{
        List<Cliente> listaC = new ArrayList(); // listaC = Lista de Clientes
        String sql = "SELECT * FROM clientes ORDER BY apellido, nombre";
        try(Connection con = Conexion.getConnection();
            PreparedStatement ps = con.prepareStatement(sql)){
            
            ResultSet rs = ps.executeQuery();
            
            while(rs.next()){
                listaC.add(new Cliente(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("apellido"),
                        rs.getInt("dni"),
                        rs.getString("direccion"),
                        rs.getLong("telefono")
                ));
            }
        }catch(SQLException e){
            throw new ErrorAccesoDatosExceptions("¡ALERTA! Hubo un error al buscar la lista de clientes.", e);
        }
        return listaC;
    }
}
