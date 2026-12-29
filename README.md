# CineBook

[Live demo](https://cinebook-vx0a.onrender.com/) · [Browse movies](https://cinebook-vx0a.onrender.com/movies)

CineBook is a movie ticket booking app built with Next.js, Tailwind CSS, Java 17, Spring Boot and PostgreSQL. The demo uses December 2026 releases with simulated cinemas, showtimes and prices. Checkout runs in demo or Razorpay test mode.

## Booking a ticket

1. Pick a city, movie, cinema and showtime.
2. Select seats or use **Find together**. PostgreSQL prevents competing bookings for the same seat, and the map updates live.
3. Review the five-minute hold, add refreshments, apply an offer and confirm.
4. Open **My bookings** to download a QR ticket and receipt or cancel an eligible booking.

Theatre owners manage screens, schedules, inventory and QR check-in. Administrators manage the catalogue, staff access and sales reports.

## Run on Windows

Install JDK 17, Node.js 24 and PostgreSQL. Create the local database once in pgAdmin.

```sql
CREATE DATABASE cinebook_v2;
```

Run [deploy/windows/Start-CineBook.cmd](deploy/windows/Start-CineBook.cmd) and enter the password for your local PostgreSQL user `postgres`. The launcher starts the API on port 8080 and the frontend on port 3000. Flyway sets up the schema automatically.

Open [localhost:3000](http://localhost:3000). By default, local sign-in codes are saved in `%USERPROFILE%\.cinebook\otp`. For local staff access, use `admin@cine.test` or `owner@cine.test` with the demo password `Cinema@123`.

On a hosted instance, use separate verified accounts for staff. After [granting the first administrator access](deploy/vps/README.md#4-grant-the-first-administrator-access), sign in at `/admin`. Have the owner sign in once with their own email. Under **Owners**, assign that address to one cinema. The owner then signs in again at `/owner` using Google or an email code. A role change ends existing sessions for that account.

## Project structure

| Folder | Contents |
| --- | --- |
| [frontend](frontend/src/) | Next.js routes, UI components and booking flows |
| [backend](backend/src/main/java/com/cinebook/) | Spring Boot API, booking logic and PostgreSQL access |
| [deploy](deploy/) | [Windows setup](deploy/windows/), [Render](deploy/free/) and [Linux VPS](deploy/vps/) |

Optional integrations can be set up with [Configure-CineBook.cmd](deploy/windows/Configure-CineBook.cmd). Keep credentials outside Git. See [credits](frontend/CREDITS.md) for artwork and data sources.

## Finding frontend code

[Routes](frontend/src/app/) load screens from [features](frontend/src/features/). For example, start with [SeatSelection](frontend/src/features/booking/seats/SeatSelection.jsx) to change the seat map, or [Checkout](frontend/src/features/booking/checkout/Checkout.jsx) to change the booking summary.

| Folder in `frontend/src` | What belongs here |
| --- | --- |
| `components/layout`, `components/common`, `components/ui` | Navigation and dialogs, shared movie components, reusable controls |
| `services`, `lib` | Feature API endpoints, shared HTTP client and link helpers |
| `providers`, `hooks` | Shared app state, session handling and loading |
| `constants`, `utils`, `styles` | Shared values, formatting and global CSS |

Keep feature-specific hooks and styles next to their screens. The [booking service](frontend/src/services/booking.js) handles seat availability, holds and ticket requests.

## Finding backend code

Start in [com.cinebook](backend/src/main/java/com/cinebook/). For a seat hold, follow [BookingController](backend/src/main/java/com/cinebook/controller/BookingController.java) → [BookingService](backend/src/main/java/com/cinebook/service/BookingService.java) → [BookingRepository](backend/src/main/java/com/cinebook/repository/BookingRepository.java).

| Package | What to change here |
| --- | --- |
| `controller`, `dto` | HTTP routes, request validation and response formats |
| `service`, `event` | Business rules, transactions and seat updates after commit |
| `repository`, `entity` | Parameterized SQL and the Java records used with Spring JDBC |
| `security`, `config` | JWT, Google login, role checks and Spring beans |
| `integration`, `util`, `exception` | Razorpay client, pricing, PDF helpers and API error handling |

[Flyway migrations](backend/src/main/resources/db/migration/) manage the schema. Run `mvnw.cmd test` from the `backend` folder on Windows.
