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

    public void setSpecialization(String value) {
        // Rejects if value isn't provided or value is ""
        if (value == null || value.isBlank())
            throw new IllegalArgumentException("Specialization cannot be blank.");
        specialization = value.trim();
    }

    public void setRoomNumber(String value) {
        // Rejects if value isn't provided or value is ""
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