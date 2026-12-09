# Hospital Management System Project Report

## Overview

This is a console based Java application for managing **Patient** and **Doctor** records in memory. It follows an MVC layout with a repository layer, input validation, custom exceptions, and JSON file loading.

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
        │   ├── JsonRepository.java
        │   └── PatientRepository.java
        ├── util/
        │   └── JsonDataLoader.java
        └── view/
            └── ConsoleView.java
```

---

## Application Flow Diagram

```text
+-------------------------------------------------------------------------+
|                                Main.java                                |
|  Creates PatientRepository and DoctorRepository, sets up                |
|  HospitalController and Scanner, then starts ConsoleView                |
+------------------------------------+------------------------------------+
                                     |
                                     v
+-------------------------------------------------------------------------+
|                             ConsoleView.java                            |
|  Shows menus, reads user input, calls controller methods,               |
|  and prints any error messages                                          |
+------------------------------------+------------------------------------+
                                     |
                                     v
+-------------------------------------------------------------------------+
|                         HospitalController.java                         |
|  Handles Patient and Doctor operations and external JSON imports;       |
|  throws RecordNotFoundException if an ID does not exist                 |
+------------------------------------+------------------------------------+
                                     |
                                     v
+-------------------------------------------------------------------------+
|                            Repository Layer                             |
|  IRepository.java <T, ID>  (CRUD interface)                             |
|         ^                                                               |
|         | implements                                                    |
|  InMemoryRepository.java <T, ID>  (stores data in LinkedHashMap)        |
|         ^                                                               |
|         | extends                                                       |
|  JsonRepository.java <T, ID>  (loads on startup and saves on changes)   |
|         ^                                                               |
|         +---------------------------+---------------------------+       |
|         | extends                   | extends                   |       |
|  PatientRepository.java      DoctorRepository.java                      |
|  (data/patients.json)        (data/doctors.json)                        |
+--------------------+-----------------------------------+----------------+
                     |                                   |
         parses / writes JSON                 throws on duplicate/missing ID
                     |                                   |
                     v                                   v
+------------------------------------+  +---------------------------------+
|        JsonDataLoader.java         |  |        Exceptions Layer         |
|  Parses and formats JSON arrays,   |  |  DuplicateRecordException.java  |
|  maps Patient and Doctor fields    |  |  RecordNotFoundException.java   |
+--------------------+---------------+  +---------------------------------+
                     |
                     v
+------------------------------------+
|            Model Layer             |
|  Person.java -> Patient / Doctor   |
+------------------------------------+
```

---

## JSON Data Examples

`JsonDataLoader` checks for `data/patients.json` and `data/doctors.json` when the program starts. It looks in the current folder first and then in the parent `data` folder if the app is run from `src`. You can also load any JSON file from the **Load from JSON** menu in `ConsoleView`.

### `patients.json`

```json
[
  {
    "id": 101,
    "name": "Aarav Sharma",
    "age": 34,
    "phone": "9876543210",
    "ailment": "Fever",
    "bloodGroup": "O+"
  },
  {
    "id": 102,
    "name": "Priya Nair",
    "age": 28,
    "phone": "9123456789",
    "ailment": "Migraine",
    "bloodGroup": "AB-"
  }
]
```

### `doctors.json`

```json
[
  {
    "id": 201,
    "name": "Dr. Meera Sen",
    "age": 45,
    "phone": "9988776655",
    "specialization": "Cardiology",
    "roomNumber": "302A"
  },
  {
    "id": 202,
    "name": "Dr. Rohan Das",
    "age": 39,
    "phone": "9012345678",
    "specialization": "Neurology",
    "roomNumber": "210B"
  }
]
```

---

## File Breakdown

### `src/hospital/Main.java`

This is the entry point of the program. It creates the patient and doctor repositories, which load their JSON files automatically, sets up the controller and `Scanner`, and starts the console menu.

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

This interface defines the basic save, read, update, and delete methods for any entity type `T` and ID type `ID`.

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

This is a custom runtime exception thrown when trying to add a record with an ID that already exists.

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

This is a custom runtime exception thrown when a record ID cannot be found during a search, update, or delete.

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

This abstract base class holds the fields shared by both patients and doctors, which are `id`, `name`, `age`, and `phone`.

The constructor sets the `id` and calls the setters for `name`, `age`, and `phone` so the values are checked right away.

```java
    protected Person(int id, String name, int age, String phone) {
        this.id = id;
        setName(name);
        setAge(age);
        setPhone(phone);
    }
