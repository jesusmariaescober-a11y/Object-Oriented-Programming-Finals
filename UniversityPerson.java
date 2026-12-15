
public abstract class UniversityPerson implements SystemRegistrable {
    protected final String id;
    protected final String fullName;
    protected boolean cleared = false;

    protected UniversityPerson(String id, String fullName) {
        this.id = id;
        this.fullName = fullName;
    }

    public String getId() {
         return id; 
    }
    public String getFullName() {
         return fullName; 
    }
    public boolean isCleared() {
         return cleared; 
    }

    public abstract String getListingDetail();

    protected abstract boolean isEligibleForClearance();

    protected String clearanceMessage() {
        return "[CLEARANCE] " + fullName + (cleared ? " is CLEARED." : " is on HOLD.");
    }

    public void approveClearance() {
        cleared = isEligibleForClearance();
        System.out.println(clearanceMessage());
    }
}