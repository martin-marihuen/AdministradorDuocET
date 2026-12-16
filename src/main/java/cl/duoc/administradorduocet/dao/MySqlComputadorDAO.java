package cl.duoc.administradorduocet.dao;

import cl.duoc.administradorduocet.conexion.ConexionBD;
import cl.duoc.administradorduocet.model.Computador;
import cl.duoc.administradorduocet.model.ComputadorAdministrativo;
import cl.duoc.administradorduocet.model.ComputadorLaboratorio;
import cl.duoc.administradorduocet.model.MotivoBloqueo;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class MySqlComputadorDAO implements ComputadorDAO {
    private static final String SQL_SELECT =
            "SELECT id_computador, codigo, ubicacion, tipo_computador, estado_bloqueo, motivo_bloqueo, numero_sala, area_asignada " +
                    "FROM computador_eft ORDER BY id_computador";
    private static final String SQL_INSERT =
            "INSERT INTO computador_eft (codigo, ubicacion, tipo_computador, estado_bloqueo, motivo_bloqueo, numero_sala, area_asignada) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_UPDATE =
            "UPDATE computador_eft SET codigo = ?, ubicacion = ?, tipo_computador = ?, estado_bloqueo = ?, motivo_bloqueo = ?, numero_sala = ?, area_asignada = ? " +
                    "WHERE id_computador = ?";
    private static final String SQL_DELETE =
            "DELETE FROM computador_eft WHERE id_computador = ?";

    @Override
    public List<Computador> listarTodos() throws PersistenciaException {
        List<Computador> lista = new ArrayList<>();
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(SQL_SELECT);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearFila(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("Error al consultar computadores en MySQL.", e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public boolean insertar(Computador computador) throws PersistenciaException {
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
                ps.setString(1, computador.getCodigo());
                ps.setString(2, computador.getUbicacion());
                ps.setString(3, computador.getTipoComputador());
                ps.setString(4, computador.getEstadoTexto());
                if (computador.isBloqueado() && computador.getMotivoBloqueo() != null) {
                    ps.setString(5, computador.getMotivoBloqueo().name());
                } else {
                    ps.setNull(5, Types.VARCHAR);
                }
                if (computador instanceof ComputadorLaboratorio lab) {
                    ps.setInt(6, lab.getNumeroSala());
                    ps.setNull(7, Types.VARCHAR);
                } else if (computador instanceof ComputadorAdministrativo adm) {
                    ps.setNull(6, Types.INTEGER);
                    ps.setString(7, adm.getAreaAsignada());
                } else {
                    ps.setNull(6, Types.INTEGER);
                    ps.setNull(7, Types.VARCHAR);
                }
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al insertar computador en MySQL.", e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public boolean actualizar(Computador computador) throws PersistenciaException {
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
                ps.setString(1, computador.getCodigo());
                ps.setString(2, computador.getUbicacion());
                ps.setString(3, computador.getTipoComputador());
                ps.setString(4, computador.getEstadoTexto());
                if (computador.isBloqueado() && computador.getMotivoBloqueo() != null) {
                    ps.setString(5, computador.getMotivoBloqueo().name());
                } else {
                    ps.setNull(5, Types.VARCHAR);
                }
                if (computador instanceof ComputadorLaboratorio lab) {
                    ps.setInt(6, lab.getNumeroSala());
                    ps.setNull(7, Types.VARCHAR);
                } else if (computador instanceof ComputadorAdministrativo adm) {
                    ps.setNull(6, Types.INTEGER);
                    ps.setString(7, adm.getAreaAsignada());
                } else {
                    ps.setNull(6, Types.INTEGER);
                    ps.setNull(7, Types.VARCHAR);
                }
                ps.setInt(8, computador.getId());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar computador en MySQL.", e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    @Override
    public boolean eliminar(int id) throws PersistenciaException {
        Connection conn = null;
        try {
            conn = ConexionBD.obtenerConexion();
            try (PreparedStatement ps = conn.prepareStatement(SQL_DELETE)) {
                ps.setInt(1, id);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar computador en MySQL.", e);
        } finally {
            ConexionBD.cerrarConexion(conn);
        }
    }

    private Computador mapearFila(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_computador");
        String codigo = rs.getString("codigo");
        String ubicacion = rs.getString("ubicacion");
        String tipo = rs.getString("tipo_computador");

        if ("ADMINISTRATIVO".equalsIgnoreCase(tipo)) {
            String area = rs.getString("area_asignada");
            return new ComputadorAdministrativo(id, codigo, ubicacion, area);
        }

        boolean bloqueado = "BLOQUEADO".equalsIgnoreCase(rs.getString("estado_bloqueo"));
        MotivoBloqueo motivo = bloqueado ? MotivoBloqueo.desdeValor(rs.getString("motivo_bloqueo")) : null;
        int sala = rs.getInt("numero_sala");
        return new ComputadorLaboratorio(id, codigo, ubicacion, bloqueado, motivo, sala);
    }
}