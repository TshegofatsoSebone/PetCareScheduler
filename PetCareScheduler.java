import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class PetCareScheduler {

    private static List<Pet> pets = new ArrayList<>();

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        loadData();

        boolean running = true;

        while (running) {
            System.out.println("\n===== PET CARE SCHEDULER =====");
            System.out.println("1. Register Pet");
            System.out.println("2. Schedule Appointment");
            System.out.println("3. Display Records");
            System.out.println("4. Generate Reports");
            System.out.println("5. Store Data");
            System.out.println("6. Exit");
            System.out.print("Select option: ");

            try {
                int choice = Integer.parseInt(scanner.nextLine());

                switch (choice) {
                    case 1 -> registerPet(scanner);
                    case 2 -> addAppointment(scanner);
                    case 3 -> displayRecords(scanner);
                    case 4 -> generateReports();
                    case 5 -> storeData();
                    case 6 -> {
                        storeData();
                        running = false;
                        System.out.println("Goodbye!");
                    }
                    default -> System.out.println("Invalid option.");
                }

            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        scanner.close();
    }

    // ================= PET REGISTRATION =================
    private static void registerPet(Scanner scanner) {
        System.out.print("Pet ID: ");
        String petId = scanner.nextLine();

        for (Pet p : pets) {
            if (p.getPetId().equals(petId)) {
                System.out.println("Pet ID already exists.");
                return;
            }
        }

        System.out.print("Name: ");
        String name = scanner.nextLine();

        System.out.print("Species/Breed: ");
        String species = scanner.nextLine();

        System.out.print("Age: ");
        int age = Integer.parseInt(scanner.nextLine());

        System.out.print("Owner Name: ");
        String owner = scanner.nextLine();

        System.out.print("Contact Info: ");
        String contact = scanner.nextLine();

        Pet pet = new Pet(
                petId, name, species, age,
                owner, contact, LocalDate.now()
        );

        pets.add(pet);
        System.out.println("Pet registered successfully.");
    }

    // ================= APPOINTMENTS =================
    private static void addAppointment(Scanner scanner) {

        System.out.print("Enter Pet ID: ");
        String petId = scanner.nextLine();

        Pet pet = pets.stream()
                .filter(p -> p.getPetId().equals(petId))
                .findFirst()
                .orElse(null);

        if (pet == null) {
            System.out.println("Pet not found.");
            return;
        }

        System.out.print("Appointment Type (vet visit, vaccination, grooming): ");
        String type = scanner.nextLine().toLowerCase();

        if (!List.of("vet visit", "vaccination", "grooming").contains(type)) {
            System.out.println("Invalid appointment type.");
            return;
        }

        System.out.print("Date & Time (yyyy-MM-ddTHH:mm): ");
        LocalDateTime dateTime = LocalDateTime.parse(scanner.nextLine());

        if (dateTime.isBefore(LocalDateTime.now())) {
            System.out.println("Appointment must be in the future.");
            return;
        }

        System.out.print("Notes (optional): ");
        String notes = scanner.nextLine();

        Appointment appointment = new Appointment(type, dateTime, notes);
        pet.addAppointment(appointment);

        System.out.println("Appointment added successfully.");
    }

    // ================= DISPLAY =================
    private static void displayRecords(Scanner scanner) {

        System.out.println("\n1. All Registered Pets");
        System.out.println("2. Appointments for Specific Pet");
        System.out.println("3. Upcoming Appointments");
        System.out.println("4. Past Appointments");
        System.out.print("Choose option: ");

        int option = Integer.parseInt(scanner.nextLine());

        switch (option) {
            case 1 -> pets.forEach(System.out::println);

            case 2 -> {
                System.out.print("Pet ID: ");
                String id = scanner.nextLine();
                pets.stream()
                        .filter(p -> p.getPetId().equals(id))
                        .findFirst()
                        .ifPresentOrElse(
                                p -> p.getAppointments().forEach(System.out::println),
                                () -> System.out.println("Pet not found.")
                        );
            }

            case 3 -> pets.forEach(p ->
                    p.getAppointments().stream()
                            .filter(a -> a.getDateTime().isAfter(LocalDateTime.now()))
                            .forEach(a -> System.out.println(p.getName() + ": " + a))
            );

            case 4 -> pets.forEach(p ->
                    p.getAppointments().stream()
                            .filter(a -> a.getDateTime().isBefore(LocalDateTime.now()))
                            .forEach(a -> System.out.println(p.getName() + ": " + a))
            );

            default -> System.out.println("Invalid option.");
        }
    }

    // ================= REPORTS =================
    private static void generateReports() {

        System.out.println("\n--- Pets with appointments in next 7 days ---");
        LocalDateTime nextWeek = LocalDateTime.now().plusDays(7);

        pets.forEach(p ->
                p.getAppointments().stream()
                        .filter(a -> a.getDateTime().isAfter(LocalDateTime.now())
                                && a.getDateTime().isBefore(nextWeek))
                        .forEach(a -> System.out.println(p.getName() + ": " + a))
        );

        System.out.println("\n--- Pets overdue for vet visit (6 months) ---");
        pets.forEach(p -> {
            Optional<Appointment> lastVet = p.getAppointments().stream()
                    .filter(a -> a.getAppointmentType().equals("vet visit"))
                    .max(Comparator.comparing(Appointment::getDateTime));

            if (lastVet.isEmpty() ||
                    ChronoUnit.MONTHS.between(lastVet.get().getDateTime(), LocalDateTime.now()) >= 6) {
                System.out.println(p.getName());
            }
        });
    }

    // ================= FILE STORAGE =================
    private static void storeData() {
        try (ObjectOutputStream out =
                     new ObjectOutputStream(new FileOutputStream("pets.dat"))) {
            out.writeObject(pets);
            System.out.println("Data saved successfully.");
        } catch (IOException e) {
            System.out.println("Error saving data.");
        }
    }

    @SuppressWarnings("unchecked")
    private static void loadData() {
        try (ObjectInputStream in =
                     new ObjectInputStream(new FileInputStream("pets.dat"))) {
            pets = (List<Pet>) in.readObject();
            System.out.println("Data loaded.");
        } catch (Exception e) {
            System.out.println("No existing data found.");
        }
    }
}
