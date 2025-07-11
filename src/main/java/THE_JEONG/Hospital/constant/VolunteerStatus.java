package THE_JEONG.Hospital.constant;

public enum VolunteerStatus {
    RECRUITING("모집중"),
    CLOSED("모집완료"),
    ONGOING("진행중"),
    COMPLETED("프로그램종료");

    private final String displayName;

    VolunteerStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
