public class InternationalExchangeStudent extends Student {
    private final String homeUniversity;
    private String visaStatus;
    private double surchargeDiscountRate = 0.0;

    public InternationalExchangeStudent(String id, String fullName,
                                        String homeUniversity, String visaStatus) {
        super(id, fullName);
        this.homeUniversity = homeUniversity;
        this.visaStatus = visaStatus;
    }

    public String getHomeUniversity() {
         return homeUniversity; 
    }
    public String getVisaStatus() {
         return visaStatus; 
         
    }
    public void setVisaStatus(String visaStatus) {
         this.visaStatus = visaStatus; 
    }

    private boolean isVisaActive() {
         return "ACTIVE".equalsIgnoreCase(visaStatus);
    }

    @Override
    protected int maxUnits() {
        return 18;   
    }

    @Override
    public String getListingDetail(){
        return "(" + homeUniversity + ")";
    }

    @Override
    public void registerToSystem() {
        System.out.println("[REG] Exchange " + fullName + " from " + homeUniversity
                + " (Visa: " + visaStatus + ")");
    }

    @Override
    public void enrollCourse(String code, int units) {
        if (!isVisaActive()) {
            System.out.println("[ERROR] Cannot enroll. Visa is not ACTIVE.");
            return;
        }
          if (totalUnits + units > maxUnits()) {
        System.out.println("[ERROR] Exchange students can take at most " + maxUnits()
                + " units. ");
        return;
    }
        super.enrollCourse(code, units);
    }

    @Override
    public double calculateTuitionOrStipend() {

        double adminFee = 5000.0;
        double foreignStudentSurcharge = 7500.0;
        double ratePerUnit = 1500.0;
        balance = adminFee + foreignStudentSurcharge * (1.0 - surchargeDiscountRate) + totalUnits * ratePerUnit - amountPaid;
        if (balance < 0) {
            balance = 0;
        }
        return balance;
    }

    @Override
    public void applyScholarshipOrGrant(double rate) {
        surchargeDiscountRate = rate;
        System.out.println("[GRANT] Applied partner MOU discount to surcharge.");
    }

    @Override
    protected boolean isEligibleForClearance() {
        return super.isEligibleForClearance() && isVisaActive();
    }

    @Override
    public void issueTranscriptOrRecord() {
        System.out.println("=== EXCHANGE RECORD ===");
        printCommonRecord();
        System.out.println("Home University: " + homeUniversity + " | Visa: " + visaStatus);
    }
}