-- =====================================================================
-- Sample seed data for the Cloud-Based Network Monitoring System
-- Runs automatically on startup (spring.sql.init.mode=always) against
-- the schema Hibernate just created (spring.jpa.hibernate.ddl-auto=create).
-- =====================================================================

-- ---------------------------------------------------------------------
-- Users
--   admin    / admin123     -> ROLE_ADMIN
--   jdoe     / user123      -> ROLE_USER
--   operator / operator123  -> ROLE_USER
-- (Passwords below are BCrypt hashes of the plaintext passwords above)
-- ---------------------------------------------------------------------
INSERT INTO users (id, username, password, email, role, enabled, created_at) VALUES
(1, 'admin',    '$2b$10$lBDGUhkBxixKgi1UzZVBAOCxtrhQvMS5GU0TSDp7LZZtaVc58vRc2', 'admin@networkmonitor.io',    'ROLE_ADMIN', true, NOW()),
(2, 'jdoe',     '$2b$10$KcYVUF1exQeilXh7lGpXoe9WkqQpKbfR3bl1d0YvI7hWQVlCX00aG', 'jdoe@networkmonitor.io',     'ROLE_USER',  true, NOW()),
(3, 'operator', '$2b$10$jRCwAmLoLqUgjOX5kfTiAO1RjhDcRTvgtfX6BbbhIBgRZloxK4986', 'operator@networkmonitor.io', 'ROLE_USER',  true, NOW());

-- ---------------------------------------------------------------------
-- Devices (simulated network infrastructure)
-- ---------------------------------------------------------------------
INSERT INTO devices (id, name, ip_address, device_type, status, location, added_by, created_at) VALUES
(1, 'Core Router 1',        '10.0.0.1',   'ROUTER',       'ONLINE',  'HQ - Server Room A', 1, NOW()),
(2, 'Edge Switch 12',       '10.0.1.12',  'SWITCH',       'ONLINE',  'HQ - Floor 2',        1, NOW()),
(3, 'App Server 01',        '10.0.2.21',  'SERVER',       'ONLINE',  'Data Center - Rack 4',1, NOW()),
(4, 'Perimeter Firewall',   '10.0.0.254', 'FIREWALL',     'ONLINE',  'HQ - Server Room A',  1, NOW()),
(5, 'Office Access Point 3','10.0.5.30',  'ACCESS_POINT', 'WARNING', 'HQ - Floor 3',        2, NOW()),
(6, 'DB Load Balancer',     '10.0.2.5',   'LOAD_BALANCER','OFFLINE', 'Data Center - Rack 2',3, NOW());

-- ---------------------------------------------------------------------
-- Historical network stats (a short recent history per device)
-- ---------------------------------------------------------------------
INSERT INTO network_stats (device_id, bandwidth_mbps, latency_ms, packet_loss_percent, cpu_usage_percent, memory_usage_percent, recorded_at) VALUES
(1, 820.5, 12.3, 0.1, 34.2, 55.1, NOW() - INTERVAL 60 MINUTE),
(1, 795.2, 14.8, 0.2, 38.9, 57.3, NOW() - INTERVAL 45 MINUTE),
(1, 810.0, 11.1, 0.1, 33.0, 54.0, NOW() - INTERVAL 30 MINUTE),
(1, 760.4, 16.4, 0.3, 41.7, 59.8, NOW() - INTERVAL 15 MINUTE),

(2, 430.1, 22.5, 0.5, 45.6, 62.0, NOW() - INTERVAL 60 MINUTE),
(2, 410.7, 25.1, 0.6, 47.2, 63.5, NOW() - INTERVAL 45 MINUTE),
(2, 455.3, 20.9, 0.4, 44.0, 60.1, NOW() - INTERVAL 30 MINUTE),
(2, 402.8, 27.6, 0.7, 49.9, 65.2, NOW() - INTERVAL 15 MINUTE),

(3, 610.2, 45.0, 1.2, 72.5, 80.3, NOW() - INTERVAL 60 MINUTE),
(3, 590.8, 48.3, 1.5, 78.1, 83.9, NOW() - INTERVAL 45 MINUTE),
(3, 575.1, 52.7, 1.8, 81.4, 86.2, NOW() - INTERVAL 30 MINUTE),
(3, 560.0, 55.9, 2.0, 84.9, 88.7, NOW() - INTERVAL 15 MINUTE),

(4, 340.6, 8.2,  0.1, 25.3, 40.5, NOW() - INTERVAL 60 MINUTE),
(4, 335.9, 9.0,  0.1, 26.7, 41.8, NOW() - INTERVAL 45 MINUTE),
(4, 350.2, 7.5,  0.0, 24.1, 39.2, NOW() - INTERVAL 30 MINUTE),
(4, 320.4, 10.3, 0.2, 28.6, 43.0, NOW() - INTERVAL 15 MINUTE),

(5, 95.3,  165.2, 6.8, 55.0, 60.4, NOW() - INTERVAL 60 MINUTE),
(5, 88.7,  172.9, 7.2, 58.3, 62.9, NOW() - INTERVAL 45 MINUTE),
(5, 80.1,  180.4, 8.1, 61.7, 65.5, NOW() - INTERVAL 30 MINUTE),
(5, 75.6,  190.8, 8.9, 63.2, 68.0, NOW() - INTERVAL 15 MINUTE),

(6, 500.0, 30.0, 0.5, 65.0, 70.0, NOW() - INTERVAL 180 MINUTE),
(6, 480.5, 33.2, 0.6, 68.4, 72.1, NOW() - INTERVAL 120 MINUTE);

-- ---------------------------------------------------------------------
-- Alerts (mix of resolved and active, matching the stats above)
-- ---------------------------------------------------------------------
INSERT INTO alerts (device_id, alert_type, severity, message, resolved, created_at, resolved_at) VALUES
(3, 'HIGH_CPU',     'MEDIUM',   'High CPU usage on App Server 01: 84.9%',              false, NOW() - INTERVAL 15 MINUTE, NULL),
(3, 'HIGH_MEMORY',  'MEDIUM',   'High memory usage on App Server 01: 88.7%',           false, NOW() - INTERVAL 15 MINUTE, NULL),
(5, 'HIGH_LATENCY', 'HIGH',     'High latency detected on Office Access Point 3: 190.8 ms', false, NOW() - INTERVAL 15 MINUTE, NULL),
(5, 'PACKET_LOSS',  'HIGH',     'Packet loss detected on Office Access Point 3: 8.9%', false, NOW() - INTERVAL 15 MINUTE, NULL),
(6, 'DEVICE_OFFLINE','CRITICAL','DB Load Balancer (10.0.2.5) has gone offline',        false, NOW() - INTERVAL 90 MINUTE, NULL),
(2, 'HIGH_LATENCY', 'HIGH',     'High latency detected on Edge Switch 12: 158.3 ms',   true,  NOW() - INTERVAL 240 MINUTE, NOW() - INTERVAL 200 MINUTE),
(1, 'LOW_BANDWIDTH','LOW',      'Low bandwidth on Core Router 1: 4.2 Mbps',            true,  NOW() - INTERVAL 300 MINUTE, NOW() - INTERVAL 280 MINUTE);
