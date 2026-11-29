-- 1. Inicialización de Roles del Sistema
INSERT INTO rol (id_rol, nombre, descripcion) VALUES
(1, 'Administrador', 'Control total del sistema, configuración y gestión de usuarios y roles'),
(2, 'Funcionario', 'Gestión, revisión, atención y derivación de reclamos ciudadanos')
ON CONFLICT (id_rol) DO NOTHING;

-- 2. Inicialización de Áreas Municipales
INSERT INTO area (id_area, nombre, descripcion) VALUES
(1, 'Atención al Ciudadano', 'Mesa de partes, recepción inicial y derivación de reclamos'),
(2, 'Obras Públicas', 'Mantenimiento de pistas, veredas e infraestructura'),
(3, 'Gestión Ambiental', 'Limpieza pública y mantenimiento de áreas verdes'),
(4, 'Administracion General', 'Administracion del departamento principal administrativo')
ON CONFLICT (id_area) DO NOTHING;

-- 3. Usuarios del Sistema
-- Admin (Rol 1) -> admin_root | admin123
INSERT INTO usuario (id_usuario, nombre_usuario, nombres, correo, contrasena, estado, id_rol, id_area) VALUES
(1, 'admin_root', 'Administrador del Sistema', 'admin@municipalidad.gob.pe', '$2a$10$MEgE9cmiG7.CwT0JLLSxxew3kRsg2lFnjp9qV8E12gDpvW6ggVCc.', true, 1, 4)
ON CONFLICT (id_usuario) DO NOTHING;

-- Funcionario 1: Atención al Ciudadano (Área 1) -> funcionario_juan | func123
INSERT INTO usuario (id_usuario, nombre_usuario, nombres, correo, contrasena, estado, id_rol, id_area) VALUES
(2, 'funcionario_juan', 'Juan Pérez (Atención al Público)', 'juan@municipalidad.gob.pe', '$2a$10$5wwfXufKmjfyWF7oBZMlAOo7izugY64XwAtuQJcaH9F.EEMUmAKTa', true, 2, 1)
ON CONFLICT (id_usuario) DO NOTHING;

-- Funcionario 2: Obras Públicas (Área 2) -> funcionario_carlos | func123
INSERT INTO usuario (id_usuario, nombre_usuario, nombres, correo, contrasena, estado, id_rol, id_area) VALUES
(3, 'funcionario_carlos', 'Carlos Ramos (Obras Públicas)', 'carlos@municipalidad.gob.pe', '$2a$10$5wwfXufKmjfyWF7oBZMlAOo7izugY64XwAtuQJcaH9F.EEMUmAKTa', true, 2, 2)
ON CONFLICT (id_usuario) DO NOTHING;

-- Funcionario 3: Gestión Ambiental (Área 3) -> funcionario_ana | func123
INSERT INTO usuario (id_usuario, nombre_usuario, nombres, correo, contrasena, estado, id_rol, id_area) VALUES
(4, 'funcionario_ana', 'Ana Torres (Gestión Ambiental)', 'ana@municipalidad.gob.pe', '$2a$10$5wwfXufKmjfyWF7oBZMlAOo7izugY64XwAtuQJcaH9F.EEMUmAKTa', true, 2, 3)
ON CONFLICT (id_usuario) DO NOTHING;

-- 4. Inicialización de Categorías Fijas de Reclamo
INSERT INTO categoria (id_categoria, nombre, descripcion) VALUES
(1, 'Limpieza Pública', 'Recojo de residuos sólidos, desmonte o falta de barrido en calles y parques'),
(2, 'Seguridad y Serenazgo', 'Falta de patrullaje, comercio ambulatorio no autorizado o consumo de alcohol en vía pública'),
(3, 'Áreas Verdes', 'Falta de poda, riego o mantenimiento en parques y jardines')
ON CONFLICT (id_categoria) DO NOTHING;

-- 5. Inicialización de un Ciudadano de prueba
INSERT INTO ciudadano (id_ciudadano, dni, nombres, apellidos, correo, telefono, sexo) VALUES
(1, '72345678', 'María', 'López', 'maria.lopez@email.com', '987654321', 'F')
ON CONFLICT (id_ciudadano) DO NOTHING;

