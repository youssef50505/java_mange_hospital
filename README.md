<div align="center">

# MedCore · Hospital Management System (Java Swing)

**A desktop hospital system in plain Java: three kinds of user, one login screen, appointments, prescriptions and invoices. Written to show what object-oriented design looks like once it leaves the slides.**

[![License: MIT](https://img.shields.io/badge/license-MIT-green.svg)](LICENSE)
![Java](https://img.shields.io/badge/Java-11%2B-orange)
![Swing](https://img.shields.io/badge/UI-Swing%20%2F%20AWT-6c7a89)

</div>

## What is this?

A single-window Swing application with a role-based login:

- **Admin** adds and removes doctors and patients, and sees every appointment in the system
- **Doctor** sees their own appointments, completes or cancels them, and writes a prescription
- **Patient** books an appointment from a doctor's open slots, then reads their prescriptions and invoices

Data lives in memory and is seeded at start-up with three doctors and two patients, so the app is usable the moment it opens. It is a learning project: nothing is saved to a database and nothing here is meant for real patient data.

## What you can learn from it

- **Inheritance and polymorphism doing real work.** `User` is the parent of `Admin`, `Doctor` and `Patient`, and `getRole()` is abstract, so every subclass has to say what it is. `HospitalGUI` reads the returned type once after login and opens the matching dashboard; from there on each panel works with its own class and its own fields, and each model checks its own password through `authenticate`.
- **Encapsulation you can point at.** A patient's prescriptions and invoices are returned as `Collections.unmodifiableList(...)`, so a panel can read them but cannot quietly append to them. The password is checked by the model, not by the form.
- **A layer split that stays readable.** `models` holds the data and rules, `services.HospitalService` is a singleton that owns the collections and hands out queries, `gui` holds only the screens. Every panel talks to the service, never to another panel.
- **Swing without the default grey.** `gui/Theme.java` is the whole look: gradients, cards, rounded buttons, custom fonts and colours in one place, so a screen never hard-codes a colour.
- **A list where every item is a row with its own buttons.** `AdminPanel` builds the user list by hand and closes over each row's delete button, which is the usual first taste of callbacks and event listeners in Java.

## The roles and their seeded logins

| User | ID | Password | Can do |
|------|----|----------|--------|
| Admin | `admin` | `admin123` | Add and delete doctors and patients, see all appointments |
| Doctor | `doc1` | `pass` | Cardiology, 150 per visit, three open slots |
| Doctor | `doc2` | `pass` | Neurology, 200 per visit, two open slots |
| Doctor | `doc3` | `pass` | Pediatrics, 120 per visit, two open slots |
| Patient | `pat1` | `pass` | Book, view prescriptions and invoices |
| Patient | `pat2` | `pass` | Book, view prescriptions and invoices |

## Run it

Needs a JDK 11 or newer, no third-party libraries.

```bash
git clone https://github.com/youssef50505/java_mange_hospital.git
cd java_mange_hospital

# compile
javac -d out $(find src -name "*.java")

# run
java -cp out hospital.gui.HospitalGUI
```

On Windows (PowerShell), replace the compile line with:

```powershell
javac -d out (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName })
```

`out/` is already in `.gitignore`.

## Project layout

```
src/hospital/models/     User, Admin, Doctor, Patient, Appointment, Prescription, Invoice
src/hospital/services/   HospitalService: the singleton data layer and its seeded data
src/hospital/gui/        HospitalGUI (window + login), AdminPanel, DoctorPanel, PatientPanel, Theme
```

## Known limits

- Everything is in memory, so closing the app resets it. A real system needs a database and a repository layer under the service.
- Passwords are compared in plain text. Hashing belongs in the model before this goes anywhere near real users.
- Billing is a single amount per visit; there is no insurance or partial payment.

Listing the limits is part of the exercise: knowing what a prototype is missing is as useful as knowing what it does.

## Author

Youssef Hassan

## License

MIT. See [LICENSE](LICENSE).
