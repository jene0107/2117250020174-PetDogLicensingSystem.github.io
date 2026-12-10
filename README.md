# 2117250020174-PetDogLicensingSystem.github.io
# Pet Dog Licensing System

An IoT-based **Pet Dog Licensing System** built using Java (Swing, JDBC, Socket Server), MySQL, and an ESP32 microcontroller with an MFRC522 RFID reader and buzzer. It digitizes pet dog registration and enables instant licence and vaccination verification via RFID scanning.

## Key Features
- **Digital Record Management:** Register and manage dog, owner, licence, and vaccination details through a Java Swing desktop interface.
- **Fast Verification:** Uses a Hashtable-based in-memory cache (`LicenseCache.java`) for quick licence lookups without overloading the database.
- **Real-Time IoT Integration:** ESP32 running MicroPython scans RFID tags, sends the UID over Wi-Fi to the Java socket server, and triggers a buzzer alert based on licence validity.
- **Automated Deployment:** Containerized with Docker and automatically built and pushed to Docker Hub using GitHub Actions.

## Project Structure
- `PetLicensingApp.java` – Main Java Swing GUI application
- `DBConnection.java` – JDBC connection handler for MySQL
- `LicenseCache.java` – Hashtable-based in-memory licence cache
- `ESP32Server.java` – Java Socket Server communicating with ESP32 over Wi-Fi
- `database.sql` – MySQL database schema and table setup
- `main.py` – MicroPython script for ESP32 RFID scanning, Wi-Fi communication, and buzzer control
- `mfrc522.py` – MicroPython driver library for the MFRC522 RFID module
- `Dockerfile` – Container configuration for packaging the Java application
- `.github/workflows/docker.yml` – GitHub Actions CI/CD workflow for pushing to Docker Hub

## Tech Stack
- **Application:** Java (Swing, JDBC, Socket Programming)
- **Database & Data Structure:** MySQL, Hashtable
- **Hardware / IoT:** ESP32 (MicroPython via Thonny IDE), MFRC522 RFID Reader, Buzzer
- **DevOps & Deployment:** GitHub, Docker, GitHub Actions

## Setup & Usage

### 1. Database Setup
Import `database.sql` into MySQL and update your database credentials in `DBConnection.java`.

### 2. Run Java Application
Open the project in Eclipse IDE, ensure the MySQL JDBC driver is added to the build path, and run `PetLicensingApp.java`.

### 3. Hardware Setup (ESP32)
Upload `mfrc522.py` and `main.py` to the ESP32 using Thonny IDE, configure your Wi-Fi credentials and server IP, and scan an RFID tag.

### 4. Docker Image
Pull the pre-built Docker image directly from Docker Hub:
```bash
docker pull jene0107/pet-dog-licensing:latest

