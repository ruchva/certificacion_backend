--esquema usuarios
CREATE SCHEMA IF NOT EXISTS usuarios AUTHORIZATION postgres;

CREATE TABLE usuarios.usuarios (
	_estado varchar(30) NOT NULL,
	_transaccion varchar(30) NOT NULL,
	_usuario_creacion int8 NOT NULL,
	_fecha_creacion timestamp DEFAULT now() NOT NULL,
	_usuario_modificacion int8 NULL,
	_fecha_modificacion timestamp DEFAULT now() NULL,
	id serial4 NOT NULL,
	usuario varchar(50) NOT NULL,
	contrasena varchar(255) NOT NULL,
	ciudadania_digital bool DEFAULT false NOT NULL,
	correo_electronico varchar NULL,
	intentos int4 DEFAULT 0 NOT NULL,
	codigo_desbloqueo varchar(100) NULL,
	codigo_recuperacion varchar(100) NULL,
	codigo_transaccion varchar(100) NULL,
	codigo_activacion varchar(100) NULL,
	fecha_bloqueo timestamp NULL,
	url_foto varchar NULL,
	id_persona int8 NOT NULL,
	CONSTRAINT "CHK_b86f9009275cfc1b237eba3c47" CHECK (((_estado)::text = ANY (ARRAY[('ACTIVO'::character varying)::text, ('INACTIVO'::character varying)::text, ('CREADO'::character varying)::text, ('PENDIENTE'::character varying)::text]))),
	CONSTRAINT "PK_d7281c63c176e152e4c531594a8" PRIMARY KEY (id),
	CONSTRAINT "UQ_0790a401b9d234fa921e9aa1777" UNIQUE (usuario)
);
CREATE INDEX "IDX_36cfdee58d872216c8b3459f28" ON usuarios.usuarios USING btree (codigo_recuperacion);
CREATE INDEX "IDX_3b6f33f6db6db2d4e658ecd4d5" ON usuarios.usuarios USING btree (codigo_transaccion);
CREATE INDEX "IDX_456af1be360cf169e437da4f57" ON usuarios.usuarios USING btree (codigo_desbloqueo);
CREATE INDEX "IDX_bf266c21a9837e1a2d88646d09" ON usuarios.usuarios USING btree (codigo_activacion);
CREATE INDEX idx_usuarios_correo ON usuarios.usuarios USING btree (correo_electronico);
CREATE INDEX idx_usuarios_estado_usuario ON usuarios.usuarios USING btree (_estado, usuario);
CREATE INDEX idx_usuarios_persona ON usuarios.usuarios USING btree (id_persona);
CREATE INDEX idx_usuarios_usuario ON usuarios.usuarios USING btree (usuario);

CREATE TABLE usuarios.roles (
	_estado varchar(30) NOT NULL,
	_transaccion varchar(30) NOT NULL,
	_usuario_creacion int8 NOT NULL,
	_fecha_creacion timestamp DEFAULT now() NOT NULL,
	_usuario_modificacion int8 NULL,
	_fecha_modificacion timestamp DEFAULT now() NULL,
	id bigserial NOT NULL,
	rol varchar(50) NOT NULL,
	nombre varchar(100) NOT NULL,
	descripcion varchar(255) NOT NULL,
	CONSTRAINT "CHK_7e56801a11afa1820594d681e8" CHECK (((_estado)::text = ANY (ARRAY[('ACTIVO'::character varying)::text, ('INACTIVO'::character varying)::text]))),
	CONSTRAINT "PK_c1433d71a4838793a49dcad46ab" PRIMARY KEY (id),
	CONSTRAINT "UQ_e9355d00b489aef35a3dbb5ea79" UNIQUE (rol)
);
CREATE INDEX idx_roles_estado ON usuarios.roles USING btree (_estado);
CREATE INDEX idx_roles_nombre ON usuarios.roles USING btree (nombre);

