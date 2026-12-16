DROP DATABASE IF EXISTS fantasy_pl;
CREATE DATABASE fantasy_pl;
USE fantasy_pl;
CREATE TABLE users (id BIGINT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(100) NOT NULL, email VARCHAR(150) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL, role VARCHAR(20) NOT NULL, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP);
CREATE TABLE players (id BIGINT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(100) NOT NULL, club VARCHAR(60) NOT NULL,
  position VARCHAR(3) NOT NULL, price DECIMAL(4,1) NOT NULL, total_points INT NOT NULL DEFAULT 0, available BOOLEAN NOT NULL DEFAULT TRUE);
CREATE TABLE fantasy_teams (id BIGINT AUTO_INCREMENT PRIMARY KEY, user_id BIGINT NOT NULL UNIQUE, name VARCHAR(80) NOT NULL UNIQUE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, FOREIGN KEY (user_id) REFERENCES users(id));
CREATE TABLE team_players (id BIGINT AUTO_INCREMENT PRIMARY KEY, team_id BIGINT NOT NULL, player_id BIGINT NOT NULL,
  UNIQUE (team_id, player_id), FOREIGN KEY (team_id) REFERENCES fantasy_teams(id) ON DELETE CASCADE,
  FOREIGN KEY (player_id) REFERENCES players(id));
CREATE TABLE league_settings (id BIGINT PRIMARY KEY, budget DECIMAL(5,1) NOT NULL DEFAULT 80.0,
  min_def INT NOT NULL DEFAULT 3, max_def INT NOT NULL DEFAULT 5,
  min_mid INT NOT NULL DEFAULT 2, max_mid INT NOT NULL DEFAULT 5,
  min_fwd INT NOT NULL DEFAULT 1, max_fwd INT NOT NULL DEFAULT 3,
  max_per_club INT NOT NULL DEFAULT 3);
INSERT INTO league_settings (id,budget,min_def,max_def,min_mid,max_mid,min_fwd,max_fwd,max_per_club) VALUES (1,80.0,3,5,2,5,1,3,3);
INSERT INTO users (name,email,password,role) VALUES ('Admin','admin@fpl.com','$2b$10$US1ErO7xroQzTXMWmicjtezB5.tCoyvlX.HLZWnIPESEyXPXGIEOm','ADMIN');
INSERT INTO players (name,club,position,price,total_points) VALUES
('David Raya','Arsenal','GK',5.5,60),
('William Saliba','Arsenal','DEF',6.0,66),
('Gabriel Magalhaes','Arsenal','DEF',6.0,66),
('Bukayo Saka','Arsenal','MID',10.0,13),
('Declan Rice','Arsenal','MID',6.5,71),
('Alisson','Liverpool','GK',5.5,60),
('Virgil van Dijk','Liverpool','DEF',6.0,66),
('Dominik Szoboszlai','Liverpool','MID',6.5,71),
('Florian Wirtz','Liverpool','MID',8.5,93),
('Alexander Isak','Liverpool','FWD',10.5,18),
('Gianluigi Donnarumma','Manchester City','GK',5.5,60),
('Ruben Dias','Manchester City','DEF',5.5,60),
('Josko Gvardiol','Manchester City','DEF',6.0,66),
('Phil Foden','Manchester City','MID',8.0,88),
('Erling Haaland','Manchester City','FWD',14.0,57),
('Robert Sanchez','Chelsea','GK',5.0,55),
('Reece James','Chelsea','DEF',5.5,60),
('Cole Palmer','Chelsea','MID',10.5,18),
('Enzo Fernandez','Chelsea','MID',6.5,71),
('Joao Pedro','Chelsea','FWD',7.5,82),
('Matthijs de Ligt','Manchester United','DEF',5.0,55),
('Bruno Fernandes','Manchester United','MID',9.0,2),
('Bryan Mbeumo','Manchester United','MID',8.0,88),
('Benjamin Sesko','Manchester United','FWD',7.5,82),
('Emiliano Martinez','Aston Villa','GK',5.0,55),
('Ezri Konsa','Aston Villa','DEF',4.5,49),
('Morgan Rogers','Aston Villa','MID',7.0,77),
('Ollie Watkins','Aston Villa','FWD',9.0,2),
('Nick Pope','Newcastle','GK',5.0,55),
('Sven Botman','Newcastle','DEF',4.5,49),
('Bruno Guimaraes','Newcastle','MID',6.5,71),
('Nick Woltemade','Newcastle','FWD',7.0,77),
('Guglielmo Vicario','Tottenham','GK',5.0,55),
('Pedro Porro','Tottenham','DEF',5.5,60),
('Micky van de Ven','Tottenham','DEF',4.5,49),
('Mohammed Kudus','Tottenham','MID',6.5,71),
('Dominic Solanke','Tottenham','FWD',7.5,82);
