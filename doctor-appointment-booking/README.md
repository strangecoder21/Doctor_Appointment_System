# Carewell appointment booking

A React and Spring Boot booking application backed by MySQL. It includes JWT-authenticated patient access, a clinic homepage with doctor details and reviews, booking flow, an aggregate clinic dashboard and optional WhatsApp notifications.

## Design

Flyway creates the doctor, patient, appointment, admin account and slot reservation tables. The seeded doctor offers eight half-hour slots daily from 17:00 to 21:00. Configure the clinic time zone using CLINIC_ZONE.

Booking runs in a Spring transaction. It inserts the patient and appointment, then inserts a reservation whose primary key is doctor, date and start time. MySQL arbitrates concurrent inserts. A duplicate key raises a conflict and rolls back the entire transaction. Cancellation locks the appointment and deletes its reservation in the same transaction. The appointment history remains.

## Local setup

Install Java 17+, Maven, Node.js 20+ and Docker. Copy .env.example to .env and replace both passwords. Docker Compose reads .env automatically.

1. Run `docker compose up -d mysql` and wait for the database to become healthy.
2. Set DB_PASSWORD to the same value in your backend shell. Set CLINIC_ZONE to the clinic's IANA time zone if needed. Optional DB_URL and DB_USER override the defaults.
3. In backend, run `mvn spring-boot:run`.
4. In frontend, run `npm install` then `npm run dev`. Open the URL printed by Vite.

The Vite development server proxies /api to localhost:8080. For a separate deployment, serve the frontend and API under the same origin or set VITE_API_URL to the API base URL with appropriate server configuration.

## API

| Method | Path | Purpose |
| --- | --- | --- |
| GET | /api/doctors | List doctors |
| GET | /api/doctors/{id}/slots?date=YYYY-MM-DD | List eight slots and availability |
| POST | /api/appointments | Book a slot |
| GET | /api/appointments/{id} | View confirmation |
| POST | /api/appointments/{id}/cancel | Cancel booking |
| GET | /api/overview?date=YYYY-MM-DD | Aggregate weekly activity and notification counts |

## Landing page and dashboard

Open `/` for the landing page, `/book` for booking and `/dashboard` for the clinic overview. The dashboard refreshes every 30 seconds and shows selected-day counts, weekly activity, slot availability and notification queue counts. Counts cover all doctors. The schedule selector filters slots by doctor. This overview has no login and does not display patient names, contact details or reasons. It is intended for local development.

## Logging

Spring Boot uses Log4j2 through SLF4J. Console formatting and log levels live in `backend/src/main/resources/log4j2-spring.xml`. Booking events include schedule information without patient names, contact details or consultation reasons. A booking log entry is written inside the transaction and does not by itself prove the transaction committed.

## WhatsApp notifications

Notifications are disabled by default. When enabled, booking inserts an outbox row in the same transaction. A scheduled worker submits a WhatsApp Cloud API template to the configured recipient. It retries failed requests up to five times. A provider acceptance is not a delivery receipt. A crash or ambiguous network failure can result in duplicate messages.

The integration expects a WhatsApp Business phone ID, an API access token, a recipient who has agreed to receive messages, and an approved template with two body parameters for appointment date and time. The message contains no patient identity or clinical details. See [Meta's WhatsApp Business Platform documentation](https://developers.facebook.com/documentation/business-messaging/whatsapp/overview).

The backend reads these environment variables

| Variable | Purpose |
| --- | --- |
| WHATSAPP_ENABLED | Set to true to enable new notifications |
| WHATSAPP_API_VERSION | Supported Graph API version, in vN.N form |
| WHATSAPP_PHONE_ID | Business phone number ID |
| WHATSAPP_TOKEN | Provider access token |
| WHATSAPP_RECIPIENT | Recipient number with country code, digits only |
| WHATSAPP_TEMPLATE | Approved template name |
| WHATSAPP_LANGUAGE | Template language code, defaults to en_US |
| WHATSAPP_POLL_MS | Poll interval in milliseconds, defaults to 5000 |

These variables must be present in the backend process environment. The root Compose `.env` file is not automatically loaded by Spring Boot. No messages are queued while notifications are disabled. Previously queued rows remain in the database.

Booking JSON fields are doctorId, date, startTime, name, mobile, email, age, optional gender and reason. A successful booking returns 201 with bookingId and schedule details. A conflicting booking returns 409 with the message “Sorry, this slot has just been booked. Please select another available time.” Invalid fields return 400 and missing records return 404.

## Tests

Run `mvn test` in backend. The integration test starts MySQL using Testcontainers and sends 12 concurrent HTTP requests. It checks for one 201 and eleven 409 responses, then verifies cancellation and rebooking. It is skipped if Docker is unavailable. Run `npm run build` in frontend to check the production bundle.

## Deployment status

The dashboard currently provides aggregate activity only. Authentication uses a signed access JWT and a rotating refresh session; both expire after the configured 30-minute window by default. Set `JWT_SECRET` to a random value of at least 32 characters in production. The first run seeds demo access using `DEMO_EMAIL` and `DEMO_PASSWORD` (defaults: `patient@carewell.test` / `carewell123`).

The login page is `/login`; authenticated users land on `/` to view doctors and patient reviews, then can continue to `/book`. The dashboard and booking APIs require a valid bearer token. Booking IDs currently serve as cancellation references and must be kept private. Do not deploy this version with real patient information. The integration test requires a working Docker daemon.
