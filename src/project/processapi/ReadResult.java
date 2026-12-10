package project.processapi;

public class ReadResult {
    private final StorageStatus status;
    private final IntegerData data;
    private final String message;

    private ReadResult(StorageStatus status, IntegerData data, String message) {
        this.status = status;
        this.data = data;
        this.message = message;
    }

    public static ReadResult success(IntegerData data) {
        return new ReadResult(StorageStatus.SUCCESS, data, "Read successful");
    }

    public static ReadResult failure(String message) {
        return new ReadResult(StorageStatus.FAILURE, null, message);
    }

    public StorageStatus getStatus() {
        return status;
    }
    public IntegerData getData() {
        return data;
    }
    public String getMessage() {
        return message;
    }
}
