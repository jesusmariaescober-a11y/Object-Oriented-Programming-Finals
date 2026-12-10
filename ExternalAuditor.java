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
        auditedCourses.add(code + " [AUDIT]");
        calculateTuitionOrStipend();
        System.out.println("[AUDIT] Added " + code + " to audit list.");
    }

    @Override
    public void dropCourse(String code) {
        boolean removed = auditedCourses.removeIf(course -> course.startsWith(code));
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
        discountRate = rate; // balance -= balance * rate; 
        // remeber the rate wound not touch the balance so recoumputethe bill with discount 
        calculateTuitionOrStipend();
        System.out.println("[BILLING] Corporate partner discount applied.");
    }

    @Override
    public double getBalance() {
         return calculateTuitionOrStipend(); // no return kaya ng error
    }

    @Override
    public void issueTranscriptOrRecord() {
        System.out.println("=== CERTIFICATE OF ATTENDANCE (NO CREDIT): " + fullName + " ===");
        System.out.println("Audited Courses: " + auditedCourses);
    }

    @Override
    protected boolean isEligibleForClearance() {
         return calculateTuitionOrStipend() <= 0;  // stale value 
         // return getBalance() <= 0.0
    }

    @Override
    protected String clearanceMessage() {
        return "[CLEARANCE] Library/Campus Pass " + (cleared ? "ACTIVE" : "SUSPENDED");
    }
}

// other errors was typos calculateTutionOrStipend() was not returning the balance and was not updating the balance correctly after payments and discounts. The applyScholarshipOrGrant method was incorrectly setting the balance to the rate instead of applying a discount. The getBalance method now correctly returns the calculated balance.