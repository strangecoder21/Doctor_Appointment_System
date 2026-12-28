# Doctor Appointment System

A full-stack healthcare scheduling project built with Spring Boot, React and MySQL. Patients can choose a consultation slot, confirm a booking and cancel it. The clinic overview brings daily and weekly activity together, with optional WhatsApp booking notifications.

## Projects

| Folder | Description |
| --- | --- |
| [doctor-appointment-booking](./doctor-appointment-booking/) | Carewell booking application, clinic dashboard, SQL migrations, tests and setup guide |

## Highlights

- Eight daily half-hour consultation slots
- Transactional booking with a database-enforced reservation key
- Responsive React interface and live availability
- Log4j2 application logging
- Optional WhatsApp Cloud API notifications through a persistent outbox

See the [application guide](./doctor-appointment-booking/README.md) for setup, API routes, configuration and known limitations.

## Project status

This is a development project. The dashboard currently exposes aggregate activity without admin authentication. Patient-management access controls and production deployment work remain outstanding. Do not use real patient data in this version.
