package hospital.repository;

import hospital.model.Patient;

public class PatientRepository extends InMemoryRepository<Patient, Integer> {
    public PatientRepository() {
        // Passes the reference to the function getId of Patient to the parent class
        super(Patient::getId);
    }
}