CREATE TABLE usuarios.usuarios_roles (
	_estado varchar(30) NOT NULL,
	_transaccion varchar(30) NOT NULL,
	_usuario_creacion int8 NOT NULL,
	_fecha_creacion timestamp DEFAULT now() NOT NULL,
	_usuario_modificacion int8 NULL,
	_fecha_modificacion timestamp DEFAULT now() NULL,
	id bigserial NOT NULL,
	id_rol int8 NOT NULL,
	id_usuario int8 NOT NULL,
	CONSTRAINT "CHK_1d395c40701d7e78396c3fb6f1" CHECK (((_estado)::text = ANY (ARRAY[('ACTIVO'::character varying)::text, ('INACTIVO'::character varying)::text]))),
	CONSTRAINT "PK_28de221731be7761ba1b165df08" PRIMARY KEY (id),
	CONSTRAINT "FK_c658b8c0773fc6a78fcd295878d" FOREIGN KEY (id_rol) REFERENCES usuarios.roles(id),
	CONSTRAINT "FK_fff4c9f548a476cc170128314dc" FOREIGN KEY (id_usuario) REFERENCES usuarios.usuarios(id)
);
CREATE INDEX idx_usuarios_roles_rol ON usuarios.usuarios_roles USING btree (id_rol);
CREATE INDEX idx_usuarios_roles_usuario ON usuarios.usuarios_roles USING btree (id_usuario);
CREATE INDEX idx_usuarios_roles_usuario_estado ON usuarios.usuarios_roles USING btree (id_usuario, _estado);

CREATE TABLE usuarios.personas (
	_estado varchar(30) NOT NULL,
	_transaccion varchar(30) NOT NULL,
	_usuario_creacion int8 NOT NULL,
	_fecha_creacion timestamp DEFAULT now() NOT NULL,
	_usuario_modificacion int8 NULL,
	_fecha_modificacion timestamp DEFAULT now() NULL,
	id bigserial NOT NULL,
	nombres varchar(100) NULL,
	primer_apellido varchar(100) NULL,
	segundo_apellido varchar(100) NULL,
	tipo_documento varchar(15) DEFAULT 'CI'::character varying NOT NULL,
	tipo_documento_otro varchar(50) NULL,
	nro_documento varchar(50) NOT NULL,
	fecha_nacimiento date NULL,
	telefono varchar(50) NULL,
	genero varchar(15) NULL,
	observacion varchar(255) NULL,
	uuid_ciudadano uuid NULL,
	id_departamento int4 NULL,
	id_distrito int4 NULL,
	correo varchar(40) NULL,
	CONSTRAINT "CHK_5bf623e988eda9f1ee56b49581" CHECK (((_estado)::text = ANY (ARRAY[('ACTIVO'::character varying)::text, ('INACTIVO'::character varying)::text]))),
	CONSTRAINT "CHK_762e4eaa6cf745f33298dfbd4c" CHECK (((tipo_documento)::text = ANY (ARRAY[('CI'::character varying)::text, ('PASAPORTE'::character varying)::text, ('OTRO'::character varying)::text]))),
	CONSTRAINT "CHK_cf88805ad4a3aec7b9e04bbc58" CHECK (((genero)::text = ANY (ARRAY[('M'::character varying)::text, ('F'::character varying)::text, ('OTRO'::character varying)::text]))),
	CONSTRAINT "PK_714aa5d028f8f3e6645e971cecd" PRIMARY KEY (id)
);
CREATE INDEX idx_personas_doc ON usuarios.personas USING btree (nro_documento);
CREATE INDEX idx_personas_estado ON usuarios.personas USING btree (_estado);
CREATE INDEX idx_personas_nombre ON usuarios.personas USING btree (nombres, primer_apellido, segundo_apellido);
CREATE INDEX idx_personas_tipo_doc ON usuarios.personas USING btree (tipo_documento);
CREATE INDEX idx_personas_tipo_nro ON usuarios.personas USING btree (tipo_documento, nro_documento);
CREATE INDEX idx_personas_uuid ON usuarios.personas USING btree (uuid_ciudadano);

CREATE TABLE usuarios.modulos (
	_estado varchar(30) NOT NULL,
	_transaccion varchar(30) NOT NULL,
	_usuario_creacion int8 NOT NULL,
	_fecha_creacion timestamp DEFAULT now() NOT NULL,
	_usuario_modificacion int8 NULL,
	_fecha_modificacion timestamp DEFAULT now() NULL,
	id bigserial NOT NULL,
	"label" varchar(50) NOT NULL,
	url varchar(50) NOT NULL,
	nombre varchar(50) NOT NULL,
	propiedades jsonb NOT NULL,
	id_modulo int8 NULL,
	CONSTRAINT "CHK_6e5c7c292e38b5d7cdc9217557" CHECK (((_estado)::text = ANY (ARRAY[('ACTIVO'::character varying)::text, ('INACTIVO'::character varying)::text]))),
	CONSTRAINT "PK_ba8d97b7acc232a928b1d686c5f" PRIMARY KEY (id),
	CONSTRAINT "UQ_90425c1640c0d15e56835cb0dc6" UNIQUE (url),
	CONSTRAINT "FK_68ad50fa332064a72e31fcdf87a" FOREIGN KEY (id_modulo) REFERENCES usuarios.modulos(id)
);
CREATE INDEX idx_modulos_estado ON usuarios.modulos USING btree (_estado);
CREATE INDEX idx_modulos_nombre ON usuarios.modulos USING btree (nombre);
CREATE INDEX idx_modulos_padre ON usuarios.modulos USING btree (id_modulo);

