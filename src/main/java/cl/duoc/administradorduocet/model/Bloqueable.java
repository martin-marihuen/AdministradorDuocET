package cl.duoc.administradorduocet.model;

public interface Bloqueable {
    void bloquear();
    void bloquear(MotivoBloqueo motivo);
    void desbloquear();
    boolean isBloqueado();
}
