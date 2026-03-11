package ehacks._6.server.dto.Test;

public class TestRequest {
    private String passcode;

    // No-arg constructor required for Jackson deserialization
    public TestRequest() {
    }

    public TestRequest(String passcode) {
        this.passcode = passcode;
    }

    public String getPasscode() {
        return passcode;
    }

    public void setPasscode(String passcode) {
        this.passcode = passcode;
    }
}
