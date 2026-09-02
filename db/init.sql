CREATE TABLE IF NOT EXISTS reservas (
    id          SERIAL PRIMARY KEY,
    nombre      VARCHAR(150) NOT NULL,
    email       VARCHAR(150) NOT NULL,
    telefono    VARCHAR(50),
    fecha       DATE NOT NULL,
    personas    INTEGER NOT NULL DEFAULT 1,
    mensaje     TEXT,
    estado      VARCHAR(20) NOT NULL DEFAULT 'pendiente',
    creado_en   TIMESTAMP NOT NULL DEFAULT now()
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
    imagen      VARCHAR(200) NOT NULL
);

INSERT INTO menu_categorias (nombre, orden) VALUES
    ('Cafés', 1),
    ('Desayunos', 2),
    ('Meriendas', 3),
    ('Postres', 4);

INSERT INTO menu_items (categoria_id, nombre, descripcion, precio, imagen, orden) VALUES
    ((SELECT id FROM menu_categorias WHERE nombre = 'Cafés'), 'Latte',
        'Espresso con leche vaporizada y una capa de espuma suave.', 3200.00, 'img/cafe-latte.svg', 1),
    ((SELECT id FROM menu_categorias WHERE nombre = 'Cafés'), 'Americano',
        'Espresso alargado con agua caliente, de sabor intenso.', 2600.00, 'img/cafe-americano.svg', 2),
    ((SELECT id FROM menu_categorias WHERE nombre = 'Cafés'), 'Capuccino',
        'Espresso, leche vaporizada y espuma en partes iguales.', 3300.00, 'img/cafe-capuccino.svg', 3),
    ((SELECT id FROM menu_categorias WHERE nombre = 'Desayunos'), 'Tostado casero',
        'Pan de masa madre, jamón, queso y tomate.', 4800.00, 'img/desayuno-tostado.svg', 1),
    ((SELECT id FROM menu_categorias WHERE nombre = 'Desayunos'), 'Bowl de avena',
        'Avena, frutas de estación, yogur natural y miel.', 4200.00, 'img/desayuno-avena.svg', 2),
    ((SELECT id FROM menu_categorias WHERE nombre = 'Desayunos'), 'Desayuno completo',
        'Café o té, jugo de naranja, tostadas y medialunas.', 6900.00, 'img/desayuno-completo.svg', 3),
    ((SELECT id FROM menu_categorias WHERE nombre = 'Meriendas'), 'Medialunas (x3)',
        'De manteca, horneadas todos los días.', 2900.00, 'img/merienda-medialunas.svg', 1),
    ((SELECT id FROM menu_categorias WHERE nombre = 'Meriendas'), 'Scones caseros',
        'Con mermelada casera y crema.', 3400.00, 'img/merienda-scones.svg', 2),
    ((SELECT id FROM menu_categorias WHERE nombre = 'Meriendas'), 'Té con leche',
        'Selección de tés de hebra con leche vaporizada.', 2400.00, 'img/merienda-teconleche.svg', 3),
    ((SELECT id FROM menu_categorias WHERE nombre = 'Postres'), 'Cheesecake',
        'Con coulis de frutos rojos de estación.', 4100.00, 'img/postre-cheesecake.svg', 1),
    ((SELECT id FROM menu_categorias WHERE nombre = 'Postres'), 'Brownie con helado',
        'Brownie tibio de chocolate con una bocha de helado.', 4600.00, 'img/postre-browniehelado.svg', 2),
    ((SELECT id FROM menu_categorias WHERE nombre = 'Postres'), 'Tarta de manzana',
        'Receta casera, servida tibia.', 3800.00, 'img/postre-tartamanzana.svg', 3);

INSERT INTO eventos (titulo, descripcion, fecha, imagen) VALUES
    ('Cata de cafés de origen', 'Una tarde para descubrir y comparar cafés de distintas regiones junto a nuestro equipo de barismo.', CURRENT_DATE + INTERVAL '14 days', 'img/evento-cata.svg'),
    ('Lanzamiento de la carta de primavera', 'Presentamos los nuevos sabores de temporada: postres, cafés fríos y meriendas especiales.', CURRENT_DATE + INTERVAL '30 days', 'img/evento-lanzamiento.svg'),
    ('Música en vivo, tarde de acústico', 'Un artista local nos acompaña con música en vivo mientras disfrutás tu café de la tarde.', CURRENT_DATE + INTERVAL '45 days', 'img/evento-musica.svg');