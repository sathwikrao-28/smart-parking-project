CREATE TABLE users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  email VARCHAR(150) UNIQUE NOT NULL,
  password VARCHAR(100) NOT NULL,
  role VARCHAR(20) NOT NULL
);

CREATE TABLE parking_lots (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(120) NOT NULL,
  location VARCHAR(200) NOT NULL,
  total_slots2w INT NOT NULL,
  total_slots4w INT NOT NULL,
  available_slots2w INT NOT NULL,
  available_slots4w INT NOT NULL,
  price_per_hour2w DOUBLE NOT NULL,
  price_per_hour4w DOUBLE NOT NULL
);

CREATE TABLE bookings (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  lot_id BIGINT NOT NULL,
  vehicle_number VARCHAR(40) NOT NULL,
  vehicle_type VARCHAR(20) NOT NULL,
  start_time DATETIME NOT NULL,
  end_time DATETIME NOT NULL,
  amount_paid DOUBLE NOT NULL,
  total_amount DOUBLE NOT NULL,
  fine_amount DOUBLE NOT NULL,
  cancellation_fee DOUBLE NOT NULL,
  status VARCHAR(20) NOT NULL,
  CONSTRAINT fk_user FOREIGN KEY (user_id) REFERENCES users(id),
  CONSTRAINT fk_lot FOREIGN KEY (lot_id) REFERENCES parking_lots(id)
);
