-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Värd: mysql
-- Tid vid skapande: 23 jan 2026 kl 21:36
-- Serverversion: 8.0.44
-- PHP-version: 8.3.26

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Databas: `Library`
--

-- --------------------------------------------------------

--
-- Tabellstruktur `Media`
--

CREATE TABLE `Media` (
  `id` bigint NOT NULL,
  `title` varchar(100) NOT NULL,
  `genre` varchar(100) NOT NULL,
  `creator` varchar(100) NOT NULL,
  `mediaType` enum('Book','Audiobook','E-book','Game','Movie','Magazine') NOT NULL,
  `status` enum('Available','Unavailable','Reserved') NOT NULL DEFAULT 'Available'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumpning av Data i tabell `Media`
--

INSERT INTO `Media` (`id`, `title`, `genre`, `creator`, `mediaType`, `status`) VALUES
(1, 'Pride and Prejudice', 'Romance', 'Jane Austen', 'Book', 'Available'),
(2, 'Becoming', 'Biography', 'Michelle Obama', 'Audiobook', 'Available'),
(3, 'To kill a Mockingbird', 'Fiction', 'Harper Lee', 'Book', 'Available'),
(4, 'The Chronicles of Narnia', 'Fantasy', 'C.S. Lewis', 'E-book', 'Available'),
(5, 'FIFA 23', 'Sports', 'EA', 'Game', 'Available'),
(6, 'The Lord of the Rings: The Fellowship of the Ring', 'Fantasy', 'J.R.R. Tolkien', 'Movie', 'Available'),
(7, 'National Geographic (March 2024)', 'Science', 'Various authors', 'Magazine', 'Available'),
(8, 'Need for Speed', 'Racing', 'EA', 'Game', 'Unavailable'),
(9, 'It', 'Horror', 'Stephen King', 'Book', 'Unavailable'),
(10, 'The Shining', 'Horror', 'Stephen King', 'Book', 'Available');

-- --------------------------------------------------------

--
-- Tabellstruktur `Reservation`
--

CREATE TABLE `Reservation` (
  `id` bigint NOT NULL,
  `userId` bigint NOT NULL,
  `mediaId` bigint NOT NULL,
  `reservedAt` datetime NOT NULL,
  `expiresAt` datetime NOT NULL,
  `active` tinyint(1) DEFAULT '1'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumpning av Data i tabell `Reservation`
--

INSERT INTO `Reservation` (`id`, `userId`, `mediaId`, `reservedAt`, `expiresAt`, `active`) VALUES
(3, 9, 9, '2026-01-23 22:17:51', '2026-02-22 22:17:51', 0);

-- --------------------------------------------------------

--
-- Tabellstruktur `UserMedia`
--

CREATE TABLE `UserMedia` (
  `id` bigint NOT NULL,
  `userId` bigint NOT NULL,
  `mediaId` bigint NOT NULL,
  `borrowDate` date NOT NULL,
  `returnDate` date DEFAULT NULL,
  `deadline` date DEFAULT NULL,
  `activeLoan` tinyint GENERATED ALWAYS AS ((case when (`returnDate` is null) then 1 else NULL end)) STORED
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumpning av Data i tabell `UserMedia`
--

INSERT INTO `UserMedia` (`id`, `userId`, `mediaId`, `borrowDate`, `returnDate`, `deadline`) VALUES
(8, 1, 10, '2026-01-23', '2026-01-23', '2026-02-22'),
(9, 1, 9, '2026-01-23', '2026-01-23', '2026-02-22'),
(10, 9, 8, '2026-01-23', NULL, '2026-02-02'),
(11, 9, 9, '2026-01-23', NULL, '2026-02-22');

-- --------------------------------------------------------

--
-- Tabellstruktur `Users`
--

CREATE TABLE `Users` (
  `id` bigint NOT NULL,
  `userName` varchar(30) NOT NULL,
  `password` varchar(100) NOT NULL,
  `mail` varchar(100) NOT NULL,
  `totalBorrowed` bigint DEFAULT '0'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumpning av Data i tabell `Users`
--

INSERT INTO `Users` (`id`, `userName`, `password`, `mail`, `totalBorrowed`) VALUES
(1, 'bea09bea', '$2a$10$7se0DMvdE.aNRNEwKIuIqekHMlmeJmIQAb1RokgecKTeLarHstZjK', 'b', 0),
(5, 'w', '$2a$10$m2euSGQL5yznBdTKVSRXReDVIrB0pX/B6m7gY4GvagB7QrfNNDBzS', 'w', 0),
(6, 'c', '$2a$10$Aj0xmlQyUH9aEt5G1/dypO1VNThd44o8zpRDuii2ovkPjA6MYHEqu', 'c', 0),
(7, 'p', '$2a$10$hEfwW5poLOLxfn7dEaZrmelfd474sMB863Z0wCYk7ZMyykhYLVV9K', 'p', 0),
(9, 'm', '$2a$10$juhqCxF61BZNJTgnzq1mceJDAbs7TBmZDY7tX9pPylBVpCgnPHbtu', 'm', 2);

--
-- Index för dumpade tabeller
--

--
-- Index för tabell `Media`
--
ALTER TABLE `Media`
  ADD PRIMARY KEY (`id`);

--
-- Index för tabell `Reservation`
--
ALTER TABLE `Reservation`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `mediaId` (`mediaId`),
  ADD KEY `userId` (`userId`);

--
-- Index för tabell `UserMedia`
--
ALTER TABLE `UserMedia`
  ADD PRIMARY KEY (`id`),
  ADD KEY `userId` (`userId`),
  ADD KEY `mediaId` (`mediaId`);

--
-- Index för tabell `Users`
--
ALTER TABLE `Users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `userName` (`userName`);

--
-- AUTO_INCREMENT för dumpade tabeller
--

--
-- AUTO_INCREMENT för tabell `Media`
--
ALTER TABLE `Media`
  MODIFY `id` bigint NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- AUTO_INCREMENT för tabell `Reservation`
--
ALTER TABLE `Reservation`
  MODIFY `id` bigint NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT för tabell `UserMedia`
--
ALTER TABLE `UserMedia`
  MODIFY `id` bigint NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=12;

--
-- AUTO_INCREMENT för tabell `Users`
--
ALTER TABLE `Users`
  MODIFY `id` bigint NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=10;

--
-- Restriktioner för dumpade tabeller
--

--
-- Restriktioner för tabell `Reservation`
--
ALTER TABLE `Reservation`
  ADD CONSTRAINT `Reservation_ibfk_1` FOREIGN KEY (`userId`) REFERENCES `Users` (`id`),
  ADD CONSTRAINT `Reservation_ibfk_2` FOREIGN KEY (`mediaId`) REFERENCES `Media` (`id`);

--
-- Restriktioner för tabell `UserMedia`
--
ALTER TABLE `UserMedia`
  ADD CONSTRAINT `UserMedia_ibfk_1` FOREIGN KEY (`userId`) REFERENCES `Users` (`id`),
  ADD CONSTRAINT `UserMedia_ibfk_2` FOREIGN KEY (`mediaId`) REFERENCES `Media` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
