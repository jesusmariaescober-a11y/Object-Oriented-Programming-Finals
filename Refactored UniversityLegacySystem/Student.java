import java.util.ArrayList;
import java.util.List;

public abstract class Student extends UniversityPerson
        implements CourseEnrollable, FinancialAccount, AcademicRecord {

    protected record Course(String code, int units) {
        @Override
        public String toString() {
            return code + " (" + units + "u)";
        }
    } 

    protected final List<Course> courses = new ArrayList<>();
    protected int totalUnits = 0;
    protected double balance = 0.0; 
    protected double amountPaid = 0.0;
    protected Student(String id, String fullName) {
        super(id, fullName);
    }

    protected abstract int maxUnits();

    @Override
    public void enrollCourse(String code, int units) {
        if (totalUnits + units > maxUnits()) {
            System.out.println("[ERROR] Max unit load (" + maxUnits() + ") exceeded for " + fullName);
            return;
        }
        courses.add(new Course(code, units));
        totalUnits += units;
        calculateTuitionOrStipend();
        System.out.println("[ENROLL] Added " + code + " to " + fullName);
    }

    @Override
    public void dropCourse(String code) {
        for (Course c : courses) {
            if (c.code().equals(code)) {
                courses.remove(c);
                totalUnits -= c.units();
                calculateTuitionOrStipend();
                System.out.println("[DROP] Dropped " + code + " for " + fullName);
                return;
            }
        }
        System.out.println("[WARN] Course not found.");
    }

    @Override
    public void processPayment(double amount) {

        if (amount <= 0) {
            System.out.println("[ERROR] Invalid payment amount.");
            return; // no return 1 error 
        }
        double due = calculateTuitionOrStipend();
        if(balance <= 0){
            System.out.println("[ERROR] No outstanding balance. Payment not required.");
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
        calculateTuitionOrStipend(); // added to recalculate balance after payment
        System.out.println("[BILLING] Paid PHP " + amount + ". Remaining: PHP " + balance);
        
    }


    @Override
    public double getBalance() {
        return calculateTuitionOrStipend();
    }

    @Override
    protected boolean isEligibleForClearance() {
         return calculateTuitionOrStipend() <= 0; 
    }

    @Override
    protected String clearanceMessage() {
        return isEligibleForClearance()
                ? "[CLEARANCE] " + fullName + " is CLEARED."
                : "[CLEARANCE] HOLD: " + fullName + " still owes PHP " + balance;
    }

    protected void printCommonRecord() {
        System.out.println("Name: " + fullName + " [" + id + "]");
        System.out.println("Courses: " + courses + " | Units: " + totalUnits);
        System.out.println("Balance: PHP " +getBalance());
    }
}