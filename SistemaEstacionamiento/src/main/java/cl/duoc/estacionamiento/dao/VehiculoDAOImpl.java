package cl.duoc.estacionamiento.dao;

import cl.duoc.estacionamiento.conexion.ConexionBD;
import cl.duoc.estacionamiento.model.Automovil;
import cl.duoc.estacionamiento.model.Motocicleta;
import cl.duoc.estacionamiento.model.Vehiculo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class VehiculoDAOImpl implements VehiculoDAO {

    private static final int TIPO_AUTOMOVIL = 1;
    private static final int TIPO_MOTOCICLETA = 2;

    @Override
    public List<Vehiculo> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT id, id_tipo, patente, marca, modelo,
                       horas_estacionamiento, cantidad_puertas, cilindrada
                FROM vehiculo
                ORDER BY id
                """;

        List<Vehiculo> lista = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                int idTipo = rs.getInt("id_tipo");
                String patente = rs.getString("patente");
                String marca = rs.getString("marca");
                String modelo = rs.getString("modelo");
                int horasEstacionamiento = rs.getInt("horas_estacionamiento");

                Vehiculo vehiculo;
                if (idTipo == TIPO_AUTOMOVIL) {
                    vehiculo = new Automovil(
                            patente,
                            marca,
                            modelo,
                            horasEstacionamiento,
                            rs.getInt("cantidad_puertas")
                    );
                } else {
                    vehiculo = new Motocicleta(
                            patente,
                            marca,
                            modelo,
                            horasEstacionamiento,
                            rs.getInt("cilindrada")
                    );
                }
                vehiculo.setId(id);
                lista.add(vehiculo);
            }
            return lista;

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener la lista de vehículos desde la base de datos", e);
        }
    }

    @Override
    public void insertar(Vehiculo vehiculo) throws PersistenciaException {
        String sql = """
                INSERT INTO vehiculo (id_tipo, patente, marca, modelo,
                                      horas_estacionamiento, cantidad_puertas, cilindrada)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            if (vehiculo instanceof Automovil automovil) {
                ps.setInt(1, TIPO_AUTOMOVIL);
                ps.setString(2, automovil.getPatente());
                ps.setString(3, automovil.getMarca());
                ps.setString(4, automovil.getModelo());
                ps.setInt(5, automovil.getHorasEstacionamiento());
                ps.setInt(6, automovil.getCantidadPuertas());
                ps.setNull(7, Types.INTEGER);
            } else if (vehiculo instanceof Motocicleta motocicleta) {
                ps.setInt(1, TIPO_MOTOCICLETA);
                ps.setString(2, motocicleta.getPatente());
                ps.setString(3, motocicleta.getMarca());
                ps.setString(4, motocicleta.getModelo());
                ps.setInt(5, motocicleta.getHorasEstacionamiento());
                ps.setNull(6, Types.INTEGER);
                ps.setInt(7, motocicleta.getCilindrada());
            }

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    vehiculo.setId(keys.getInt(1));
                } else {
                    throw new SQLException("No se obtuvo el identificador generado del vehículo");
                }
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar el vehículo en la base de datos", e);
        }
    }

    @Override
    public void actualizar(Vehiculo vehiculo) throws PersistenciaException {
        String sql = """
                UPDATE vehiculo
                SET id_tipo = ?, patente = ?, marca = ?, modelo = ?,
                    horas_estacionamiento = ?, cantidad_puertas = ?, cilindrada = ?
                WHERE id = ?
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (vehiculo instanceof Automovil automovil) {
                ps.setInt(1, TIPO_AUTOMOVIL);
                ps.setString(2, automovil.getPatente());
                ps.setString(3, automovil.getMarca());
                ps.setString(4, automovil.getModelo());
                ps.setInt(5, automovil.getHorasEstacionamiento());
                ps.setInt(6, automovil.getCantidadPuertas());
                ps.setNull(7, Types.INTEGER);
            } else if (vehiculo instanceof Motocicleta motocicleta) {
                ps.setInt(1, TIPO_MOTOCICLETA);
                ps.setString(2, motocicleta.getPatente());
                ps.setString(3, motocicleta.getMarca());
                ps.setString(4, motocicleta.getModelo());
                ps.setInt(5, motocicleta.getHorasEstacionamiento());
                ps.setNull(6, Types.INTEGER);
                ps.setInt(7, motocicleta.getCilindrada());
            }
            ps.setInt(8, vehiculo.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar los datos del vehículo", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM vehiculo WHERE id = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el vehículo", e);
        }
    }
}
