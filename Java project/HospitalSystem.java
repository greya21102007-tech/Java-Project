class Doctor {
    private String doctorId;
    private String name;
    private String specialization;
    private String[] availableSlots;

    public Doctor(String doctorId, String name, String specialization, String[] availableSlots) {
        this.doctorId = doctorId;
        this.name = name;
        this.specialization = specialization;
        this.availableSlots = availableSlots;
    }

    public boolean hasSlot(String slot) {
        for (String s : availableSlots) {
            if (s.equals(slot)) return true;
        }
        return false;
    }

    public String getDoctorId() { return doctorId; }
    public String getName() { return name; }
    public String[] getAvailableSlots() { return availableSlots; }
}
class Patient {
    private String patientId;
    private String name;
    private int age;
    private String ailment;

    public Patient(String patientId, String name, int age, String ailment) {
        this.patientId = patientId;
        this.name = name;
        this.age = age;
        this.ailment = ailment;
    }

    public String getPatientId() { return patientId; }
    public String getName() { return name; }
}

class Appointment {
    private String appointmentId;
    private Doctor doctor;
    private Patient patient;
    private String timeSlot;
    private boolean isCancelled;

    public Appointment(String appointmentId, Doctor doctor, Patient patient, String timeSlot) {
        this.appointmentId = appointmentId;
        this.doctor = doctor;
        this.patient = patient;
        this.timeSlot = timeSlot;
        this.isCancelled = false;
    }

    public void cancel() {
        isCancelled = true;
    }

    public boolean isCancelled() {
        return isCancelled;
    }

    public String getAppointmentId() { return appointmentId; }
    public Doctor getDoctor() { return doctor; }
    public Patient getPatient() { return patient; }
    public String getTimeSlot() { return timeSlot; }
}


class AppointmentManager {
    private Doctor[] doctors;
    private Patient[] patients;
    private Appointment[] appointments;
    private int apptCount = 0;

    public AppointmentManager(Doctor[] doctors, Patient[] patients, int size) {
        this.doctors = doctors;
        this.patients = patients;
        this.appointments = new Appointment[size];
    }

    public Doctor findDoctor(String id) {
        for (Doctor d : doctors) {
            if (d.getDoctorId().equals(id)) return d;
        }
        return null;
    }

    public Patient findPatient(String id) {
        for (Patient p : patients) {
            if (p.getPatientId().equals(id)) return p;
        }
        return null;
    }

    public boolean isSlotAvailable(Doctor doc, String slot) {
        for (int i = 0; i < apptCount; i++) {
            Appointment a = appointments[i];

            if (!a.isCancelled() &&
                a.getDoctor().getDoctorId().equals(doc.getDoctorId()) &&
                a.getTimeSlot().equals(slot)) {
                return false;
            }
        }
        return true;
    }

    public String bookAppointment(String apptId, String docId, String patId, String slot) {

        Doctor doc = findDoctor(docId);
        if (doc == null) return "ERROR: Doctor not found";

        if (!doc.hasSlot(slot)) return "ERROR: Slot not in schedule";

        if (!isSlotAvailable(doc, slot)) return "ERROR: Slot already booked";

        Patient pat = findPatient(patId);
        if (pat == null) return "ERROR: Patient not found";

        appointments[apptCount++] = new Appointment(apptId, doc, pat, slot);

        return "SUCCESS: Appointment booked";
    }

    public String cancelAppointment(String apptId) {
        for (int i = 0; i < apptCount; i++) {
            if (appointments[i].getAppointmentId().equals(apptId)) {

                if (appointments[i].isCancelled())
                    return "INFO: Already cancelled";

                appointments[i].cancel();
                return "SUCCESS: Cancelled";
            }
        }
        return "ERROR: Appointment not found";
    }

    public void printAllAppointments() {
        System.out.println("\n--- All Appointments ---");

        for (int i = 0; i < apptCount; i++) {
            Appointment a = appointments[i];

            String status = a.isCancelled() ? "CANCELLED" : "CONFIRMED";

            System.out.println("[" + status + "] "
                    + a.getAppointmentId() + " | "
                    + a.getDoctor().getName() + " | "
                    + a.getPatient().getName() + " | "
                    + a.getTimeSlot());
        }
    }
}



public class HospitalSystem {
    public static void main(String[] args) {

        String[] slots1 = {"09:00 AM", "10:00 AM", "11:00 AM"};
        String[] slots2 = {"09:30 AM", "10:30 AM"};

        Doctor d1 = new Doctor("D1", "Dr. Sarah Khan", "Cardio", slots1);
        Doctor d2 = new Doctor("D2", "Dr. Raj Patel", "Neuro", slots2);

        Patient p1 = new Patient("P1", "Alice Johnson", 25, "Fever");
        Patient p2 = new Patient("P2", "Bob Martinez", 30, "Headache");

        Doctor[] doctors = {d1, d2};
        Patient[] patients = {p1, p2};

        AppointmentManager manager = new AppointmentManager(doctors, patients, 10);

        System.out.println("\n--- Booking ---");

        System.out.println(manager.bookAppointment("APT-001", "D1", "P1", "09:00 AM"));
        System.out.println(manager.bookAppointment("APT-002", "D2", "P2", "09:30 AM"));
        System.out.println(manager.bookAppointment("APT-003", "D1", "P2", "09:00 AM")); // error

        manager.printAllAppointments();

        System.out.println("\n--- Cancel ---");
        System.out.println(manager.cancelAppointment("APT-001"));

        manager.printAllAppointments();
    }
}