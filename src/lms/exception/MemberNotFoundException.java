package lms.exception;

// Unchecked: an unknown id is a data or programming mistake.
public class MemberNotFoundException extends RuntimeException {
    private final String memberId;

    public MemberNotFoundException(String memberId) {
        super("No member with id '" + memberId + "'");
        this.memberId = memberId;
    }

    public String getMemberId() {
        return memberId;
    }
}