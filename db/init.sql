CREATE TABLE IF NOT EXISTS reservas (
    id          SERIAL PRIMARY KEY,
    codigo      VARCHAR(12) NOT NULL UNIQUE,
    nombre      VARCHAR(150) NOT NULL,
    email       VARCHAR(150) NOT NULL,
    telefono    VARCHAR(50),
    fecha       DATE NOT NULL,
    hora        TIME NOT NULL,
    personas    INTEGER NOT NULL DEFAULT 1 CHECK (personas > 0),
    mensaje     TEXT,
    estado      VARCHAR(20) NOT NULL DEFAULT 'confirmada',
    creado_en   TIMESTAMP NOT NULL DEFAULT now()
);

-- Acelera el cálculo de disponibilidad por día y franja horaria (solo cuenta lo que ocupa lugar).
CREATE INDEX IF NOT EXISTS idx_reservas_fecha_hora ON reservas (fecha, hora) WHERE estado <> 'cancelada';

-- Días en los que el local no abre (feriados, vacaciones, eventos privados). Se gestionan desde el panel admin.
CREATE TABLE IF NOT EXISTS agenda_cierres (
    fecha   DATE PRIMARY KEY,
    motivo  VARCHAR(120) NOT NULL
);

CREATE TABLE IF NOT EXISTS admin_usuarios (
    id              SERIAL PRIMARY KEY,
    usuario         VARCHAR(60) NOT NULL UNIQUE,
    password_hash   VARCHAR(64) NOT NULL,
    creado_en       TIMESTAMP NOT NULL DEFAULT now()
);


INSERT INTO admin_usuarios (usuario, password_hash) VALUES
    ('admin', '3a8762f75825d1ebe1c5ae71c5b03ab181043685a5e878a236ce933d808382cb')
    ON CONFLICT (usuario) DO NOTHING;

