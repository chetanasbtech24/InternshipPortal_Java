// ============================================================
//  INTERNSHIP & SKILL TRACKING PORTAL
//  A Java OOP Mini Project
//  Demonstrates: Abstraction, Encapsulation, Inheritance,
//                Polymorphism, ArrayList, Exception Handling
// ============================================================

import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Scanner;

// ============================================================
// OOP CONCEPT: ABSTRACTION
// An abstract class cannot be instantiated directly.
// It defines a common blueprint for all "Person" types.
// getDetails() is declared abstract — every subclass MUST
// provide its own implementation (Polymorphism via overriding).
// ============================================================
abstract class Person {

    // OOP CONCEPT: ENCAPSULATION
    // Fields are private — they cannot be accessed directly
    // from outside this class. We expose them via getters/setters.
    private String name;
    private String email;

    // Constructor
    public Person(String name, String email) {
        this.name  = name;
        this.email = email;
    }

    // --- Getters ---
    public String getName()  { return name; }
    public String getEmail() { return email; }

    // --- Setters ---
    public void setName(String name)   { this.name  = name; }
    public void setEmail(String email) { this.email = email; }

    // OOP CONCEPT: ABSTRACTION + POLYMORPHISM
    // Abstract method — forces every subclass to override this.
    public abstract void getDetails();
}


// ============================================================
// OOP CONCEPT: INHERITANCE
// Student extends Person — it "IS-A" Person.
// It inherits name & email, and adds student-specific fields.
// ============================================================
class Student extends Person {

    // Encapsulated fields specific to Student
    private String usn;
    private ArrayList<String> skills;      // Dynamic list of skills
    private Internship internship;         // Composition: Student HAS-AN Internship

    // Constructor
    public Student(String name, String email, String usn) {
        super(name, email);                // Call parent constructor
        this.usn        = usn;
        this.skills     = new ArrayList<>();
        this.internship = null;            // No internship assigned yet
    }

    // --- Getters ---
    public String          getUsn()        { return usn; }
    public ArrayList<String> getSkills()   { return skills; }
    public Internship      getInternship() { return internship; }

    // --- Setters ---
    public void setUsn(String usn)                   { this.usn = usn; }
    public void setInternship(Internship internship) { this.internship = internship; }

    // Add a single skill to the student's skill list
    public void addSkill(String skill) {
        skills.add(skill);
    }

    // OOP CONCEPT: POLYMORPHISM (Method Overriding)
    // This overrides the abstract getDetails() from Person.
    // At runtime, Java calls THIS version when the object is a Student.
    @Override
    public void getDetails() {
        System.out.println("\n" + repeatChar('=', 55));
        System.out.println("         STUDENT PROFILE");
        System.out.println(repeatChar('=', 55));
        System.out.printf("  %-15s : %s%n", "Name",  getName());
        System.out.printf("  %-15s : %s%n", "Email", getEmail());
        System.out.printf("  %-15s : %s%n", "USN",   usn);

        // Display Skills
        System.out.printf("  %-15s : ", "Skills");
        if (skills.isEmpty()) {
            System.out.println("No skills added yet.");
        } else {
            System.out.println(String.join(", ", skills));
        }

        // Display Internship
        System.out.printf("  %-15s : ", "Internship");
        if (internship == null) {
            System.out.println("Not assigned yet.");
        } else {
            System.out.println();
            internship.displayInternship();
        }
        System.out.println(repeatChar('=', 55));
    }

    // Utility: repeat a character n times
    private String repeatChar(char c, int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(c);
        return sb.toString();
    }
}


// ============================================================
// OOP CONCEPT: ENCAPSULATION (standalone class)
// Internship is a separate entity with its own private fields
// and public accessors. Student "has-an" Internship (Composition).
// ============================================================
class Internship {

    private String companyName;
    private int    durationMonths;   // Duration in months
    private String role;

    // Constructor
    public Internship(String companyName, int durationMonths, String role) {
        this.companyName    = companyName;
        this.durationMonths = durationMonths;
        this.role           = role;
    }

    // --- Getters ---
    public String getCompanyName()    { return companyName; }
    public int    getDurationMonths() { return durationMonths; }
    public String getRole()           { return role; }

    // --- Setters ---
    public void setCompanyName(String companyName)       { this.companyName    = companyName; }
    public void setDurationMonths(int durationMonths)    { this.durationMonths = durationMonths; }
    public void setRole(String role)                     { this.role           = role; }

