package com.minedu.planificacion.diploma.diploma_backend.presentation.requests;
import java.util.List;

import lombok.Data;

@Data
public class ListadoRequest {

    private String title;
    private String serial;
    private String subtitle;
    private String denomination;
    private String for_;
    private String subject;
    private String photo;
    private String logo;
    private List<String> content;

}
