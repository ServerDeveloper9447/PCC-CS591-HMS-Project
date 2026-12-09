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
