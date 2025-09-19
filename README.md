# Sistem Informasi Penitipan Gerobak Dagang

Backend API untuk sistem manajemen penitipan gerobak dagang dengan pembayaran bulanan.

## 🚀 Fitur

- **Authentication JWT** dengan Spring Security
- **CRUD Management**: Pedagang, Gerobak, Lokasi Penitipan
- **Transaksi Penitipan** dengan validasi bisnis
- **Sistem Pembayaran** dengan status (Pending, Lunas, Gagal)
- **Laporan dan Statistik**
- **Role-based Access Control**

## 🛠️ Teknologi

- Java 21
- Spring Boot 3.5.5
- Spring Data JPA
- MySQL Database
- JWT Authentication
- Maven

## 📋 Requirement

- JDK 21
- Maven 3.6+
- MySQL 8.0+

## ⚡ Instalasi & Menjalankan

1. **Clone Repository**
   ```bash
   git clone https://gitlab.com/username-anda/titip-gerobak-api.git
   cd titip-gerobak-api
 
2. **CREATE DATABASE** 
   ```bash
   db_gerobak_titip;

3. **Application.Properties**
   ```bash
   spring.datasource.url=jdbc:mysql://localhost:3306/db_gerobak_titip
   spring.datasource.username=root
   spring.datasource.password=password-anda

4. **Run Maven Program**
   ```bash
   mvn spring-boot:run
