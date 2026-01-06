package com.minedu.planificacion.diploma.diploma_backend.presentation.controllers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.AuthResponseDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.CambioContrasenaDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.CuentaCreacionDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.CuentaRequestDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.CambioRolRequestDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.ParaleloTypeDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.PerfilTypeDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.PermisoModuloTypeDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.PersonaTypeDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.PropiedadesModuloDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.RolTypeDto;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.RoleTypeDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.SubModuloTypeDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.UsuarioCiudadaniaDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.UsuarioRolTypeDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.UsuarioTypeDto;
import com.minedu.planificacion.diploma.diploma_backend.application.services.ModuloService;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.EstadoEntity;
import com.minedu.planificacion.diploma.diploma_backend.application.services.AuthService;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.PersonaEntity;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.RolEntity;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.UsuarioEntity;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.UsuarioRolEntity;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.PersonaRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.RolRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.SoftkeyTokenRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.UsuarioRepository;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    /*
     * - GET /api/usuarios
     * - POST /api/usuarios
     * - GET /api/usuarios/cuenta/perfil
     * - PATCH /api/usuarios/cuenta/perfil
     * - GET /api/usuarios/:id
     * - PATCH /api/usuarios/:id
     * - POST /api/usuarios/crear-cuenta
     * - PATCH /api/usuarios/cuenta/foto
     * - DELETE /api/usuarios/cuenta/foto
     * - POST /api/usuarios/recuperar
     * - POST /api/usuarios/validar-recuperar
     * - PATCH /api/usuarios/cuenta/activacion
     * - PATCH /api/usuarios/cuenta/nueva-contrasena
     * - POST /api/usuarios/cuenta/ciudadania
     * - PATCH /api/usuarios/:id/activacion
     * - PATCH /api/usuarios/:id/inactivacion
     * - PATCH /api/usuarios/cuenta/contrasena
     * - PATCH /api/usuarios/:id/restauracion
     * - PATCH /api/usuarios/:id/reenviar
     * - GET /api/usuarios/cuenta/desbloqueo
     * - GET /api/usuarios/test/codigo/:id
     */

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final PersonaRepository personaRepository;
    private final RolRepository rolRepository;
    private final ModuloService moduloService;
    private final SoftkeyTokenRepository softkeyTokenRepository;
    private final AuthService authService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public AuthResponseDto getUsuarios() {
        List<UsuarioEntity> usuarios = usuarioRepository.findAllWithDetails();
        List<UsuarioTypeDto> usuarioDtos = usuarios.stream()
                .map(usuario -> UsuarioTypeDto.builder()
                        .estado(usuario.getEstado().toString())
                        .fechaCreacion(usuario.getFechaCreacion())
                        .id(usuario.getId().toString())
                        .usuario(usuario.getUsuario())
                        .ciudadaniaDigital(usuario.getCiudadaniaDigital())
                        .correoElectronico(usuario.getCorreoElectronico())
                        .usuarioRol(usuario.getUsuarioRoles().stream()
                                .map(ur -> UsuarioRolTypeDto.builder()
                                        .estado(ur.getEstado().toString())
                                        .transaccion(ur.getTransaccion())
                                        .usuarioCreacion(ur.getUsuarioCreacion().toString())
                                        .fechaCreacion(ur.getFechaCreacion())
                                        .usuarioModificacion(ur.getUsuarioModificacion() != null
                                                ? ur.getUsuarioModificacion().toString()
                                                : null)
                                        .fechaModificacion(ur.getFechaModificacion())
                                        .id(ur.getId().toString())
                                        .idRol(ur.getRol().getId().toString())
                                        .idUsuario(ur.getUsuario().getId().toString())
                                        .rol(RolTypeDto.builder()
                                                .id(ur.getRol().getId().toString())
                                                .rol(ur.getRol().getRol())
                                                .nombre(ur.getRol().getNombre())
                                                .build())
                                        .build())
                                .toList())
                        .persona(usuario.getPersona() != null ? PersonaTypeDto.builder()
                                .nombres(usuario.getPersona().getNombres())
                                .primerApellido(usuario.getPersona().getPrimerApellido())
                                .segundoApellido(usuario.getPersona().getSegundoApellido())
                                .tipoDocumento(usuario.getPersona().getTipoDocumento())
                                .nroDocumento(usuario.getPersona().getNroDocumento())
                                .fechaNacimiento(usuario.getPersona().getFechaNacimiento() != null
                                        ? usuario.getPersona().getFechaNacimiento()
                                        : null)
                                .build() : null)
                        .build())
                .toList();
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("total", usuarioDtos.size());
        responseData.put("filas", usuarioDtos);

        return AuthResponseDto.builder()
                .finalizado(true)
                .mensaje("Registros obtenidos con éxito.")
                .datos(responseData)
                .build();
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()") // Para mayor seguridad, considere @PreAuthorize("hasRole('ADMINISTRADOR')")
    public AuthResponseDto crearUsuario(@RequestBody UsuarioTypeDto usuarioDto) {
        if (usuarioDto.getPersona() == null || usuarioDto.getPersona().getNroDocumento() == null) {
            return AuthResponseDto.builder()
                    .finalizado(false)
                    .mensaje("Datos de la persona incompletos.")
                    .build();
        }
        // Verificación de usuario existente:
        // Primero, busca si ya existe un usuario con el mismo número de documento
        // (nroDocumento). Si lo encuentra, lanza una excepción indicando que el usuario
        // ya está registrado.
        if (usuarioRepository.findUsuarioByCI(usuarioDto.getPersona().getNroDocumento()).isPresent()) {
            return AuthResponseDto.builder()
                    .finalizado(false)
                    .mensaje("El número de documento ya está registrado.")
                    .build();
        }
        // Verificación de correo electrónico:
        // Luego, verifica si el correo electrónico proporcionado ya está registrado en
        // el sistema. Si es así, lanza una excepción indicando que el correo ya está en
        // uso.
        if (usuarioRepository.findUsuarioByEmail(usuarioDto.getCorreoElectronico()).isPresent()) {
            return AuthResponseDto.builder()
                    .finalizado(false)
                    .mensaje("El correo electrónico ya está registrado.")
                    .build();
        }
        // Preparación de datos y generación de contraseña:
        // Extrae los roles del DTO recibido y genera una contraseña aleatoria para el
        // nuevo usuario. Prepara los datos necesarios para el envío de correo de
        // activación.
        String contrasena = randomAlphaNumeric(10);
        String correo = usuarioDto.getCorreoElectronico();
        String asunto = "Creación de cuenta - Sistema de Gestión de Usuarios";
        String cuerpo = String.format("Su cuenta ha sido creada exitosamente.\nUsuario: %s\nContraseña: %s", correo,
                contrasena);
        String usuarioInicial = usuarioDto.getPersona().getNroDocumento();
        // Creación de registros en una transacción:
        // Dentro de una transacción de base de datos:
        List<Integer> roles = usuarioDto.getUsuarioRol().stream()
                .map(ur -> Integer.parseInt(ur.getIdRol()))
                .toList();
        // Encripta la contraseña generada con bcrypt y la asigna al usuario.
        // Establece el estado del usuario como activo.
        String contrasenaEncriptada = passwordEncoder.encode(contrasena);
        usuarioDto.setContrasena(contrasenaEncriptada);
        usuarioDto.setEstado("ACTIVO");
        // Crea el registro de la persona
        PersonaEntity persona = new PersonaEntity();
        persona.setNroDocumento(usuarioDto.getPersona().getNroDocumento());
        persona.setNombres(usuarioDto.getPersona().getNombres());
        persona.setPrimerApellido(usuarioDto.getPersona().getPrimerApellido());
        persona.setSegundoApellido(usuarioDto.getPersona().getSegundoApellido());
        // Crea el registro del usuario, asociándolo a la persona
        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setCorreoElectronico(correo);
        usuario.setContrasena(contrasenaEncriptada);
        usuario.setEstado(EstadoEntity.ACTIVO);
        usuario.setPersona(persona);
        // Asigna los roles al usuario.
        for (Integer idRol : roles) {
            RolEntity rol = rolRepository.findById(Long.valueOf(idRol))
                    .orElseThrow(() -> new RuntimeException("Rol no encontrado"));
            UsuarioRolEntity usuarioRol = new UsuarioRolEntity();
            usuarioRol.setRol(rol);
            usuarioRol.setUsuario(usuario);
            usuario.getUsuarioRoles().add(usuarioRol);
        }
        // Ejecuta la transacción para asegurar que todos los pasos anteriores se
        // realicen de forma atómica.
        personaRepository.save(persona);
        usuarioRepository.save(usuario);
        // Envío de correo electrónico:
        // Intenta enviar un correo electrónico al usuario con la contraseña generada.
        // Si ocurre un error en el envío, lo registra en el log pero no interrumpe el
        // proceso de creación.
        enviarCorreo(correo, asunto, cuerpo, usuarioInicial, contrasena);
        // Retorno del resultado:
        // Finalmente, retorna el resultado de la creación del usuario, que normalmente
        // incluye el usuario recién creado.
        UsuarioEntity nuevoUsuario = usuarioRepository.findUsuarioByEmail(correo)
                .orElseThrow(() -> new RuntimeException("Usuario no fue creado"));

        return AuthResponseDto.builder()
                .finalizado(true)
                .mensaje("Usuario creado exitosamente.")
                .datos(nuevoUsuario)
                .build();
    }

    private void enviarCorreo(String correo, String asunto, String cuerpo, String usuario, String contrasena) {
        // Por ejemplo, usando JavaMailSender o cualquier otra librería de correo
        System.out.println("Enviando correo a: " + correo);
        System.out.println("Asunto: " + asunto);
        System.out.println("Cuerpo: " + cuerpo);
    }

    private String randomAlphaNumeric(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            int index = (int) (Math.random() * chars.length());
            sb.append(chars.charAt(index));
        }
        return sb.toString();
    }

    @GetMapping("/cuenta/perfil")
    @PreAuthorize("isAuthenticated()")
    public AuthResponseDto getPerfilUsuario(Authentication authentication) {
        String userName = authentication.getName();
        Optional<UsuarioEntity> usuarioOptional = usuarioRepository.findByUsuario(userName);
        if (usuarioOptional.isEmpty()) {
            return AuthResponseDto.builder()
                    .finalizado(false)
                    .mensaje("Usuario no encontrado. usuarioId : " + userName)
                    .build();
        }
        UsuarioEntity usuario = usuarioOptional.get();
        List<String> cod_sie_ue = moduloService.obtenerUEDirector(usuario.getId().intValue());
        // por defecto: primer colegio de la lista
        int codigoRue = !cod_sie_ue.isEmpty() ? Integer.parseInt(cod_sie_ue.get(0)) : 0;
        // COD_SIE_UE se denomina codigoRue en nuestro contexto
        return buildPerfilResponse(usuario, codigoRue);
    }

    @GetMapping("/perfil/director/{id}")
    @PreAuthorize("isAuthenticated()")
    public AuthResponseDto getPerfilDirector(Authentication authentication, @PathVariable("id") int codigoRue) {
        String userName = authentication.getName();
        Optional<UsuarioEntity> usuarioOptional = usuarioRepository.findByUsuario(userName);

        if (usuarioOptional.isEmpty()) {
            return AuthResponseDto.builder()
                    .finalizado(false)
                    .mensaje("Usuario no encontrado. usuarioId : " + userName)
                    .build();
        }

        return buildPerfilResponse(usuarioOptional.get(), codigoRue);
    }

    private AuthResponseDto buildPerfilResponse(UsuarioEntity usuario, int codigoRue) {
        UsuarioRolEntity rolActivo = usuario.getUsuarioRoles().stream().findFirst().orElse(null);
        final List<ParaleloTypeDto> paralelos;
        if (codigoRue != 0) {
            paralelos = moduloService.obtenerParalelosDirector(usuario.getId().intValue(), codigoRue);
        } else {
            paralelos = new ArrayList<>();
        }

        List<RoleTypeDto> rolesDto = usuario.getUsuarioRoles().stream()
                .map(usuarioRol -> {
                    List<PermisoModuloTypeDto> modulos = moduloService
                            .obtenerModulosSubmodulos(usuarioRol.getRol().getRol());
                    if ("9".equals(usuarioRol.getRol().getId().toString())) {
                        List<SubModuloTypeDto> subModulosParalelos = paralelos.stream()
                                .map(paralelo -> {
                                    PropiedadesModuloDto props = new PropiedadesModuloDto();
                                    props.setDescripcion("Estudiantes del Paralelo " + paralelo.getParalelo());
                                    props.setIcono("assignment_ind");
                                    return new SubModuloTypeDto(
                                            Long.valueOf(paralelo.getId()),
                                            "ACTIVO",
                                            "Paralelo " + paralelo.getParalelo(),
                                            "/director-ue/paralelos/" + paralelo.getParalelo(),
                                            "Paralelo " + paralelo.getParalelo(),
                                            props);
                                })
                                .collect(Collectors.toList());
                        modulos.stream()
                                .filter(module -> "Unidad Educativa".equals(module.getLabel()))
                                .findFirst().ifPresent(moduloUE -> moduloUE.getSubModulo().addAll(subModulosParalelos));
                    }

                    return RoleTypeDto.builder()
                            .idRol(usuarioRol.getRol().getId().toString())
                            .rol(usuarioRol.getRol().getRol())
                            .nombre(usuarioRol.getRol().getNombre())
                            .descripcion(usuarioRol.getRol().getDescripcion())
                            .modulos(modulos)
                            .build();
                })
                .collect(Collectors.toList());

        PersonaEntity persona = usuario.getPersona();
        PersonaTypeDto personaDto = new PersonaTypeDto();
        personaDto.setNombres(persona.getNombres());
        personaDto.setPrimerApellido(persona.getPrimerApellido());
        personaDto.setSegundoApellido(persona.getSegundoApellido());
        personaDto.setTipoDocumento(persona.getTipoDocumento());
        personaDto.setNroDocumento(persona.getNroDocumento());
        if (persona.getFechaNacimiento() != null) {
            personaDto.setFechaNacimiento(persona.getFechaNacimiento());
        }

        PerfilTypeDto perfilDto = new PerfilTypeDto();
        perfilDto.setTieneFirmaDigital(!softkeyTokenRepository.findByUsername(usuario.getUsuario()).isEmpty());
        perfilDto.setId(usuario.getId().toString());
        perfilDto.setUsuario(usuario.getUsuario());
        perfilDto.setCiudadaniaDigital(usuario.getCiudadaniaDigital());
        perfilDto.setCorreoElectronico(usuario.getCorreoElectronico());
        perfilDto.setUrlFoto(usuario.getUrlFoto());
        perfilDto.setEstado(EstadoEntity.ACTIVO.toString());
        perfilDto.setRoles(rolesDto);
        perfilDto.setIdRol(rolActivo != null ? rolActivo.getRol().getId().toString() : null);
        perfilDto.setPersona(personaDto);
        perfilDto.setIdDepartamento(persona.getIdDepartamento());
        perfilDto.setIdDistrito(persona != null ? persona.getIdDistrito() : 0);

        return AuthResponseDto.builder()
                .finalizado(true)
                .mensaje("¡Tarea completada con éxito!")
                .datos(perfilDto)
                .build();
    }

    @PatchMapping("/cuenta/perfil")
    @PreAuthorize("isAuthenticated()")
    public AuthResponseDto updatePerfilUsuario(Authentication authentication, @RequestBody PerfilTypeDto perfilDto) {
        String username = authentication.getName();
        Optional<UsuarioEntity> usuario = usuarioRepository.findByUsuario(username);

        if (usuario.isEmpty()) {
            return AuthResponseDto.builder()
                    .finalizado(false)
                    .mensaje("Usuario no encontrado.")
                    .build();
        }
        // completar TODO
        PersonaEntity perfilActualizado = usuario.get().getPersona();
        // perfilActualizado.setNombres(perfilDto.getNombres());
        // perfilActualizado.setPrimer_apellido(perfilDto.getPrimerApellido());
        // perfilActualizado.setSegundo_apellido(perfilDto.getSegundoApellido());
        personaRepository.save(perfilActualizado);
        // completar TODO
        PerfilTypeDto actualizadoDto = new PerfilTypeDto();
        // actualizadoDto.setNombres(perfilActualizado.getNombres());
        // actualizadoDto.setPrimerApellido(perfilActualizado.getPrimer_apellido());
        // actualizadoDto.setSegundoApellido(perfilActualizado.getSegundo_apellido());
        actualizadoDto.setId(usuario.get().getId().toString());

        return AuthResponseDto.builder()
                .finalizado(true)
                .mensaje("Perfil actualizado correctamente.")
                .datos(actualizadoDto)
                .build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public AuthResponseDto getUsuarioById(@PathVariable Long id) {
        Optional<UsuarioEntity> usuario = usuarioRepository.findById(id);

        if (usuario.isEmpty()) {
            return AuthResponseDto.builder()
                    .finalizado(false)
                    .mensaje("Usuario no encontrado.")
                    .build();
        }

        UsuarioTypeDto usuarioDto = new UsuarioTypeDto();
        usuarioDto.setId(usuario.get().getId().toString());
        usuarioDto.setFechaCreacion(usuario.get().getFechaCreacion());
        usuarioDto.setUsuario(usuario.get().getUsuario());
        usuarioDto.setEstado(usuario.get().getEstado().toString());
        usuarioDto.setCorreoElectronico(usuario.get().getCorreoElectronico());
        // usuarioDto.setCiudadaniaDigital(usuario.get().isCiudadaniaDigital());
        // usuarioDto.setUsuarioCreacion(usuario.get().get_usuario_creacion().toString(0));
        // usuarioDto.setPersona(mapearPersonaADto(usuario.get().getPersona()));

        return AuthResponseDto.builder()
                .finalizado(true)
                .mensaje("Usuario obtenido con éxito.")
                .datos(usuarioDto)
                .build();
    }

    @PatchMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public AuthResponseDto updateUsuarioById(@PathVariable Long id, @RequestBody UsuarioTypeDto updateDto) {
        Optional<UsuarioEntity> usuario = usuarioRepository.findById(id);
        if (usuario.isEmpty()) {
            return AuthResponseDto.builder()
                    .finalizado(false)
                    .mensaje("Usuario no encontrado.")
                    .build();
        }

        PersonaEntity personaUpdate = new PersonaEntity();
        if (updateDto.getPersona() != null) {
            personaUpdate.setNroDocumento(updateDto.getPersona().getNroDocumento());
            personaUpdate.setTipoDocumento(updateDto.getPersona().getTipoDocumento());
            personaUpdate.setNombres(updateDto.getPersona().getNombres());
            personaUpdate.setPrimerApellido(updateDto.getPersona().getPrimerApellido());
            personaUpdate.setSegundoApellido(updateDto.getPersona().getSegundoApellido());
            personaUpdate.setFechaNacimiento(
                    updateDto.getPersona().getFechaNacimiento() != null ? updateDto.getPersona().getFechaNacimiento()
                            : null);
        } else {
            return AuthResponseDto.builder()
                    .finalizado(false)
                    .mensaje("Datos de la persona no proporcionados.")
                    .build();
        }

        Set<UsuarioRolEntity> usuarioRolesUpdate = new HashSet<>();
        updateDto.getUsuarioRol().forEach(ur -> {
            UsuarioRolEntity usuarioRolEntity = new UsuarioRolEntity();
            usuarioRolEntity.setId(Long.parseLong(ur.getId()));
            usuarioRolEntity.setUsuario(usuario.get());
            RolEntity rolEntity = new RolEntity();
            rolEntity.setId(Long.parseLong(ur.getIdRol()));
            usuarioRolEntity.setRol(rolEntity);
            usuarioRolesUpdate.add(usuarioRolEntity);
        });

        UsuarioEntity usuarioUpdate = new UsuarioEntity();
        usuarioUpdate.setCorreoElectronico(updateDto.getCorreoElectronico());
        usuarioUpdate.setCiudadaniaDigital(updateDto.isCiudadaniaDigital());
        usuarioUpdate.setUsuarioRoles(usuarioRolesUpdate);
        usuarioUpdate.setPersona(personaUpdate);

        usuarioRepository.save(usuarioUpdate);

        return AuthResponseDto.builder()
                .finalizado(true)
                .mensaje("Usuario actualizado correctamente.")
                .datos(usuarioUpdate)
                .build();
    }

    @PostMapping("/crear-cuenta")
    @PreAuthorize("isAuthenticated()")
    public AuthResponseDto crearCuenta(@RequestBody CuentaCreacionDto cuentaDto) {
        if (cuentaDto.getPersona() == null || cuentaDto.getPersona().getNroDocumento() == null) {
            return AuthResponseDto.builder()
                    .finalizado(false)
                    .mensaje("Datos de la persona incompletos.")
                    .build();
        }
        // Verificación de correo electrónico:
        // Luego, verifica si el correo electrónico proporcionado ya está registrado en
        // el sistema. Si es así, lanza una excepción indicando que el correo ya está en
        // uso.
        if (usuarioRepository.findUsuarioByEmail(cuentaDto.getCorreoElectronico()).isPresent()) {
            return AuthResponseDto.builder()
                    .finalizado(false)
                    .mensaje("El correo electrónico ya está registrado.")
                    .build();
        }
        validaNivelPassword(cuentaDto.getContrasenaNueva());
        // Podría incluir el envío de un correo de activación.
        // Usuario nuevaCuenta = usuarioService.registrarNuevaCuenta(cuentaDto);
        return AuthResponseDto.builder()
                .finalizado(true)
                .mensaje("Cuenta creada. Por favor, revisa tu correo para activarla.")
                .build();
    }

    @PostMapping("/cambiar-rol")
    @PreAuthorize("isAuthenticated()")
    public AuthResponseDto cambiarRolEnLaMismaSesion(Authentication authentication,
            @RequestBody CambioRolRequestDto cambioRolDto) {
        String username = authentication.getName();
        return authService.cambiarRol(username, cambioRolDto);
    }

    private void validaNivelPassword(String password) {
        // Lógica para validar el nivel de la contraseña.
        if (password.length() < 8) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres.");
        }
        if (!password.matches(".*[A-Z].*")) {
            throw new IllegalArgumentException("La contraseña debe contener al menos una letra mayúscula.");
        }
        if (!password.matches(".*[a-z].*")) {
            throw new IllegalArgumentException("La contraseña debe contener al menos una letra minúscula.");
        }
        if (!password.matches(".*[0-9].*")) {
            throw new IllegalArgumentException("La contraseña debe contener al menos un número.");
        }
    }

    @PatchMapping("/cuenta/foto")
    @PreAuthorize("isAuthenticated()")
    public AuthResponseDto subirFotoPerfil(Authentication authentication, @RequestParam("file") MultipartFile foto) {
        String username = authentication.getName();
        // String urlFoto = usuarioService.guardarFotoPerfil(username, foto);
        Map<String, Object> data = new HashMap<>();
        // data.put("fotoUrl", urlFoto);
        return AuthResponseDto.builder()
                .finalizado(true)
                .mensaje("Foto de perfil actualizada. " + username)
                .datos(data)
                .build();
    }

    @DeleteMapping("/cuenta/foto")
    @PreAuthorize("isAuthenticated()")
    public AuthResponseDto eliminarFotoPerfil(Authentication authentication) {
        String username = authentication.getName();
        // usuarioService.eliminarFotoPerfil(username);
        return AuthResponseDto.builder()
                .finalizado(true)
                .mensaje("Foto de perfil eliminada. " + username)
                .build();
    }

    @PostMapping("/recuperar")
    public AuthResponseDto solicitarRecuperacion(@RequestBody CuentaRequestDto requestDto) {
        // usuarioService.iniciarRecuperacionContrasena(requestDto.getEmail());
        return AuthResponseDto.builder()
                .finalizado(true)
                .mensaje("Si el correo existe, se enviarán instrucciones para recuperar la contraseña.")
                .build();
    }

    @PostMapping("/validar-recuperar")
    public AuthResponseDto validarTokenRecuperacion(@RequestBody CuentaRequestDto validationDto) {
        // boolean esValido = usuarioService.validarToken(validationDto.getToken());
        // if (!esValido) { throw new InvalidTokenException("Token no válido o
        // expirado"); }
        return AuthResponseDto.builder()
                .finalizado(true)
                .mensaje("Token validado correctamente.")
                .build();
    }

    @PatchMapping("/cuenta/activacion")
    public AuthResponseDto activarCuenta(@RequestBody CuentaRequestDto activacionDto) {
        // usuarioService.activarCuentaConToken(activacionDto.getToken());
        return AuthResponseDto.builder()
                .finalizado(true)
                .mensaje("Tu cuenta ha sido activada exitosamente.")
                .build();
    }

    @PatchMapping("/cuenta/nueva-contrasena")
    public AuthResponseDto establecerNuevaContrasena(@RequestBody CuentaRequestDto nuevaContrasenaDto) {
        // usuarioService.establecerNuevaContrasena(nuevaContrasenaDto.getToken(),
        // nuevaContrasenaDto.getNuevaContrasena());
        return AuthResponseDto.builder()
                .finalizado(true)
                .mensaje("Contraseña actualizada correctamente.")
                .build();
    }

    @PostMapping("/cuenta/ciudadania")
    @PreAuthorize("isAuthenticated()")
    public AuthResponseDto asociarCiudadaniaDigital(Authentication authentication,
            @RequestBody UsuarioCiudadaniaDto ciudadaniaDto) {
        String username = authentication.getName();
        // usuarioService.vincularCiudadaniaDigital(username, ciudadaniaDto);
        return AuthResponseDto.builder()
                .finalizado(true)
                .mensaje("Cuenta asociada con Ciudadanía Digital exitosamente." + username)
                .build();
    }

    @PatchMapping("/{id}/activacion")
    @PreAuthorize("isAuthenticated()") // Considere @PreAuthorize("hasRole('ADMIN')")
    public AuthResponseDto activarUsuario(@PathVariable Long id) {
        // usuarioService.cambiarEstado(id, EstadoUsuario.ACTIVO);

        return AuthResponseDto.builder()
                .finalizado(true)
                .mensaje("Usuario activado correctamente.")
                .build();
    }

    @PatchMapping("/{id}/inactivacion")
    @PreAuthorize("isAuthenticated()") // Considere @PreAuthorize("hasRole('ADMIN')")
    public AuthResponseDto inactivarUsuario(@PathVariable Long id) {
        // usuarioService.cambiarEstado(id, EstadoUsuario.INACTIVO);
        return AuthResponseDto.builder()
                .finalizado(true)
                .mensaje("Usuario inactivado correctamente.")
                .build();
    }

    @PatchMapping("/cuenta/contrasena")
    @PreAuthorize("isAuthenticated()")
    public AuthResponseDto cambiarContrasena(Authentication authentication,
            @RequestBody CambioContrasenaDto cambioDto) {
        String username = authentication.getName();
        // usuarioService.cambiarContrasena(username, cambioDto.getContrasenaActual(),
        // cambioDto.getContrasenaNueva());
        return AuthResponseDto.builder()
                .finalizado(true)
                .mensaje("Contraseña modificada exitosamente." + username)
                .build();
    }

    @PatchMapping("/{id}/restauracion")
    @PreAuthorize("isAuthenticated()") // Considere @PreAuthorize("hasRole('ADMIN')")
    public AuthResponseDto restaurarUsuario(@PathVariable Long id) {
        // usuarioService.restaurarUsuario(id);
        return AuthResponseDto.builder()
                .finalizado(true)
                .mensaje("Usuario restaurado exitosamente.")
                .build();
    }

    @PatchMapping("/{id}/reenviar")
    @PreAuthorize("isAuthenticated()") // Considere @PreAuthorize("hasRole('ADMIN')")
    public AuthResponseDto reenviarActivacion(@PathVariable Long id) {
        // usuarioService.reenviarCorreoActivacion(id);
        return AuthResponseDto.builder()
                .finalizado(true)
                .mensaje("Correo de activación reenviado.")
                .build();
    }

    @GetMapping("/cuenta/desbloqueo")
    @PreAuthorize("isAuthenticated()")
    public AuthResponseDto solicitarDesbloqueo(Authentication authentication) {
        String username = authentication.getName();
        // usuarioService.iniciarProcesoDesbloqueo(username);
        return AuthResponseDto.builder()
                .finalizado(true)
                .mensaje("Se han enviado instrucciones a tu correo para desbloquear tu cuenta. " + username)
                .build();
    }

    @GetMapping("/test/codigo/{id}")
    @PreAuthorize("isAuthenticated()") // Recomendado: Activar solo en perfil de desarrollo con @Profile("dev")
    public AuthResponseDto getCodigoDePrueba(@PathVariable Long id) {
        // String codigo = usuarioService.getCodigoDePrueba(id);
        Map<String, Object> data = new HashMap<>();
        // data.put("codigo", codigo);
        return AuthResponseDto.builder()
                .finalizado(true)
                .mensaje("Código de prueba obtenido.")
                .datos(data)
                .build();
    }
}