CREATE TABLE IF NOT EXISTS newsletter_suscriptores (
    id          SERIAL PRIMARY KEY,
    email       VARCHAR(150) NOT NULL UNIQUE,
    creado_en   TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS menu_categorias (
    id      SERIAL PRIMARY KEY,
    nombre  VARCHAR(80) NOT NULL,
    orden   INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS menu_items (
    id              SERIAL PRIMARY KEY,
    categoria_id    INTEGER NOT NULL REFERENCES menu_categorias(id) ON DELETE CASCADE,
    nombre          VARCHAR(120) NOT NULL,
    descripcion     VARCHAR(300),
    precio          NUMERIC(10,2) NOT NULL,
    imagen          VARCHAR(200) NOT NULL,
    orden           INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS eventos (
    id          SERIAL PRIMARY KEY,
    titulo      VARCHAR(150) NOT NULL,
    descripcion TEXT,
    fecha       DATE NOT NULL,
    hora        TIME NOT NULL DEFAULT '18:00',
    cupos       INTEGER NOT NULL DEFAULT 20 CHECK (cupos >= 0),
    imagen      VARCHAR(200) NOT NULL
);

-- Inscripciones a eventos. 'confirmada' ocupa cupo, 'espera' es lista de espera (se promueve sola
-- cuando se libera lugar) y 'cancelada' no ocupa nada.
CREATE TABLE IF NOT EXISTS evento_inscripciones (
    id          SERIAL PRIMARY KEY,
    evento_id   INTEGER NOT NULL REFERENCES eventos(id) ON DELETE CASCADE,
    codigo      VARCHAR(12) NOT NULL UNIQUE,
    nombre      VARCHAR(150) NOT NULL,
    email       VARCHAR(150) NOT NULL,
    telefono    VARCHAR(50),
    lugares     INTEGER NOT NULL DEFAULT 1 CHECK (lugares > 0),
    estado      VARCHAR(20) NOT NULL DEFAULT 'confirmada',
    creado_en   TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_inscripciones_evento ON evento_inscripciones (evento_id, estado);

INSERT INTO menu_categorias (nombre, orden) VALUES
    ('Cafés', 1),
    ('Desayunos', 2),
    ('Meriendas', 3),
    ('Postres', 4);

INSERT INTO menu_items (categoria_id, nombre, descripcion, precio, imagen, orden) VALUES
    ((SELECT id FROM menu_categorias WHERE nombre = 'Cafés'), 'Latte',
        'Espresso con leche vaporizada y una capa de espuma suave.', 3200.00, 'img/menu-latte.webp', 1),
    ((SELECT id FROM menu_categorias WHERE nombre = 'Cafés'), 'Americano',
        'Espresso alargado con agua caliente, de sabor intenso.', 2600.00, 'img/menu-americano.svg', 2),
    ((SELECT id FROM menu_categorias WHERE nombre = 'Cafés'), 'Capuccino',
        'Espresso, leche vaporizada y espuma en partes iguales.', 3300.00, 'img/menu-capuccino.webp', 3),
    ((SELECT id FROM menu_categorias WHERE nombre = 'Desayunos'), 'Tostado casero',
        'Pan de masa madre, jamón, queso y tomate.', 4800.00, 'img/menu-tostado.webp', 1),
    ((SELECT id FROM menu_categorias WHERE nombre = 'Desayunos'), 'Tostada de palta',
        'Pan de masa madre, palta pisada, huevo y semillas.', 5200.00, 'img/menu-tostada-palta.webp', 2),
    ((SELECT id FROM menu_categorias WHERE nombre = 'Desayunos'), 'Bowl de avena',
        'Avena, frutas de estación, yogur natural y miel.', 4200.00, 'img/menu-avena.svg', 3),
    ((SELECT id FROM menu_categorias WHERE nombre = 'Desayunos'), 'Desayuno completo',
        'Café o té, jugo de naranja, tostadas y medialunas.', 6900.00, 'img/menu-desayuno-completo.webp', 4),
    ((SELECT id FROM menu_categorias WHERE nombre = 'Meriendas'), 'Medialunas (x3)',
        'De manteca, horneadas todos los días.', 2900.00, 'img/menu-medialunas.webp', 1),
    ((SELECT id FROM menu_categorias WHERE nombre = 'Meriendas'), 'Scones caseros',
        'Con mermelada casera y crema.', 3400.00, 'img/menu-scones.svg', 2),
    ((SELECT id FROM menu_categorias WHERE nombre = 'Meriendas'), 'Roll de canela',
        'Masa suave, canela y glaseado de queso crema.', 3600.00, 'img/menu-roll-canela.webp', 3),
    ((SELECT id FROM menu_categorias WHERE nombre = 'Meriendas'), 'Cupcake del día',
        'Bizcochuelo esponjoso con crema de dulce de leche; el sabor cambia cada día.', 3000.00, 'img/menu-cupcake.webp', 4),
    ((SELECT id FROM menu_categorias WHERE nombre = 'Meriendas'), 'Té con leche',
        'Selección de tés de hebra con leche vaporizada.', 2400.00, 'img/menu-te-con-leche.svg', 5),
    ((SELECT id FROM menu_categorias WHERE nombre = 'Postres'), 'Red velvet',
        'Capas de bizcochuelo rojo y crema de queso. La favorita de la casa.', 4500.00, 'img/menu-red-velvet.webp', 1),
    ((SELECT id FROM menu_categorias WHERE nombre = 'Postres'), 'Torta de chocolate',
        'Bizcochuelo húmedo de chocolate con ganache.', 4300.00, 'img/menu-torta-chocolate.webp', 2),
    ((SELECT id FROM menu_categorias WHERE nombre = 'Postres'), 'Cheesecake',
        'Con coulis de frutos rojos de estación.', 4100.00, 'img/menu-cheesecake.svg', 3),
    ((SELECT id FROM menu_categorias WHERE nombre = 'Postres'), 'Brownie con helado',
        'Brownie tibio de chocolate con una bocha de helado.', 4600.00, 'img/menu-brownie.svg', 4),
    ((SELECT id FROM menu_categorias WHERE nombre = 'Postres'), 'Cookie bar',
        'Barra de cookie con chips de chocolate y maníes, crocante por fuera y tierna por dentro.', 3200.00, 'img/menu-cookie-bar.webp', 5),
    ((SELECT id FROM menu_categorias WHERE nombre = 'Postres'), 'Tarta de manzana',
        'Receta casera, servida tibia.', 3800.00, 'img/menu-tarta-manzana.svg', 6);

-- Eventos de ejemplo repartidos en los próximos 2 meses (se corren a lunes-sábado porque los domingos no abrimos),
-- así el calendario del sitio siempre se ve con contenido. El horario y los cupos son de ejemplo.
INSERT INTO eventos (titulo, descripcion, fecha, hora, cupos, imagen) VALUES
    ('Taller de latte art',
        'Aprendé a texturizar la leche y dibujar corazones y rosetas con nuestros baristas. Incluye una bebida y materiales.',
        CURRENT_DATE + 4 + (EXTRACT(DOW FROM CURRENT_DATE + 4) = 0)::int, '17:00', 10, 'img/menu-latte.webp'),
    ('Cata de cafés de origen',
        'Una tarde para descubrir y comparar cafés de distintas regiones junto a nuestro equipo de barismo.',
        CURRENT_DATE + 9 + (EXTRACT(DOW FROM CURRENT_DATE + 9) = 0)::int, '18:00', 14, 'img/cafe-desayuno.webp'),
    ('Tarde de lectura y café',
        'Traé tu libro favorito y disfrutá de un rato de lectura en silencio, con café de filtro libre.',
        CURRENT_DATE + 13 + (EXTRACT(DOW FROM CURRENT_DATE + 13) = 0)::int, '16:30', 12, 'img/espacio-lectura.webp'),
    ('Merienda de pastelería de autor',
        'Degustación guiada de nuestras tortas y postres de la casa, con maridaje de cafés y tés.',
        CURRENT_DATE + 18 + (EXTRACT(DOW FROM CURRENT_DATE + 18) = 0)::int, '17:30', 16, 'img/red-velvet-torta.webp'),
    ('Lanzamiento de la nueva carta',
        'Presentamos los nuevos sabores de temporada: postres, cafés fríos y meriendas especiales.',
        CURRENT_DATE + 25 + (EXTRACT(DOW FROM CURRENT_DATE + 25) = 0)::int, '19:00', 30, 'img/torta-del-dia.webp'),
    ('Música en vivo, tarde de acústico',
        'Un artista local nos acompaña con música en vivo mientras disfrutás tu café de la tarde.',
        CURRENT_DATE + 32 + (EXTRACT(DOW FROM CURRENT_DATE + 32) = 0)::int, '18:30', 25, 'img/interior.webp'),
    ('Taller de latte art (segunda fecha)',
        'Repetimos el taller por la gran demanda. Cupos limitados, con lista de espera.',
        CURRENT_DATE + 40 + (EXTRACT(DOW FROM CURRENT_DATE + 40) = 0)::int, '17:00', 10, 'img/menu-latte.webp'),
    ('Brunch de aniversario',
        'Celebramos un año más de Blossom con un brunch especial y sorpresas para quienes nos acompañan.',
        CURRENT_DATE + 52 + (EXTRACT(DOW FROM CURRENT_DATE + 52) = 0)::int, '11:00', 40, 'img/deayuno-completo.webp');

-- Algunos feriados de ejemplo para mostrar días cerrados en la agenda de reservas.
INSERT INTO agenda_cierres (fecha, motivo) VALUES
    ('2026-12-08', 'Feriado nacional'),
    ('2026-12-25', 'Navidad'),
    ('2027-01-01', 'Año Nuevo')
    ON CONFLICT (fecha) DO NOTHING;

-- Algunas reservas e inscripciones de ejemplo para que la agenda no arranque vacía (y se vean franjas con pocos lugares).
INSERT INTO reservas (codigo, nombre, email, telefono, fecha, hora, personas, mensaje) VALUES
    ('BLS-DEMO01', 'Camila Rossi', 'camila@example.com', '2915550101', CURRENT_DATE + 1 + (EXTRACT(DOW FROM CURRENT_DATE + 1) = 0)::int, '09:30', 4, 'Cumpleaños de mi mamá'),
    ('BLS-DEMO02', 'Martín Gómez', 'martin@example.com', '2915550102', CURRENT_DATE + 1 + (EXTRACT(DOW FROM CURRENT_DATE + 1) = 0)::int, '09:30', 12, NULL),
    ('BLS-DEMO03', 'Lucía Pereyra', 'lucia@example.com', NULL, CURRENT_DATE + 1 + (EXTRACT(DOW FROM CURRENT_DATE + 1) = 0)::int, '09:30', 12, 'Reunión de trabajo'),
    ('BLS-DEMO04', 'Sofía Díaz', 'sofia@example.com', '2915550104', CURRENT_DATE + 2 + (EXTRACT(DOW FROM CURRENT_DATE + 2) = 0)::int, '17:30', 2, NULL);


-- =====================================================================================================================
-- Novedades: Pasaporte Blossom (sellos), check-in con QR y recomendador de menú.
-- Es idempotente: se puede ejecutar más de una vez y NO borra datos. Ejecutalo en la base de Railway (Postgres > Data/Query)
-- antes de desplegar la nueva versión de la app. (db/init.sql ya incluye este mismo bloque para instalaciones nuevas.)
-- =====================================================================================================================

-- 1) Asistencia: cuando el local escanea el QR o ingresa el código, se guarda el momento. Cada asistencia = 1 sello.
ALTER TABLE reservas              ADD COLUMN IF NOT EXISTS asistio_en TIMESTAMP;
ALTER TABLE evento_inscripciones  ADD COLUMN IF NOT EXISTS asistio_en TIMESTAMP;

CREATE INDEX IF NOT EXISTS idx_reservas_asistio ON reservas (lower(email)) WHERE asistio_en IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_inscripciones_asistio ON evento_inscripciones (lower(email)) WHERE asistio_en IS NOT NULL;

-- 2) Premios del pasaporte ya entregados (cada 5 sellos se gana un postre; acá se registra cuando se canjea).
CREATE TABLE IF NOT EXISTS pasaporte_canjes (
    id          SERIAL PRIMARY KEY,
    email       VARCHAR(150) NOT NULL,
    creado_en   TIMESTAMP NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_canjes_email ON pasaporte_canjes (lower(email));

-- 3) Etiquetas del menú para el recomendador.
--    tipo: bebida | comida          momento: manana | tarde | todo       perfil: dulce | salado | neutro
--    intensidad (bebidas): 0 sin cafeína, 1 suave, 2 normal, 3 bien cargado
--    porte (comidas): 1 bocadito, 2 porción, 3 contundente              compartir: sirve para compartir
ALTER TABLE menu_items ADD COLUMN IF NOT EXISTS tipo        VARCHAR(10) NOT NULL DEFAULT 'comida';
ALTER TABLE menu_items ADD COLUMN IF NOT EXISTS momento     VARCHAR(10) NOT NULL DEFAULT 'todo';
ALTER TABLE menu_items ADD COLUMN IF NOT EXISTS perfil      VARCHAR(10) NOT NULL DEFAULT 'neutro';
ALTER TABLE menu_items ADD COLUMN IF NOT EXISTS intensidad  INTEGER NOT NULL DEFAULT 0;
ALTER TABLE menu_items ADD COLUMN IF NOT EXISTS porte       INTEGER NOT NULL DEFAULT 2;
ALTER TABLE menu_items ADD COLUMN IF NOT EXISTS compartir   BOOLEAN NOT NULL DEFAULT FALSE;

-- Una bebida sin cafeína, para que el recomendador siempre tenga qué ofrecer.
INSERT INTO menu_items (categoria_id, nombre, descripcion, precio, imagen, orden)
SELECT (SELECT id FROM menu_categorias WHERE nombre = 'Cafés'), 'Chocolate caliente',
       'Cacao intenso con leche vaporizada. Sin cafeína, ideal para las tardes frías.', 3400.00, 'img/menu-chocolate.svg', 4
WHERE NOT EXISTS (SELECT 1 FROM menu_items WHERE nombre = 'Chocolate caliente')
  AND EXISTS (SELECT 1 FROM menu_categorias WHERE nombre = 'Cafés');

-- Etiquetas de los productos de la carta original (se aplican por nombre; los productos nuevos que cargues desde el panel
-- quedan como "comida / todo el día / neutro" y también aparecen en las recomendaciones).
UPDATE menu_items SET tipo = 'bebida', porte = 1, momento = 'todo',   intensidad = 2 WHERE nombre = 'Latte';
UPDATE menu_items SET tipo = 'bebida', porte = 1, momento = 'manana', intensidad = 3 WHERE nombre = 'Americano';
UPDATE menu_items SET tipo = 'bebida', porte = 1, momento = 'todo',   intensidad = 2 WHERE nombre = 'Capuccino';
UPDATE menu_items SET tipo = 'bebida', porte = 1, momento = 'tarde',  intensidad = 1 WHERE nombre = 'Té con leche';
UPDATE menu_items SET tipo = 'bebida', porte = 1, momento = 'tarde',  intensidad = 0 WHERE nombre = 'Chocolate caliente';

UPDATE menu_items SET momento = 'manana', perfil = 'salado', porte = 3                  WHERE nombre = 'Tostado casero';
UPDATE menu_items SET momento = 'manana', perfil = 'salado', porte = 3                  WHERE nombre = 'Tostada de palta';
UPDATE menu_items SET momento = 'manana', perfil = 'dulce',  porte = 2                  WHERE nombre = 'Bowl de avena';
UPDATE menu_items SET momento = 'manana', perfil = 'neutro', porte = 3                  WHERE nombre = 'Desayuno completo';
UPDATE menu_items SET momento = 'todo',   perfil = 'dulce',  porte = 1, compartir = TRUE WHERE nombre = 'Medialunas (x3)';
UPDATE menu_items SET momento = 'tarde',  perfil = 'dulce',  porte = 2                  WHERE nombre = 'Scones caseros';
UPDATE menu_items SET momento = 'tarde',  perfil = 'dulce',  porte = 2                  WHERE nombre = 'Roll de canela';
UPDATE menu_items SET momento = 'tarde',  perfil = 'dulce',  porte = 1                  WHERE nombre = 'Cupcake del día';
UPDATE menu_items SET momento = 'tarde',  perfil = 'dulce',  porte = 2, compartir = TRUE WHERE nombre = 'Red velvet';
UPDATE menu_items SET momento = 'tarde',  perfil = 'dulce',  porte = 2, compartir = TRUE WHERE nombre = 'Torta de chocolate';
UPDATE menu_items SET momento = 'tarde',  perfil = 'dulce',  porte = 2                  WHERE nombre = 'Cheesecake';
UPDATE menu_items SET momento = 'tarde',  perfil = 'dulce',  porte = 3, compartir = TRUE WHERE nombre = 'Brownie con helado';
UPDATE menu_items SET momento = 'todo',   perfil = 'dulce',  porte = 1                  WHERE nombre = 'Cookie bar';
UPDATE menu_items SET momento = 'tarde',  perfil = 'dulce',  porte = 2, compartir = TRUE WHERE nombre = 'Tarta de manzana';

-- Visitas de ejemplo con asistencia ya registrada, para poder probar el Pasaporte desde el principio:
-- código BLS-DEMO01 + email camila@example.com (4 sellos, a uno del primer premio).
INSERT INTO reservas (codigo, nombre, email, telefono, fecha, hora, personas, mensaje, asistio_en) VALUES
    ('BLS-DEMO11', 'Camila Rossi', 'camila@example.com', '2915550101', CURRENT_DATE - 28, '09:30', 2, NULL, (CURRENT_DATE - 28) + TIME '09:35'),
    ('BLS-DEMO12', 'Camila Rossi', 'camila@example.com', '2915550101', CURRENT_DATE - 19, '17:30', 2, NULL, (CURRENT_DATE - 19) + TIME '17:40'),
    ('BLS-DEMO13', 'Camila Rossi', 'camila@example.com', '2915550101', CURRENT_DATE - 11, '16:30', 6, 'Cumpleaños', (CURRENT_DATE - 11) + TIME '16:35'),
    ('BLS-DEMO14', 'Camila Rossi', 'camila@example.com', '2915550101', CURRENT_DATE - 5, '10:30', 1, NULL, (CURRENT_DATE - 5) + TIME '10:30')
    ON CONFLICT (codigo) DO NOTHING;
