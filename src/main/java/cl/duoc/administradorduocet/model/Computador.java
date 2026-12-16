package cl.duoc.administradorduocet.model;

public abstract class Computador implements Bloqueable {
    private int id;
    private String codigo;
    private String ubicacion;
    private boolean bloqueado;
    private MotivoBloqueo motivoBloqueo;

    protected Computador() {
    }

    protected Computador(int id, String codigo, String ubicacion, boolean bloqueado, MotivoBloqueo motivoBloqueo) {
        this.id = id;
        this.codigo = codigo;
        this.ubicacion = ubicacion;
        this.bloqueado = bloqueado;
        this.motivoBloqueo = motivoBloqueo;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    @Override
    public boolean isBloqueado() {
        return bloqueado;
    }

    public void setBloqueado(boolean bloqueado) {
        this.bloqueado = bloqueado;
        if (!bloqueado) {
            this.motivoBloqueo = null;
        }
    }

    public MotivoBloqueo getMotivoBloqueo() {
        return motivoBloqueo;
    }

    public void setMotivoBloqueo(MotivoBloqueo motivoBloqueo) {
        this.motivoBloqueo = motivoBloqueo;
    }

    public String getEstadoTexto() {
        return bloqueado ? "BLOQUEADO" : "DESBLOQUEADO";
    }

    public String getMotivoTexto() {
        if (!bloqueado || motivoBloqueo == null) {
            return "-";
        }
        return motivoBloqueo.getEtiqueta();
    }

    public abstract String getTipoComputador();

    @Override
    public void bloquear() {
        this.bloqueado = true;
        if (this.motivoBloqueo == null) {
            this.motivoBloqueo = MotivoBloqueo.PAGINA_NO_SOLICITADA;
        }
    }

    @Override
    public void bloquear(MotivoBloqueo motivo) {
        this.bloqueado = true;
        this.motivoBloqueo = (motivo == null) ? MotivoBloqueo.PAGINA_NO_SOLICITADA : motivo;
    }

    @Override
    public void desbloquear() {
        this.bloqueado = false;
        this.motivoBloqueo = null;
    }

    public String generarResumen() {
        if (bloqueado) {
            return codigo + " [" + getTipoComputador() + "] - BLOQUEADO (" + getMotivoTexto() + ")";
        }
        return codigo + " [" + getTipoComputador() + "] - DESBLOQUEADO";
    }
}