-- =====================================================
-- Yepeto - Carpintería de melamina
-- V1: esquema inicial + datos de prueba
-- Los "enums" se guardan como VARCHAR con CHECK para
-- que Hibernate (@Enumerated(EnumType.STRING)) funcione con ddl-auto=validate
-- =====================================================

-- ---------- Seguridad / personal ----------
CREATE TABLE rol (
    id      BIGSERIAL PRIMARY KEY,
    nombre  VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE trabajador (
    id             BIGSERIAL PRIMARY KEY,
    rol_id         BIGINT       NOT NULL REFERENCES rol(id),
    nombre         VARCHAR(100) NOT NULL,
    ci             VARCHAR(20)  NOT NULL UNIQUE,
    telefono       VARCHAR(20),
    correo         VARCHAR(100),
    username       VARCHAR(50)  NOT NULL UNIQUE,
    password_hash  VARCHAR(255) NOT NULL,
    activo         BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at     TIMESTAMP    NOT NULL DEFAULT now()
);

-- ---------- Catálogo ----------
CREATE TABLE categoria (
    id           BIGSERIAL PRIMARY KEY,
    nombre       VARCHAR(60) NOT NULL UNIQUE,
    descripcion  VARCHAR(255)
);

CREATE TABLE producto (
    id                  BIGSERIAL PRIMARY KEY,
    categoria_id        BIGINT       NOT NULL REFERENCES categoria(id),
    nombre              VARCHAR(100) NOT NULL,
    descripcion         TEXT,
    medidas_referencia  VARCHAR(100),
    colores_disponibles VARCHAR(255),
    acabado             VARCHAR(100),
    materiales          VARCHAR(255),
    precio_referencial  NUMERIC(10,2),
    disponible          BOOLEAN   NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE foto_producto (
    id           BIGSERIAL PRIMARY KEY,
    producto_id  BIGINT       NOT NULL REFERENCES producto(id) ON DELETE CASCADE,
    ruta         VARCHAR(255) NOT NULL,
    orden        INT          DEFAULT 0,
    es_principal BOOLEAN      NOT NULL DEFAULT FALSE
);

-- ---------- Clientes y solicitudes ----------
CREATE TABLE cliente (
    id          BIGSERIAL PRIMARY KEY,
    nombre      VARCHAR(100) NOT NULL,
    telefono    VARCHAR(20)  NOT NULL,
    correo      VARCHAR(100),
    direccion   VARCHAR(255),
    created_at  TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE solicitud (
    id                      BIGSERIAL PRIMARY KEY,
    codigo                  VARCHAR(20) NOT NULL UNIQUE,
    cliente_id              BIGINT NOT NULL REFERENCES cliente(id),
    producto_id             BIGINT REFERENCES producto(id),
    trabajador_id           BIGINT REFERENCES trabajador(id),
    tipo                    VARCHAR(20) NOT NULL
        CHECK (tipo IN ('ESTANDAR','A_MEDIDA')),
    estado                  VARCHAR(30) NOT NULL DEFAULT 'RECIBIDA'
        CHECK (estado IN ('RECIBIDA','EN_REVISION','COTIZADA','ACEPTADA',
                          'EN_FABRICACION','TERMINADA','EN_INSTALACION',
                          'ENTREGADA','RECHAZADA','CANCELADA')),
    medidas_aproximadas     VARCHAR(100),
    color                   VARCHAR(50),
    distribucion            VARCHAR(255),
    cantidad_compartimentos INT,
    tipo_puertas            VARCHAR(50),
    accesorios              VARCHAR(255),
    acabado                 VARCHAR(100),
    observaciones           TEXT,
    fecha_registro          TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE archivo_adjunto (
    id            BIGSERIAL PRIMARY KEY,
    solicitud_id  BIGINT       NOT NULL REFERENCES solicitud(id) ON DELETE CASCADE,
    ruta          VARCHAR(255) NOT NULL,
    tipo          VARCHAR(30),
    descripcion   VARCHAR(255)
);

-- ---------- Cotización y pedido ----------
CREATE TABLE cotizacion (
    id                     BIGSERIAL PRIMARY KEY,
    solicitud_id           BIGINT NOT NULL REFERENCES solicitud(id),
    trabajador_id          BIGINT NOT NULL REFERENCES trabajador(id),
    fecha                  TIMESTAMP NOT NULL DEFAULT now(),
    monto                  NUMERIC(10,2) NOT NULL,
    materiales_definidos   TEXT,
    fecha_estimada_entrega DATE,
    estado                 VARCHAR(20) NOT NULL DEFAULT 'ENVIADA'
        CHECK (estado IN ('ENVIADA','ACEPTADA','RECHAZADA')),
    fecha_respuesta        TIMESTAMP
);

CREATE TABLE pedido (
    id                   BIGSERIAL PRIMARY KEY,
    cotizacion_id        BIGINT NOT NULL UNIQUE REFERENCES cotizacion(id),
    fecha_registro       TIMESTAMP NOT NULL DEFAULT now(),
    fecha_limite         DATE,
    requiere_instalacion BOOLEAN NOT NULL DEFAULT FALSE
);

-- ---------- Fabricación e instalación ----------
CREATE TABLE fabricacion (
    id                BIGSERIAL PRIMARY KEY,
    pedido_id         BIGINT NOT NULL UNIQUE REFERENCES pedido(id),
    fecha_inicio      TIMESTAMP,
    fecha_fin         TIMESTAMP,
    etapa_actual      VARCHAR(50),
    porcentaje_avance INT DEFAULT 0
);

CREATE TABLE avance_fabricacion (
    id             BIGSERIAL PRIMARY KEY,
    fabricacion_id BIGINT NOT NULL REFERENCES fabricacion(id),
    trabajador_id  BIGINT NOT NULL REFERENCES trabajador(id),
    fecha          TIMESTAMP NOT NULL DEFAULT now(),
    etapa          VARCHAR(50) NOT NULL,
    porcentaje     INT,
    observaciones  TEXT
);

CREATE TABLE instalacion (
    id                  BIGSERIAL PRIMARY KEY,
    pedido_id           BIGINT NOT NULL UNIQUE REFERENCES pedido(id),
    trabajador_id       BIGINT REFERENCES trabajador(id),
    fecha_programada    DATE,
    horario             VARCHAR(30),
    direccion           VARCHAR(255),
    fecha_realizada     TIMESTAMP,
    conformidad_cliente BOOLEAN DEFAULT FALSE,
    observaciones       TEXT
);

-- ---------- Historial ----------
CREATE TABLE historial_estado (
    id              BIGSERIAL PRIMARY KEY,
    solicitud_id    BIGINT NOT NULL REFERENCES solicitud(id) ON DELETE CASCADE,
    trabajador_id   BIGINT REFERENCES trabajador(id),
    fecha           TIMESTAMP NOT NULL DEFAULT now(),
    estado_anterior VARCHAR(30),
    estado_nuevo    VARCHAR(30) NOT NULL,
    observacion     VARCHAR(255)
);

-- ---------- Índices ----------
CREATE INDEX idx_producto_categoria   ON producto(categoria_id);
CREATE INDEX idx_producto_disponible  ON producto(disponible);
CREATE INDEX idx_foto_producto        ON foto_producto(producto_id);
CREATE INDEX idx_solicitud_cliente    ON solicitud(cliente_id);
CREATE INDEX idx_solicitud_estado     ON solicitud(estado);
CREATE INDEX idx_cotizacion_solicitud ON cotizacion(solicitud_id);
CREATE INDEX idx_avance_fabricacion   ON avance_fabricacion(fabricacion_id);
CREATE INDEX idx_historial_solicitud  ON historial_estado(solicitud_id);

-- =====================================================
-- DATOS DE PRUEBA
-- =====================================================
INSERT INTO rol (nombre) VALUES
 ('ADMINISTRADOR'), ('COMERCIALIZACION'), ('FABRICACION'), ('INSTALACION');

-- Contraseña de todos: admin123  (BCrypt)
INSERT INTO trabajador (rol_id, nombre, ci, telefono, correo, username, password_hash) VALUES
 (1, 'Administrador Yepeto', '1000001', '70000001', 'admin@yepeto.com',  'admin',     '$2a$10$l.YEUP2wiv4vElIHjkkTT.01tCt51128gSsA5bmyS9ibi/l.MY7y2'),
 (2, 'María López',          '1000002', '70000002', 'maria@yepeto.com',  'maria',     '$2a$10$l.YEUP2wiv4vElIHjkkTT.01tCt51128gSsA5bmyS9ibi/l.MY7y2'),
 (3, 'Carlos Mamani',        '1000003', '70000003', 'carlos@yepeto.com', 'carlos',    '$2a$10$l.YEUP2wiv4vElIHjkkTT.01tCt51128gSsA5bmyS9ibi/l.MY7y2'),
 (4, 'Pedro Quispe',         '1000004', '70000004', 'pedro@yepeto.com',  'pedro',     '$2a$10$l.YEUP2wiv4vElIHjkkTT.01tCt51128gSsA5bmyS9ibi/l.MY7y2');

INSERT INTO categoria (nombre, descripcion) VALUES
 ('Roperos',      'Roperos y closets de melamina'),
 ('Cocinas',      'Muebles de cocina'),
 ('Escritorios',  'Escritorios y muebles de oficina'),
 ('Estantes',     'Estantes y repisas'),
 ('Muebles TV',   'Muebles para televisión'),
 ('Bibliotecas',  'Bibliotecas y libreros'),
 ('Mesas',        'Mesas de comedor y centro'),
 ('Cómodas',      'Cómodas y cajoneras');

INSERT INTO producto (categoria_id, nombre, descripcion, medidas_referencia, colores_disponibles, acabado, materiales, precio_referencial) VALUES
 (1, 'Ropero de 3 puertas',  'Ropero con barral, cajones y entrepaños.',     '200 x 180 x 55 cm', 'Blanco, Wenge, Roble', 'Mate',   'Melamina 18 mm, canto PVC 2 mm', 2800.00),
 (3, 'Escritorio ejecutivo', 'Escritorio con cajonera y pasacables.',        '140 x 75 x 60 cm',  'Wenge, Gris',          'Mate',   'Melamina 18 mm',                 1500.00),
 (5, 'Mueble para TV',       'Mueble bajo con repisas y puertas corredizas.', '160 x 50 x 40 cm',  'Blanco, Roble',        'Brillo', 'Melamina 15 mm',                 1200.00),
 (2, 'Cocina modular',       'Muebles altos y bajos para cocina.',           'Por metro lineal',  'Blanco, Gris',         'Mate',   'Melamina hidrófuga 18 mm',       3500.00),
 (6, 'Biblioteca de 5 niveles','Librero con 5 entrepaños regulables.',       '180 x 80 x 30 cm',  'Wenge, Blanco',        'Mate',   'Melamina 18 mm',                 900.00),
 (7, 'Mesa de comedor',      'Mesa rectangular para 6 personas.',            '160 x 75 x 90 cm',  'Roble, Wenge',         'Brillo', 'Melamina 25 mm',                 1100.00);

INSERT INTO foto_producto (producto_id, ruta, orden, es_principal) VALUES
 (1, '/uploads/productos/ropero-3-puertas.jpg',  0, TRUE),
 (2, '/uploads/productos/escritorio-ejecutivo.jpg', 0, TRUE),
 (3, '/uploads/productos/mueble-tv.jpg',         0, TRUE),
 (4, '/uploads/productos/cocina-modular.jpg',    0, TRUE),
 (5, '/uploads/productos/biblioteca-5.jpg',      0, TRUE),
 (6, '/uploads/productos/mesa-comedor.jpg',      0, TRUE);