CREATE TABLE usuarios.casbin_rule (
	id serial4 NOT NULL,
	ptype varchar NULL,
	v0 varchar NULL,
	v1 varchar NULL,
	v2 varchar NULL,
	v3 varchar NULL,
	v4 varchar NULL,
	v5 varchar NULL,
	v6 varchar NULL,
	CONSTRAINT "PK_e147354d31e2748a3a5da5e3060" PRIMARY KEY (id)
);
CREATE INDEX idx_casbin_ptype ON usuarios.casbin_rule USING btree (ptype);
CREATE INDEX idx_casbin_ptype_v0_v1 ON usuarios.casbin_rule USING btree (ptype, v0, v1);
CREATE INDEX idx_casbin_v0 ON usuarios.casbin_rule USING btree (v0);
CREATE INDEX idx_casbin_v1 ON usuarios.casbin_rule USING btree (v1);

CREATE TABLE usuarios.refresh_tokens (
	id varchar NOT NULL,
	grant_id varchar NOT NULL,
	iat timestamp NOT NULL,
	expires_at timestamp NOT NULL,
	is_revoked bool NOT NULL,
	"data" jsonb NOT NULL,
	CONSTRAINT "PK_7d8bee0204106019488c4c50ffa" PRIMARY KEY (id)
);
CREATE INDEX idx_tokens_expiration ON usuarios.refresh_tokens USING btree (expires_at);
CREATE INDEX idx_tokens_grant ON usuarios.refresh_tokens USING btree (grant_id);
CREATE INDEX idx_tokens_revoked ON usuarios.refresh_tokens USING btree (is_revoked);


--esquema parametricas
CREATE SCHEMA IF NOT EXISTS parametricas AUTHORIZATION postgres;

CREATE TABLE parametricas.formato (
	_estado varchar(50) NULL,
	_transaccion varchar(50) NULL,
	_usuario_creacion int4 NULL,
	_fecha_creacion varchar(50) NULL,
	_usuario_modificacion varchar(50) NULL,
	_fecha_modificacion varchar(50) NULL,
	id int4 NULL,
	codigo varchar(50) NULL,
	nombre varchar(50) NULL,
	grupo varchar(50) NULL,
	descripcion varchar(50) NULL
);


--esquema operativo
CREATE SCHEMA IF NOT EXISTS operativo AUTHORIZATION postgres;

CREATE TABLE operativo.departamentos (
	id_departamento serial4 NOT NULL,
	nombre_departamento varchar(255) NOT NULL,
	sigla varchar NULL,
	CONSTRAINT departamentos_pkey PRIMARY KEY (id_departamento)
);

CREATE TABLE operativo.distritos (
	id_distrito serial4 NOT NULL,
	nombre_distrito varchar(255) NOT NULL,
	id_departamento int4 NOT NULL,
	CONSTRAINT distritos_pkey PRIMARY KEY (id_distrito),
	CONSTRAINT fk_departamento FOREIGN KEY (id_departamento) REFERENCES operativo.departamentos(id_departamento) ON DELETE CASCADE
);
CREATE INDEX idx_distritos_departamento ON operativo.distritos (id_departamento);

CREATE TABLE operativo.unidades_educativas (
	id_unidad_educativa serial4 NOT NULL,
	nombre varchar(255) NOT NULL,
	direccion text NULL,
	id_distrito int4 NOT NULL,
	cod_sie_ue int4 NOT NULL,
	CONSTRAINT colegios_cod_sie_ue_key UNIQUE (cod_sie_ue),
	CONSTRAINT unidades_educativas_pkey PRIMARY KEY (id_unidad_educativa),
	CONSTRAINT fk_distrito FOREIGN KEY (id_distrito) REFERENCES operativo.distritos(id_distrito) ON DELETE CASCADE
);
CREATE INDEX idx_ue_cod_sie ON operativo.unidades_educativas (cod_sie_ue);
CREATE INDEX idx_ue_distrito ON operativo.unidades_educativas (id_distrito);
CREATE INDEX idx_ue_distrito_sie ON operativo.unidades_educativas (id_distrito,cod_sie_ue);

