# MedCore

Hospital management desktop application in Java 21 and Swing.

[![CI](https://github.com/youssef50505/java_mange_hospital/actions/workflows/ci.yml/badge.svg)](https://github.com/youssef50505/java_mange_hospital/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/license-MIT-green.svg)](LICENSE)
![Java](https://img.shields.io/badge/Java-21-orange)
![Maven](https://img.shields.io/badge/build-Maven%203.9-blue)

One window, three roles. An administrator registers doctors and patients, a doctor works
through the day's appointments and prescribes, a patient books a visit and pays the bill.
Data lives in memory: this is a teaching project, not a system for real patient records.

## Screens

| | |
|---|---|
| ![Sign in](docs/screenshots/01-login.png) | ![Administrator dashboard](docs/screenshots/02-admin-dashboard.png) |
| Sign in | Administrator dashboard |
| ![Register a doctor](docs/screenshots/03-admin-add-doctor.png) | ![Manage users](docs/screenshots/04-admin-manage-users.png) |
| Registering a doctor | Managing accounts |
| ![Doctor appointments](docs/screenshots/05-doctor-appointments.png) | ![Prescribe](docs/screenshots/06-doctor-prescribe.png) |
| The doctor's appointments | Writing a prescription |
| ![Patient records](docs/screenshots/07-patient-records.png) | ![Book an appointment](docs/screenshots/08-patient-booking.png) |
| The patient's file | Booking a visit |
| ![Invoices](docs/screenshots/09-patient-invoices.png) | |
| Invoices, with a paid, an open and a voided one | |

The demo logins are `admin / admin123`, `doc1 / pass` and `pat1 / pass`.

## Requirements

- JDK 21 or newer
- Maven 3.9 or newer (only for building; the jar needs nothing but the JDK)

## Build, test and run

```bash
git clone https://github.com/youssef50505/java_mange_hospital.git
cd java_mange_hospital

# compile, run the 71 tests and package target/medcore.jar
mvn -B verify
```

Output of that command on a clean clone:

```
[INFO] Tests run: 71, Failures: 0, Errors: 0, Skipped: 0
[INFO] Building jar: /path/to/java_mange_hospital/target/medcore.jar
[INFO] BUILD SUCCESS
```

Start the desktop window:

```bash
java -jar target/medcore.jar
```

The jar carries its own manifest, so no classpath or module path is needed:

```bash
$ java -jar target/medcore.jar --version
MedCore 1.0.0
```

On a machine without a display, the same jar checks itself without opening a window:

```bash
$ java -jar target/medcore.jar --selftest
MedCore 1.0.0 self-test
demo data: true
booked APP1 with Dr. Sarah Smith on 2026-12-08 at 09:00 AM
invoice INV1 for 150.00
appointment APP1 is COMPLETED
invoice INV1 is PAID
counts doctors=3 patients=2 appointments=1 scheduled=0
self-test passed
```

`--help` lists the three commands. Continuous integration runs `mvn -B verify` and then
`java -jar target/medcore.jar --selftest` on every push and pull request.

## Configuration

Nothing that can change between machines is compiled in. The application reads these
variables from the environment; `.env.example` lists them with their defaults.

| Variable | Default | Meaning |
|---|---|---|
| `MEDCORE_DEMO_DATA` | `true` | Create the demo doctors and patients at start-up |
| `MEDCORE_DEFAULT_PASSWORD` | `pass` | Password given to accounts created from the Admin pages (at least 4 characters) |
| `MEDCORE_WINDOW_WIDTH` | `1020` | Initial window width, 640 to 3840 |
| `MEDCORE_WINDOW_HEIGHT` | `660` | Initial window height, 480 to 2160 |

A value that cannot be used stops the application with a message naming the variable:

```bash
$ MEDCORE_WINDOW_WIDTH=wide java -jar target/medcore.jar
Startup failed: MEDCORE_WINDOW_WIDTH must be a whole number, but was wide
```

## How the code is split

```
src/main/java/hospital/
  App.java               entry point: window, --selftest, --version, --help
  config/AppConfig.java  the environment, read and validated once
  models/                User, Admin, Doctor, Patient, Appointment, Prescription, Invoice
  services/              HospitalService, the rules; ValidationException
  gui/                   HospitalGUI (the window), HospitalAppPanel (login and shell),
                         AdminPanel, DoctorPanel, PatientPanel, Theme
src/test/java/hospital/
  models/                the invariants of each model
  services/              the rules of the service
  config/                how the environment is read
  tools/ScreenshotTool   renders the screens to PNG for this README
```

`models` and `services` import nothing from Swing, so the whole rule set runs and is
tested without a display. `gui` holds no rule of its own: a screen collects input, calls
one service method and shows the result or the message of the exception it got back.

The rules the tests pin down:

- **Accounts.** Ids are unique across doctors, patients and administrators. Passwords are
  checked by the account, never by a form. The last administrator cannot be removed.
- **Slots.** A doctor offers a fixed list of slots; a slot is opened once, and booking
  consumes it, so the same slot cannot be sold twice.
- **Booking.** The date has to be today or later and has to be written as `yyyy-mm-dd`;
  the slot has to be one that doctor still has open; both accounts have to be registered.
- **Cancelling.** Cancelling a scheduled visit releases the slot and voids its unpaid
  invoice, so the patient is not billed for a visit that did not happen. A paid invoice
  stays paid. A completed or cancelled visit cannot change state again.
- **Billing.** An invoice can be paid once, a voided invoice can never be paid, and the
  patient's totals ignore voided invoices.
- **Removing an account** cancels that user's scheduled visits and frees the slots.

## Tests

```bash
mvn -B test
```

71 tests, no display needed. `HospitalServiceTest` runs against a fixed clock
(2026-12-08) so the "today or later" rule is stable.

## Screenshots

`ScreenshotTool` drives the real window and writes the PNG files in `docs/screenshots`.
On a machine without a display, run it under a virtual screen:

```bash
mvn -B test-compile
xvfb-run -s "-screen 0 1280x900x24" java -cp target/classes:target/test-classes \
    hospital.tools.ScreenshotTool docs/screenshots
```

## Known limits

- Everything is in memory: closing the application resets it. A real system needs a
  database and a repository layer under the service.
- Passwords are compared as plain text. Hashing belongs in `User` before this is used
  with real accounts.
- Billing is one amount per visit; there is no insurance, partial payment or refund.
- The window is sized in pixels and does not scale the fonts with the display.

## Author

Youssef Hassan

## License

MIT. See [LICENSE](LICENSE).
