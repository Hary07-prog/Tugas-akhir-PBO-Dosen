package academic.model;

public class AcademicPeriod {
    private final int periodId;
    private final String periodName;
    private final boolean active;

    public AcademicPeriod(int periodId, String periodName, boolean active) {
        this.periodId = periodId;
        this.periodName = periodName;
        this.active = active;
    }

    public int getPeriodId() { return periodId; }
    public String getPeriodName() { return periodName; }
    public boolean isActive() { return active; }

    @Override
    public String toString() {
        return active ? periodName + " (aktif)" : periodName;
    }
}