CREATE TABLE operativo.estudiantes (
	id_estudiante serial4 NOT NULL,
	cod_sie_ue int4 NOT NULL,
	codigo_rude varchar(18) NOT NULL,
	ap_paterno varchar(255) NULL,
	ap_materno varchar(255) NULL,
	nombre varchar(255) NOT NULL,
	fecha_nacimiento date NOT NULL,
	genero varchar(20) NULL,
	ci varchar(20) NULL,
	ci_complemento varchar(10) NULL,
	dni varchar(20) NULL,
	email varchar(255) NULL,
	telefono varchar(20) NULL,
	direccion text NULL,
	id_unidad_educativa int4 NOT NULL,
	paralelo varchar(2) NOT NULL,
	estado_matricula varchar NULL,
	estado_proceso varchar NULL,
	provincia varchar NULL,
	localidad varchar NULL,
	pais int4 NULL,
	CONSTRAINT estudiantes_pkey PRIMARY KEY (id_estudiante),
	CONSTRAINT uq_estudiantes_rude2 UNIQUE (codigo_rude)
);
CREATE INDEX idx_estudiantes_estado ON operativo.estudiantes (estado_matricula);
CREATE INDEX idx_estudiantes_proceso ON operativo.estudiantes (estado_proceso);
CREATE INDEX idx_estudiantes_rude ON operativo.estudiantes (codigo_rude);
CREATE INDEX idx_estudiantes_sie ON operativo.estudiantes (cod_sie_ue);
CREATE INDEX idx_estudiantes_unidad ON operativo.estudiantes (id_unidad_educativa);


CREATE TABLE operativo.tramites (
	id_tramite serial4 NOT NULL,
	codigo_rude varchar(18) NOT NULL,
	estado varchar(50) DEFAULT true NOT NULL,
	fecha_registro date DEFAULT CURRENT_DATE NOT NULL,
	fecha_limite date NOT NULL,
	observacion int8 NULL,
	id_revisor int4 NULL,
	tipo_tramite varchar(10) NOT NULL,--1: Bachiller
	usuario_registro varchar(100) NULL,
	fecha_modificacion date NULL,
	usuario_modificacion varchar(100) NULL,
	CONSTRAINT tramites_pkey PRIMARY KEY (id_tramite)
);
CREATE INDEX idx_tramites_estado ON operativo.tramites (estado);
CREATE INDEX idx_tramites_estado_tipo ON operativo.tramites (estado,tipo_tramite);
CREATE INDEX idx_tramites_rude ON operativo.tramites (codigo_rude);
CREATE INDEX idx_tramites_rude_estado ON operativo.tramites (codigo_rude,estado);
CREATE INDEX idx_tramites_tipo ON operativo.tramites (tipo_tramite);

CREATE TABLE operativo.tramite_observaciones (
	id serial4 NOT NULL,
	id_tramite int4 NOT NULL,
	id_observacion int4 NOT NULL,
	descripcion_adicional varchar(255) NULL,
	fecha_registro timestamp DEFAULT CURRENT_TIMESTAMP NULL,
	usuario_registro varchar(100) NULL,
	estado bool NULL,
	CONSTRAINT tramite_observaciones_pkey PRIMARY KEY (id),
	CONSTRAINT fk_observacion FOREIGN KEY (id_observacion) REFERENCES operativo.observaciones(id) ON DELETE RESTRICT,
	CONSTRAINT fk_tramite FOREIGN KEY (id_tramite) REFERENCES operativo.tramites(id_tramite) ON DELETE CASCADE
);
CREATE INDEX idx_tramite_obs_fecha ON operativo.tramite_observaciones USING btree (fecha_registro DESC);
CREATE INDEX idx_tramite_obs_observacion ON operativo.tramite_observaciones USING btree (id_observacion);
CREATE INDEX idx_tramite_obs_tramite ON operativo.tramite_observaciones USING btree (id_tramite);

CREATE TABLE operativo.observaciones (
	id serial4 NOT NULL,
	tipo varchar(10) NOT NULL,
	glosa varchar(255) NOT NULL,
	CONSTRAINT observaciones_pkey PRIMARY KEY (id)
);

CREATE TABLE operativo.periodos (
	id serial4 NOT NULL,
	nombre varchar(255) NOT NULL,
	inicio varchar NOT NULL,
	fin varchar NOT NULL,
	estado bool DEFAULT false NULL,
	CONSTRAINT periodos_pkey PRIMARY KEY (id)
);

