# Hospital Management System — Project Report

## Overview

The Hospital Management System is a console-based Java application structured using the Model-View-Controller (MVC) pattern and the Repository pattern. It manages **Patient** and **Doctor** records in memory with input validation, custom runtime exceptions, and an interactive command-line menu.

---

## Directory Tree

```text
HospitalManagementSystem/
└── src/
    └── hospital/
        ├── Main.java
        ├── controller/
        │   └── HospitalController.java
        ├── exceptions/
        │   ├── DuplicateRecordException.java
        │   └── RecordNotFoundException.java
        ├── interfaces/
        │   └── IRepository.java
        ├── model/
        │   ├── Doctor.java
        │   ├── Patient.java
        │   └── Person.java
        ├── repository/
        │   ├── DoctorRepository.java
        │   ├── InMemoryRepository.java
        │   └── PatientRepository.java
        └── view/
            └── ConsoleView.java
```

---

## Application Flow Diagram

```text
+-------------------------------------------------------------------------+
|                                Main.java                                |
|  Creates PatientRepository, DoctorRepository, HospitalController,       |
|  and Scanner(System.in), then calls ConsoleView.start()                 |
+------------------------------------+------------------------------------+
                                     |
                                     v
+-------------------------------------------------------------------------+
|                             ConsoleView.java                            |
|  Displays CLI menus (Main -> Patient / Doctor), reads validated input,  |
|  calls controller CRUD methods, and catches RuntimeException errors     |
+--------------------+---------------------------------+------------------+
                     |                                 |
      creates / passes data                    delegates CRUD calls
                     |                                 |
                     v                                 v
+------------------------------------+  +---------------------------------+
|            Model Layer             |  |     HospitalController.java     |
|  Person.java (abstract base)       |  |  Coordinates Patient & Doctor   |
|   ├── Patient.java (ailment,blood) |  |  operations; throws             |
|   └── Doctor.java  (spec, room)    |  |  RecordNotFoundException when   |
|  Validates fields in setters       |  |  Optional from findById is empty|
+------------------------------------+  +----------------+----------------+
                                                         |
                                       calls save/findAll/findById/update/delete
                                                         |
                                                         v
+-------------------------------------------------------------------------+
|                            Repository Layer                             |
|  IRepository.java <T, ID>  (generic CRUD interface)                     |
|         ^                                                               |
|         | implements                                                    |
|  InMemoryRepository.java <T, ID>  (LinkedHashMap + idExtractor)         |
|         ^                                                               |
|         +---------------------------+---------------------------+       |
|         | extends                   | extends                   |       |
|  PatientRepository.java      DoctorRepository.java                      |
|  (Patient::getId)            (Doctor::getId)                            |
+------------------------------------+------------------------------------+
                                     |
                      throws on duplicate ID / missing ID
                                     |
                                     v
+-------------------------------------------------------------------------+
|                             Exceptions Layer                            |
|  DuplicateRecordException.java  (thrown by save() on existing ID)       |
|  RecordNotFoundException.java   (thrown by update()/delete()/get*()     |
|                                  when ID is not found)                  |
+-------------------------------------------------------------------------+
```

---

## File-by-File Breakdown

### `src/hospital/Main.java`

The application entry point. It instantiates `PatientRepository`, `DoctorRepository`, and `HospitalController`, opens a `Scanner` on `System.in` inside a try-with-resources block, and starts `ConsoleView`.

```java
package hospital;

import hospital.controller.HospitalController;
import hospital.repository.*;
import hospital.view.ConsoleView;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        PatientRepository patientRepository = new PatientRepository();
        DoctorRepository doctorRepository = new DoctorRepository();
        HospitalController controller = new HospitalController(patientRepository, doctorRepository);
        
        try (Scanner scanner = new Scanner(System.in)) {
            new ConsoleView(controller, scanner).start();
        }
    }
}
```

---

### `src/hospital/interfaces/IRepository.java`

Defines a generic CRUD repository contract parameterized by entity type `T` and identifier type `ID`.

```java
package hospital.interfaces;

import java.util.List;
import java.util.Optional;

public interface IRepository<T, ID> {
    void save(T entity);

    List<T> findAll();

    Optional<T> findById(ID id);

    void update(ID id, T entity);

    void delete(ID id);
}
```