```

`setAge` checks that the age is between 0 and 120, and `setPhone` checks that the phone number has 10 digits. Both throw an `IllegalArgumentException` if the input is invalid.

```java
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
```

Subclasses must implement `getRole`, which `summary` uses to format the person details into a single line.

```java
    public abstract String getRole();

    public String summary() {
        return getRole() + " | ID: " + id + " | Name: " + name + " | Age: " + age + " | Phone: " + phone;
    }
```

---

### `src/hospital/model/Doctor.java`

This class extends `Person` to represent a doctor, adding `specialization` and `roomNumber`.

The constructor passes the common fields to `Person` and validates `specialization` and `roomNumber` so neither can be blank.

```java
    public Doctor(int id, String name, int age, String phone, String specialization, String roomNumber) {
        super(id, name, age, phone);
        setSpecialization(specialization);
        setRoomNumber(roomNumber);
    }

    public void setSpecialization(String value) {
        if (value == null || value.isBlank())
            throw new IllegalArgumentException("Specialization cannot be blank.");
        specialization = value.trim();
    }
```

It overrides `getRole` to return `"DOCTOR"` and adds specialization and room number to `summary`.

```java
    @Override
    public String getRole() {
        return "DOCTOR";
    }

    @Override
    public String summary() {
        return super.summary() + " | Specialization: " + specialization + " | Room: " + roomNumber;
    }
```

---

### `src/hospital/model/Patient.java`

This class extends `Person` to represent a patient, adding `ailment` and `bloodGroup`.

`setBloodGroup` checks the input against valid blood types, ignoring case, and then saves the value in uppercase.

```java
    public void setBloodGroup(String bloodGroup) {
        if (bloodGroup == null || !bloodGroup.matches("(?i)A\\+|A-|B\\+|B-|AB\\+|AB-|O\\+|O-"))
            throw new IllegalArgumentException("Enter a valid blood group.");
        this.bloodGroup = bloodGroup.toUpperCase();
    }
```

It overrides `getRole` to return `"PATIENT"` and adds ailment and blood group to `summary`.

```java
    @Override
    public String getRole() {
        return "PATIENT";
    }

    @Override
    public String summary() {
        return super.summary() + " | Ailment: " + ailment + " | Blood: " + bloodGroup;
    }
```

---

### `src/hospital/repository/InMemoryRepository.java`

This class implements `IRepository` using a `LinkedHashMap` to keep records in memory in the order they were added.

`save` uses `idExtractor` to get the record ID and throws `DuplicateRecordException` if that ID is already in the map.

```java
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
```

`update` checks that the ID exists and matches the entity ID before replacing it. `delete` removes the entry and throws `RecordNotFoundException` if nothing was removed.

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
```

---

### `src/hospital/repository/JsonRepository.java`

This class extends `InMemoryRepository` so JSON files act as the primary storage. It loads existing records from the JSON file on creation and writes the updated list back to disk on every save, update, and delete.

`save`, `update`, and `delete` call the parent class method first and then call `persist` to write the current records to the JSON file.

```java
    @Override
    public void save(T entity) {
        super.save(entity);
        persist();
    }

    @Override
    public void update(ID id, T entity) {
        super.update(id, entity);
        persist();
    }

    @Override
    public void delete(ID id) {
        super.delete(id);
        persist();
    }
```

`persist` converts each stored object into a map using `toMap` and writes the list to `storagePath` through `JsonDataLoader.writeObjectArray`.

```java
    private void persist() {
        List<Map<String, Object>> items = new ArrayList<>();
        for (T entity : findAll()) {
            items.add(toMap.apply(entity));
        }
        try {
            JsonDataLoader.writeObjectArray(storagePath, items);
        } catch (IOException ex) {
            throw new RuntimeException("Failed to save JSON file " + storagePath + ": " + ex.getMessage(), ex);
        }
    }
```

---

### `src/hospital/repository/DoctorRepository.java`

This class sets up `JsonRepository` for `Doctor` objects backed by `data/doctors.json`.

```java
package hospital.repository;

import hospital.model.Doctor;
import hospital.util.JsonDataLoader;

public class DoctorRepository extends JsonRepository<Doctor, Integer> {
    public DoctorRepository() {
        super(
                Doctor::getId,
                JsonDataLoader.resolveStoragePath("doctors.json"),
                JsonDataLoader::doctorFromMap,
                JsonDataLoader::doctorToMap);
    }
}
```

---

### `src/hospital/repository/PatientRepository.java`

This class sets up `JsonRepository` for `Patient` objects backed by `data/patients.json`.

```java
package hospital.repository;

import hospital.model.Patient;
import hospital.util.JsonDataLoader;

public class PatientRepository extends JsonRepository<Patient, Integer> {
    public PatientRepository() {
        super(
                Patient::getId,
                JsonDataLoader.resolveStoragePath("patients.json"),
                JsonDataLoader::patientFromMap,
                JsonDataLoader::patientToMap);
    }
}
```

