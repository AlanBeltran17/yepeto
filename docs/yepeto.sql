--
-- PostgreSQL database dump
--

\restrict kgq30EgWcoJXEF9iTEhHQsfofCaWoXh5ge1sRZ4UUtdTubahOSB56qzVy6Pon6T

-- Dumped from database version 16.13
-- Dumped by pg_dump version 16.13

-- Started on 2026-12-16 18:27:00

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- TOC entry 231 (class 1259 OID 19033)
-- Name: archivo_adjunto; Type: TABLE; Schema: public; Owner: yepeto
--

CREATE TABLE public.archivo_adjunto (
    id bigint NOT NULL,
    solicitud_id bigint NOT NULL,
    ruta character varying(255) NOT NULL,
    tipo character varying(30),
    descripcion character varying(255)
);


ALTER TABLE public.archivo_adjunto OWNER TO yepeto;

--
-- TOC entry 230 (class 1259 OID 19032)
-- Name: archivo_adjunto_id_seq; Type: SEQUENCE; Schema: public; Owner: yepeto
--

CREATE SEQUENCE public.archivo_adjunto_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.archivo_adjunto_id_seq OWNER TO yepeto;

--
-- TOC entry 5059 (class 0 OID 0)
-- Dependencies: 230
-- Name: archivo_adjunto_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: yepeto
--

ALTER SEQUENCE public.archivo_adjunto_id_seq OWNED BY public.archivo_adjunto.id;


--
-- TOC entry 239 (class 1259 OID 19100)
-- Name: avance_fabricacion; Type: TABLE; Schema: public; Owner: yepeto
--

CREATE TABLE public.avance_fabricacion (
    id bigint NOT NULL,
    fabricacion_id bigint NOT NULL,
    trabajador_id bigint NOT NULL,
    fecha timestamp without time zone DEFAULT now() NOT NULL,
    etapa character varying(50) NOT NULL,
    porcentaje integer,
    observaciones text
);


ALTER TABLE public.avance_fabricacion OWNER TO yepeto;

--
-- TOC entry 238 (class 1259 OID 19099)
-- Name: avance_fabricacion_id_seq; Type: SEQUENCE; Schema: public; Owner: yepeto
--

CREATE SEQUENCE public.avance_fabricacion_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.avance_fabricacion_id_seq OWNER TO yepeto;

--
-- TOC entry 5060 (class 0 OID 0)
-- Dependencies: 238
-- Name: avance_fabricacion_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: yepeto
--

ALTER SEQUENCE public.avance_fabricacion_id_seq OWNED BY public.avance_fabricacion.id;


--
-- TOC entry 221 (class 1259 OID 18956)
-- Name: categoria; Type: TABLE; Schema: public; Owner: yepeto
--

CREATE TABLE public.categoria (
    id bigint NOT NULL,
    nombre character varying(60) NOT NULL,
    descripcion character varying(255)
);


ALTER TABLE public.categoria OWNER TO yepeto;

--
-- TOC entry 220 (class 1259 OID 18955)
-- Name: categoria_id_seq; Type: SEQUENCE; Schema: public; Owner: yepeto
--

CREATE SEQUENCE public.categoria_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.categoria_id_seq OWNER TO yepeto;

--
-- TOC entry 5061 (class 0 OID 0)
-- Dependencies: 220
-- Name: categoria_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: yepeto
--

ALTER SEQUENCE public.categoria_id_seq OWNED BY public.categoria.id;


--
-- TOC entry 227 (class 1259 OID 18995)
-- Name: cliente; Type: TABLE; Schema: public; Owner: yepeto
--