CREATE TABLE operativo.unidades_educativas_persona (
	id_unidad_educativa int4 NULL,
	id_usuario int4 NULL,
	id_persona int8 NULL,
	gestion int4 NULL
);
CREATE INDEX idx_ue_persona_ue ON operativo.unidades_educativas_persona USING btree (id_unidad_educativa);
CREATE INDEX idx_ue_persona_usuario_gestion ON operativo.unidades_educativas_persona USING btree (id_usuario, gestion);
CREATE INDEX idx_unidades_educativas_persona_usuario ON operativo.unidades_educativas_persona USING btree (id_usuario);

CREATE TABLE operativo.unidades_educativas_paralelos (
	id_unidad_educativa int4 NULL,
	cantidad_paralelos int4 NULL
);
CREATE INDEX idx_colegios_paralelos_codue ON operativo.unidades_educativas_paralelos USING btree (id_unidad_educativa);
CREATE INDEX idx_unidades_educativas_paralelos_ue ON operativo.unidades_educativas_paralelos USING btree (id_unidad_educativa);

CREATE TABLE operativo.departamentos_persona (
	id_departamento int4 NULL,
	id_usuario varchar NULL,
	id_persona varchar NULL
);

CREATE TABLE operativo.documentos_fisicos_estados_transiciones (
	id bigserial NOT NULL,
	estado_origen varchar(60) NOT NULL,
	estado_destino varchar(60) NOT NULL,
	habilitado bool DEFAULT true NOT NULL,
	CONSTRAINT documentos_fisicos_estados_transiciones_pkey PRIMARY KEY (id),
	CONSTRAINT uq_documentos_fisicos_estados_transiciones UNIQUE (estado_origen, estado_destino)
);

CREATE TABLE operativo.diploma_documentos (
	id_documento int4 DEFAULT nextval('operativo.estudiantes_documentos_id_documento_seq'::regclass) NOT NULL,
	codigo_rude varchar(18) NULL,
	tipo_documento varchar(100) NOT NULL,
	nombre_archivo varchar(255) NOT NULL,
	file_path varchar(500) NOT NULL,
	tipo_mime varchar(100) NULL,
	estado varchar(10) DEFAULT 'ACTIVO'::character varying NULL,
	fecha_upload timestamp DEFAULT CURRENT_TIMESTAMP NULL,
	fecha_actualizacion timestamp NULL,
	observaciones text NULL,
	id_usuario int4 NULL,
	usuario_rol varchar(50) NULL,
	CONSTRAINT estudiantes_documentos_pkey PRIMARY KEY (id_documento)
);
CREATE INDEX idx_estudiantes_documentos_estado ON operativo.diploma_documentos USING btree (estado);
CREATE INDEX idx_estudiantes_documentos_rude ON operativo.diploma_documentos USING btree (codigo_rude);
CREATE INDEX idx_estudiantes_documentos_tipo ON operativo.diploma_documentos USING btree (tipo_documento);
CREATE INDEX idx_estudiantes_documentos_tipo_estado ON operativo.diploma_documentos USING btree (tipo_documento, estado);

CREATE TABLE operativo.estudiantes_historial_academico (
	id int4 GENERATED ALWAYS AS IDENTITY( INCREMENT BY 1 MINVALUE 1 MAXVALUE 2147483647 START 1 CACHE 1 NO CYCLE) NOT NULL,
	codigo_rude varchar(20) NOT NULL,
	codigo_sie int4 NULL,
	distrito_educativo varchar(100) NULL,
	unidad_educativa varchar(150) NULL,
	escolaridad varchar(50) NULL,
	estado_matricula varchar(100) NULL,
	gestion int4 NULL,
	CONSTRAINT estudiantes_historial_academico_pkey PRIMARY KEY (id)
);
CREATE INDEX idx_historial_codigo_rude ON operativo.estudiantes_historial_academico USING btree (codigo_rude);
CREATE INDEX idx_historial_codigo_sie ON operativo.estudiantes_historial_academico USING btree (codigo_sie);
CREATE INDEX idx_historial_rude ON operativo.estudiantes_historial_academico USING btree (codigo_rude);
CREATE INDEX idx_historial_rude_gestion ON operativo.estudiantes_historial_academico USING btree (codigo_rude, gestion);
CREATE INDEX idx_historial_sie ON operativo.estudiantes_historial_academico USING btree (codigo_sie);
CREATE INDEX idx_historial_sie_gestion ON operativo.estudiantes_historial_academico USING btree (codigo_sie, gestion);

