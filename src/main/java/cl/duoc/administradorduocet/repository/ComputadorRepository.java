package cl.duoc.administradorduocet.repository;

import cl.duoc.administradorduocet.dao.ComputadorDAO;
import cl.duoc.administradorduocet.dao.PersistenciaException;
import cl.duoc.administradorduocet.model.Computador;
import cl.duoc.administradorduocet.model.ComputadorAdministrativo;
import cl.duoc.administradorduocet.model.MotivoBloqueo;
import java.util.ArrayList;
import java.util.List;

public class ComputadorRepository {
    private final ComputadorDAO dao;
    private final List<Computador> equipos;

    public ComputadorRepository(ComputadorDAO dao) {
        this.dao = dao;
        this.equipos = new ArrayList<>();
    }

    public List<Computador> obtenerTodos() throws PersistenciaException {
        List<Computador> datos = dao.listarTodos();
        equipos.clear();
        equipos.addAll(datos);
        return new ArrayList<>(equipos);
    }

    public boolean agregar(Computador computador) throws PersistenciaException {
        if (computador instanceof ComputadorAdministrativo) {
            computador.desbloquear();
        }
        boolean creado = dao.insertar(computador);
        if (creado) {
            obtenerTodos();
        }
        return creado;
    }

    public boolean editar(Computador computador) throws PersistenciaException {
        if (computador instanceof ComputadorAdministrativo) {
            computador.desbloquear();
        }
        boolean actualizado = dao.actualizar(computador);
        if (actualizado) {
            obtenerTodos();
        }
        return actualizado;
    }

    public boolean quitar(int id) throws PersistenciaException {
        boolean eliminado = dao.eliminar(id);
        if (eliminado) {
            equipos.removeIf(item -> item.getId() == id);
        }
        return eliminado;
    }

    public boolean cambiarBloqueo(Computador computador, boolean bloquear, MotivoBloqueo motivo) throws PersistenciaException {
        if (computador instanceof ComputadorAdministrativo) {
            computador.desbloquear();
            return editar(computador);
        }
        if (bloquear) {
            computador.bloquear(motivo);
        } else {
            computador.desbloquear();
        }
        return editar(computador);
    }
}