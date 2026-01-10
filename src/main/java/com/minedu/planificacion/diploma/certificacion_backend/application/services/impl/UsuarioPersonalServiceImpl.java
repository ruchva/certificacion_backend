package com.minedu.planificacion.diploma.certificacion_backend.application.services.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.minedu.planificacion.diploma.certificacion_backend.application.dto.UsuarioPersonaDto;
import com.minedu.planificacion.diploma.certificacion_backend.application.services.UsuarioPersonalService;
import com.minedu.planificacion.diploma.certificacion_backend.domain.models.UsuarioPersonaModel;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories.UsuariosInformacionRepository;

@Service
public class UsuarioPersonalServiceImpl implements UsuarioPersonalService {
    @Autowired
    private UsuariosInformacionRepository usuariosInformacionRepository;

    @Override
    public UsuarioPersonaModel buscar(String usuario, String rol) {
        UsuarioPersonaDto informacion = usuariosInformacionRepository.buscar(usuario, rol);
        UsuarioPersonaModel user = new UsuarioPersonaModel();
        user.setIdUsuario(informacion.getIdUsuario());
        user.setIdPersona(informacion.getIdPersona());
        user.setUsuario(informacion.getUsuario());
        user.setRol(informacion.getRol());
        user.setRolNombre(informacion.getRolNombre());
        user.setNombres(informacion.getNombres());
        user.setPrimerApellido(informacion.getPrimerApellido());
        user.setSegundoApellido(informacion.getSegundoApellido());
        user.setIdDepartamento(informacion.getIdDepartamento());
        user.setIdDistrito(informacion.getIdDistrito());
        user.setNombreDepartamento(informacion.getNombreDepartamento());
        user.setNombreDistrito(informacion.getNombreDistrito());
        return user;
    }

    @Override
    public List<UsuarioPersonaModel> buscarRol(String rol) {
        return usuariosInformacionRepository.buscarRol(rol).stream().map(i -> {
            UsuarioPersonaModel user = new UsuarioPersonaModel();
            user.setIdUsuario(i.getIdUsuario());
            user.setIdPersona(i.getIdPersona());
            user.setUsuario(i.getUsuario());
            user.setRol(i.getRol());
            user.setRolNombre(i.getRolNombre());
            user.setNombres(i.getNombres());
            user.setPrimerApellido(i.getPrimerApellido());
            user.setSegundoApellido(i.getSegundoApellido());
            user.setIdDepartamento(i.getIdDepartamento());
            user.setIdDistrito(i.getIdDistrito());
            user.setNombreDepartamento(i.getNombreDepartamento());
            user.setNombreDistrito(i.getNombreDistrito());
            return user;
        }).toList();
    }
}