CREATE TABLE operativo.tramites_historial (
	id_historial serial4 NOT NULL,
	id_tramite int4 NOT NULL,
	codigo_rude varchar(18) NULL,
	estado varchar(50) NULL,
	fecha_registro date NULL,
	fecha_limite date NULL,
	observacion int8 NULL,
	id_revisor int4 NULL,
	tipo_tramite varchar(10) NULL,
	usuario_registro varchar(100) NULL,
	fecha_modificacion date NULL,
	usuario_modificacion varchar(100) NULL,
	tipo_evento varchar(10) NOT NULL,
	fecha_evento timestamp DEFAULT CURRENT_TIMESTAMP NOT NULL,
	usuario_evento varchar(100) NULL,
	datos_anteriores jsonb NULL,
	CONSTRAINT tramites_historial_pkey PRIMARY KEY (id_historial)
);

CREATE TABLE operativo.documentos_fisicos_movimientos (
	id bigserial NOT NULL,
	seguimiento_id int8 NOT NULL,
	estado varchar(60) NOT NULL,
	usuario_origen varchar(50) NOT NULL,
	usuario_destino varchar(50) NULL,
	id_departamento int4 NULL,
	id_distrito int4 NULL,
	id_unidad_educativa int4 NULL,
	observacion varchar(500) NULL,
	requiere_reproceso bool DEFAULT false NOT NULL,
	fecha_estado timestamp DEFAULT CURRENT_TIMESTAMP NOT NULL,
	CONSTRAINT documentos_fisicos_movimientos_pkey PRIMARY KEY (id),
	CONSTRAINT fk_documentos_fisicos_movimientos_seguimiento FOREIGN KEY (seguimiento_id) REFERENCES operativo.documentos_fisicos_seguimientos(id) ON DELETE CASCADE
);
CREATE INDEX idx_documentos_fisicos_movimientos_seguimiento ON operativo.documentos_fisicos_movimientos USING btree (seguimiento_id);

CREATE TABLE operativo.documentos_fisicos_seguimientos (
	id bigserial NOT NULL,
	codigo_rude varchar(20) NOT NULL,
	id_tramite int4 NOT NULL,
	id_diploma int8 NULL,
	estado_actual varchar(60) NOT NULL,
	id_departamento int4 NOT NULL,
	id_distrito int4 NULL,
	id_unidad_educativa int4 NULL,
	usuario_actual varchar(50) NOT NULL,
	observacion_actual varchar(500) NULL,
	requiere_reproceso bool DEFAULT false NOT NULL,
	fecha_estado timestamp DEFAULT CURRENT_TIMESTAMP NOT NULL,
	CONSTRAINT documentos_fisicos_seguimientos_codigo_rude_key UNIQUE (codigo_rude),
	CONSTRAINT documentos_fisicos_seguimientos_pkey PRIMARY KEY (id),
	CONSTRAINT fk_documentos_fisicos_seguimientos_diploma FOREIGN KEY (id_diploma) REFERENCES operativo.diplomas(id_diploma),
	CONSTRAINT fk_documentos_fisicos_seguimientos_tramite FOREIGN KEY (id_tramite) REFERENCES operativo.tramites(id_tramite)
);
CREATE INDEX idx_documentos_fisicos_seguimientos_departamento ON operativo.documentos_fisicos_seguimientos USING btree (id_departamento);
CREATE INDEX idx_documentos_fisicos_seguimientos_distrito ON operativo.documentos_fisicos_seguimientos USING btree (id_distrito);
CREATE UNIQUE INDEX uq_documentos_fisicos_seguimientos_diploma ON operativo.documentos_fisicos_seguimientos USING btree (id_diploma) WHERE (id_diploma IS NOT NULL);

CREATE TABLE operativo.lotes_impresion (
	id_lote serial4 NOT NULL,
	descripcion text NULL,
	id_unidad_educativa int4 NULL,
	id_distrito int4 NULL,
	fecha_registro date NULL,
	usuario_registro varchar(100) NULL,
	fecha_impresion date NULL,
	usuario_impresion varchar(100) NULL,
	estado int2 NULL,
	cod_sie_ue int4 NULL,
	id_departamento int4 NULL,
	cantidad int4 NULL,
	CONSTRAINT lotes_impresion_pkey PRIMARY KEY (id_lote),
	CONSTRAINT fk_colegio FOREIGN KEY (id_unidad_educativa) REFERENCES operativo.unidades_educativas(id_unidad_educativa) ON DELETE CASCADE,
	CONSTRAINT fk_distrito FOREIGN KEY (id_distrito) REFERENCES operativo.distritos(id_distrito) ON DELETE CASCADE
);
CREATE INDEX idx_lotes_impresion_distrito ON operativo.lotes_impresion USING btree (id_distrito);
CREATE INDEX idx_lotes_impresion_fecha ON operativo.lotes_impresion USING btree (fecha_registro DESC);
CREATE INDEX idx_lotes_impresion_ue ON operativo.lotes_impresion USING btree (id_unidad_educativa);

