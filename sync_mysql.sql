ALTER TABLE accommodations 
  ADD COLUMN IF NOT EXISTS photo_url VARCHAR(500) NULL AFTER contact_email,
  ADD COLUMN IF NOT EXISTS gallery_photos TEXT NULL AFTER photo_url,
  ADD COLUMN IF NOT EXISTS amenities TEXT NULL AFTER gallery_photos,
  ADD COLUMN IF NOT EXISTS cancellation_policy TEXT NULL AFTER amenities;

DELETE FROM rooms;
DELETE FROM accommodations;
DELETE FROM admins;
DELETE FROM users WHERE email NOT IN ('chanlanmiddle08@gmail.com', 'chanlanmiddle07@gmail.com');

INSERT IGNORE INTO users (first_name, last_name, email, phone_number, password_hash, user_type, is_active, created_at, updated_at)
VALUES ('Admin', 'NAVCOM', 'admin@navcom.com', '+255700000000', '$2a$12$osc8UqObtaTpVZuaPaaWaeiKX6ChoRfoBPE1fwbK15e2X41GTtGW2', 'admin', 1, NOW(), NOW());

SET @admin_user_id = (SELECT user_id FROM users WHERE email = 'admin@navcom.com');

INSERT IGNORE INTO admins (user_id, admin_level, is_active, created_at, updated_at)
VALUES (@admin_user_id, 'PLATFORM_ADMIN', 1, NOW(), NOW());

SET @admin_id = (SELECT admin_id FROM admins WHERE user_id = @admin_user_id);

INSERT INTO accommodations (created_by_admin_id, accommodation_name, accommodation_type, description, region, district, ward, street_address, latitude, longitude, contact_phone, contact_email, photo_url, gallery_photos, amenities, cancellation_policy, is_verified, is_active, created_at, updated_at)
VALUES 
(@admin_id, 'Dar es Salaam Serena Hotel', 'HOTEL', 'Luxury waterfront hotel in the heart of Dar es Salaam with ocean views, pool, and fine dining.', 'Dar es Salaam', 'Ilala', 'Kivukoni', 'Ohio Street', -6.81500000, 39.28900000, '+255222111000', 'reservations@serena.co.tz', 'https://images.unsplash.com/photo-1571896349842-33c89424de2d?w=800', '[\"https://images.unsplash.com/photo-1562778612-e1e0cda9915c?w=800\"]', '[\"Free WiFi\",\"Parking\",\"Restaurant\",\"Room Service\",\"Swimming Pool\",\"Airport Shuttle\"]', 'Free cancellation up to 24 hours before check-in.', 1, 1, NOW(), NOW()),
(@admin_id, 'Harbour View Suites', 'HOTEL', 'Modern serviced apartments overlooking Dar es Salaam harbour. Ideal for business travelers.', 'Dar es Salaam', 'Ilala', 'Kivukoni', 'Sokoine Drive', -6.82000000, 39.28300000, '+255222111001', 'info@harbourview.tz', 'https://images.unsplash.com/photo-1566073771259-6a8506099945?w=800', '[\"https://images.unsplash.com/photo-1582719508461-905c673771fd?w=800\"]', '[\"Free WiFi\",\"Parking\",\"Restaurant\",\"Room Service\",\"Swimming Pool\",\"Airport Shuttle\"]', 'Free cancellation up to 24 hours before check-in.', 1, 1, NOW(), NOW()),
(@admin_id, 'Kariakoo Budget Inn', 'GUEST_HOUSE', 'Clean, affordable rooms near Kariakoo Market. Great for budget-conscious travelers.', 'Dar es Salaam', 'Ilala', 'Kariakoo', 'Mikoroshoni Street', -6.82800000, 39.27600000, '+255222111002', 'kariakooinn@example.com', 'https://images.unsplash.com/photo-1520250497591-112f2f40a3f4?w=800', '[\"https://images.unsplash.com/photo-1590490360182-c33d57733427?w=800\"]', '[\"Free WiFi\",\"Parking\",\"Breakfast Included\"]', 'Free cancellation up to 24 hours before check-in.', 0, 1, NOW(), NOW()),
(@admin_id, 'Mbezi Beach Resort', 'HOTEL', 'Beachfront resort with private beach access, restaurant, and water sports activities.', 'Dar es Salaam', 'Kinondoni', 'Mbezi Beach', 'Bagamoyo Road', -6.73800000, 39.22500000, '+255222111003', 'info@mbeachresort.tz', 'https://images.unsplash.com/photo-1551882547-ff40c63fe5fa?w=800', '[\"https://images.unsplash.com/photo-1520250497591-112f2f40a3f4?w=800\"]', '[\"Free WiFi\",\"Parking\",\"Restaurant\",\"Room Service\",\"Swimming Pool\",\"Airport Shuttle\"]', 'Free cancellation up to 48 hours before check-in. 50% charge for late cancellation.', 1, 1, NOW(), NOW()),
(@admin_id, 'Sinza Comfort Lodge', 'GUEST_HOUSE', 'Quiet guest house in Sinza neighborhood. Walking distance to shops and restaurants.', 'Dar es Salaam', 'Kinondoni', 'Sinza', 'Morogoro Road', -6.79500000, 39.25800000, '+255222111004', 'sinzacl@example.com', 'https://images.unsplash.com/photo-1580587771525-78b9dba3b914?w=800', '[\"https://images.unsplash.com/photo-1564013799919-ab600027ffc6?w=800\"]', '[\"Free WiFi\",\"Parking\",\"Breakfast Included\"]', 'Free cancellation up to 24 hours before check-in.', 1, 1, NOW(), NOW()),
(@admin_id, 'Ubungo Plaza Hotel', 'HOTEL', 'Conveniently located near Ubungo bus terminal. All rooms have AC and WiFi.', 'Dar es Salaam', 'Ubungo', 'Ubungo', 'Nyerere Road', -6.80600000, 39.21500000, '+255222111005', 'booking@ubungoplaza.tz', 'https://images.unsplash.com/photo-1502672260266-1c1ef2d93688?w=800', '[\"https://images.unsplash.com/photo-1560448204-e02f11c3d0e2?w=800\"]', '[\"Free WiFi\",\"Parking\",\"Restaurant\",\"Room Service\",\"Swimming Pool\",\"Airport Shuttle\"]', 'Free cancellation up to 24 hours before check-in.', 0, 1, NOW(), NOW());

