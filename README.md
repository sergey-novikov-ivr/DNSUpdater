# DNSUpdater

## Overview

DNSUpdater is a Spring Boot application that automatically detects public IP address changes and updates DNS A records using supported domain registrars.

Currently supported registrars:
- NameSilo
- GoDaddy

Supported IP detection methods:
- External web services (public IP lookup)
- Local network detection
- UPNP (prepared for extension)

The application also provides a small web UI for configuration review and status monitoring.

---

## Main Features

- Detect public IP address changes automatically
- Periodic IP validation using configurable interval
- Update DNS A records through registrar APIs
- Multiple fallback public IP providers
- Web UI using Thymeleaf + Bootstrap
- JSON-based configuration (`config.json`)
- Spring Boot standalone JAR deployment

---

## Technology Stack

- Java 20
- Spring Boot 3
- Maven
- Thymeleaf
- Gson
- Bootstrap

---

## Project Structure

```text
src/main/java
 ├── configuration        # Configuration loading/controllers
 ├── controller           # Main web pages
 ├── domainregistrars     # Registrar integrations
 ├── helper               # Utility helpers
 ├── ipdetector           # IP detection services
 ├── models               # DTO and configuration models
 └── upnp                 # UPNP support
```

---

## Configuration

Main configuration file:

```text
config.json
```

Example registrar configuration:

```json
"godaddy": {
  "name": "GoDaddy",
  "host": "https://api.godaddy.com",
  "key": "YOUR_KEY",
  "secret": "YOUR_SECRET"
}
```

Example domain configuration:

```json
{
  "domain": "example.com",
  "type": "A",
  "name": "",
  "ttl": 3600,
  "disabled": false
}
```

---

## Run Locally

### Build

```bash
mvn clean package
```

### Run

```bash
java -jar target/DNSUpdater-1.8-SNAPSHOT.jar
```

Default application port:

```text
8810
```

Open in browser:

```text
http://localhost:8810
```