    // Display internship details in a formatted way
    public void displayInternship() {
        System.out.printf("    %-13s : %s%n", "Company",  companyName);
        System.out.printf("    %-13s : %d month(s)%n", "Duration", durationMonths);
        System.out.printf("    %-13s : %s%n", "Role",    role);
    }
}


// ============================================================
// PORTAL MANAGER
// Handles all business logic: storing students, searching,
// assigning internships, and adding skills.
// This separates concerns — keeping main() clean.
// ============================================================
class PortalManager {

    // ArrayList to store multiple Student objects dynamically
    private ArrayList<Student> studentList = new ArrayList<>();

    // --------------------------------------------------------
    // Add a new student to the portal
    // --------------------------------------------------------
    public void addStudent(Scanner sc) {
        System.out.println("\n--- Add New Student ---");
        System.out.print("Enter Name  : ");
        String name = sc.nextLine().trim();

        System.out.print("Enter Email : ");
        String email = sc.nextLine().trim();

        System.out.print("Enter USN   : ");
        String usn = sc.nextLine().trim().toUpperCase();

        // Check for duplicate USN
        if (findStudentByUsn(usn) != null) {
            System.out.println("[!] A student with USN " + usn + " already exists.");
            return;
        }

        studentList.add(new Student(name, email, usn));
        System.out.println("[✔] Student \"" + name + "\" added successfully!");
    }

    // --------------------------------------------------------
    // Add one or more skills to an existing student
    // --------------------------------------------------------
    public void addSkillToStudent(Scanner sc) {
        System.out.println("\n--- Add Skill to Student ---");
        System.out.print("Enter USN : ");
        String usn = sc.nextLine().trim().toUpperCase();

        Student student = findStudentByUsn(usn);
        if (student == null) {
            System.out.println("[!] Student not found with USN: " + usn);
            return;
        }

        System.out.print("How many skills to add? : ");
        int count = readInt(sc);
        sc.nextLine(); // consume newline

        for (int i = 1; i <= count; i++) {
            System.out.print("  Skill " + i + " : ");
            String skill = sc.nextLine().trim();
            if (!skill.isEmpty()) {
                student.addSkill(skill);
            }
        }
        System.out.println("[✔] Skills added to " + student.getName() + " successfully!");
    }

    // --------------------------------------------------------
    // Assign an internship to an existing student
    // --------------------------------------------------------
    public void assignInternship(Scanner sc) {
        System.out.println("\n--- Assign Internship ---");
        System.out.print("Enter USN : ");
        String usn = sc.nextLine().trim().toUpperCase();

        Student student = findStudentByUsn(usn);
        if (student == null) {
            System.out.println("[!] Student not found with USN: " + usn);
            return;
        }

        System.out.print("Company Name     : ");
        String company = sc.nextLine().trim();

        System.out.print("Role             : ");
        String role = sc.nextLine().trim();

        System.out.print("Duration (months): ");
        int duration = readInt(sc);
        sc.nextLine(); // consume newline

        Internship internship = new Internship(company, duration, role);
        student.setInternship(internship);
        System.out.println("[✔] Internship at \"" + company + "\" assigned to " + student.getName() + "!");
    }

    // --------------------------------------------------------
    // Display full profile of a student
    // OOP: Calls overridden getDetails() — Polymorphism in action
    // --------------------------------------------------------
    public void displayStudentProfile(Scanner sc) {
        System.out.println("\n--- Display Student Profile ---");
        System.out.print("Enter USN : ");
        String usn = sc.nextLine().trim().toUpperCase();

        Student student = findStudentByUsn(usn);
        if (student == null) {
            System.out.println("[!] Student not found with USN: " + usn);
            return;
        }

        student.getDetails(); // Polymorphic call
    }

