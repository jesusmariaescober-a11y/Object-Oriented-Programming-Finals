public class RegularUndergrad extends Student {
    private final String program;
    private double discountRate = 0.0;

    public RegularUndergrad(String id, String fullName, String program) {
        super(id, fullName);
        this.program = program;
    }

    public String getProgram() { return program; }

    @Override
    protected int maxUnits() { return 24; }

    @Override
    public String getListingDetail(){
        return "(" + program + ")";
    }
    
    @Override
    public void registerToSystem() {
        System.out.println("[REG] Undergrad " + fullName + " (" + id + ") - " + program);
    }

    @Override
    public double calculateTuitionOrStipend() {  
        double ratePerUnit = 1500.0;
        double miscFee = 4500.0;
        double gross = (totalUnits * ratePerUnit) + miscFee;
        balance = gross - (gross * discountRate) - amountPaid;
        if (balance < 0) {
            balance = 0;
        }
        return balance;
    }

    @Override
    public void applyScholarshipOrGrant(double rate) {
        discountRate = rate;
        System.out.println("[GRANT] Applied " + (rate * 100) + "% discount to " + fullName);
    }

    @Override
    public void issueTranscriptOrRecord() {
        System.out.println("=== OFFICIAL RECORD ===");
        printCommonRecord();
        System.out.println("Program: " + program);
    }
}
