package cl.duoc.administradorduocet.model;

public class ComputadorLaboratorio extends Computador {
    private int numeroSala;

    public ComputadorLaboratorio() {
    }

    public ComputadorLaboratorio(int id, String codigo, String ubicacion,
                                 boolean bloqueado, MotivoBloqueo motivoBloqueo, int numeroSala) {
        super(id, codigo, ubicacion, bloqueado, motivoBloqueo);
        this.numeroSala = numeroSala;
    }

    public int getNumeroSala() {
        return numeroSala;
    }

    public void setNumeroSala(int numeroSala) {
        this.numeroSala = numeroSala;
    }

    @Override
    public String getTipoComputador() {
        return "LABORATORIO";
    }

    @Override
    public String generarResumen() {
        return super.generarResumen() + " - Sala " + numeroSala;
    }
}