CREATE TABLE operativo.diplomas (
	id_diploma serial4 NOT NULL,
	id_tramite int4 NOT NULL,
	departamento varchar(50) NULL,
	especialidad varchar(100) NULL,
	nombre_completo varchar(200) NULL,
	lugar_nacimiento varchar(100) NULL,
	fecha_nacimiento varchar(200) NULL,
	num_serie varchar(200) NULL,
	url_diploma_generado varchar(200) NULL,
	url_diploma_firmado varchar(200) NULL,
	diploma_generado varchar(200) NULL,
	codigo_qr text NULL,
	firma_1 text NULL,
	fecha_emision date NULL,
	lote_impresion int4 NULL,
	tipo_diploma varchar(10) NULL,
	tipo_serie varchar(10) NULL,
	ciudad_emision varchar(100) NULL,
	dia_emision varchar(10) NULL,
	mes_anio_emision varchar(100) NULL,
	codigo_barra text NULL,
	firma_2 text NULL,
	cargo_1 varchar(100) NULL,
	cargo_2 varchar(100) NULL,
	diploma_firmado varchar(200) NULL,
	fecha_firma date NULL,
	sigla varchar(4) NULL,
	gestion int2 NULL,
	secuencial int4 NULL,
	CONSTRAINT diplomas_pkey PRIMARY KEY (id_diploma),
	CONSTRAINT fk_lote FOREIGN KEY (lote_impresion) REFERENCES operativo.lotes_impresion(id_lote) ON DELETE CASCADE,
	CONSTRAINT fk_tramite FOREIGN KEY (id_tramite) REFERENCES operativo.tramites(id_tramite) ON DELETE CASCADE
);
CREATE INDEX idx_diplomas_fecha ON operativo.diplomas USING btree (fecha_emision DESC);
CREATE INDEX idx_diplomas_lote ON operativo.diplomas USING btree (lote_impresion);
CREATE INDEX idx_diplomas_tipo ON operativo.diplomas USING btree (tipo_diploma);
CREATE INDEX idx_diplomas_tramite ON operativo.diplomas USING btree (id_tramite);

CREATE TABLE operativo.notificaciones (
	id bigserial NOT NULL,
	usuario_id int8 NOT NULL,
	titulo varchar(255) NOT NULL,
	mensaje text NOT NULL,
	leida bool DEFAULT false NULL,
	fecha_creacion date DEFAULT CURRENT_TIMESTAMP NULL,
	tipo varchar(100) NULL,
	referencia_id int8 NULL,
	user_created int8 NULL,
	user_updated int8 NULL,
	user_deleted int8 NULL,
	created_at timestamp DEFAULT CURRENT_TIMESTAMP NULL,
	updated_at timestamp NULL,
	deleted_at timestamp NULL,
	CONSTRAINT notificaciones_pkey PRIMARY KEY (id)
);
CREATE INDEX idx_notificaciones_leida ON operativo.notificaciones USING btree (leida);
CREATE INDEX idx_notificaciones_tipo ON operativo.notificaciones USING btree (tipo);
CREATE INDEX idx_notificaciones_usuario ON operativo.notificaciones USING btree (usuario_id);

CREATE TABLE operativo.serie_secuencias (
	sigla varchar(10) NOT NULL,
	gestion int2 NOT NULL,
	secuencial int8 DEFAULT 0 NOT NULL,
	fecha_actualizacion timestamp DEFAULT now() NULL,
	CONSTRAINT serie_secuencias_pkey PRIMARY KEY (sigla, gestion)
);


--funciones
-- DROP FUNCTION operativo.create_tracking_historial();

CREATE OR REPLACE FUNCTION operativo.create_tracking_historial()
 RETURNS trigger
 LANGUAGE plpgsql
