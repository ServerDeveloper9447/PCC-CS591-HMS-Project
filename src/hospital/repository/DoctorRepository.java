package hospital.repository;

import hospital.model.Doctor;

public class DoctorRepository extends InMemoryRepository<Doctor, Integer> {
    public DoctorRepository() {
        // Passes the reference to the function getId of Doctor to the parent class
        super(Doctor::getId);
    }
}