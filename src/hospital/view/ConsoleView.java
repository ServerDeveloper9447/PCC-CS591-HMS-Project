package hospital.view;

import hospital.controller.HospitalController;
import hospital.model.*;
import java.nio.file.Path;
import java.util.*;

public class ConsoleView {
    private final HospitalController controller;
    private final Scanner input;

    public ConsoleView(HospitalController c, Scanner s) {
        controller = c;
        input = s;
    }

    // Starting point for the program called from main()
    public void start() {
        boolean running = true;
        System.out.println("========================================");
        System.out.println("      HOSPITAL MANAGEMENT SYSTEM        ");
        System.out.println("========================================");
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
    }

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

    // Prints the menu for patients in the CLI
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

    // Prints the menu for the doctor in the CLI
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

    // Prompts the fields for adding a patient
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

    // Prompts the fields for updating a patient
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

    // Prompts the fields for adding a doctor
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

    // Prompts the fields for updating a doctor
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

    // Shows all patients from the Patient List
    private void showPatients(List<Patient> list) {
        if (list.isEmpty()) {
            System.out.println("No patient records.");
            return;
        }
        list.forEach(p -> System.out.println(p.summary()));
    }

    // Shows all doctors from the Doctor List
    private void showDoctors(List<Doctor> list) {
        if (list.isEmpty()) {
            System.out.println("No doctor records.");
            return;
        }
        list.forEach(d -> System.out.println(d.summary()));
    }

    // Reads an integer cleanly from the CLI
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

    // Reads a string cleanly from the CLI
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