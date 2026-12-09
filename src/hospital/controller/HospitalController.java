package hospital.controller;

import hospital.exceptions.RecordNotFoundException;
import hospital.model.*;
import hospital.repository.*;
import hospital.util.JsonDataLoader;
import java.io.IOException;
import java.nio.file.Path;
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
        // orElseThrow is a method of Optional class provided by java
        // which throws the specified exception without the use of explicit try catch by user
        return patients.findById(id)
                .orElseThrow(() -> new RecordNotFoundException("Patient ID " + id + " was not found."));
    }

    public void updatePatient(int id, Patient p) {
        patients.update(id, p);
    }

    public void deletePatient(int id) {
        patients.delete(id);
    }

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

    public void loadPatientsFromJson(Path path) {
        try {
            JsonDataLoader.loadPatients(patients, path);
        } catch (IOException ex) {
            throw new RuntimeException("Failed to read JSON file: " + ex.getMessage(), ex);
        }
    }

    public void loadDoctorsFromJson(Path path) {
        try {
            JsonDataLoader.loadDoctors(doctors, path);
        } catch (IOException ex) {
            throw new RuntimeException("Failed to read JSON file: " + ex.getMessage(), ex);
        }
    }
}