---

### `src/hospital/exceptions/DuplicateRecordException.java`

Defines an unchecked exception (`RuntimeException` subclass) thrown when attempting to save an entity whose ID already exists in the repository.

```java
package hospital.exceptions;

public class DuplicateRecordException extends RuntimeException {
    public DuplicateRecordException(String messege) {
        super(messege);
    }
}
```

---

### `src/hospital/exceptions/RecordNotFoundException.java`

Defines an unchecked exception (`RuntimeException` subclass) thrown when a requested entity ID cannot be found during lookup, update, or deletion.

```java
package hospital.exceptions;

public class RecordNotFoundException extends RuntimeException {
    public RecordNotFoundException(String messege) {
        super(messege);
    }
}
```

---

### `src/hospital/model/Person.java`

An abstract base class representing common attributes and validation rules for people in the hospital (`id`, `name`, `age`, `phone`), along with an abstract `getRole()` method and a formatted `summary()` method.

#### 1. Fields, Constructor, and Getters

Stores the immutable `id` and delegates `name`, `age`, and `phone` initialization to validated setters, while exposing read accessors for all four fields.

```java
package hospital.model;

public abstract class Person {
    private final int id;
    private String name;
    private int age;
    private String phone;

    protected Person(int id, String name, int age, String phone) {
        this.id = id;
        setName(name);
        setAge(age);
        setPhone(phone);
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getPhone() {
        return phone;
    }
```

#### 2. Validated Setters and Abstract/Summary Methods

Validates that `name` is non-blank, `age` is between `0` and `120`, and `phone` consists of exactly 10 digits (`[0-9]{10}`). Declares `getRole()` for subclasses to implement and provides a base `summary()` string.

```java
    public void setName(String name) {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Name cannot be blank.");
        this.name = name.trim();
    }

    public void setAge(int age) {
        if (age < 0 || age > 120)
            throw new IllegalArgumentException("Age must be between 0 and 120.");
        this.age = age;
    }

    public void setPhone(String phone) {
        if (phone == null || !phone.matches("[0-9]{10}"))
            throw new IllegalArgumentException("Phone must contain exactly 10 digits.");
        this.phone = phone;
    }

    public abstract String getRole();

    public String summary() {
        return getRole() + " | ID: " + id + " | Name: " + name + " | Age: " + age + " | Phone: " + phone;
    }
}
```

---

### `src/hospital/model/Doctor.java`

Represents a doctor in the system, extending `Person` with `specialization` and `roomNumber`.

#### 1. Fields, Constructor, and Getters

Initializes inherited `Person` fields via `super(...)` and sets `specialization` and `roomNumber` through their respective setters.

```java
package hospital.model;

public class Doctor extends Person {
    private String specialization;
    private String roomNumber;

    public Doctor(int id, String name, int age, String phone, String specialization, String roomNumber) {
        super(id, name, age, phone);
        setSpecialization(specialization);
        setRoomNumber(roomNumber);
    }

    public String getSpecialization() {
        return specialization;
    }

    public String getRoomNumber() {
        return roomNumber;
    }
```

#### 2. Validated Setters and Overridden Methods

Ensures `specialization` and `roomNumber` are non-blank, trims whitespace, returns `"DOCTOR"` from `getRole()`, and appends doctor-specific fields to `summary()`.

```java
    public void setSpecialization(String value) {
        if (value == null || value.isBlank())
            throw new IllegalArgumentException("Specialization cannot be blank.");
        specialization = value.trim();
    }

    public void setRoomNumber(String value) {
        if (value == null || value.isBlank())
            throw new IllegalArgumentException("Room cannot be blank.");
        roomNumber = value.trim();
    }

    @Override
    public String getRole() {
        return "DOCTOR";
    }

    @Override
    public String summary() {
        return super.summary() + " | Specialization: " + specialization + " | Room: " + roomNumber;
    }
}
```

---

### `src/hospital/model/Patient.java`

Represents a patient in the system, extending `Person` with `ailment` and `bloodGroup`.

