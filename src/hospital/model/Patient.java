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

    public void setAilment(String ailment) {
        // .isBlack() returns true if ailemnt is "" (empty string)
        if (ailment == null || ailment.isBlank())
            throw new IllegalArgumentException("Ailment cannot be blank.");
        this.ailment = ailment.trim();
    }

    public void setBloodGroup(String bloodGroup) {
        // rejects if bloodGroup not provided or if it doesn't match the followng regex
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