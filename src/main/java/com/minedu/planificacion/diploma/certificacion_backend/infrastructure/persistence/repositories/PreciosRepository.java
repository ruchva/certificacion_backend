package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PreciosRepository {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    public List<Map<String, Object>> lista() {
        String sql = """
                select
                p.id_precio as id_precio,
                p.nombre_precio as nombre_precio,
                p.precio as precio,
                p.moneda as moneda,
                p.moneda_abreviatura as moneda_abreviatura,
                p.descripcion as descripcion,
                P.fecha_creacion as fecha_creacion,
                P.estado as estado
                from servicios.precios p
                where p.estado = true;
                """;

        return jdbcTemplate.queryForList(sql);
    }

    public Map<String, Object> insert(String nombrePrecio, BigDecimal precio, String moneda, String monedaAbreviatura,
            String descripcion) {
        String sql = """
                insert into servicios.precios (nombre_precio, precio, moneda, moneda_abreviatura, descripcion)
                values(?, ?, ?, ?, ?)
                returning
                id_precio,
                nombre_precio,
                precio,
                moneda,
                moneda_abreviatura,
                descripcion,
                estado
                """;

        return jdbcTemplate.queryForMap(sql, nombrePrecio, precio, moneda, monedaAbreviatura, descripcion);
    }

    public Map<String, Object> update(Long idPrecio, String nombrePrecio, BigDecimal precio, String moneda,
            String monedaAbreviatura, String descripcion) {
        String sql = """
                update servicios.precios
                set
                nombre_precio = ?,
                precio = ?,
                moneda = ?,
                moneda_abreviatura = ?,
                descripcion = ?
                where id_precio = ?
                returning
                id_precio,
                nombre_precio,
                precio,
                moneda,
                moneda_abreviatura,
                descripcion,
                estado
                """;

        return jdbcTemplate.queryForMap(sql, nombrePrecio, precio, moneda, monedaAbreviatura, descripcion, idPrecio);
    }

    public Map<String, Object> delete(Long idPrecio) {
        String sql = """
                update servicios.precios
                set estado = false
                where id_precio = ?
                returning
                id_precio,
                nombre_precio,
                precio,
                moneda,
                moneda_abreviatura,
                descripcion,
                estado
                """;

        return jdbcTemplate.queryForMap(sql, idPrecio);
    }
}