    // --------------------------------------------------------
    // Search student by USN and show a brief summary
    // --------------------------------------------------------
    public void searchStudentByUsn(Scanner sc) {
        System.out.println("\n--- Search Student by USN ---");
        System.out.print("Enter USN : ");
        String usn = sc.nextLine().trim().toUpperCase();

        Student student = findStudentByUsn(usn);
        if (student == null) {
            System.out.println("[!] No student found with USN: " + usn);
        } else {
            System.out.println("\n[✔] Student Found!");
            System.out.println("    Name  : " + student.getName());
            System.out.println("    Email : " + student.getEmail());
            System.out.println("    USN   : " + student.getUsn());
            System.out.println("    Skills: " +
                (student.getSkills().isEmpty() ? "None" : String.join(", ", student.getSkills())));
            System.out.println("    Intern: " +
                (student.getInternship() == null ? "Not assigned"
                    : student.getInternship().getCompanyName() + " (" + student.getInternship().getRole() + ")"));
        }
    }

    // --------------------------------------------------------
    // Display all students (summary list)
    // --------------------------------------------------------
    public void listAllStudents() {
        if (studentList.isEmpty()) {
            System.out.println("[!] No students registered yet.");
            return;
        }
        System.out.println("\n--- All Registered Students ---");
        System.out.printf("  %-5s  %-20s  %-30s  %-10s%n", "No.", "Name", "Email", "USN");
        System.out.println("  " + "-".repeat(70));
        int i = 1;
        for (Student s : studentList) {
            System.out.printf("  %-5d  %-20s  %-30s  %-10s%n",
                i++, s.getName(), s.getEmail(), s.getUsn());
        }
    }

    // --------------------------------------------------------
    // Private helper: Find a Student in the list by USN
    // Returns null if not found
    // --------------------------------------------------------
    private Student findStudentByUsn(String usn) {
        for (Student s : studentList) {
            if (s.getUsn().equalsIgnoreCase(usn)) {
                return s;
            }
        }
        return null;
    }

    // --------------------------------------------------------
    // Utility: Safely read an integer, handle bad input
    // OOP: exception handling wraps user input risk
    // --------------------------------------------------------
    private int readInt(Scanner sc) {
        while (true) {
            try {
                int val = sc.nextInt();
                if (val <= 0) throw new InputMismatchException();
                return val;
            } catch (InputMismatchException e) {
                System.out.print("[!] Invalid input. Enter a positive number: ");
                sc.nextLine(); // clear buffer
            }
        }
    }
}


// ============================================================
// MAIN CLASS — Entry Point
// Menu-driven interface using Scanner
// ============================================================
public class InternshipPortal {

    public static void main(String[] args) {

        Scanner       sc      = new Scanner(System.in);
        PortalManager portal  = new PortalManager();

        printBanner();

        boolean running = true;

        while (running) {
            printMenu();
            System.out.print("  Enter your choice: ");

            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("[!] Please enter a valid number (1–7).\n");
                continue;
            }

            switch (choice) {
                case 1 -> portal.addStudent(sc);
                case 2 -> portal.addSkillToStudent(sc);
                case 3 -> portal.assignInternship(sc);
                case 4 -> portal.displayStudentProfile(sc);
                case 5 -> portal.searchStudentByUsn(sc);
                case 6 -> portal.listAllStudents();
                case 7 -> {
                    System.out.println("\n  Thank you for using the Internship Portal. Goodbye!\n");
                    running = false;
                }
                default -> System.out.println("[!] Invalid choice. Please select 1–7.\n");
            }
        }

        sc.close();
    }

    // --------------------------------------------------------
    // Print the startup banner
    // --------------------------------------------------------
    private static void printBanner() {
        System.out.println();
        System.out.println("  ╔══════════════════════════════════════════════════════╗");
        System.out.println("  ║      INTERNSHIP & SKILL TRACKING PORTAL              ║");
        System.out.println("  ║      Java OOP Mini Project | v1.0                    ║");
        System.out.println("  ╚══════════════════════════════════════════════════════╝");
        System.out.println();
    }

    // --------------------------------------------------------
    // Print the main menu
    // --------------------------------------------------------
    private static void printMenu() {
        System.out.println("\n  ┌─────────────────────────────────┐");
        System.out.println("  │           MAIN MENU             │");
        System.out.println("  ├─────────────────────────────────┤");
        System.out.println("  │  1. Add Student                 │");
        System.out.println("  │  2. Add Skill                   │");
        System.out.println("  │  3. Assign Internship           │");
        System.out.println("  │  4. Display Full Profile        │");
        System.out.println("  │  5. Search Student by USN       │");
        System.out.println("  │  6. List All Students           │");
        System.out.println("  │  7. Exit                        │");
        System.out.println("  └─────────────────────────────────┘");
    }
}
