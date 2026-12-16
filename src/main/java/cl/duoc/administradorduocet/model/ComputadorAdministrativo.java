package cl.duoc.administradorduocet.model;

public class ComputadorAdministrativo extends Computador {
    private String areaAsignada;

    public ComputadorAdministrativo() {
        super(0, "", "", false, null);
    }

    public ComputadorAdministrativo(int id, String codigo, String ubicacion, String areaAsignada) {
        super(id, codigo, ubicacion, false, null);
        this.areaAsignada = areaAsignada;
    }

    public ComputadorAdministrativo(int id, String codigo, String ubicacion,
                                    boolean bloqueado, MotivoBloqueo motivoBloqueo, String areaAsignada) {
        super(id, codigo, ubicacion, false, null);
        this.areaAsignada = areaAsignada;
    }

    public String getAreaAsignada() {
        return areaAsignada;
    }

    public void setAreaAsignada(String areaAsignada) {
        this.areaAsignada = areaAsignada;
    }

    @Override
    public String getTipoComputador() {
        return "ADMINISTRATIVO";
    }

    @Override
    public boolean isBloqueado() {
        return false;
    }

    @Override
    public void setBloqueado(boolean bloqueado) {
        super.setBloqueado(false);
        super.setMotivoBloqueo(null);
    }

    @Override
    public void setMotivoBloqueo(MotivoBloqueo motivoBloqueo) {
        super.setMotivoBloqueo(null);
    }

    @Override
    public void bloquear() {
        desbloquear();
    }

    @Override
    public void bloquear(MotivoBloqueo motivo) {
        desbloquear();
    }

    @Override
    public void desbloquear() {
        super.setBloqueado(false);
        super.setMotivoBloqueo(null);
    }

    @Override
    public String generarResumen() {
        return getCodigo() + " [" + getTipoComputador() + "] - DESBLOQUEADO - Área "
                + (areaAsignada == null || areaAsignada.isBlank() ? "N/A" : areaAsignada);
    }
}