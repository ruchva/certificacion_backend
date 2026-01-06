package com.minedu.planificacion.diploma.diploma_backend.infrastructure.config;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import javax.sql.DataSource;

import org.casbin.jcasbin.main.Enforcer;
import org.casbin.jcasbin.model.Model;
import org.casbin.jcasbin.persist.file_adapter.FilteredAdapter.Filter;
import org.casbin.adapter.JDBCAdapter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class CasbinConfig {

    @Autowired
    private DataSource dataSource;

    @Bean
    @Primary
    Enforcer enforcer() {

        try {
            // * Carga model.conf - compatibilidad para contenedores
            ClassLoader cl = Thread.currentThread().getContextClassLoader();
            InputStream modelStream = cl.getResourceAsStream("model.conf");
            if (modelStream == null) {
                throw new IllegalStateException("model.conf no encontrado en classpath");
            }
            String modelText = new String(modelStream.readAllBytes(), StandardCharsets.UTF_8);
            Model model = new Model();
            model.loadModelFromText(modelText);
            
            JDBCAdapter adapter = new JDBCAdapter(dataSource,
                        true,
                        "casbin_rule",
                        true);
            Enforcer enforcer = new Enforcer(model, adapter);
            Filter filter = new Filter();
            filter.g = new String[] { "", "", "", "backend" }; // Filtrar por dominio "backend"
            enforcer.loadFilteredPolicy(filter);
            return enforcer;

        } catch (Exception e) {
            throw new RuntimeException("Error al inicializar Casbin Enforcer", e);
        }

    }
}