#### 1. Fields, Constructor, and Getters

Initializes inherited `Person` fields via `super(...)` and sets `ailment` and `bloodGroup` through their respective setters.

```java
package hospital.model;

public class Patient extends Person {
    private String ailment;
    private String bloodGroup;

    public Patient(int id, String name, int age, String phone, String ailment, String bloodGroup) {
        super(id, name, age, phone);
        setAilment(ailment);
        setBloodGroup(bloodGroup);
    }

    public String getAilment() {
        return ailment;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }
```

#### 2. Validated Setters and Overridden Methods

Validates that `ailment` is non-blank and `bloodGroup` matches a valid ABO/Rh blood group (`A+`, `A-`, `B+`, `B-`, `AB+`, `AB-`, `O+`, `O-`, case-insensitive, normalized to uppercase). Overrides `getRole()` to return `"PATIENT"` and appends patient details to `summary()`.

```java
    public void setAilment(String ailment) {
        if (ailment == null || ailment.isBlank())
            throw new IllegalArgumentException("Ailment cannot be blank.");
        this.ailment = ailment.trim();
    }

    public void setBloodGroup(String bloodGroup) {
        if (bloodGroup == null || !bloodGroup.matches("(?i)A\\+|A-|B\\+|B-|AB\\+|AB-|O\\+|O-"))
            throw new IllegalArgumentException("Enter a valid blood group.");
        this.bloodGroup = bloodGroup.toUpperCase();
    }

    @Override
    public String getRole() {
        return "PATIENT";
    }

    @Override
    public String summary() {
        return super.summary() + " | Ailment: " + ailment + " | Blood: " + bloodGroup;
    }
}
```

---

### `src/hospital/repository/InMemoryRepository.java`

Provides a generic in-memory implementation of `IRepository<T, ID>` backed by a `LinkedHashMap` to preserve insertion order, using a `Function<T, ID>` to extract entity IDs.

#### 1. Storage and Save/Read Operations

Initializes the `LinkedHashMap` and `idExtractor`, implements `save` (throwing `DuplicateRecordException` if the ID already exists), `findAll` (returning a snapshot `ArrayList`), and `findById` (returning an `Optional`).

```java
package hospital.repository;

import hospital.exceptions.DuplicateRecordException;
import hospital.exceptions.RecordNotFoundException;
import hospital.interfaces.IRepository;
import java.util.*;
import java.util.function.Function;

public class InMemoryRepository<T, ID> implements IRepository<T, ID> {
    private final Map<ID, T> records = new LinkedHashMap<>();
    private final Function<T, ID> idExtractor;

    public InMemoryRepository(Function<T, ID> idExtractor) {
        this.idExtractor = idExtractor;
    }

    @Override
    public void save(T entity) {
        ID id = idExtractor.apply(entity);
        if (records.containsKey(id))
            throw new DuplicateRecordException("ID " + id + " already exists.");
        records.put(id, entity);
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(records.values());
    }

    @Override
    public Optional<T> findById(ID id) {
        return Optional.ofNullable(records.get(id));
    }
```

#### 2. Update and Delete Operations

Updates an existing record after verifying the ID exists (otherwise throwing `RecordNotFoundException`) and ensuring the entity's ID matches the target ID (`IllegalArgumentException` otherwise). Deletes by ID, throwing `RecordNotFoundException` if no record was present.

```java
    @Override
    public void update(ID id, T entity) {
        if (!records.containsKey(id))
            throw new RecordNotFoundException("No record found with ID " + id + ".");
        if (!id.equals(idExtractor.apply(entity)))
            throw new IllegalArgumentException("Entity ID must match searched ID.");
        records.put(id, entity);
    }

    @Override
    public void delete(ID id) {
        if (records.remove(id) == null)
            throw new RecordNotFoundException("No record found with ID " + id + ".");
    }
}
```

---

### `src/hospital/repository/DoctorRepository.java`

Specializes `InMemoryRepository` for `Doctor` entities keyed by `Integer` IDs, passing `Doctor::getId` as the ID extractor.

```java
package hospital.repository;

import hospital.model.Doctor;

public class DoctorRepository extends InMemoryRepository<Doctor, Integer> {
    public DoctorRepository() {
        super(Doctor::getId);
    }
}
```

