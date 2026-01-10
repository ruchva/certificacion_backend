package com.minedu.planificacion.diploma.certificacion_backend.domain.enums;

public enum EstadoTramiteEnum {
    POR_COMPLETAR("PC", "Por Completar"),
    COMPLETO("CO", "Completo"),

    EN_REVISION("ER", "En Revisión"),
    VALIDADO("VA", "Validado"),
    ENVIADO_JEFE_LEGALIZACIONES("JL", "Jefe de Legalizaciones"),

    OBSERVADO_POR_DDE("OD", "Observado por DDE"),
    FALTAN_REQUISITOS("FR", "Faltan Requisitos"),

    REZAGADO("RZ", "Rezagado"),

    DIPLOMA_GENERADO("GENE", "Diploma Generado"),
    ELIMINADO("ELIM", "Eliminado"),

    TECNICO_DEPARTAMENTAL("TECDDE", "Tecnico Departamental"),

    TECNICO_LEGALIZACIONES("TL", "Tecnico Legalizaciones"),
    JEFE_LEGALIZACIONES("JL", "JEFE Legalizaciones");

    private final String codigo;
    private final String descripcion;

    EstadoTramiteEnum(String codigo, String descripcion) {
        this.codigo = codigo;
        this.descripcion = descripcion;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Obtiene el enum por código
     */
    public static EstadoTramiteEnum fromCodigo(String codigo) {
        if (codigo == null)
            return null;

        for (EstadoTramiteEnum estado : values()) {
            if (estado.codigo.equals(codigo)) {
                return estado;
            }
        }
        return null;
    }

    /**
     * Verifica si es un estado se puede derivar
     */
    public boolean puedeDerivarse() {
        return this == COMPLETO;
    }

    /**
     * Verifica si el estado está en 1ra Bandeja (Por Completar) del director
     */
    public boolean esBandejaPorCompletar() {
        return this == POR_COMPLETAR || this == COMPLETO;
    }

    /**
     * Verifica si el estado está en 2da Bandeja (Enviados a DDE) del director
     */
    public boolean esBandejaEnviadosDDE() {
        return this == EN_REVISION || this == VALIDADO || this == ENVIADO_JEFE_LEGALIZACIONES;
    }

    /**
     * Verifica si el estado está en 3ra Bandeja (Observados) del director
     */
    public boolean esBandejaObservados() {
        return this == OBSERVADO_POR_DDE || this == FALTAN_REQUISITOS;
    }

    /**
     * Verifica si el estado está en 4ta Bandeja (Rezagados) del director
     */
    public boolean esBandejaRezagados() {
        return this == REZAGADO;
    }

    /**
     * Verifica si el estado está en bandeja del director (cualquiera de las 4)
     */
    public boolean esBandejaDirector() {
        return esBandejaPorCompletar() || esBandejaEnviadosDDE() ||
                esBandejaObservados() || esBandejaRezagados();
    }

    /**
     * Verifica si el estado está en bandeja del técnico
     */
    public boolean esBandejaTecnico() {
        return this == TECNICO_LEGALIZACIONES;
    }

    /**
     * Verifica si el estado está en bandeja del jefe
     */
    public boolean esBandejaJefe() {
        return this == VALIDADO;
    }

    /**
     * Verifica si el estado indica que está observado
     */
    public boolean esObservado() {
        return this == OBSERVADO_POR_DDE || this == FALTAN_REQUISITOS;
    }

    /**
     * Verifica si el estado indica que está completo (listo para derivar)
     */
    public boolean esCompleto() {
        return this == COMPLETO;
    }

    /**
     * Verifica si el estado indica que está en revisión
     */
    public boolean esEnRevision() {
        return this == EN_REVISION;
    }

    /**
     * Verifica si el estado indica que está validado
     */
    public boolean esValidado() {
        return this == VALIDADO;
    }

    /**
     * Verifica si el estado indica que fue enviado a jefe de legalizaciones
     */
    public boolean esEnviadoJefeLegalizaciones() {
        return this == ENVIADO_JEFE_LEGALIZACIONES;
    }

    /**
     * Verifica si el estado indica que está rezagado
     */
    public boolean esRezagado() {
        return this == REZAGADO;
    }
}
