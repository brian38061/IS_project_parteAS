CREATE DATABASE IF NOT EXISTS ipn_motocicletas CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ipn_motocicletas;

CREATE TABLE academic_units (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(150) NOT NULL,
  code VARCHAR(50) NOT NULL UNIQUE,
  status ENUM('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE user_types (
  id TINYINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(50) NOT NULL UNIQUE,
  created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE users (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  academic_unit_id BIGINT UNSIGNED NOT NULL,
  user_type_id TINYINT UNSIGNED NOT NULL,
  institutional_id VARCHAR(80) NOT NULL,
  first_name VARCHAR(80) NOT NULL,
  last_name VARCHAR(120) NOT NULL,
  email VARCHAR(180) NOT NULL,
  phone VARCHAR(30) NULL,
  profile_photo_path VARCHAR(255) NULL,
  identity_document_path VARCHAR(255) NULL,
  institutional_document_path VARCHAR(255) NULL,
  privacy_accepted_at DATETIME NULL,
  password_hash VARCHAR(255) NOT NULL,
  status ENUM('PENDING_REVIEW','ACTIVE','SUSPENDED','REJECTED','ANONYMIZED') NOT NULL DEFAULT 'PENDING_REVIEW',
  approved_at DATETIME NULL,
  approved_by BIGINT UNSIGNED NULL,
  last_login_at DATETIME NULL,
  created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uq_users_email (email),
  UNIQUE KEY uq_users_institutional (academic_unit_id, institutional_id),
  KEY idx_users_status (academic_unit_id, status),
  CONSTRAINT fk_users_unit FOREIGN KEY (academic_unit_id) REFERENCES academic_units(id),
  CONSTRAINT fk_users_type FOREIGN KEY (user_type_id) REFERENCES user_types(id),
  CONSTRAINT fk_users_approver FOREIGN KEY (approved_by) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE roles (
  id SMALLINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(60) NOT NULL UNIQUE,
  description VARCHAR(180) NULL
) ENGINE=InnoDB;

CREATE TABLE permissions (
  id SMALLINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL UNIQUE,
  description VARCHAR(180) NULL
) ENGINE=InnoDB;

CREATE TABLE role_permissions (
  role_id SMALLINT UNSIGNED NOT NULL,
  permission_id SMALLINT UNSIGNED NOT NULL,
  PRIMARY KEY (role_id, permission_id),
  FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
  FOREIGN KEY (permission_id) REFERENCES permissions(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE user_roles (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT UNSIGNED NOT NULL,
  role_id SMALLINT UNSIGNED NOT NULL,
  academic_unit_id BIGINT UNSIGNED NULL,
  UNIQUE KEY uq_user_role_scope (user_id, role_id, academic_unit_id),
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
  FOREIGN KEY (academic_unit_id) REFERENCES academic_units(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE motorcycles (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  plate VARCHAR(30) NOT NULL,
  plate_normalized VARCHAR(30) NOT NULL,
  brand VARCHAR(80) NOT NULL,
  model VARCHAR(80) NOT NULL,
  color VARCHAR(50) NOT NULL,
  model_year SMALLINT UNSIGNED NULL,
  distinguishing_features VARCHAR(255) NULL,
  vehicle_photo_path VARCHAR(255) NULL,
  plate_photo_path VARCHAR(255) NULL,
  ownership_document_path VARCHAR(255) NULL,
  status ENUM('PENDING','ACTIVE','SUSPENDED','INACTIVE') NOT NULL DEFAULT 'PENDING',
  created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uq_motorcycles_plate (plate_normalized),
  KEY idx_motorcycles_status (status)
) ENGINE=InnoDB;

CREATE TABLE user_motorcycles (
  user_id BIGINT UNSIGNED NOT NULL,
  motorcycle_id BIGINT UNSIGNED NOT NULL,
  relationship_type ENUM('OWNER','AUTHORIZED') NOT NULL DEFAULT 'OWNER',
  status ENUM('PENDING','ACTIVE','INACTIVE') NOT NULL DEFAULT 'PENDING',
  created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (user_id, motorcycle_id),
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  FOREIGN KEY (motorcycle_id) REFERENCES motorcycles(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE qr_credentials (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT UNSIGNED NOT NULL,
  token_hash CHAR(64) NOT NULL,
  status ENUM('ACTIVE','REVOKED','EXPIRED') NOT NULL DEFAULT 'ACTIVE',
  issued_at DATETIME NOT NULL,
  expires_at DATETIME NULL,
  revoked_at DATETIME NULL,
  revoked_by BIGINT UNSIGNED NULL,
  UNIQUE KEY uq_qr_hash (token_hash),
  KEY idx_qr_user_status (user_id, status),
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  FOREIGN KEY (revoked_by) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE access_points (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  academic_unit_id BIGINT UNSIGNED NOT NULL,
  name VARCHAR(100) NOT NULL,
  kind VARCHAR(50) NOT NULL DEFAULT 'CASETA',
  status ENUM('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
  UNIQUE KEY uq_access_point (academic_unit_id, name),
  FOREIGN KEY (academic_unit_id) REFERENCES academic_units(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE access_sessions (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  academic_unit_id BIGINT UNSIGNED NOT NULL,
  user_id BIGINT UNSIGNED NOT NULL,
  motorcycle_id BIGINT UNSIGNED NOT NULL,
  entry_point_id BIGINT UNSIGNED NOT NULL,
  exit_point_id BIGINT UNSIGNED NULL,
  entered_by BIGINT UNSIGNED NOT NULL,
  exited_by BIGINT UNSIGNED NULL,
  status ENUM('OPEN','CLOSED','INCIDENT') NOT NULL DEFAULT 'OPEN',
  entry_at DATETIME NOT NULL,
  exit_at DATETIME NULL,
  entry_idempotency_key VARCHAR(100) NULL,
  exit_idempotency_key VARCHAR(100) NULL,
  entry_photo_path VARCHAR(255) NULL,
  entry_plate_photo_path VARCHAR(255) NULL,
  exit_photo_path VARCHAR(255) NULL,
  notes VARCHAR(500) NULL,
  created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  open_motorcycle_id BIGINT UNSIGNED GENERATED ALWAYS AS (IF(status = 'OPEN', motorcycle_id, NULL)) STORED,
  UNIQUE KEY uq_open_motorcycle (open_motorcycle_id),
  UNIQUE KEY uq_entry_idempotency (entered_by, entry_idempotency_key),
  UNIQUE KEY uq_exit_idempotency (exited_by, exit_idempotency_key),
  KEY idx_access_open (academic_unit_id, status, entry_at),
  KEY idx_access_history (user_id, motorcycle_id, entry_at),
  FOREIGN KEY (academic_unit_id) REFERENCES academic_units(id),
  FOREIGN KEY (user_id) REFERENCES users(id),
  FOREIGN KEY (motorcycle_id) REFERENCES motorcycles(id),
  FOREIGN KEY (entry_point_id) REFERENCES access_points(id),
  FOREIGN KEY (exit_point_id) REFERENCES access_points(id) ON DELETE SET NULL,
  FOREIGN KEY (entered_by) REFERENCES users(id),
  FOREIGN KEY (exited_by) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE incidents (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  academic_unit_id BIGINT UNSIGNED NOT NULL,
  access_session_id BIGINT UNSIGNED NULL,
  user_id BIGINT UNSIGNED NULL,
  motorcycle_id BIGINT UNSIGNED NULL,
  reported_by BIGINT UNSIGNED NOT NULL,
  type VARCHAR(80) NOT NULL,
  severity ENUM('INFO','WARNING','CRITICAL') NOT NULL DEFAULT 'WARNING',
  description TEXT NOT NULL,
  status ENUM('OPEN','IN_REVIEW','RESOLVED','CANCELLED') NOT NULL DEFAULT 'OPEN',
  resolution TEXT NULL,
  resolved_by BIGINT UNSIGNED NULL,
  resolved_at DATETIME NULL,
  created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_incidents_status (academic_unit_id, status, created_at),
  FOREIGN KEY (academic_unit_id) REFERENCES academic_units(id),
  FOREIGN KEY (access_session_id) REFERENCES access_sessions(id) ON DELETE SET NULL,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
  FOREIGN KEY (motorcycle_id) REFERENCES motorcycles(id) ON DELETE SET NULL,
  FOREIGN KEY (reported_by) REFERENCES users(id),
  FOREIGN KEY (resolved_by) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE incident_evidence (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  incident_id BIGINT UNSIGNED NOT NULL,
  file_path VARCHAR(255) NOT NULL,
  created_by BIGINT UNSIGNED NOT NULL,
  created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (incident_id) REFERENCES incidents(id) ON DELETE CASCADE,
  FOREIGN KEY (created_by) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE audit_logs (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  actor_user_id BIGINT UNSIGNED NULL,
  academic_unit_id BIGINT UNSIGNED NULL,
  action VARCHAR(100) NOT NULL,
  entity_type VARCHAR(80) NULL,
  entity_id BIGINT UNSIGNED NULL,
  result ENUM('SUCCESS','DENIED','FAILURE') NOT NULL DEFAULT 'SUCCESS',
  metadata JSON NULL,
  ip_address VARCHAR(45) NULL,
  created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_audit_date (academic_unit_id, created_at),
  KEY idx_audit_entity (entity_type, entity_id),
  FOREIGN KEY (actor_user_id) REFERENCES users(id) ON DELETE SET NULL,
  FOREIGN KEY (academic_unit_id) REFERENCES academic_units(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE auth_sessions (
  id CHAR(64) PRIMARY KEY,
  user_id BIGINT UNSIGNED NOT NULL,
  ip_address VARCHAR(45) NULL,
  user_agent VARCHAR(255) NULL,
  last_activity_at DATETIME NOT NULL,
  expires_at DATETIME NOT NULL,
  revoked_at DATETIME NULL,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE devices (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT UNSIGNED NOT NULL,
  device_identifier VARCHAR(180) NOT NULL,
  app_version VARCHAR(30) NULL,
  status ENUM('ACTIVE','REVOKED') NOT NULL DEFAULT 'ACTIVE',
  last_activity_at DATETIME NULL,
  UNIQUE KEY uq_device_identifier (device_identifier),
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE api_tokens (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT UNSIGNED NOT NULL,
  device_identifier VARCHAR(180) NOT NULL,
  token_hash CHAR(64) NOT NULL,
  expires_at DATETIME NOT NULL,
  revoked_at DATETIME NULL,
  last_used_at DATETIME NULL,
  created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uq_api_token_hash (token_hash),
  KEY idx_api_token_user (user_id, revoked_at, expires_at),
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE notifications (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT UNSIGNED NOT NULL,
  type VARCHAR(80) NOT NULL,
  title VARCHAR(160) NOT NULL,
  body VARCHAR(500) NOT NULL,
  channel ENUM('INTERNAL','PUSH','EMAIL') NOT NULL DEFAULT 'INTERNAL',
  status ENUM('PENDING','SENT','FAILED','READ') NOT NULL DEFAULT 'PENDING',
  sent_at DATETIME NULL,
  read_at DATETIME NULL,
  created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE system_settings (
  id BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
  academic_unit_id BIGINT UNSIGNED NOT NULL,
  setting_key VARCHAR(100) NOT NULL,
  setting_value VARCHAR(255) NOT NULL,
  updated_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uq_system_setting (academic_unit_id, setting_key),
  FOREIGN KEY (academic_unit_id) REFERENCES academic_units(id) ON DELETE CASCADE
) ENGINE=InnoDB;

INSERT INTO academic_units (name, code) VALUES ('Escuela Superior de Cómputo (ESCOM)', 'ESCOM');
INSERT INTO user_types (name) VALUES ('ESTUDIANTE'), ('TRABAJADOR'), ('PROFESOR'), ('PERSONAL_LIMPIEZA'), ('EXTERNO'), ('DIRECTIVO'), ('POLICIA'), ('ADMINISTRATIVO');
INSERT INTO roles (name, description) VALUES ('PROPIETARIO','Estudiante o trabajador con motocicleta'), ('SEGURIDAD','Personal de seguridad'), ('ADMINISTRADOR','Administrador operativo'), ('SUPERADMINISTRADOR','Administrador global');
INSERT INTO permissions (name, description) VALUES
('user.view','Consultar usuarios'),('user.manage','Aprobar y administrar usuarios'),('motorcycle.view','Consultar motocicletas'),('motorcycle.manage','Aprobar y administrar motocicletas'),('qr.view','Consultar QR propio'),('qr.scan','Escanear QR'),('qr.revoke','Revocar QR'),('access.entry','Registrar entradas'),('access.exit','Registrar salidas'),('access.view','Consultar accesos'),('access.override','Autorizar correcciones de acceso'),('incident.view','Consultar incidencias'),('incident.manage','Gestionar incidencias'),('reports.view','Consultar reportes'),('reports.export','Exportar reportes'),('audit.view','Consultar auditoría'),('configuration.manage','Gestionar configuración');

INSERT INTO access_points (academic_unit_id, name, kind) SELECT id, 'Acceso principal', 'ENTRY' FROM academic_units WHERE code = 'ESCOM';
INSERT INTO access_points (academic_unit_id, name, kind) SELECT id, 'Salida norte', 'EXIT' FROM academic_units WHERE code = 'ESCOM';
INSERT INTO access_points (academic_unit_id, name, kind) SELECT id, 'Salida sur', 'EXIT' FROM academic_units WHERE code = 'ESCOM';
INSERT INTO system_settings (academic_unit_id, setting_key, setting_value) SELECT id, 'access_capacity', '0' FROM academic_units WHERE code = 'ESCOM';
INSERT INTO system_settings (academic_unit_id, setting_key, setting_value) SELECT id, 'qr_ttl_seconds', '300' FROM academic_units WHERE code = 'ESCOM';
INSERT INTO system_settings (academic_unit_id, setting_key, setting_value) SELECT id, 'geofence_radius_meters', '100' FROM academic_units WHERE code = 'ESCOM';

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p WHERE r.name = 'PROPIETARIO' AND p.name IN ('qr.view','motorcycle.view');
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p WHERE r.name = 'SEGURIDAD' AND p.name IN ('qr.scan','access.entry','access.exit','access.view','access.override','incident.view','incident.manage');
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p WHERE r.name = 'ADMINISTRADOR' AND p.name IN ('user.view','motorcycle.view','access.view','incident.view','incident.manage','reports.view','reports.export');
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p WHERE r.name = 'SUPERADMINISTRADOR';