-- 6. Inicialización de Reclamos (3 en Atención al Ciudadano + 2 derivados a Obras Públicas y Gestión Ambiental)
INSERT INTO reclamo (id_reclamo, asunto, descripcion, estado, fecha_registro, prioridad, id_ciudadano, id_categoria, id_area, id_usuario_asignado) VALUES
(1, 'Vereda rota en la plaza', 'Hay un bache peligroso en la vereda que dificulta el paso peatonal.', 'REGISTRADO', CURRENT_TIMESTAMP - INTERVAL '5 hours', 'ALTA', 1, 2, 1, 2),
(2, 'Basura acumulada en parque', 'Hace 3 días no pasa el camión recolector por el parque central.', 'REGISTRADO', CURRENT_TIMESTAMP - INTERVAL '1 day', 'MEDIA', 1, 1, 1, 2),
(3, 'Falta de patrullaje nocturno', 'Se requiere mayor presencia de serenazgo en la avenida principal.', 'EN_PROCESO', CURRENT_TIMESTAMP - INTERVAL '3 hours', 'BAJA', 1, 2, 1, 2),
(4, 'Pista hundida en avenida principal', 'Hundimiento de asfalto que representa riesgo para vehículos y peatones.', 'EN_PROCESO', CURRENT_TIMESTAMP - INTERVAL '2 hours', 'ALTA', 1, 2, 2, 3),
(5, 'Poda urgente de árboles', 'Ramas secas a punto de caer sobre las bancas del parque infantil.', 'EN_PROCESO', CURRENT_TIMESTAMP - INTERVAL '1 hour', 'MEDIA', 1, 3, 3, 4)
ON CONFLICT (id_reclamo) DO NOTHING;

-- 7. Notificaciones de prueba filtradas por usuario/área
INSERT INTO notificacion (id_notificacion, id_reclamo, id_usuario_destino, asunto, mensaje, estado, leida, fecha_envio) VALUES
(1, 1, 2, 'Nuevo reclamo asignado', 'Se registró el reclamo N° 1 en Atención al Ciudadano.', 'ENVIADO', false, NOW() - INTERVAL '4 hours'),
(2, 2, 2, 'Seguimiento pendiente', 'El reclamo N° 2 lleva más de 24 horas sin atención.', 'ENVIADO', true, NOW() - INTERVAL '1 day'),
(3, 3, 2, 'Reclamo en proceso', 'El reclamo N° 3 requiere actualización de estado.', 'ENVIADO', false, NOW() - INTERVAL '2 hours'),
(4, 4, 3, 'Caso derivado a Obras Públicas', 'Se te derivó el reclamo N° 4 sobre pista hundida en avenida principal.', 'ENVIADO', false, NOW() - INTERVAL '1 hour'),
(5, 5, 4, 'Caso derivado a Gestión Ambiental', 'Se te derivó el reclamo N° 5 sobre poda urgente de árboles.', 'ENVIADO', false, NOW() - INTERVAL '30 minutes')
ON CONFLICT (id_notificacion) DO NOTHING;

-- 8. Sincronizar secuencias de PostgreSQL
SELECT setval(pg_get_serial_sequence('rol', 'id_rol'), COALESCE((SELECT MAX(id_rol) FROM rol), 1));
SELECT setval(pg_get_serial_sequence('area', 'id_area'), COALESCE((SELECT MAX(id_area) FROM area), 1));
SELECT setval(pg_get_serial_sequence('usuario', 'id_usuario'), COALESCE((SELECT MAX(id_usuario) FROM usuario), 1));
SELECT setval(pg_get_serial_sequence('categoria', 'id_categoria'), COALESCE((SELECT MAX(id_categoria) FROM categoria), 1));
SELECT setval(pg_get_serial_sequence('ciudadano', 'id_ciudadano'), COALESCE((SELECT MAX(id_ciudadano) FROM ciudadano), 1));
SELECT setval(pg_get_serial_sequence('reclamo', 'id_reclamo'), COALESCE((SELECT MAX(id_reclamo) FROM reclamo), 1));
SELECT setval(pg_get_serial_sequence('notificacion', 'id_notificacion'), COALESCE((SELECT MAX(id_notificacion) FROM notificacion), 1));