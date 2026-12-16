package cl.duoc.administradorduocet.dao;

import cl.duoc.administradorduocet.model.Computador;
import java.util.List;

public interface ComputadorDAO {
    List<Computador> listarTodos() throws PersistenciaException;
    boolean insertar(Computador computador) throws PersistenciaException;
    boolean actualizar(Computador computador) throws PersistenciaException;
    boolean eliminar(int id) throws PersistenciaException;
}