INSERT INTO rooms (accommodation_id, room_type, room_name, description, capacity_adults, capacity_children, price_tzs, availability_status, total_units, available_units, created_at, updated_at)
SELECT a.accommodation_id, 'SINGLE', 'Standard Single', CONCAT('Comfortable standard single at ', a.accommodation_name), 1, 0, 45000, 'AVAILABLE', 10, 8, NOW(), NOW() FROM accommodations a WHERE a.accommodation_type = 'HOTEL';

INSERT INTO rooms (accommodation_id, room_type, room_name, description, capacity_adults, capacity_children, price_tzs, availability_status, total_units, available_units, created_at, updated_at)
SELECT a.accommodation_id, 'DOUBLE', 'Standard Double', CONCAT('Comfortable standard double at ', a.accommodation_name), 2, 1, 65000, 'AVAILABLE', 8, 6, NOW(), NOW() FROM accommodations a WHERE a.accommodation_type = 'HOTEL';

INSERT INTO rooms (accommodation_id, room_type, room_name, description, capacity_adults, capacity_children, price_tzs, availability_status, total_units, available_units, created_at, updated_at)
SELECT a.accommodation_id, 'DELUXE', 'Deluxe Room', CONCAT('Comfortable deluxe room at ', a.accommodation_name), 2, 2, 95000, 'AVAILABLE', 5, 4, NOW(), NOW() FROM accommodations a WHERE a.accommodation_type = 'HOTEL';

INSERT INTO rooms (accommodation_id, room_type, room_name, description, capacity_adults, capacity_children, price_tzs, availability_status, total_units, available_units, created_at, updated_at)
SELECT a.accommodation_id, 'SUITE', 'Executive Suite', CONCAT('Comfortable executive suite at ', a.accommodation_name), 3, 2, 150000, 'AVAILABLE', 3, 2, NOW(), NOW() FROM accommodations a WHERE a.accommodation_type = 'HOTEL';

INSERT INTO rooms (accommodation_id, room_type, room_name, description, capacity_adults, capacity_children, price_tzs, availability_status, total_units, available_units, created_at, updated_at)
SELECT a.accommodation_id, 'SINGLE', 'Single Room', CONCAT('Comfortable single room at ', a.accommodation_name), 1, 0, 25000, 'AVAILABLE', 5, 4, NOW(), NOW() FROM accommodations a WHERE a.accommodation_type = 'GUEST_HOUSE';

INSERT INTO rooms (accommodation_id, room_type, room_name, description, capacity_adults, capacity_children, price_tzs, availability_status, total_units, available_units, created_at, updated_at)
SELECT a.accommodation_id, 'DOUBLE', 'Double Room', CONCAT('Comfortable double room at ', a.accommodation_name), 2, 1, 38000, 'AVAILABLE', 4, 3, NOW(), NOW() FROM accommodations a WHERE a.accommodation_type = 'GUEST_HOUSE';

INSERT INTO rooms (accommodation_id, room_type, room_name, description, capacity_adults, capacity_children, price_tzs, availability_status, total_units, available_units, created_at, updated_at)
SELECT a.accommodation_id, 'FAMILY', 'Family Room', CONCAT('Comfortable family room at ', a.accommodation_name), 4, 2, 55000, 'AVAILABLE', 3, 2, NOW(), NOW() FROM accommodations a WHERE a.accommodation_type = 'GUEST_HOUSE';