---

### `src/hospital/controller/HospitalController.java`

This class connects the console view to the patient and doctor repositories and handles JSON file loading requests.

`getPatient` looks up a record by ID and throws `RecordNotFoundException` if the `Optional` is empty. `getDoctor` does the same for doctors.

```java
    public Patient getPatient(int id) {
        return patients.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Patient ID " + id + " was not found."));
    }
```

`loadPatientsFromJson` calls `JsonDataLoader` and wraps any `IOException` into a `RuntimeException` so the menu loop can catch and display it. `loadDoctorsFromJson` works the same way.

```java
    public void loadPatientsFromJson(Path path) {
        try {
            JsonDataLoader.loadPatients(patients, path);
        } catch (IOException ex) {
            throw new RuntimeException("Failed to read JSON file: " + ex.getMessage(), ex);
        }
    }
```

---

### `src/hospital/view/ConsoleView.java`

This class runs the command line menu, reads user input, and prints results and errors.

The `start` loop shows the main menu and catches any `RuntimeException` so bad input or missing records do not crash the program.

```java
        while (running) {
            System.out.println("\n1. Patient Management\n2. Doctor Management\n3. Load from JSON\n0. Exit");
            int choice = readInt("Choose: ");
            try {
                switch (choice) {
                    case 1 -> patientMenu();
                    case 2 -> doctorMenu();
                    case 3 -> loadFromJsonMenu();
                    case 0 -> {
                        running = false;
                        System.out.println("Thank you. Application closed.");
                    }
                    default -> System.out.println("Please select 0, 1, 2 or 3.");
                }
            } catch (RuntimeException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
```

`loadFromJsonMenu` asks whether to load patients or doctors, asks for the file path, and passes it to the controller.

```java
    private void loadFromJsonMenu() {
        System.out.println("\n--- LOAD FROM JSON ---\n1. Load Patients\n2. Load Doctors\n0. Back");
        int choice = readInt("Choose: ");
        if (choice == 0) {
            return;
        }
        if (choice != 1 && choice != 2) {
            System.out.println("Invalid menu choice.");
            return;
        }
        String filePath = readText("JSON file path: ");
        Path path = Path.of(filePath);
        if (choice == 1) {
            controller.loadPatientsFromJson(path);
            System.out.println("Patients loaded successfully.");
        } else {
            controller.loadDoctorsFromJson(path);
            System.out.println("Doctors loaded successfully.");
        }
    }
```

`readInt` keeps asking until the user types a valid whole number.

```java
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
```

---

### `src/hospital/util/JsonDataLoader.java`

This utility reads, parses, and writes JSON files for patient and doctor records without using external libraries.

`resolveStoragePath` locates `data/patients.json` or `data/doctors.json` in the current folder or in the parent `data` folder when run from `src`.

```java
    public static Path resolveStoragePath(String fileName) {
        Path direct = Path.of("data", fileName);
        if (Files.exists(direct) || Files.isDirectory(Path.of("data"))) {
            return direct;
        }
        Path parent = Path.of("..", "data", fileName);
        if (Files.exists(parent) || Files.isDirectory(Path.of("..", "data"))) {
            return parent;
        }
        return direct;
    }
```

`writeObjectArray` ensures the parent directory exists and writes the formatted JSON array to disk.

```java
    public static void writeObjectArray(Path path, List<Map<String, Object>> items) throws IOException {
        Path parent = path.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.writeString(path, formatObjectArray(items));
    }
```

`loadPatients` reads the file, parses the JSON array, pulls out each field, builds a `Patient` object, and saves it to the repository. `loadDoctors` works the same way.

```java
    public static void loadPatients(PatientRepository repo, Path path) throws IOException {
        String content = Files.readString(path);
        for (Map<String, Object> obj : parseObjectArray(content)) {
            Patient patient = new Patient(
                    requireInt(obj, "id"),
                    requireString(obj, "name"),
                    requireInt(obj, "age"),
                    requireString(obj, "phone"),
                    requireString(obj, "ailment"),
                    requireString(obj, "bloodGroup"));
            repo.save(patient);
        }
    }
```

`parseObject` uses a regex matcher to read key and value pairs from each JSON object body into a `LinkedHashMap` so the loader can look up each field by name.

```java
    private static Map<String, Object> parseObject(String body) {
        Map<String, Object> map = new LinkedHashMap<>();
        Matcher matcher = FIELD_PATTERN.matcher(body);
        while (matcher.find()) {
            String key = unescape(matcher.group(1));
            Object value = matcher.group(2) != null
                    ? unescape(matcher.group(2))
                    : Integer.parseInt(matcher.group(3));
            map.put(key, value);
        }
        return map;
    }
```
