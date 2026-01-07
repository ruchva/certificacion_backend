package com.minedu.planificacion.diploma.diploma_backend.infrastructure.config;

import java.util.Arrays;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minedu.planificacion.diploma.diploma_backend.application.services.ModuloService;
import com.minedu.planificacion.diploma.diploma_backend.application.services.impl.JwtServiceImpl;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.PersonaRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.SoftkeyTokenRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.UsuarioRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.security.filter.CasbinInterceptor;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.security.filter.JwtAuthenticationFilter;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.security.filter.JwtValidationFilter;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.security.filter.StaticTokenFilter;

@EnableMethodSecurity
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private AuthenticationConfiguration authenticationConfiguration;

    @Autowired
    private CasbinInterceptor casbinInterceptor;

    @Autowired
    private AppConfig appConfig;

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    AuthenticationManager authenticationManager() throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http,
                                    UsuarioRepository usuarioRepository,
                                    PersonaRepository personaRepository,
                                    SoftkeyTokenRepository softkeyTokenRepository,
                                    ModuloService moduloService,
                                    JwtServiceImpl jwtUtil,
                                    ObjectMapper objectMapper) throws Exception {
        // *.1 instancia el filtro de autenticación para asignarle una URL de proceso específica.
        JwtAuthenticationFilter jwtAuthenticationFilter
                    = new JwtAuthenticationFilter(authenticationManager(),
                                    usuarioRepository,
                                    personaRepository,
                                    softkeyTokenRepository,
                                    moduloService,
                                    jwtUtil,
                                    objectMapper);
        jwtAuthenticationFilter.setFilterProcessesUrl("/api/auth");

        // *.2 Configuración de seguridad HTTP
        http.authorizeHttpRequests(authz -> authz
                    // * endpoints publicos
                    .requestMatchers(
            "/api/estado",
                        "/api/auth",
                        "/api/login",
                        "/ws-diplomas/**",
                        "/api/verificacion/**",
                        "/api/debug/**",
                        "/swagger-ui/**",
                        "/v3/api-docs/**",
                        "/api/servicios",
                        "/api/nacionalidad-tipo",
                        "/api/precios",
                        "/api/solicitudes"
                    ).permitAll()
                    // * endpoints del worker, protegido por token estático
                    .requestMatchers("/api/worker/**").hasAuthority("ROLE_WORKER")
                    .requestMatchers("/api/worker/documentos/**").hasAuthority("ROLE_WORKER")

                    // * endpoints para usuarios autenticados
                    .requestMatchers("/api/autorizacion/**").authenticated()
                    .requestMatchers("/api/diplomas/**").authenticated()
                    .requestMatchers("/api/usuarios/**").authenticated()
                    .requestMatchers("/api/recursos/**").authenticated()
                    .requestMatchers("/api/periodo/**").authenticated()
                    .requestMatchers("/api/parametros/**").authenticated()
                    .requestMatchers("/api/operativo/**").authenticated()
                    .requestMatchers("/api/estudiantes/**").authenticated()
                    .requestMatchers("/api/bandejas/**").authenticated()
                    .requestMatchers("/api/unidades-educativas/**").authenticated()
                    .requestMatchers("/api/ubicaciones/**").authenticated()
                    .requestMatchers("/api/queue/**").authenticated()
                    .requestMatchers("/api/estadisticas/**").authenticated()
                    .requestMatchers("/api/documentos/**").authenticated()
                    .requestMatchers("/api/sincronizar/**").authenticated()
                    .anyRequest().authenticated())
            .addFilter(jwtAuthenticationFilter)
            .addFilterAfter(new JwtValidationFilter(authenticationManager()), JwtAuthenticationFilter.class)
            .addFilterBefore(new StaticTokenFilter(appConfig.getToken()), JwtValidationFilter.class)
            .csrf(config -> config.disable())
            .sessionManagement(management -> management.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .cors(cors -> cors.configurationSource(configurationSource()));
        return http.build();
    }

    @Bean
    CorsConfigurationSource configurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(Arrays.asList("*"));
        config.setAllowedOrigins(Arrays.asList("http://100.0.102.147:3001"));
        config.setAllowedMethods(Arrays.asList("POST", "GET", "PUT", "DELETE"));
        config.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    FilterRegistrationBean<CorsFilter> corsFilter() {
        FilterRegistrationBean<CorsFilter> corsBean = new FilterRegistrationBean<>(
                new CorsFilter(this.configurationSource()));
        corsBean.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return corsBean;
    }

    // ! INTERCEPTOR CASBIN
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(casbinInterceptor)
            .addPathPatterns("/api/**") // * todos los endpoint
            .excludePathPatterns(
                "/api/worker/**",
                "/api/auth",
                "/api/login",
                "/api/estado",
                "/api/servicios",
                "/api/nacionalidad-tipo",
                "/api/precios",
                "/api/solicitudes"
        );// * excluye publicos
    }
}
