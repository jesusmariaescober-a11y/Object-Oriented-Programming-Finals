import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class UniversityLegacySystem {

    private static final List<UniversityPerson> database = new ArrayList<>();
    private static final Scanner scanner = new Scanner(System.in);
    

    public static void main(String[] args) {
        legacyData();

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    listRecords();
                    break;
                case "2":   
                    registerNewPerson();
                    break;
                case "3":
                    enrollCourse();
                    break;
                case "4":
                    dropCourse();
                    break;
                case "5":
                    assessBilling();
                    break;
                case "6": 
                    processPayment();
                    break;
                case "7":
                    viewRecordAndClearance();
                    break;
                case "8": 
                    specialAdministrativeUpdate(); 
                    break; 
                case "0": {
                    running = false;
                    System.out.println("Shutting down University System...");
                    break;
                }
                default: System.out.println("Invalid option.");
                    break;
            }
        }
        scanner.close();
    }

    private static void legacyData() { //legacy database peoples
        database.add(new RegularUndergrad("2026-001", "Maria Santos", "BS Information Technology"));
        database.add(new GraduateStudent("2026-002", "Juan Dela Cruz", "AI in Distributed Systems"));
        database.add(new InternationalExchangeStudent("2026-003", "Kenji Takahashi", "Tokyo Tech", "ACTIVE"));
        database.add(new TeachingAssistant("2026-004", "Elena Reyes", "CS101 - Intro to Programming"));
        database.add(new ExternalAuditor("2026-005", "Carlos Mendoza", "Department of Science and Tech"));
    }

    private static void printMenu() { //menu display 
        System.out.println("\n=======================================================");
        System.out.println("      UNIVERSITY ENROLLMENT & BILLING SYSTEM (v1)      ");
        System.out.println("=======================================================");
        System.out.println("1. List All Registered Records");
        System.out.println("2. Register New Person");
        System.out.println("3. Enroll Course");
        System.out.println("4. Drop Course"); 
        System.out.println("5. Assess Tuition / Billing & Apply Grant");
        System.out.println("6. Process Payment");
        System.out.println("7. View Official Record & Check Clearance");
        System.out.println("8. Special Administrative Update");
        System.out.println("0. Exit System");
        System.out.print("Select option: ");
    }

    private static void listRecords() { //display list (case 1)
        for (int i = 0; i < database.size(); i++) {
            UniversityPerson p = database.get(i);
            System.out.println(i + ": [" + roleLabel(p) + "] " + p.getId() + " - " + p.getFullName() + " " + p.getListingDetail());            
        }
    }

    private static String roleLabel(UniversityPerson p) { //gives the role of the university member
        if (p instanceof RegularUndergrad) return "UNDERGRAD";
        if (p instanceof GraduateStudent) return "GRAD";
        if (p instanceof InternationalExchangeStudent) return "EXCHANGE";
        if (p instanceof TeachingAssistant) return "TA";
        if (p instanceof ExternalAuditor) return "AUDITOR";
        return "PERSON"; 
    }

    private static void registerNewPerson() { //register (case 2)
         System.out.print("Type (1=Undergrad, 2=Grad, 3=Exchange, 4=TA, 5=Auditor): ");
        String type = scanner.nextLine().trim();

        System.out.print("Enter ID: ");
        String id = scanner.nextLine();
        System.out.print("Enter Full Name: ");
        String name = scanner.nextLine();

        UniversityPerson person;
        switch (type) {
            case "1": {
                System.out.print("Enter Degree Program: ");
                String program = scanner.nextLine();
                person = new RegularUndergrad(id, name, program);
                break;
            }
            case "2": {
                System.out.print("Enter Thesis Topic: ");
                String topic = scanner.nextLine();
                person = new GraduateStudent(id, name, topic);
                break;
            }
            case "3": {
                System.out.print("Enter Home University: ");
                String homeUniversity = scanner.nextLine();
                String visa = askVisaStatus();
                person = new InternationalExchangeStudent(id, name, homeUniversity, visa);
                break;
            }
            case "4": {
                System.out.print("Enter Assigned Course to Assist: ");
                String assignedCourse = scanner.nextLine();
                person = new TeachingAssistant(id, name, assignedCourse);
                break;
            }
            case "5": {
                System.out.print("Enter External Organization: ");
                String organization = scanner.nextLine();
                person = new ExternalAuditor(id, name, organization);
                break;
            }
            default:
                System.out.println("Invalid Choice! Please pick from the options above.");
                return;
        }

        person.registerToSystem();
        database.add(person);
    }

        // asks y/n and turns the answer into the visa status text the program uses
    private static String askVisaStatus() {
        System.out.print("ENTER VISA STATUS, ACTIVE (Y) / EXPIRED (N): ");
        String answer = scanner.nextLine().trim();

        while (!answer.equalsIgnoreCase("y") && !answer.equalsIgnoreCase("n")) {
            System.out.print("Invalid Input, Please type Y or N: ");
            answer = scanner.nextLine().trim();
        }

        if (answer.equalsIgnoreCase("y")) {
            return "ACTIVE";
        } else {
            return "EXPIRED";
        }
    }

    private static void enrollCourse() { //enroll course (case 3)
        UniversityPerson p = selectPerson();
        if (p == null) return;

        if (!(p instanceof CourseEnrollable enrollable)) {
            System.out.println("[ERROR] This person cannot enroll in courses.");
            return;
        }

        System.out.print("Course Code (e.g., IT202): ");
        String code = scanner.nextLine().toUpperCase();
        if (p instanceof ExternalAuditor) {
            enrollable.enrollCourse(code, 0);
            return;
        }
        System.out.print("Units: ");
        Integer units = readInt("");
        if (units == null || units <= 0){
            System.out.println("[ERROR] Cannot Enter 0 or Negative units.");
            return;
        }
        enrollable.enrollCourse(code, units);
    }

    private static void dropCourse() { //drop course (case 4)
        UniversityPerson p = selectPerson();
        if (p == null) return;
        
        
        if (!(p instanceof CourseEnrollable enrollable)) {
            System.out.println("[ERROR] This person cannot drop course.");
            return;
        }
        System.out.print("Course Code to drop (e.g., IT202): ");
        String code = scanner.nextLine().toUpperCase();
        enrollable.dropCourse(code);
    }

    private static void assessBilling() { //assess billing (case 5) 
        UniversityPerson p = selectPerson();
        if (p == null) return;

        if (!(p instanceof FinancialAccount account)) {
            System.out.println("[ERROR] This person has no financial account.");
            return;
        }

        System.out.println("[ASSESSMENT] Initial Computed Amount: PHP " + account.calculateTuitionOrStipend());
        System.out.print("Apply Grant/Discount? (y/n): ");

        if (scanner.nextLine().equalsIgnoreCase("y")) {
            if (p instanceof GraduateStudent) {
                System.out.print("Enter flat research grant in PHP: ");
            } else {
                System.out.print("Enter discount rate (e.g., 0.20 for 20%): ");
            }
            Double value = readDouble();

            
            if (value == null) {
                System.out.println("[ERROR] Invalid grant/discount value.");
                return;
            }

            if (value < 0) {
                System.out.println("[ERROR] Grant/Discount value cannot be negative.");
                return;
            }

            if(!(p instanceof GraduateStudent) && value > 1.0) {
                System.out.println("[ERROR] Discount Rate cannot exceed 100%.");
                return; 
            } 

            
            account.applyScholarshipOrGrant(value);
            System.out.println("[ASSESSMENT] Updated Amount: PHP " + account.calculateTuitionOrStipend());
        }
    }

    private static void processPayment() { //process payment (case 6)
        UniversityPerson p = selectPerson();
        if (p == null) return;

        if (!(p instanceof FinancialAccount account)) {
            System.out.println("[ERROR] This person has no financial account.");
            return;
        }

        System.out.print("Enter Payment Amount (PHP): ");
        Double amount = readDouble();
        if (amount == null) return;

        account.processPayment(amount);
    }

    private static void viewRecordAndClearance() { //case 7
        UniversityPerson p = selectPerson();
        if (p == null) return;

        if (p instanceof AcademicRecord record) {
            record.issueTranscriptOrRecord();
        } else {
            System.out.println("[INFO] No academic record for " + p.getFullName() + ".");
        }
        p.approveClearance();
    }

    private static void specialAdministrativeUpdate() { //case 8
        UniversityPerson target = selectPerson();
        if (target == null) return;

        System.out.println("1. Update Thesis Topic (Grad Only)");
        System.out.println("2. Update Visa Status (Exchange Only)");
        System.out.println("3. Update Stipend Amount (TA Only)");
        System.out.print("Select update: ");

        switch (scanner.nextLine().trim()) {
            case "1" : {
                if (target instanceof GraduateStudent grad) {
                    System.out.print("New Thesis Topic: ");
                    grad.setThesisTopic(scanner.nextLine());
                    System.out.println("Updated successfully.");
                } else {
                    System.out.println("[ERROR] Not a graduate student.");
                }
                break;
            }
            case "2" : {
                if (target instanceof InternationalExchangeStudent ex) {
                   ex.setVisaStatus(askVisaStatus());
                    System.out.println("Updated successfully.");
                } else {
                    System.out.println("[ERROR] Not an exchange student.");
                }
                break;
            }
            case "3" : {
                if (target instanceof TeachingAssistant ta) {
                    System.out.print("New Monthly Stipend: ");
                    Double stipend = readDouble();
                    if (stipend != null) {
                        ta.setMonthlyStipend(stipend);
                        System.out.println("Updated successfully.");
                    }
                } else {
                    System.out.println("[ERROR] Not a teaching assistant.");
                }
                break;
            }
            default : System.out.println("[ERROR] Unknown update option.");
                break;
        }
    }

    private static UniversityPerson selectPerson() { 
        if (database.isEmpty()) {
            System.out.println("[ERROR] No records.");
            return null;
        }
        Integer idx = readInt("Enter Record Index (0 to " + (database.size() - 1) + "): ");
        if (idx == null) return null;

        if (idx < 0 || idx >= database.size()) {
            System.out.println("[ERROR] Invalid index.");
            return null;
        }
        return database.get(idx);
    }

    private static Integer readInt(String prompt) {
        System.out.print(prompt);
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("[ERROR] Please enter a whole number.");
            return null;
        }
    }
                                                                                                                
    private static Double readDouble() { 
        try {                           
            return Double.parseDouble(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("[ERROR] Please enter a valid number.");
            return null;
        }
    }
}