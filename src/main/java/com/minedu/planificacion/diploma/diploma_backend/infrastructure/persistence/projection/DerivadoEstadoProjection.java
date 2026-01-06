package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.projection;

import java.util.List;

public interface DerivadoEstadoProjection {
    List<String> getObservados();
    List<String> getRezagados();
    List<String> getDerivados();
}


