public class GraduateStudent extends Student {
    private String thesisTopic;
    private double researchGrant = 0.0;

    public GraduateStudent(String id, String fullName, String thesisTopic) {
        super(id, fullName);
        this.thesisTopic = thesisTopic;
    }

    public String getThesisTopic() {
         return thesisTopic; 
    }
    public void setThesisTopic(String thesisTopic) {
         this.thesisTopic = thesisTopic; 
    }

    @Override
    protected int maxUnits() {
         return 12; 
    }

    @Override
    public String getListingDetail(){
        return "(Thesis: " + thesisTopic + ")";
    }

    @Override
    public void registerToSystem() {
        System.out.println("[REG] Grad " + fullName + " (" + id + ") | Thesis: " + thesisTopic);
    }

    @Override
    public double calculateTuitionOrStipend() {
        double ratePerUnit = 2800.0;
        double labAndLibraryFee = 6000.0;
        double gross = (totalUnits * ratePerUnit) + labAndLibraryFee;
        balance = gross - researchGrant - amountPaid;
        if (balance < 0) {
        balance = 0;
    }
    return balance;
}

    @Override
    public void applyScholarshipOrGrant(double flatAmount) {
        researchGrant = flatAmount;
        System.out.println("[GRANT] Applied research grant of PHP " + flatAmount + " to " + fullName);
    }

    @Override
    public void issueTranscriptOrRecord() {
        System.out.println("=== GRADUATE RECORD ===");
        printCommonRecord();
        System.out.println("Thesis: " + thesisTopic);
    }
}