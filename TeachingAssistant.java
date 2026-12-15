import java.util.ArrayList;
import java.util.List;

public class TeachingAssistant extends UniversityPerson
        implements CourseEnrollable, FinancialAccount, AcademicRecord {

    private record Course(String code, int units) {
        @Override
        public String toString() {
             return code + " (" + units + "u)"; 
        }
    }        
    private final String assignedCourse;
    private final List<Course> enrolledCourses = new ArrayList<>();
    private int units = 0;
    private double tuitionBalance = 0.0;
    private double amountPaid = 0.0;
    private double monthlyStipend = 18000.0;

    public TeachingAssistant(String id, String fullName, String assignedCourse) {
        super(id, fullName);
        this.assignedCourse = assignedCourse;
    }

    public String getAssignedCourse() { 
        return assignedCourse; 
    }
    public double getMonthlyStipend() { 
        return monthlyStipend; 
    }
    public void setMonthlyStipend(double monthlyStipend) { 
        this.monthlyStipend = monthlyStipend; 
    }

    @Override
    public String getListingDetail(){
        return "(Assisting: " + assignedCourse + ")";
    }

    @Override
    public void registerToSystem() {
        System.out.println("[REG] TA " + fullName + " assigned to assist " + assignedCourse);
    }

    @Override
    public void enrollCourse(String code, int u) {
        if (units + u > 12) {   // your limit
            System.out.println("[ERROR] Max unit load (12) exceeded for " + fullName);
            return;
}
        enrolledCourses.add(new Course(code ,u));
        units += u;
        System.out.println("[ENROLL] TA " + fullName + " enrolled in " + code);
    }

    @Override
    public void dropCourse(String code) {
        for (Course c : enrolledCourses) {
            if (c.code().equalsIgnoreCase(code)) {
                enrolledCourses.remove(c);
                units -= c.units();   // subtract the course's real units
                System.out.println("[DROP] TA dropped " + code);
                return;
            }
        }
        System.out.println("[WARN] Course not found.");
    }

    @Override
    public double calculateTuitionOrStipend() {
        double grossTuition = (units * 2800.0) + 6000.0;
        tuitionBalance = grossTuition - monthlyStipend - amountPaid;
    
        if (tuitionBalance < 0) {
        tuitionBalance = 0;
    }
        return tuitionBalance;
    }

    @Override
    public void processPayment(double amount) {
        if (amount <= 0) {
            System.out.println("[ERROR] Invalid payment amount.");
            return;
        }
        double due = calculateTuitionOrStipend();
        if (due <= 0) {
            System.out.println("[INFO] No outstanding balance. Payment not required.");
            return;
        }
        double paid = amount;
        if (paid > due){
            paid = due;
        }
        if (amount > due) {
            System.out.println("[INFO] Excess payment of PHP " + (amount - due) + " not applied.");
        }
        amountPaid += paid;
        calculateTuitionOrStipend();
        System.out.println("[BILLING] Paid PHP " + amount + ". Remaining: PHP " + tuitionBalance);
    }

    @Override
    public void applyScholarshipOrGrant(double rate) {
        monthlyStipend += monthlyStipend * rate;
        //calculateTuitionOrStipend(); 
        System.out.println("[PAYROLL] Increased TA stipend to PHP " + monthlyStipend);
    }

    @Override
    public double getBalance() { 
        return calculateTuitionOrStipend();
    }

    @Override
    public void issueTranscriptOrRecord() {
        //double currentBalance = calculateTuitionOrStipend(); 
        System.out.println("=== TA RECORD: " + fullName + " (Assisting: " + assignedCourse + ") ===");
        System.out.println("Enrolled: " + enrolledCourses + " | Net Ledger: PHP " + calculateTuitionOrStipend());
    }

    @Override
    protected boolean isEligibleForClearance() { 
        return calculateTuitionOrStipend() <= 0;
    }

    @Override
    protected String clearanceMessage() {
        return cleared
                ? "[CLEARANCE] TA " + fullName + " cleared."
                : "[CLEARANCE] HOLD: TA owes PHP " + tuitionBalance;
    }
}