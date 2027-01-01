# Bus Ticket Booking System (Java + MySQL)

A desktop bus ticket booking application built with Java Swing and MySQL (via JDBC). It supports two roles: **users**, who browse schedules, check seat availability, book and cancel seats; and **admins**, who manage buses, routes, and schedules and view all bookings and registered users. A console version of the same workflows is also included.

## Features

### User
- Register and log in with email and password
- View available schedules (route, travel date, departure time, fare)
- View seat availability for a schedule as a color-coded seat grid (green = available, red = booked)
- Book a seat for a passenger; already-booked seats are rejected
- View own bookings ("My Bookings")
- Cancel a booking (only bookings owned by the logged-in user can be cancelled; the seat is freed)

### Admin
- Add buses (bus number, name, total seats)
- Add routes (source → destination)
- Add schedules (bus, route, travel date, departure time, fare) — seat rows for the schedule are generated automatically from the bus's total seat count
- View all bookings and all registered users
- View schedules

### Console version
`BusBookingSystem.java` provides the same register/login, user menu, and admin menu in the terminal, sharing the same database.

## Tech Stack

| Area | Technology |
| --- | --- |
| Language | Java |
| GUI | Java Swing / AWT |
| Database | MySQL |
| DB access | JDBC (MySQL Connector/J, bundled as `mysql-connector-j-9.6.0.jar`) |
| Concepts | OOP, role-based access, relational schema with foreign keys, `PreparedStatement` queries |

## How It Works / Architecture

Each screen is a Swing `JFrame` class; all database access goes through the single `DBConnection` helper, and queries use `PreparedStatement` parameters.

| Class | Responsibility |
| --- | --- |
| `MainFrame` | Login screen and GUI entry point; routes to the admin or user dashboard based on role |
| `RegisterFrame` | New user registration |
| `UserDashboard` / `AdminDashboard` | Role-based menus |
| `ViewSchedulesFrame` | Schedule listing (shared by both roles) |
| `ViewSeatsFrame` | Color-coded seat availability grid for a schedule |
| `BookSeatFrame` | Seat booking with double-booking check |
| `MyBookingsFrame` | Logged-in user's bookings |
| `CancelBookingFrame` | Booking cancellation with ownership check; frees the seat |
| `AddBusFrame` / `AddRouteFrame` / `AddScheduleFrame` | Admin data entry; adding a schedule auto-creates its seats |
| `ViewAllBookingsFrame` / `ViewAllUsersFrame` | Admin overview tables |
| `BusBookingSystem` | Console version (menus for both roles) |
| `DBConnection` | Single JDBC connection factory; reads DB config from environment variables |

### Database schema (`init_db.sql`)

| Table | Purpose |
| --- | --- |
| `users` | Accounts with `username`, unique `email`, `password`, and `role` (`admin`/`user`) |
| `buses` | Bus number, name, and total seats |
| `routes` | Source and destination |
| `schedules` | Bus + route + travel date/time + fare (foreign keys to `buses`, `routes`) |
| `seats` | One row per seat per schedule with an `is_booked` flag |
| `bookings` | User, schedule, seat number, and passenger name |

## Getting Started

### Prerequisites

- JDK 8 or newer (`javac` and `java` on your PATH)
- MySQL Server running locally

### 1. Clone

```bash
git clone https://github.com/nikhilmalakala/bus-ticket-booking-system.git
cd bus-ticket-booking-system
```

### 2. Create the database

Run the bundled schema script — it creates the `busbooking` database, all tables, and seeds an admin account (see the last line of `init_db.sql`; change that password before any non-local use):

```bash
mysql -u root -p < init_db.sql
```

### 3. Configure the database connection

`DBConnection.java` reads its settings from environment variables, falling back to a local MySQL instance:

| Variable | Default |
| --- | --- |
| `DB_URL` | `jdbc:mysql://localhost:3306/busbooking` |
| `DB_USER` | `root` |
| `DB_PASSWORD` | _(empty — set this to your MySQL password)_ |

```bash
# macOS/Linux
export DB_PASSWORD=your_mysql_password

# Windows (Command Prompt)
set DB_PASSWORD=your_mysql_password

# Windows (PowerShell)
$env:DB_PASSWORD = "your_mysql_password"
```

### 4. Compile and run

The MySQL Connector/J driver jar is included in the repo and must be on the classpath.

```bash
# Compile all sources
javac -cp mysql-connector-j-9.6.0.jar *.java

# Run the Swing GUI (macOS/Linux)
java -cp .:mysql-connector-j-9.6.0.jar MainFrame

# Run the Swing GUI (Windows)
java -cp .;mysql-connector-j-9.6.0.jar MainFrame

# Or run the console version instead (macOS/Linux; use ; on Windows)
java -cp .:mysql-connector-j-9.6.0.jar BusBookingSystem
```

Log in with the seeded admin account from `init_db.sql` to add buses, routes, and schedules first, then register a normal user account to book seats.

## Screenshots / Demo

<!-- TODO: add screenshots here, e.g. docs/login.png, docs/user-dashboard.png,
     docs/seat-grid.png showing the color-coded seat availability. -->
_Screenshots to be added (login, dashboards, and the seat-availability grid)._

## Limitations & Future Improvements

- Passwords are currently stored as plain text in the `users` table — hashing them (e.g. BCrypt) is the top priority before any real deployment.
- Booking inserts the booking row and marks the seat booked as two separate statements; wrapping them in a transaction would prevent inconsistent state if one fails.
- `DBConnection.getConnection()` returns `null` on failure, which surfaces as errors in callers; throwing a clear exception would make failures easier to diagnose.
- Possible next steps: search/filter schedules by route and date, payment integration, and moving to a build tool (Maven/Gradle) instead of a bundled driver jar.

## Key Learnings

- Designing a normalized relational schema (users, buses, routes, schedules, seats, bookings) with foreign keys.
- JDBC CRUD with `PreparedStatement`, generated keys, and joins across tables.
- Building a multi-screen Swing application with role-based navigation.
- Keeping seat inventory consistent across booking and cancellation flows.

## Author

**Nikhil Malakala** — CSE student
GitHub: [@nikhilmalakala](https://github.com/nikhilmalakala)
