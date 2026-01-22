-- Insert Parking Lots
INSERT INTO parking_lot_table (id, location, capacity) VALUES (1, 'Downtown Plaza', 50);
INSERT INTO parking_lot_table (id, location, capacity) VALUES (2, 'Shopping Mall West', 100);
INSERT INTO parking_lot_table (id, location, capacity) VALUES (3, 'Airport Terminal A', 200);
INSERT INTO parking_lot_table (id, location, capacity) VALUES (4, 'City Center', 75);
INSERT INTO parking_lot_table (id, location, capacity) VALUES (5, 'Residential Complex', 30);

-- Insert Vehicles (using CAR, MOTORCYCLE, TRUCK instead of SEDAN, SUV)
INSERT INTO vehicle_table (id, plate_number, car_type, owner_name) VALUES (1, 'ABC-1234', 'CAR', 'John Doe');
INSERT INTO vehicle_table (id, plate_number, car_type, owner_name) VALUES (2, 'XYZ-5678', 'CAR', 'Jane Smith');
INSERT INTO vehicle_table (id, plate_number, car_type, owner_name) VALUES (3, 'DEF-9012', 'TRUCK', 'Mike Johnson');
INSERT INTO vehicle_table (id, plate_number, car_type, owner_name) VALUES (4, 'GHI-3456', 'CAR', 'Sarah Williams');
INSERT INTO vehicle_table (id, plate_number, car_type, owner_name) VALUES (5, 'JKL-7890', 'MOTORCYCLE', 'David Brown');
INSERT INTO vehicle_table (id, plate_number, car_type, owner_name) VALUES (6, 'MNO-2468', 'CAR', 'Emily Davis');
INSERT INTO vehicle_table (id, plate_number, car_type, owner_name) VALUES (7, 'PQR-1357', 'TRUCK', 'Robert Wilson');

-- Insert Active Parking Sessions (currently parked - no check_out_time)
INSERT INTO parking_session_table (id, vehicle_license_plate, parking_lot_id, check_in_time, check_out_time, version)
VALUES (1, 1, 1, PARSEDATETIME('2026-01-22 08:30:00', 'yyyy-MM-dd HH:mm:ss'), NULL, 0);

INSERT INTO parking_session_table (id, vehicle_license_plate, parking_lot_id, check_in_time, check_out_time, version)
VALUES (2, 2, 2, PARSEDATETIME('2026-01-22 09:15:00', 'yyyy-MM-dd HH:mm:ss'), NULL, 0);

INSERT INTO parking_session_table (id, vehicle_license_plate, parking_lot_id, check_in_time, check_out_time, version)
VALUES (3, 5, 1, PARSEDATETIME('2026-01-22 10:00:00', 'yyyy-MM-dd HH:mm:ss'), NULL, 0);

-- Insert Completed Parking Sessions (checked out)
INSERT INTO parking_session_table (id, vehicle_license_plate, parking_lot_id, check_in_time, check_out_time, version)
VALUES (4, 3, 3, PARSEDATETIME('2026-01-21 14:00:00', 'yyyy-MM-dd HH:mm:ss'), PARSEDATETIME('2026-01-21 18:30:00', 'yyyy-MM-dd HH:mm:ss'), 0);

INSERT INTO parking_session_table (id, vehicle_license_plate, parking_lot_id, check_in_time, check_out_time, version)
VALUES (5, 4, 2, PARSEDATETIME('2026-01-20 07:45:00', 'yyyy-MM-dd HH:mm:ss'), PARSEDATETIME('2026-01-20 17:00:00', 'yyyy-MM-dd HH:mm:ss'), 0);

INSERT INTO parking_session_table (id, vehicle_license_plate, parking_lot_id, check_in_time, check_out_time, version)
VALUES (6, 6, 4, PARSEDATETIME('2026-01-19 11:20:00', 'yyyy-MM-dd HH:mm:ss'), PARSEDATETIME('2026-01-19 15:45:00', 'yyyy-MM-dd HH:mm:ss'), 0);

INSERT INTO parking_session_table (id, vehicle_license_plate, parking_lot_id, check_in_time, check_out_time, version)
VALUES (7, 7, 1, PARSEDATETIME('2026-01-18 06:00:00', 'yyyy-MM-dd HH:mm:ss'), PARSEDATETIME('2026-01-18 20:30:00', 'yyyy-MM-dd HH:mm:ss'), 0);