---

### `src/hospital/repository/PatientRepository.java`

Specializes `InMemoryRepository` for `Patient` entities keyed by `Integer` IDs, passing `Patient::getId` as the ID extractor.

```java
package hospital.repository;

import hospital.model.Patient;

public class PatientRepository extends InMemoryRepository<Patient, Integer> {
    public PatientRepository() {
        super(Patient::getId);
    }
}
```

---

### `src/hospital/controller/HospitalController.java`

Acts as the application controller coordinating CRUD operations for both patients and doctors by delegating to `PatientRepository` and `DoctorRepository`.

#### 1. Constructor and Patient Operations

Stores repository dependencies and exposes `addPatient`, `getPatients`, `getPatient` (throwing `RecordNotFoundException` when absent), `updatePatient`, and `deletePatient`.

```java
package hospital.controller;

import hospital.exceptions.RecordNotFoundException;
import hospital.model.*;
import hospital.repository.*;
import java.util.List;

public class HospitalController {
    private final PatientRepository patients;
    private final DoctorRepository doctors;

    public HospitalController(PatientRepository p, DoctorRepository d) {
        patients = p;
        doctors = d;
    }

    public void addPatient(Patient p) {
        patients.save(p);
    }

    public List<Patient> getPatients() {
        return patients.findAll();
    }

    public Patient getPatient(int id) {
        return patients.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Patient ID " + id + " was not found."));
    }

    public void updatePatient(int id, Patient p) {
        patients.update(id, p);
    }

    public void deletePatient(int id) {
        patients.delete(id);
    }
```

#### 2. Doctor Operations

Exposes `addDoctor`, `getDoctors`, `getDoctor` (throwing `RecordNotFoundException` when absent), `updateDoctor`, and `deleteDoctor`.

```java
    public void addDoctor(Doctor d) {
        doctors.save(d);
    }

    public List<Doctor> getDoctors() {
        return doctors.findAll();
    }

    public Doctor getDoctor(int id) {
        return doctors.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Doctor ID " + id + " was not found."));
    }

    public void updateDoctor(int id, Doctor d) {
        doctors.update(id, d);
    }

    public void deleteDoctor(int id) {
        doctors.delete(id);
    }
}
```

---

### `src/hospital/view/ConsoleView.java`

Implements the interactive command-line interface, handling main menu navigation, patient/doctor submenus, user input parsing, and exception display.

#### 1. Main Loop (`start`)

Displays the application banner and main menu (`Patient Management`, `Doctor Management`, `Exit`), routing choices and catching `RuntimeException` errors to keep the CLI running.

```java
package hospital.view;

import hospital.controller.HospitalController;
import hospital.model.*;
import java.util.*;

public class ConsoleView {
    private final HospitalController controller;
    private final Scanner input;

    public ConsoleView(HospitalController c, Scanner s) {
        controller = c;
        input = s;
    }

    public void start() {
        boolean running = true;
        System.out.println("========================================");
        System.out.println("      HOSPITAL MANAGEMENT SYSTEM        ");
        System.out.println("========================================");
        while (running) {
            System.out.println("\n1. Patient Management\n2. Doctor Management\n0. Exit");
            int choice = readInt("Choose: ");
            try {
                switch (choice) {
                    case 1 -> patientMenu();
                    case 2 -> doctorMenu();
                    case 0 -> {
                        running = false;
                        System.out.println("Thank you. Application closed.");
                    }
                    default -> System.out.println("Please select 0, 1 or 2.");
                }
            } catch (RuntimeException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }
```

#### 2. Patient and Doctor Submenus

Provides CRUD menu loops (`Add`, `View all`, `Search by ID`, `Update`, `Delete`, `Back`) for patients and doctors, catching and printing any `RuntimeException` thrown by the controller or models.

