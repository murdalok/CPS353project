package project.processapi;

public class WriteResult {
    private final StorageStatus status;
    private final String message;

    private WriteResult(StorageStatus status, String message) {
        this.status = status;
        this.message = message;
    }

    public static WriteResult success() {
        return new WriteResult(StorageStatus.SUCCESS, "Write successful");
    }

    public static WriteResult failure(String message) {
        return new WriteResult(StorageStatus.FAILURE, message);
    }

    public StorageStatus getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }
}
