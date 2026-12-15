import java.util.ArrayList;
import java.util.List;

public class ExternalAuditor extends UniversityPerson
        implements CourseEnrollable, FinancialAccount , AcademicRecord {

    private final String organization;
    private final double auditFee = 2000.0; 
    
    private final List<String> auditedCourses = new ArrayList<>();
    private double balance = 0.0;
    private double amountPaid = 0.0;
    private double discountRate = 0.0;

    public ExternalAuditor(String id, String fullName, String organization) {
        super(id, fullName);
        this.organization = organization;
    }

    public String getOrganization() {
        return organization; 
     }  

    @Override
    public String getListingDetail(){
        return "(" + organization + ")";
    }

    @Override
    public void registerToSystem() {
        System.out.println("[REG] External Auditor " + fullName + " from " + organization);
    }

    @Override
    public void enrollCourse(String code, int units) {
        if (code.isBlank()) {
            System.out.println("[ERROR] Course code cannot be empty.");
            return;
        }
        if (auditedCourses.contains(code + " [AUDIT]")) {
            System.out.println("[ERROR] Already auditing " + code + ".");
            return;
        }
        auditedCourses.add(code + " [AUDIT]");
        calculateTuitionOrStipend();
        System.out.println("[AUDIT] Added " + code + " to audit list.");
    }



    @Override
    public void dropCourse(String code) {
        boolean removed = auditedCourses.remove(code + " [AUDIT]");
        if (removed) {
            calculateTuitionOrStipend();
            System.out.println("[AUDIT] Removed " + code);
        } else {
            System.out.println("[WARN] Audited course not found.");
        }
    }

    @Override
    public double calculateTuitionOrStipend() {

        double gross = auditedCourses.size() * auditFee;  
        double discountedGross = gross * (1.0 - discountRate);
        double netBalance = discountedGross - amountPaid;

        if (netBalance < 0.0) {
            balance = 0.0;
        } else { 
            balance = netBalance; 
        }
        return balance; 
    }
    
    @Override
    public void processPayment(double amount) {
        if (amount <= 0) {
            System.out.println("[ERROR] Invalid payment amount.");
            return;
        }
    
        double currentDue = calculateTuitionOrStipend();
        if (currentDue <= 0) {
            System.out.println("[INFO] No outstanding balance. Payment not required.");
            return; 
        }

        double payedAmount; { 
            if (amount > currentDue) {
                payedAmount = currentDue; 
                System.out.println("[INFO] Excess payment of PHP " + (amount - currentDue) + " not applied."); 
            } else { 
                payedAmount = amount; 
            }
        }

        amountPaid += payedAmount;
        calculateTuitionOrStipend(); // calculate new balance after payment
        System.out.println("[BILLING] Audit fee paid: PHP " + payedAmount + ". Remaining: PHP " + balance);
    }

    @Override
    public void applyScholarshipOrGrant(double rate) {
        discountRate = rate; 
        calculateTuitionOrStipend();
        System.out.println("[BILLING] Corporate partner discount applied.");
    }

    @Override
    public double getBalance() {
         return calculateTuitionOrStipend(); 
    }

    @Override
    public void issueTranscriptOrRecord() {
        System.out.println("=== CERTIFICATE OF ATTENDANCE (NO CREDIT): " + fullName + " ===");
        System.out.println("Audited Courses: " + auditedCourses);
    }

    @Override
    protected boolean isEligibleForClearance() {
         return calculateTuitionOrStipend() <= 0; 
    }

    @Override
    protected String clearanceMessage() {
        return "[CLEARANCE] Library/Campus Pass " + (cleared ? "ACTIVE" : "SUSPENDED");
    }
}

