package Model;

import java.time.LocalDate;

public class Waiver {

    private String waiverId;
    private String content;
    private String version;
    private LocalDate signedDate;
    private String status;

    public Waiver(String waiverId, String content, String version, LocalDate signedDate, String status) {
        this.waiverId = waiverId;
        this.content = content;
        this.version = version;
        this.signedDate = signedDate;
        this.status = status;
    }

    public boolean isSigned() {
        return signedDate != null && status != null && status.equalsIgnoreCase("SIGNED");
    }

    public String getWaiverId() { return waiverId; }
    public String getContent() { return content; }
    public String getVersion() { return version; }
    public LocalDate getSignedDate() { return signedDate; }
    public String getStatus() { return status; }
}
