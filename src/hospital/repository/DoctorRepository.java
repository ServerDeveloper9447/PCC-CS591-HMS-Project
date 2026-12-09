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