```java
    private void patientMenu() {
        boolean back = false;
        while (!back) {
            System.out.println(
                    "\n--- PATIENT MENU ---\n1. Add\n2. View all\n3. Search by ID\n4. Update\n5. Delete\n0. Back");
            int c = readInt("Choose: ");
            try {
                switch (c) {
                    case 1 -> addPatient();
                    case 2 -> showPatients(controller.getPatients());
                    case 3 -> System.out.println(controller.getPatient(readInt("Patient ID: ")).summary());
                    case 4 -> updatePatient();
                    case 5 -> {
                        controller.deletePatient(readInt("Patient ID to delete: "));
                        System.out.println("Patient deleted.");
                    }
                    case 0 -> back = true;
                    default -> System.out.println("Invalid menu choice.");
                }
            } catch (RuntimeException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private void doctorMenu() {
        boolean back = false;
        while (!back) {
            System.out.println(
                    "\n--- DOCTOR MENU ---\n1. Add\n2. View all\n3. Search by ID\n4. Update\n5. Delete\n0. Back");
            int c = readInt("Choose: ");
            try {
                switch (c) {
                    case 1 -> addDoctor();
                    case 2 -> showDoctors(controller.getDoctors());
                    case 3 -> System.out.println(controller.getDoctor(readInt("Doctor ID: ")).summary());
                    case 4 -> updateDoctor();
                    case 5 -> {
                        controller.deleteDoctor(readInt("Doctor ID to delete: "));
                        System.out.println("Doctor deleted.");
                    }
                    case 0 -> back = true;
                    default -> System.out.println("Invalid menu choice.");
                }
            } catch (RuntimeException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }
```

#### 3. Patient and Doctor Form Handlers

Prompts the user for entity fields and invokes `HospitalController` to create or update `Patient` and `Doctor` records.

```java
    private void addPatient() {
        int id = readInt("ID: ");
        String name = readText("Name: ");
        int age = readInt("Age: ");
        String phone = readText("10-digit phone: ");
        String ailment = readText("Ailment: ");
        String blood = readText("Blood group: ");
        controller.addPatient(new Patient(id, name, age, phone, ailment, blood));
        System.out.println("Patient added successfully.");
    }

    private void updatePatient() {
        int id = readInt("Existing patient ID: ");
        System.out.println("Current: " + controller.getPatient(id).summary());
        String name = readText("New name: ");
        int age = readInt("New age: ");
        String phone = readText("New 10-digit phone: ");
        String ailment = readText("New ailment: ");
        String blood = readText("New blood group: ");
        controller.updatePatient(id, new Patient(id, name, age, phone, ailment, blood));
        System.out.println("Patient updated successfully.");
    }

    private void addDoctor() {
        int id = readInt("ID: ");
        String name = readText("Name: ");
        int age = readInt("Age: ");
        String phone = readText("10-digit phone: ");
        String spec = readText("Specialization: ");
        String room = readText("Room: ");
        controller.addDoctor(new Doctor(id, name, age, phone, spec, room));
        System.out.println("Doctor added successfully.");
    }

    private void updateDoctor() {
        int id = readInt("Existing doctor ID: ");
        System.out.println("Current: " + controller.getDoctor(id).summary());
        String name = readText("New name: ");
        int age = readInt("New age: ");
        String phone = readText("New 10-digit phone: ");
        String spec = readText("New specialization: ");
        String room = readText("New room: ");
        controller.updateDoctor(id, new Doctor(id, name, age, phone, spec, room));
        System.out.println("Doctor updated successfully.");
    }
```

#### 4. Display and Input Helpers

Prints lists of patients or doctors (or an empty-state message) and provides `readInt` and `readText` loops that re-prompt until valid whole numbers or non-blank strings are entered.

```java
    private void showPatients(List<Patient> list) {
        if (list.isEmpty()) {
            System.out.println("No patient records.");
            return;
        }
        list.forEach(p -> System.out.println(p.summary()));
    }

    private void showDoctors(List<Doctor> list) {
        if (list.isEmpty()) {
            System.out.println("No doctor records.");
            return;
        }
        list.forEach(d -> System.out.println(d.summary()));
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = input.nextLine().trim();
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException ex) {
                System.out.println("Enter a valid whole number.");
            }
        }
    }

    private String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String v = input.nextLine().trim();
            if (!v.isEmpty())
                return v;
            System.out.println("This field cannot be blank.");
        }
    }
}
```
