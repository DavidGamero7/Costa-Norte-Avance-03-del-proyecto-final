-- MySQL dump 10.13  Distrib 9.7.0, for Win64 (x86_64)
--
-- Host: localhost    Database: ejemplo
-- ------------------------------------------------------
-- Server version	9.7.0

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
SET @MYSQLDUMP_TEMP_LOG_BIN = @@SESSION.SQL_LOG_BIN;
SET @@SESSION.SQL_LOG_BIN= 0;

--
-- GTID state at the beginning of the backup 
--

SET @@GLOBAL.GTID_PURGED=/*!80000 '+'*/ '307da1f2-646b-11f1-9927-94e6f708c900:1-996';

--
-- Current Database: `ejemplo`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `ejemplo` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `ejemplo`;

--
-- Table structure for table `auditorias`
--

DROP TABLE IF EXISTS `auditorias`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `auditorias` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `accion` varchar(50) NOT NULL,
  `detalles` text NOT NULL,
  `fecha_hora` datetime(6) NOT NULL,
  `ip_address` varchar(50) DEFAULT NULL,
  `modulo` varchar(50) NOT NULL,
  `usuario` varchar(100) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `auditorias`
--

LOCK TABLES `auditorias` WRITE;
/*!40000 ALTER TABLE `auditorias` DISABLE KEYS */;
INSERT INTO `auditorias` VALUES (1,'CREAR','Cliente: Marcos Vasquez (DNI: 21489741)','2026-10-13 01:02:31.603735','127.0.0.1','CLIENTES','ADMIN'),(2,'ACTUALIZAR','Cliente: Juan Pérez Rodríguez (DNI: 72345678)','2026-11-15 23:03:07.190373','127.0.0.1','CLIENTES','harold@gmail.com'),(3,'ACTUALIZAR','Cliente: Carlitos Pérez Rodríguez (DNI: 72345678)','2026-11-15 23:03:25.886977','127.0.0.1','CLIENTES','harold@gmail.com'),(4,'CREAR','Nuevo Pedido: PED-261115185955 - Total: S/ 126.00','2026-11-15 23:59:55.482174','127.0.0.1','PEDIDOS','janetmoran@gmail.com'),(5,'ACTUALIZAR','Pedido PED-261115185955 cambió a estado EN_PREPARACION','2026-11-16 00:00:11.781280','127.0.0.1','PEDIDOS','janetmoran@gmail.com'),(6,'ACTUALIZAR','Pedido PED-261115185955 cambió a estado EN_PREPARACION','2026-11-16 00:00:11.781280','127.0.0.1','PEDIDOS','janetmoran@gmail.com'),(7,'COBRO','Pedido PED-261115185955 cambió a estado COBRADO','2026-11-16 00:00:20.052392','127.0.0.1','PEDIDOS','janetmoran@gmail.com');
/*!40000 ALTER TABLE `auditorias` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `categorias`
--

DROP TABLE IF EXISTS `categorias`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `categorias` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `activo` bit(1) NOT NULL,
  `descripcion` varchar(255) DEFAULT NULL,
  `nombre` varchar(100) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKqcog8b7hps1hioi9onqwjdt6y` (`nombre`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `categorias`
--

LOCK TABLES `categorias` WRITE;
/*!40000 ALTER TABLE `categorias` DISABLE KEYS */;
INSERT INTO `categorias` VALUES (1,_binary '','Description 1','Category 1'),(2,_binary '','Description 2','Category 2'),(3,_binary '','Description 3','Category 3');
/*!40000 ALTER TABLE `categorias` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `cierres_caja`
--

DROP TABLE IF EXISTS `cierres_caja`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cierres_caja` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `estado` enum('ABIERTA','CERRADA') NOT NULL,
  `fecha_apertura` datetime(6) NOT NULL,
  `fecha_cierre` datetime(6) DEFAULT NULL,
  `monto_final` decimal(10,2) DEFAULT NULL,
  `monto_inicial` decimal(10,2) NOT NULL,
  `observaciones` varchar(500) DEFAULT NULL,
  `total_efectivo` decimal(10,2) NOT NULL,
  `total_otros` decimal(10,2) NOT NULL,
  `total_tarjeta` decimal(10,2) NOT NULL,
  `total_ventas` decimal(10,2) NOT NULL,
  `usuario_responsable` varchar(100) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cierres_caja`
--

LOCK TABLES `cierres_caja` WRITE;
/*!40000 ALTER TABLE `cierres_caja` DISABLE KEYS */;
/*!40000 ALTER TABLE `cierres_caja` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `clientes`
--

DROP TABLE IF EXISTS `clientes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `clientes` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `direccion` varchar(200) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `nombre` varchar(150) NOT NULL,
  `numero_documento` varchar(20) DEFAULT NULL,
  `telefono` varchar(30) DEFAULT NULL,
  `tipo_documento` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK2viccgf178bd74vfbq8ctsv8t` (`numero_documento`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `clientes`
--

LOCK TABLES `clientes` WRITE;
/*!40000 ALTER TABLE `clientes` DISABLE KEYS */;
INSERT INTO `clientes` VALUES (1,'Av. Larco 456, Miraflores','carlos.perez@gmail.com','Carlitos Pérez Rodríguez','72345678','987654321','DNI'),(2,'Av. Javier Prado Este 2100, San Isidro','administracion@gastronomica.pe','Corporación Gastronómica SAC','20601234567','014234567','RUC'),(3,'Jr. Las Palmeras 120, Surco','maria.morales@outlook.com','María Fernanda Morales','45891234','955443322','DNI'),(4,'Av. Meigs 864','marcos.vazquez@gmail.com','Marcos Vasquez','21489741','987654421','DNI');
/*!40000 ALTER TABLE `clientes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `detalles_pedidos`
--

DROP TABLE IF EXISTS `detalles_pedidos`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `detalles_pedidos` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `cantidad` int NOT NULL,
  `notas` varchar(255) DEFAULT NULL,
  `precio_unitario` decimal(10,2) NOT NULL,
  `subtotal` decimal(10,2) NOT NULL,
  `pedido_id` bigint NOT NULL,
  `producto_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKq3ydjkdvt2h37dfstqga0m60q` (`pedido_id`),
  KEY `FKlwcdewsyvlbg12jbf5luqiotc` (`producto_id`),
  CONSTRAINT `FKlwcdewsyvlbg12jbf5luqiotc` FOREIGN KEY (`producto_id`) REFERENCES `productos` (`id`),
  CONSTRAINT `FKq3ydjkdvt2h37dfstqga0m60q` FOREIGN KEY (`pedido_id`) REFERENCES `pedidos` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `detalles_pedidos`
--

LOCK TABLES `detalles_pedidos` WRITE;
/*!40000 ALTER TABLE `detalles_pedidos` DISABLE KEYS */;
INSERT INTO `detalles_pedidos` VALUES (1,3,NULL,42.00,126.00,1,2);
/*!40000 ALTER TABLE `detalles_pedidos` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `mesas`
--

DROP TABLE IF EXISTS `mesas`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `mesas` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `capacidad` int NOT NULL,
  `estado` enum('LIBRE','MANTENIMIENTO','OCUPADA','RESERVADA') NOT NULL,
  `numero` varchar(20) NOT NULL,
  `ubicacion` varchar(50) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKj0e0hutvqcecq56ogqll8feqw` (`numero`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `mesas`
--

LOCK TABLES `mesas` WRITE;
/*!40000 ALTER TABLE `mesas` DISABLE KEYS */;
INSERT INTO `mesas` VALUES (1,4,'LIBRE','MESA-01','SALON_PRINCIPAL'),(2,2,'OCUPADA','MESA-02','SALON_PRINCIPAL'),(3,6,'LIBRE','MESA-03','SALON_PRINCIPAL');
/*!40000 ALTER TABLE `mesas` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `movimientos_caja`
--

DROP TABLE IF EXISTS `movimientos_caja`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `movimientos_caja` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `fecha_hora` datetime(6) NOT NULL,
  `metodo_pago` varchar(30) DEFAULT NULL,
  `monto` decimal(10,2) NOT NULL,
  `motivo` varchar(250) NOT NULL,
  `tipo_movimiento` enum('EGRESO','INGRESO') NOT NULL,
  `usuario_responsable` varchar(100) NOT NULL,
  `cierre_caja_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FK2ip05pyk99a04wlc42v47o5rb` (`cierre_caja_id`),
  CONSTRAINT `FK2ip05pyk99a04wlc42v47o5rb` FOREIGN KEY (`cierre_caja_id`) REFERENCES `cierres_caja` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `movimientos_caja`
--

LOCK TABLES `movimientos_caja` WRITE;
/*!40000 ALTER TABLE `movimientos_caja` DISABLE KEYS */;
/*!40000 ALTER TABLE `movimientos_caja` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `mozos`
--

DROP TABLE IF EXISTS `mozos`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `mozos` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `activo` bit(1) NOT NULL,
  `apellido` varchar(100) NOT NULL,
  `codigo` varchar(20) NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `telefono` varchar(30) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKrxwn2r08h8xeowthm1wpt5fbd` (`codigo`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `mozos`
--

LOCK TABLES `mozos` WRITE;
/*!40000 ALTER TABLE `mozos` DISABLE KEYS */;
INSERT INTO `mozos` VALUES (1,_binary '','Gómez','MZ-101','Carlos','987654321'),(2,_binary '','Mendoza','MZ-102','Lucía','912345678'),(3,_binary '','Quispe','MZ-103','Jorge','998877665'),(4,_binary '','Ríos','MZ-105','Alejandra','987654321'),(5,_binary '','Alva','MZ-106','Juan','9876543');
/*!40000 ALTER TABLE `mozos` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pedidos`
--

DROP TABLE IF EXISTS `pedidos`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pedidos` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `cliente` varchar(100) DEFAULT NULL,
  `estado` enum('CANCELADO','COBRADO','EN_PREPARACION','PENDIENTE','SERVIDO') NOT NULL,
  `fecha_hora` datetime(6) NOT NULL,
  `metodo_pago` varchar(30) DEFAULT NULL,
  `numero_pedido` varchar(30) NOT NULL,
  `tipo_pedido` enum('COMEDOR','DELIVERY','LLEVAR') NOT NULL,
  `total` decimal(10,2) NOT NULL,
  `mesa_id` bigint DEFAULT NULL,
  `mozo_id` bigint NOT NULL,
  `usuario_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK6ywv5771tibn93splh6t3ft06` (`numero_pedido`),
  KEY `FKjknq12ps8d4nqyk1xdytecupx` (`mesa_id`),
  KEY `FKgt7qkd9fqnsct1igt3v73nkkl` (`mozo_id`),
  KEY `FKpfoceigjvyas04u9bhcllnjol` (`usuario_id`),
  CONSTRAINT `FKgt7qkd9fqnsct1igt3v73nkkl` FOREIGN KEY (`mozo_id`) REFERENCES `mozos` (`id`),
  CONSTRAINT `FKjknq12ps8d4nqyk1xdytecupx` FOREIGN KEY (`mesa_id`) REFERENCES `mesas` (`id`),
  CONSTRAINT `FKpfoceigjvyas04u9bhcllnjol` FOREIGN KEY (`usuario_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pedidos`
--

LOCK TABLES `pedidos` WRITE;
/*!40000 ALTER TABLE `pedidos` DISABLE KEYS */;
INSERT INTO `pedidos` VALUES (1,'Marcos Vazquez','COBRADO','2026-11-15 23:59:55.445164','EFECTIVO','PED-261115185955','LLEVAR',126.00,NULL,1,NULL);
/*!40000 ALTER TABLE `pedidos` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `productos`
--

DROP TABLE IF EXISTS `productos`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `productos` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `descripcion` varchar(500) DEFAULT NULL,
  `disponible` bit(1) NOT NULL,
  `imagen_url` varchar(255) DEFAULT NULL,
  `nombre` varchar(150) NOT NULL,
  `precio` decimal(10,2) NOT NULL,
  `stock` int NOT NULL,
  `categoria_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK2fwq10nwymfv7fumctxt9vpgb` (`categoria_id`),
  CONSTRAINT `FK2fwq10nwymfv7fumctxt9vpgb` FOREIGN KEY (`categoria_id`) REFERENCES `categorias` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `productos`
--

LOCK TABLES `productos` WRITE;
/*!40000 ALTER TABLE `productos` DISABLE KEYS */;
INSERT INTO `productos` VALUES (1,'Lomo fino salteado al wok con papas fritas',_binary '','https://images.unsplash.com/photo-1544025162-d76694265947?w=500','Lomo Saltado Clásico',38.50,45,1),(2,'Pescado fresco del día y mariscos',_binary '','https://images.unsplash.com/photo-1535400255456-984241443b29?w=500','Ceviche Mixto Tradicional',42.00,30,1),(3,'Pisco Quebranta con jugo de limón',_binary '','https://images.unsplash.com/photo-1551024709-8f23befc6f87?w=500','Pisco Sour Clásico',22.00,80,2),(4,'Dulce de leche tradicional con merengue al oporto',_binary '','https://images.unsplash.com/photo-1551024709-8f23befc6f87?w=500','Suspiro a la Limeña',18.00,25,3);
/*!40000 ALTER TABLE `productos` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `roles`
--

DROP TABLE IF EXISTS `roles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `roles` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(50) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKofx66keruapi6vyqpv6f2or37` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `roles`
--

LOCK TABLES `roles` WRITE;
/*!40000 ALTER TABLE `roles` DISABLE KEYS */;
/*!40000 ALTER TABLE `roles` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user_roles`
--

DROP TABLE IF EXISTS `user_roles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_roles` (
  `user_id` bigint NOT NULL,
  `role` varchar(255) DEFAULT NULL,
  KEY `FKhfh9dx7w3ubf1co1vdev94g3f` (`user_id`),
  CONSTRAINT `FKhfh9dx7w3ubf1co1vdev94g3f` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_roles`
--

LOCK TABLES `user_roles` WRITE;
/*!40000 ALTER TABLE `user_roles` DISABLE KEYS */;
INSERT INTO `user_roles` VALUES (1,'ROLE_USER'),(1,'ROLE_ADMIN'),(2,'ROLE_USER'),(3,'ROLE_ADMIN'),(4,'ROLE_USER'),(5,'ROLE_USER'),(6,'ROLE_USER');
/*!40000 ALTER TABLE `user_roles` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `edad` int DEFAULT NULL,
  `email` varchar(120) NOT NULL,
  `first_name` varchar(100) NOT NULL,
  `last_name` varchar(100) NOT NULL,
  `password` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK6dotkott2kjsp8vw4d0m25fb7` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,32,'ramesh@gmail.com','Ramesh','Fadatare','$2a$10$sRZKSCccegDd3Z.k1zeeG.7T2jnIyc9dG4N1OY4Q5.cveXk8rlgAC'),(2,24,'sebas@desweb.pe','Sebas','Gonzales','$2a$10$YB2.Vz9TJJZBeIcPxCvRaenoDP1DWZD9kHGUOcGFYBKFkI.MOYk36'),(3,45,'vtapia@utp.edu.pe','Victor Hugo','Tapia','$2a$10$WGZ7G4E6bmsBHHlYWjpOqe0KLRSxKsnQ.rMNkFGXWXfadqFW8DJYC'),(4,20,'ana.torres@gmail.com','Ana','Torres','$2a$10$QAPUWZKmD3GbEZ/NAxGgDujoQX483rZ9aAHPQCOY5EUBYWycgcISe'),(5,25,'harold@gmail.com','Orlando','Alva','$2a$10$DkK46rbh8.XNECiqjhTzVOyYkbA//JzSGHh9Ng64bpuFnFNLojHBa'),(6,25,'janetmoran@gmail.com','Janet','Mooran','$2a$10$QMPglD62dseLBXABxNLbPOlNj8IUOHpzPS60Ij.gtQ4UmANt9Os4O');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping events for database 'ejemplo'
--

--
-- Dumping routines for database 'ejemplo'
--
SET @@SESSION.SQL_LOG_BIN = @MYSQLDUMP_TEMP_LOG_BIN;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-11-16 14:18:01
