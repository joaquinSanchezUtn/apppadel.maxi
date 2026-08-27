-- Seed de desarrollo (perfil "dev" únicamente, ver spring.flyway.locations en application.yml).
-- Repeatable + IDs fijos + INSERT IGNORE: idempotente, se puede volver a editar y correr sin romper nada.
-- Los turnos NO se cargan acá: los genera el ApplicationRunner de dev llamando al servicio real
-- (así el seed ejercita el mismo código que producción).

-- ===================== Complejos =====================

INSERT IGNORE INTO complejo
  (id, nombre, direccion, zona, telefono, hora_apertura, hora_cierre, duracion_turno_min, activo, creado_en)
VALUES
  (1, 'Padel Norte',        'Av. Constitución 5800', 'Constitución', '223-4550001', '08:00:00', '23:00:00', 60, TRUE, NOW(6)),
  (2, 'Cancha 9 de Julio',  '9 de Julio 3200',        'Centro',       '223-4550002', '09:00:00', '22:30:00', 90, TRUE, NOW(6));

-- ===================== Canchas =====================
-- Complejo 1: cancha 1 techada, cancha 2 descubierta. Complejo 2: cancha 3 techada (única).

INSERT IGNORE INTO cancha (id, complejo_id, nombre, techada, activa)
VALUES
  (1, 1, 'Cancha 1', TRUE,  TRUE),
  (2, 1, 'Cancha 2', FALSE, TRUE),
  (3, 2, 'Central',  TRUE,  TRUE);

-- ===================== Precios por franja =====================
-- Lunes a viernes: apertura-17:00 = valle, 17:00-cierre = pico. Sábado y domingo: apertura-cierre único.
-- La cancha descubierta (id 2) cobra el 80% del resto: 8000/12000/14000 -> 6400/9600/11200.

-- Cancha 1 (Padel Norte, 08:00-23:00, techada)
INSERT IGNORE INTO precio_franja (cancha_id, dia_semana, hora_desde, hora_hasta, precio) VALUES
  (1, 1, '08:00:00', '17:00:00', 8000.00), (1, 1, '17:00:00', '23:00:00', 12000.00),
  (1, 2, '08:00:00', '17:00:00', 8000.00), (1, 2, '17:00:00', '23:00:00', 12000.00),
  (1, 3, '08:00:00', '17:00:00', 8000.00), (1, 3, '17:00:00', '23:00:00', 12000.00),
  (1, 4, '08:00:00', '17:00:00', 8000.00), (1, 4, '17:00:00', '23:00:00', 12000.00),
  (1, 5, '08:00:00', '17:00:00', 8000.00), (1, 5, '17:00:00', '23:00:00', 12000.00),
  (1, 6, '08:00:00', '23:00:00', 14000.00),
  (1, 7, '08:00:00', '23:00:00', 14000.00);

-- Cancha 2 (Padel Norte, 08:00-23:00, descubierta, -20%)
INSERT IGNORE INTO precio_franja (cancha_id, dia_semana, hora_desde, hora_hasta, precio) VALUES
  (2, 1, '08:00:00', '17:00:00', 6400.00), (2, 1, '17:00:00', '23:00:00', 9600.00),
  (2, 2, '08:00:00', '17:00:00', 6400.00), (2, 2, '17:00:00', '23:00:00', 9600.00),
  (2, 3, '08:00:00', '17:00:00', 6400.00), (2, 3, '17:00:00', '23:00:00', 9600.00),
  (2, 4, '08:00:00', '17:00:00', 6400.00), (2, 4, '17:00:00', '23:00:00', 9600.00),
  (2, 5, '08:00:00', '17:00:00', 6400.00), (2, 5, '17:00:00', '23:00:00', 9600.00),
  (2, 6, '08:00:00', '23:00:00', 11200.00),
  (2, 7, '08:00:00', '23:00:00', 11200.00);

-- Cancha 3 (Cancha 9 de Julio, 09:00-22:30, techada)
INSERT IGNORE INTO precio_franja (cancha_id, dia_semana, hora_desde, hora_hasta, precio) VALUES
  (3, 1, '09:00:00', '17:00:00', 8000.00), (3, 1, '17:00:00', '22:30:00', 12000.00),
  (3, 2, '09:00:00', '17:00:00', 8000.00), (3, 2, '17:00:00', '22:30:00', 12000.00),
  (3, 3, '09:00:00', '17:00:00', 8000.00), (3, 3, '17:00:00', '22:30:00', 12000.00),
  (3, 4, '09:00:00', '17:00:00', 8000.00), (3, 4, '17:00:00', '22:30:00', 12000.00),
  (3, 5, '09:00:00', '17:00:00', 8000.00), (3, 5, '17:00:00', '22:30:00', 12000.00),
  (3, 6, '09:00:00', '22:30:00', 14000.00),
  (3, 7, '09:00:00', '22:30:00', 14000.00);

-- ===================== Jugadores =====================

INSERT IGNORE INTO jugador (id, google_sub, nombre, email, telefono, strikes, creado_en) VALUES
  (1, 'dev-sub-1', 'Joaquín Sánchez', 'joaquin@dev.local', NULL, 0, NOW(6)),
  (2, 'dev-sub-2', 'Maxi Pérez',      'maxi@dev.local',    NULL, 0, NOW(6)),
  (3, 'dev-sub-3', 'Ana Gómez',       'ana@dev.local',     NULL, 0, NOW(6));

-- ===================== Administradores =====================
-- El jugador 2 (Maxi) administra el complejo 1 (Padel Norte).

INSERT IGNORE INTO administrador (jugador_id, complejo_id, creado_en) VALUES
  (2, 1, NOW(6));
