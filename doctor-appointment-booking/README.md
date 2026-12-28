# Carewell · Doctor Appointment Booking

A full-stack consultation booking application with a responsive React experience, Spring Boot REST API and MySQL persistence. The clinic overview brings daily activity, weekly totals and slot availability into one view.

## What’s included

- Patient booking, confirmation and cancellation
- Eight 30-minute consultation slots each day from 5 PM to 9 PM
- Transactional reservations backed by a unique doctor/date/time key
- Clinic dashboard with automatic refresh and notification activity
- Log4j2 console logging
- Optional WhatsApp Cloud API notifications through a persistent outbox

## Architecture

```text
React + React Router + Axios
          |
       REST API
          |
Spring Boot + JPA + Flyway
          |
        MySQL
          |
   Notification outbox → WhatsApp Cloud API
```

The reservation and appointment are written in one transaction. A conflicting reservation returns HTTP 409. Cancellation releases the reservation while retaining appointment history.

## Local development

Requirements include Java 17+, Maven, Node.js 20+, npm and Docker with Compose.

From this folder, prepare the local environment using `.env.example` and your local database settings. Compose reads `.env`. The backend reads its process environment, including `DB_PASSWORD` and optionally `DB_URL`, `DB_USER` and `CLINIC_ZONE`.

Start MySQL.

```powershell
docker compose up -d mysql
docker compose ps
```

Run the backend in a separate terminal after its environment is configured.

```powershell
Set-Location backend
mvn spring-boot:run
```

Run the frontend in another terminal from this folder.

```powershell
Set-Location frontend
npm install
npm run dev
```

Open the Vite URL. The landing page is at `/`, booking at `/book` and the clinic overview at `/dashboard`. Vite proxies API requests to port 8080.

## API overview

| Method | Endpoint | Purpose |
| --- | --- | --- |
| GET | `/api/doctors` | List doctors |
| GET | `/api/doctors/{id}/slots?date=YYYY-MM-DD` | View slots |
| POST | `/api/appointments` | Book a slot |
| GET | `/api/appointments/{id}` | View confirmation |
| POST | `/api/appointments/{id}/cancel` | Cancel a booking |
| GET | `/api/overview?date=YYYY-MM-DD` | View aggregate activity |

## Notifications and logs

Log4j2 settings are in `backend/src/main/resources/log4j2-spring.xml`. Booking messages omit patient names, contact details and consultation reasons.

WhatsApp notifications are off by default. The integration expects provider settings through the backend environment and an approved template with date and time body parameters. See the [backend configuration](./backend/src/main/resources/application.yml) and [Meta’s documentation](https://developers.facebook.com/documentation/business-messaging/whatsapp/overview). Provider acceptance does not confirm delivery. Retries can occasionally produce duplicate messages.

## Tests

```powershell
Set-Location backend
mvn test
```

The MySQL concurrency integration test requires Docker. Check the test report for skips.

```powershell
Set-Location frontend
npm run build
```

## Project status

The dashboard currently displays aggregate activity without admin login. Protected patient management, status editing and production deployment work remain outstanding. The notification integration has not been verified with a live provider. Do not use this version with real patient information.