CREATE TABLE public.cliente (
    id bigint NOT NULL,
    nombre character varying(100) NOT NULL,
    telefono character varying(20) NOT NULL,
    correo character varying(100),
    direccion character varying(255),
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE public.cliente OWNER TO yepeto;

--
-- TOC entry 226 (class 1259 OID 18994)
-- Name: cliente_id_seq; Type: SEQUENCE; Schema: public; Owner: yepeto
--

CREATE SEQUENCE public.cliente_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.cliente_id_seq OWNER TO yepeto;

--
-- TOC entry 5062 (class 0 OID 0)
-- Dependencies: 226
-- Name: cliente_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: yepeto
--

ALTER SEQUENCE public.cliente_id_seq OWNED BY public.cliente.id;


--
-- TOC entry 233 (class 1259 OID 19047)
-- Name: cotizacion; Type: TABLE; Schema: public; Owner: yepeto
--

CREATE TABLE public.cotizacion (
    id bigint NOT NULL,
    solicitud_id bigint NOT NULL,
    trabajador_id bigint NOT NULL,
    fecha timestamp without time zone DEFAULT now() NOT NULL,
    monto numeric(10,2) NOT NULL,
    materiales_definidos text,
    fecha_estimada_entrega date,
    estado character varying(20) DEFAULT 'ENVIADA'::character varying NOT NULL,
    fecha_respuesta timestamp without time zone,
    CONSTRAINT cotizacion_estado_check CHECK (((estado)::text = ANY ((ARRAY['ENVIADA'::character varying, 'ACEPTADA'::character varying, 'RECHAZADA'::character varying])::text[])))
);


ALTER TABLE public.cotizacion OWNER TO yepeto;

--
-- TOC entry 232 (class 1259 OID 19046)
-- Name: cotizacion_id_seq; Type: SEQUENCE; Schema: public; Owner: yepeto
--

CREATE SEQUENCE public.cotizacion_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.cotizacion_id_seq OWNER TO yepeto;

--
-- TOC entry 5063 (class 0 OID 0)
-- Dependencies: 232
-- Name: cotizacion_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: yepeto
--

ALTER SEQUENCE public.cotizacion_id_seq OWNED BY public.cotizacion.id;


--
-- TOC entry 237 (class 1259 OID 19085)
-- Name: fabricacion; Type: TABLE; Schema: public; Owner: yepeto
--

CREATE TABLE public.fabricacion (
    id bigint NOT NULL,
    pedido_id bigint NOT NULL,
    fecha_inicio timestamp without time zone,
    fecha_fin timestamp without time zone,
    etapa_actual character varying(50),
    porcentaje_avance integer DEFAULT 0
);


ALTER TABLE public.fabricacion OWNER TO yepeto;

--
-- TOC entry 236 (class 1259 OID 19084)
-- Name: fabricacion_id_seq; Type: SEQUENCE; Schema: public; Owner: yepeto
--

CREATE SEQUENCE public.fabricacion_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.fabricacion_id_seq OWNER TO yepeto;

--
-- TOC entry 5064 (class 0 OID 0)
-- Dependencies: 236
-- Name: fabricacion_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: yepeto
--

ALTER SEQUENCE public.fabricacion_id_seq OWNED BY public.fabricacion.id;


--
-- TOC entry 215 (class 1259 OID 18917)
-- Name: flyway_schema_history; Type: TABLE; Schema: public; Owner: yepeto
--

CREATE TABLE public.flyway_schema_history (
    installed_rank integer NOT NULL,
    version character varying(50),
    description character varying(200) NOT NULL,
    type character varying(20) NOT NULL,
    script character varying(1000) NOT NULL,
    checksum integer,
    installed_by character varying(100) NOT NULL,
    installed_on timestamp without time zone DEFAULT now() NOT NULL,
    execution_time integer NOT NULL,
    success boolean NOT NULL
);


ALTER TABLE public.flyway_schema_history OWNER TO yepeto;

--
-- TOC entry 225 (class 1259 OID 18981)
-- Name: foto_producto; Type: TABLE; Schema: public; Owner: yepeto
--

CREATE TABLE public.foto_producto (
    id bigint NOT NULL,
    producto_id bigint NOT NULL,
    ruta character varying(255) NOT NULL,
    orden integer DEFAULT 0,
    es_principal boolean DEFAULT false NOT NULL
);


ALTER TABLE public.foto_producto OWNER TO yepeto;

--
-- TOC entry 224 (class 1259 OID 18980)
-- Name: foto_producto_id_seq; Type: SEQUENCE; Schema: public; Owner: yepeto
--

CREATE SEQUENCE public.foto_producto_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.foto_producto_id_seq OWNER TO yepeto;

--
-- TOC entry 5065 (class 0 OID 0)
-- Dependencies: 224
-- Name: foto_producto_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: yepeto
--

ALTER SEQUENCE public.foto_producto_id_seq OWNED BY public.foto_producto.id;


--
-- TOC entry 243 (class 1259 OID 19142)
-- Name: historial_estado; Type: TABLE; Schema: public; Owner: yepeto
--

CREATE TABLE public.historial_estado (
    id bigint NOT NULL,
    solicitud_id bigint NOT NULL,
    trabajador_id bigint,
    fecha timestamp without time zone DEFAULT now() NOT NULL,
    estado_anterior character varying(30),
    estado_nuevo character varying(30) NOT NULL,
    observacion character varying(255)
);


ALTER TABLE public.historial_estado OWNER TO yepeto;

--
-- TOC entry 242 (class 1259 OID 19141)
-- Name: historial_estado_id_seq; Type: SEQUENCE; Schema: public; Owner: yepeto
--

CREATE SEQUENCE public.historial_estado_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.historial_estado_id_seq OWNER TO yepeto;

--
-- TOC entry 5066 (class 0 OID 0)
-- Dependencies: 242
-- Name: historial_estado_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: yepeto
--

ALTER SEQUENCE public.historial_estado_id_seq OWNED BY public.historial_estado.id;


--
-- TOC entry 241 (class 1259 OID 19120)
-- Name: instalacion; Type: TABLE; Schema: public; Owner: yepeto
--

CREATE TABLE public.instalacion (
    id bigint NOT NULL,
    pedido_id bigint NOT NULL,
    trabajador_id bigint,
    fecha_programada date,
    horario character varying(30),
    direccion character varying(255),
    fecha_realizada timestamp without time zone,
    conformidad_cliente boolean DEFAULT false,
    observaciones text
);


ALTER TABLE public.instalacion OWNER TO yepeto;

--
-- TOC entry 240 (class 1259 OID 19119)
-- Name: instalacion_id_seq; Type: SEQUENCE; Schema: public; Owner: yepeto
--

CREATE SEQUENCE public.instalacion_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.instalacion_id_seq OWNER TO yepeto;

--
-- TOC entry 5067 (class 0 OID 0)
-- Dependencies: 240
-- Name: instalacion_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: yepeto
--

ALTER SEQUENCE public.instalacion_id_seq OWNED BY public.instalacion.id;


--
-- TOC entry 235 (class 1259 OID 19069)
-- Name: pedido; Type: TABLE; Schema: public; Owner: yepeto
--

CREATE TABLE public.pedido (
    id bigint NOT NULL,
    cotizacion_id bigint NOT NULL,
    fecha_registro timestamp without time zone DEFAULT now() NOT NULL,
    fecha_limite date,
    requiere_instalacion boolean DEFAULT false NOT NULL
);


ALTER TABLE public.pedido OWNER TO yepeto;

--
-- TOC entry 234 (class 1259 OID 19068)
-- Name: pedido_id_seq; Type: SEQUENCE; Schema: public; Owner: yepeto
--

CREATE SEQUENCE public.pedido_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.pedido_id_seq OWNER TO yepeto;

--
-- TOC entry 5068 (class 0 OID 0)
-- Dependencies: 234
-- Name: pedido_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: yepeto
--

ALTER SEQUENCE public.pedido_id_seq OWNED BY public.pedido.id;


--
-- TOC entry 223 (class 1259 OID 18965)
-- Name: producto; Type: TABLE; Schema: public; Owner: yepeto
--

CREATE TABLE public.producto (
    id bigint NOT NULL,
    categoria_id bigint NOT NULL,
    nombre character varying(100) NOT NULL,
    descripcion text,
    medidas_referencia character varying(100),
    colores_disponibles character varying(255),
    acabado character varying(100),
    materiales character varying(255),
    precio_referencial numeric(10,2),
    disponible boolean DEFAULT true NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE public.producto OWNER TO yepeto;

--
-- TOC entry 222 (class 1259 OID 18964)
-- Name: producto_id_seq; Type: SEQUENCE; Schema: public; Owner: yepeto
--

CREATE SEQUENCE public.producto_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.producto_id_seq OWNER TO yepeto;

--
-- TOC entry 5069 (class 0 OID 0)
-- Dependencies: 222
-- Name: producto_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: yepeto
--

ALTER SEQUENCE public.producto_id_seq OWNED BY public.producto.id;


--
-- TOC entry 217 (class 1259 OID 18927)
-- Name: rol; Type: TABLE; Schema: public; Owner: yepeto
--

CREATE TABLE public.rol (
    id bigint NOT NULL,
    nombre character varying(30) NOT NULL
);


ALTER TABLE public.rol OWNER TO yepeto;

--
-- TOC entry 216 (class 1259 OID 18926)
-- Name: rol_id_seq; Type: SEQUENCE; Schema: public; Owner: yepeto
--

CREATE SEQUENCE public.rol_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.rol_id_seq OWNER TO yepeto;

--
-- TOC entry 5070 (class 0 OID 0)
-- Dependencies: 216
-- Name: rol_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: yepeto
--

ALTER SEQUENCE public.rol_id_seq OWNED BY public.rol.id;


--
-- TOC entry 229 (class 1259 OID 19003)
-- Name: solicitud; Type: TABLE; Schema: public; Owner: yepeto
--

CREATE TABLE public.solicitud (
    id bigint NOT NULL,
    codigo character varying(20) NOT NULL,
    cliente_id bigint NOT NULL,
    producto_id bigint,
    trabajador_id bigint,
    tipo character varying(20) NOT NULL,
    estado character varying(30) DEFAULT 'RECIBIDA'::character varying NOT NULL,
    medidas_aproximadas character varying(100),
    color character varying(50),
    distribucion character varying(255),
    cantidad_compartimentos integer,
    tipo_puertas character varying(50),
    accesorios character varying(255),
    acabado character varying(100),
    observaciones text,
    fecha_registro timestamp without time zone DEFAULT now() NOT NULL,
    CONSTRAINT solicitud_estado_check CHECK (((estado)::text = ANY ((ARRAY['RECIBIDA'::character varying, 'EN_REVISION'::character varying, 'COTIZADA'::character varying, 'ACEPTADA'::character varying, 'EN_FABRICACION'::character varying, 'TERMINADA'::character varying, 'EN_INSTALACION'::character varying, 'ENTREGADA'::character varying, 'RECHAZADA'::character varying, 'CANCELADA'::character varying])::text[]))),
    CONSTRAINT solicitud_tipo_check CHECK (((tipo)::text = ANY ((ARRAY['ESTANDAR'::character varying, 'A_MEDIDA'::character varying])::text[])))
);


ALTER TABLE public.solicitud OWNER TO yepeto;

--
-- TOC entry 228 (class 1259 OID 19002)
-- Name: solicitud_id_seq; Type: SEQUENCE; Schema: public; Owner: yepeto
--

CREATE SEQUENCE public.solicitud_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.solicitud_id_seq OWNER TO yepeto;

--
-- TOC entry 5071 (class 0 OID 0)
-- Dependencies: 228
-- Name: solicitud_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: yepeto
--

ALTER SEQUENCE public.solicitud_id_seq OWNED BY public.solicitud.id;


--
-- TOC entry 219 (class 1259 OID 18936)
-- Name: trabajador; Type: TABLE; Schema: public; Owner: yepeto
--

CREATE TABLE public.trabajador (
    id bigint NOT NULL,
    rol_id bigint NOT NULL,
    nombre character varying(100) NOT NULL,
    ci character varying(20) NOT NULL,
    telefono character varying(20),
    correo character varying(100),
    username character varying(50) NOT NULL,
    password_hash character varying(255) NOT NULL,
    activo boolean DEFAULT true NOT NULL,
    created_at timestamp without time zone DEFAULT now() NOT NULL
);


ALTER TABLE public.trabajador OWNER TO yepeto;

--
-- TOC entry 218 (class 1259 OID 18935)
-- Name: trabajador_id_seq; Type: SEQUENCE; Schema: public; Owner: yepeto
--

CREATE SEQUENCE public.trabajador_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.trabajador_id_seq OWNER TO yepeto;

--
-- TOC entry 5072 (class 0 OID 0)
-- Dependencies: 218
-- Name: trabajador_id_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: yepeto
--

ALTER SEQUENCE public.trabajador_id_seq OWNED BY public.trabajador.id;


--
-- TOC entry 4821 (class 2604 OID 19036)
-- Name: archivo_adjunto id; Type: DEFAULT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.archivo_adjunto ALTER COLUMN id SET DEFAULT nextval('public.archivo_adjunto_id_seq'::regclass);


--
-- TOC entry 4830 (class 2604 OID 19103)
-- Name: avance_fabricacion id; Type: DEFAULT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.avance_fabricacion ALTER COLUMN id SET DEFAULT nextval('public.avance_fabricacion_id_seq'::regclass);


--
-- TOC entry 4809 (class 2604 OID 18959)
-- Name: categoria id; Type: DEFAULT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.categoria ALTER COLUMN id SET DEFAULT nextval('public.categoria_id_seq'::regclass);


--
-- TOC entry 4816 (class 2604 OID 18998)
-- Name: cliente id; Type: DEFAULT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.cliente ALTER COLUMN id SET DEFAULT nextval('public.cliente_id_seq'::regclass);


--
-- TOC entry 4822 (class 2604 OID 19050)
-- Name: cotizacion id; Type: DEFAULT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.cotizacion ALTER COLUMN id SET DEFAULT nextval('public.cotizacion_id_seq'::regclass);


--
-- TOC entry 4828 (class 2604 OID 19088)
-- Name: fabricacion id; Type: DEFAULT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.fabricacion ALTER COLUMN id SET DEFAULT nextval('public.fabricacion_id_seq'::regclass);


--
-- TOC entry 4813 (class 2604 OID 18984)
-- Name: foto_producto id; Type: DEFAULT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.foto_producto ALTER COLUMN id SET DEFAULT nextval('public.foto_producto_id_seq'::regclass);


--
-- TOC entry 4834 (class 2604 OID 19145)
-- Name: historial_estado id; Type: DEFAULT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.historial_estado ALTER COLUMN id SET DEFAULT nextval('public.historial_estado_id_seq'::regclass);


--
-- TOC entry 4832 (class 2604 OID 19123)
-- Name: instalacion id; Type: DEFAULT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.instalacion ALTER COLUMN id SET DEFAULT nextval('public.instalacion_id_seq'::regclass);


--
-- TOC entry 4825 (class 2604 OID 19072)
-- Name: pedido id; Type: DEFAULT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.pedido ALTER COLUMN id SET DEFAULT nextval('public.pedido_id_seq'::regclass);


--
-- TOC entry 4810 (class 2604 OID 18968)
-- Name: producto id; Type: DEFAULT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.producto ALTER COLUMN id SET DEFAULT nextval('public.producto_id_seq'::regclass);


--
-- TOC entry 4805 (class 2604 OID 18930)
-- Name: rol id; Type: DEFAULT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.rol ALTER COLUMN id SET DEFAULT nextval('public.rol_id_seq'::regclass);


--
-- TOC entry 4818 (class 2604 OID 19006)
-- Name: solicitud id; Type: DEFAULT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.solicitud ALTER COLUMN id SET DEFAULT nextval('public.solicitud_id_seq'::regclass);


--
-- TOC entry 4806 (class 2604 OID 18939)
-- Name: trabajador id; Type: DEFAULT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.trabajador ALTER COLUMN id SET DEFAULT nextval('public.trabajador_id_seq'::regclass);


--
-- TOC entry 4872 (class 2606 OID 19040)
-- Name: archivo_adjunto archivo_adjunto_pkey; Type: CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.archivo_adjunto
    ADD CONSTRAINT archivo_adjunto_pkey PRIMARY KEY (id);


--
-- TOC entry 4885 (class 2606 OID 19108)
-- Name: avance_fabricacion avance_fabricacion_pkey; Type: CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.avance_fabricacion
    ADD CONSTRAINT avance_fabricacion_pkey PRIMARY KEY (id);


--
-- TOC entry 4853 (class 2606 OID 18963)
-- Name: categoria categoria_nombre_key; Type: CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.categoria
    ADD CONSTRAINT categoria_nombre_key UNIQUE (nombre);


--
-- TOC entry 4855 (class 2606 OID 18961)
-- Name: categoria categoria_pkey; Type: CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.categoria
    ADD CONSTRAINT categoria_pkey PRIMARY KEY (id);


--
-- TOC entry 4864 (class 2606 OID 19001)
-- Name: cliente cliente_pkey; Type: CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.cliente
    ADD CONSTRAINT cliente_pkey PRIMARY KEY (id);


--
-- TOC entry 4874 (class 2606 OID 19057)
-- Name: cotizacion cotizacion_pkey; Type: CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.cotizacion
    ADD CONSTRAINT cotizacion_pkey PRIMARY KEY (id);


--
-- TOC entry 4881 (class 2606 OID 19093)
-- Name: fabricacion fabricacion_pedido_id_key; Type: CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.fabricacion
    ADD CONSTRAINT fabricacion_pedido_id_key UNIQUE (pedido_id);


--
-- TOC entry 4883 (class 2606 OID 19091)
-- Name: fabricacion fabricacion_pkey; Type: CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.fabricacion
    ADD CONSTRAINT fabricacion_pkey PRIMARY KEY (id);


--
-- TOC entry 4840 (class 2606 OID 18924)
-- Name: flyway_schema_history flyway_schema_history_pk; Type: CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.flyway_schema_history
    ADD CONSTRAINT flyway_schema_history_pk PRIMARY KEY (installed_rank);


--
-- TOC entry 4861 (class 2606 OID 18988)
-- Name: foto_producto foto_producto_pkey; Type: CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.foto_producto
    ADD CONSTRAINT foto_producto_pkey PRIMARY KEY (id);


--
-- TOC entry 4892 (class 2606 OID 19148)
-- Name: historial_estado historial_estado_pkey; Type: CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.historial_estado
    ADD CONSTRAINT historial_estado_pkey PRIMARY KEY (id);


--
-- TOC entry 4888 (class 2606 OID 19130)
-- Name: instalacion instalacion_pedido_id_key; Type: CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.instalacion
    ADD CONSTRAINT instalacion_pedido_id_key UNIQUE (pedido_id);


--
-- TOC entry 4890 (class 2606 OID 19128)
-- Name: instalacion instalacion_pkey; Type: CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.instalacion
    ADD CONSTRAINT instalacion_pkey PRIMARY KEY (id);


--
-- TOC entry 4877 (class 2606 OID 19078)
-- Name: pedido pedido_cotizacion_id_key; Type: CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.pedido
    ADD CONSTRAINT pedido_cotizacion_id_key UNIQUE (cotizacion_id);


--
-- TOC entry 4879 (class 2606 OID 19076)
-- Name: pedido pedido_pkey; Type: CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.pedido
    ADD CONSTRAINT pedido_pkey PRIMARY KEY (id);


--
-- TOC entry 4859 (class 2606 OID 18974)
-- Name: producto producto_pkey; Type: CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.producto
    ADD CONSTRAINT producto_pkey PRIMARY KEY (id);


--
-- TOC entry 4843 (class 2606 OID 18934)
-- Name: rol rol_nombre_key; Type: CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.rol
    ADD CONSTRAINT rol_nombre_key UNIQUE (nombre);


--
-- TOC entry 4845 (class 2606 OID 18932)
-- Name: rol rol_pkey; Type: CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.rol
    ADD CONSTRAINT rol_pkey PRIMARY KEY (id);


--
-- TOC entry 4868 (class 2606 OID 19016)
-- Name: solicitud solicitud_codigo_key; Type: CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.solicitud
    ADD CONSTRAINT solicitud_codigo_key UNIQUE (codigo);


--
-- TOC entry 4870 (class 2606 OID 19014)
-- Name: solicitud solicitud_pkey; Type: CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.solicitud
    ADD CONSTRAINT solicitud_pkey PRIMARY KEY (id);


--
-- TOC entry 4847 (class 2606 OID 18947)
-- Name: trabajador trabajador_ci_key; Type: CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.trabajador
    ADD CONSTRAINT trabajador_ci_key UNIQUE (ci);


--
-- TOC entry 4849 (class 2606 OID 18945)
-- Name: trabajador trabajador_pkey; Type: CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.trabajador
    ADD CONSTRAINT trabajador_pkey PRIMARY KEY (id);


--
-- TOC entry 4851 (class 2606 OID 18949)
-- Name: trabajador trabajador_username_key; Type: CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.trabajador
    ADD CONSTRAINT trabajador_username_key UNIQUE (username);


--
-- TOC entry 4841 (class 1259 OID 18925)
-- Name: flyway_schema_history_s_idx; Type: INDEX; Schema: public; Owner: yepeto
--

CREATE INDEX flyway_schema_history_s_idx ON public.flyway_schema_history USING btree (success);


--
-- TOC entry 4886 (class 1259 OID 19165)
-- Name: idx_avance_fabricacion; Type: INDEX; Schema: public; Owner: yepeto
--

CREATE INDEX idx_avance_fabricacion ON public.avance_fabricacion USING btree (fabricacion_id);


--
-- TOC entry 4875 (class 1259 OID 19164)
-- Name: idx_cotizacion_solicitud; Type: INDEX; Schema: public; Owner: yepeto
--

CREATE INDEX idx_cotizacion_solicitud ON public.cotizacion USING btree (solicitud_id);


--
-- TOC entry 4862 (class 1259 OID 19161)
-- Name: idx_foto_producto; Type: INDEX; Schema: public; Owner: yepeto
--

CREATE INDEX idx_foto_producto ON public.foto_producto USING btree (producto_id);


--
-- TOC entry 4893 (class 1259 OID 19166)
-- Name: idx_historial_solicitud; Type: INDEX; Schema: public; Owner: yepeto
--

CREATE INDEX idx_historial_solicitud ON public.historial_estado USING btree (solicitud_id);


--
-- TOC entry 4856 (class 1259 OID 19159)
-- Name: idx_producto_categoria; Type: INDEX; Schema: public; Owner: yepeto
--

CREATE INDEX idx_producto_categoria ON public.producto USING btree (categoria_id);


--
-- TOC entry 4857 (class 1259 OID 19160)
-- Name: idx_producto_disponible; Type: INDEX; Schema: public; Owner: yepeto
--

CREATE INDEX idx_producto_disponible ON public.producto USING btree (disponible);


--
-- TOC entry 4865 (class 1259 OID 19162)
-- Name: idx_solicitud_cliente; Type: INDEX; Schema: public; Owner: yepeto
--

CREATE INDEX idx_solicitud_cliente ON public.solicitud USING btree (cliente_id);


--
-- TOC entry 4866 (class 1259 OID 19163)
-- Name: idx_solicitud_estado; Type: INDEX; Schema: public; Owner: yepeto
--

CREATE INDEX idx_solicitud_estado ON public.solicitud USING btree (estado);


--
-- TOC entry 4900 (class 2606 OID 19041)
-- Name: archivo_adjunto archivo_adjunto_solicitud_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.archivo_adjunto
    ADD CONSTRAINT archivo_adjunto_solicitud_id_fkey FOREIGN KEY (solicitud_id) REFERENCES public.solicitud(id) ON DELETE CASCADE;


--
-- TOC entry 4905 (class 2606 OID 19109)
-- Name: avance_fabricacion avance_fabricacion_fabricacion_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.avance_fabricacion
    ADD CONSTRAINT avance_fabricacion_fabricacion_id_fkey FOREIGN KEY (fabricacion_id) REFERENCES public.fabricacion(id);


--
-- TOC entry 4906 (class 2606 OID 19114)
-- Name: avance_fabricacion avance_fabricacion_trabajador_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.avance_fabricacion
    ADD CONSTRAINT avance_fabricacion_trabajador_id_fkey FOREIGN KEY (trabajador_id) REFERENCES public.trabajador(id);


--
-- TOC entry 4901 (class 2606 OID 19058)
-- Name: cotizacion cotizacion_solicitud_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.cotizacion
    ADD CONSTRAINT cotizacion_solicitud_id_fkey FOREIGN KEY (solicitud_id) REFERENCES public.solicitud(id);


--
-- TOC entry 4902 (class 2606 OID 19063)
-- Name: cotizacion cotizacion_trabajador_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.cotizacion
    ADD CONSTRAINT cotizacion_trabajador_id_fkey FOREIGN KEY (trabajador_id) REFERENCES public.trabajador(id);


--
-- TOC entry 4904 (class 2606 OID 19094)
-- Name: fabricacion fabricacion_pedido_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.fabricacion
    ADD CONSTRAINT fabricacion_pedido_id_fkey FOREIGN KEY (pedido_id) REFERENCES public.pedido(id);


--
-- TOC entry 4896 (class 2606 OID 18989)
-- Name: foto_producto foto_producto_producto_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.foto_producto
    ADD CONSTRAINT foto_producto_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES public.producto(id) ON DELETE CASCADE;


--
-- TOC entry 4909 (class 2606 OID 19149)
-- Name: historial_estado historial_estado_solicitud_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.historial_estado
    ADD CONSTRAINT historial_estado_solicitud_id_fkey FOREIGN KEY (solicitud_id) REFERENCES public.solicitud(id) ON DELETE CASCADE;


--
-- TOC entry 4910 (class 2606 OID 19154)
-- Name: historial_estado historial_estado_trabajador_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.historial_estado
    ADD CONSTRAINT historial_estado_trabajador_id_fkey FOREIGN KEY (trabajador_id) REFERENCES public.trabajador(id);


--
-- TOC entry 4907 (class 2606 OID 19131)
-- Name: instalacion instalacion_pedido_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.instalacion
    ADD CONSTRAINT instalacion_pedido_id_fkey FOREIGN KEY (pedido_id) REFERENCES public.pedido(id);


--
-- TOC entry 4908 (class 2606 OID 19136)
-- Name: instalacion instalacion_trabajador_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.instalacion
    ADD CONSTRAINT instalacion_trabajador_id_fkey FOREIGN KEY (trabajador_id) REFERENCES public.trabajador(id);


--
-- TOC entry 4903 (class 2606 OID 19079)
-- Name: pedido pedido_cotizacion_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.pedido
    ADD CONSTRAINT pedido_cotizacion_id_fkey FOREIGN KEY (cotizacion_id) REFERENCES public.cotizacion(id);


--
-- TOC entry 4895 (class 2606 OID 18975)
-- Name: producto producto_categoria_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.producto
    ADD CONSTRAINT producto_categoria_id_fkey FOREIGN KEY (categoria_id) REFERENCES public.categoria(id);


--
-- TOC entry 4897 (class 2606 OID 19017)
-- Name: solicitud solicitud_cliente_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.solicitud
    ADD CONSTRAINT solicitud_cliente_id_fkey FOREIGN KEY (cliente_id) REFERENCES public.cliente(id);


--
-- TOC entry 4898 (class 2606 OID 19022)
-- Name: solicitud solicitud_producto_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.solicitud
    ADD CONSTRAINT solicitud_producto_id_fkey FOREIGN KEY (producto_id) REFERENCES public.producto(id);


--
-- TOC entry 4899 (class 2606 OID 19027)
-- Name: solicitud solicitud_trabajador_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.solicitud
    ADD CONSTRAINT solicitud_trabajador_id_fkey FOREIGN KEY (trabajador_id) REFERENCES public.trabajador(id);


--
-- TOC entry 4894 (class 2606 OID 18950)
-- Name: trabajador trabajador_rol_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: yepeto
--

ALTER TABLE ONLY public.trabajador
    ADD CONSTRAINT trabajador_rol_id_fkey FOREIGN KEY (rol_id) REFERENCES public.rol(id);


-- Completed on 2026-12-16 18:27:01

--
-- PostgreSQL database dump complete
--

\unrestrict kgq30EgWcoJXEF9iTEhHQsfofCaWoXh5ge1sRZ4UUtdTubahOSB56qzVy6Pon6T

