package cl.duoc.administradorduocet.model;

public enum MotivoBloqueo {
    USO_DE_IA("Uso de IA"),
    PAGINA_NO_SOLICITADA("Página no solicitada");

    private final String etiqueta;

    MotivoBloqueo(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public static MotivoBloqueo desdeValor(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        String normalizado = valor.trim().toUpperCase().replace(' ', '_');
        if ("USO_DE_IA".equals(normalizado) || "USO DE IA".equalsIgnoreCase(valor.trim())) {
            return USO_DE_IA;
        }
        if ("PAGINA_NO_SOLICITADA".equals(normalizado)
                || "PAGINA NO SOLICITADA".equalsIgnoreCase(valor.trim())
                || "PÁGINA NO SOLICITADA".equalsIgnoreCase(valor.trim())) {
            return PAGINA_NO_SOLICITADA;
        }
        throw new IllegalArgumentException("Motivo de bloqueo no válido: " + valor);
    }
}