AS $function$
BEGIN
    IF OLD.estado_actual IS DISTINCT FROM NEW.estado_actual THEN
        INSERT INTO operativo.documentos_tracking_historial (
            id_tracking,
            estado_anterior,
            estado_nuevo,
            fecha_cambio,
            usuario_cambio,
            id_usuario_cambio,
            observaciones,
            responsable_anterior,
            responsable_nuevo
        ) VALUES (
            NEW.id_tracking,
            OLD.estado_actual,
            NEW.estado_actual,
            CURRENT_TIMESTAMP,
            COALESCE(NEW.usuario_creacion, 'SISTEMA'),
            NEW.usuario_responsable_actual,
            NEW.observaciones,
            OLD.usuario_responsable_actual::TEXT,
            NEW.usuario_responsable_actual::TEXT
        );
    END IF;
    
    RETURN NEW;
END;
$function$
;


-- DROP FUNCTION operativo.fn_auditar_tramites();

CREATE OR REPLACE FUNCTION operativo.fn_auditar_tramites()
 RETURNS trigger
 LANGUAGE plpgsql
AS $function$
BEGIN
    IF (TG_OP = 'INSERT') THEN
        INSERT INTO operativo.tramites_historial (
            id_tramite, codigo_rude, estado, fecha_registro, fecha_limite,
            observacion, id_revisor, tipo_tramite, usuario_registro, fecha_modificacion,
            usuario_modificacion, tipo_evento, usuario_evento
        )
        VALUES (
            NEW.id_tramite, NEW.codigo_rude, NEW.estado, NEW.fecha_registro, NEW.fecha_limite,
            NEW.observacion, NEW.id_revisor, NEW.tipo_tramite, NEW.usuario_registro, NEW.fecha_modificacion,
            NEW.usuario_modificacion, 'INSERT', current_user
        );

        RETURN NEW;

    ELSIF (TG_OP = 'UPDATE') THEN
        INSERT INTO operativo.tramites_historial (
            id_tramite, codigo_rude, estado, fecha_registro, fecha_limite,
            observacion, id_revisor, tipo_tramite, usuario_registro, fecha_modificacion,
            usuario_modificacion, tipo_evento, usuario_evento, datos_anteriores
        )
        VALUES (
            NEW.id_tramite, NEW.codigo_rude, NEW.estado, NEW.fecha_registro, NEW.fecha_limite,
            NEW.observacion, NEW.id_revisor, NEW.tipo_tramite, NEW.usuario_registro, NEW.fecha_modificacion,
            NEW.usuario_modificacion, 'UPDATE', current_user, to_jsonb(OLD)
        );

        RETURN NEW;

    ELSIF (TG_OP = 'DELETE') THEN
        INSERT INTO operativo.tramites_historial (
            id_tramite, codigo_rude, estado, fecha_registro, fecha_limite,
            observacion, id_revisor, tipo_tramite, usuario_registro, fecha_modificacion,
            usuario_modificacion, tipo_evento, usuario_evento, datos_anteriores
        )
        VALUES (
            OLD.id_tramite, OLD.codigo_rude, OLD.estado, OLD.fecha_registro, OLD.fecha_limite,
            OLD.observacion, OLD.id_revisor, OLD.tipo_tramite, OLD.usuario_registro, OLD.fecha_modificacion,
            OLD.usuario_modificacion, 'DELETE', current_user, to_jsonb(OLD)
        );

        RETURN OLD;
    END IF;
END;
$function$
;


-- DROP FUNCTION operativo.next_serie_secuencias(varchar, int2);

CREATE OR REPLACE FUNCTION operativo.next_serie_secuencias(p_sigla character varying, p_gestion smallint)
 RETURNS TABLE(serie character varying, secuencia bigint)
 LANGUAGE plpgsql
AS $function$
BEGIN
  -- Si no existe, la crea
  INSERT INTO operativo.serie_secuencias (sigla, gestion, secuencial)
  VALUES (p_sigla, p_gestion, 0)
  ON CONFLICT (sigla, gestion) DO NOTHING;

  -- Bloquea el registro y obtiene el siguiente número
  RETURN QUERY
  UPDATE operativo.serie_secuencias
  SET secuencial = secuencial + 1
  WHERE sigla = p_sigla AND gestion = p_gestion
  RETURNING 
    (p_sigla || ' ' || p_gestion || ' ' || LPAD(secuencial::TEXT, 5, '0'))::VARCHAR, 
    secuencial;
END;
$function$
;


-- DROP FUNCTION operativo.update_documentos_tracking_timestamp();

CREATE OR REPLACE FUNCTION operativo.update_documentos_tracking_timestamp()
 RETURNS trigger
 LANGUAGE plpgsql
AS $function$
BEGIN
    NEW.fecha_ultima_actualizacion = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$function$
;
















