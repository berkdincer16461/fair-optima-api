-- Ana API semasi
-- Yalnizca bos veri klasorunde, ilk acilista calisir. Prod profili bu semayi degistirmez, yalnizca dogrular.
USE fairoptima_db;

CREATE TABLE fairs (
  id bigint NOT NULL AUTO_INCREMENT,
  end_date date NOT NULL,
  location varchar(200) NOT NULL,
  name varchar(150) NOT NULL,
  start_date date NOT NULL,
  status enum('ACTIVE','CANCELLED','COMPLETED','DRAFT') NOT NULL,
  theme varchar(200) DEFAULT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE halls (
  id bigint NOT NULL AUTO_INCREMENT,
  area_square_meters double NOT NULL,
  max_network_ports int NOT NULL,
  max_power_kw double NOT NULL,
  name varchar(100) NOT NULL,
  fair_id bigint NOT NULL,
  PRIMARY KEY (id),
  KEY idx_halls_fair_id (fair_id),
  CONSTRAINT fk_halls_fair_id FOREIGN KEY (fair_id) REFERENCES fairs (id)
) ENGINE=InnoDB;

CREATE TABLE booth_types (
  id bigint NOT NULL AUTO_INCREMENT,
  default_network_ports int NOT NULL,
  default_power_kw double NOT NULL,
  name varchar(100) NOT NULL,
  price_multiplier decimal(5,2) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_booth_types_name (name)
) ENGINE=InnoDB;

CREATE TABLE booths (
  id bigint NOT NULL AUTO_INCREMENT,
  area_square_meters double NOT NULL,
  base_price decimal(10,2) NOT NULL,
  booth_code varchar(50) NOT NULL,
  network_ports int NOT NULL,
  required_power_kw double NOT NULL,
  status enum('AVAILABLE','OCCUPIED','OUT_OF_SERVICE','RESERVED') NOT NULL,
  booth_type_id bigint NOT NULL,
  hall_id bigint NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_booths_booth_code (booth_code),
  KEY idx_booths_booth_type_id (booth_type_id),
  KEY idx_booths_hall_id (hall_id),
  CONSTRAINT fk_booths_booth_type_id FOREIGN KEY (booth_type_id) REFERENCES booth_types (id),
  CONSTRAINT fk_booths_hall_id FOREIGN KEY (hall_id) REFERENCES halls (id)
) ENGINE=InnoDB;

CREATE TABLE company_profiles (
  id bigint NOT NULL AUTO_INCREMENT,
  address varchar(300) NOT NULL,
  employee_count int NOT NULL,
  phone varchar(20) NOT NULL,
  tax_number varchar(10) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_company_profiles_tax_number (tax_number)
) ENGINE=InnoDB;

CREATE TABLE companies (
  id bigint NOT NULL AUTO_INCREMENT,
  contact_email varchar(150) NOT NULL,
  created_at datetime(6) NOT NULL,
  description varchar(1000) DEFAULT NULL,
  name varchar(150) NOT NULL,
  owner_subject varchar(36) DEFAULT NULL,
  sector varchar(100) NOT NULL,
  website varchar(255) DEFAULT NULL,
  profile_id bigint DEFAULT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_companies_profile_id (profile_id),
  CONSTRAINT fk_companies_profile_id FOREIGN KEY (profile_id) REFERENCES company_profiles (id)
) ENGINE=InnoDB;

CREATE TABLE reservations (
  id bigint NOT NULL AUTO_INCREMENT,
  created_at datetime(6) NOT NULL,
  end_date date NOT NULL,
  requested_network_ports int NOT NULL,
  requested_power_kw double NOT NULL,
  start_date date NOT NULL,
  status enum('APPROVED','CANCELLED','PENDING','REJECTED') NOT NULL,
  booth_id bigint NOT NULL,
  company_id bigint NOT NULL,
  PRIMARY KEY (id),
  KEY idx_reservations_booth_id (booth_id),
  KEY idx_reservations_company_id (company_id),
  CONSTRAINT fk_reservations_company_id FOREIGN KEY (company_id) REFERENCES companies (id),
  CONSTRAINT fk_reservations_booth_id FOREIGN KEY (booth_id) REFERENCES booths (id)
) ENGINE=InnoDB;

CREATE TABLE extra_services (
  id bigint NOT NULL AUTO_INCREMENT,
  active bit(1) NOT NULL,
  daily_price decimal(10,2) NOT NULL,
  description varchar(500) DEFAULT NULL,
  name varchar(100) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_extra_services_name (name)
) ENGINE=InnoDB;

CREATE TABLE reservation_extra_services (
  reservation_id bigint NOT NULL,
  extra_service_id bigint NOT NULL,
  PRIMARY KEY (reservation_id,extra_service_id),
  KEY idx_reservation_extra_services_extra_service_id (extra_service_id),
  CONSTRAINT fk_reservation_extra_services_extra_service_id FOREIGN KEY (extra_service_id) REFERENCES extra_services (id),
  CONSTRAINT fk_reservation_extra_services_reservation_id FOREIGN KEY (reservation_id) REFERENCES reservations (id)
) ENGINE=InnoDB;
