# Hospital Management System

This repository contains the hospital management system project for the Course Extracurricular of PCC-CS591 at SVIST

### Project Directory Structure
```txt
.gitignore
Readme.md

src
│   compileAndRun.sh
│   
└───hospital
    │   Main.class
    │   Main.java
    │   
    ├───controller
    │       HospitalController.class
    │       HospitalController.java
    │       
    ├───exceptions
    │       DuplicateRecordException.class
    │       DuplicateRecordException.java
    │       RecordNotFoundException.class
    │       RecordNotFoundException.java
    │       
    ├───interfaces
    │       IRepository.class
    │       IRepository.java
    │       
    ├───model
    │       Doctor.class
    │       Doctor.java
    │       Patient.class
    │       Patient.java
    │       Person.class
    │       Person.java
    │       
    ├───repository
    │       DoctorRepository.class
    │       DoctorRepository.java
    │       InMemoryRepository.class
    │       InMemoryRepository.java
    │       JsonRepository.java
    │       PatientRepository.class
    │       PatientRepository.java
    │       
    ├───util
    │       JsonDataLoader.java
    │       
    └───view
            ConsoleView.class
            ConsoleView.java
```

### JSON Data Storage
- **Primary JSON persistence**: `PatientRepository` and `DoctorRepository` extend `JsonRepository`, automatically loading from and saving every add, update, and delete to `data/patients.json` and `data/doctors.json`.
- **Load from CLI**: Select `3. Load from JSON` from the main menu and enter the path to an external JSON file to import records into the repository.

### Compiling and Running
Run `src/compileAndRun.sh`