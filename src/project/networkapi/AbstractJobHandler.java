package project.networkapi;

import project.conceptualapi.ComputationAPI;
import project.processapi.DataStorageAPI;
import project.processapi.IntegerData;
import project.processapi.ReadResult;
import project.processapi.StorageStatus;
import project.processapi.WriteResult;
import java.util.Objects;

public abstract class AbstractJobHandler {
    private final DataStorageAPI storage;
    private final ComputationAPI computation;

    protected AbstractJobHandler(DataStorageAPI storage, ComputationAPI computation) {
        this.storage = Objects.requireNonNull(storage, "Storage API object cannot be null.");
        this.computation = Objects.requireNonNull(computation, "Computation API object cannot be null.");
    }

    protected ComputationAPI getComputation() {
        return computation;
    }


    protected abstract IntegerData computeAll(IntegerData input);

    public JobResponse submitJobRequest(InputSource inputSource, OutputDestination outputDestination, Delimiter delimiter) {
        if (inputSource == null) {
            return new ComputeJobResponse(JobResponseCode.INVALID, "inputSource can not be null");
        }
        if (outputDestination == null) {
            return new ComputeJobResponse(JobResponseCode.INVALID, "outputDestination can not be null");
        }
        // Null delimiter is treated as default
        Delimiter effectiveDelimiter = (delimiter == null) ? new ResultDelimiter() : delimiter;

        try {
            ReadResult readResult = this.storage.read(inputSource);
            if (readResult == null || readResult.getStatus() != StorageStatus.SUCCESS) {
                String reason = (readResult == null) ? "no result returned" : readResult.getMessage();
                return new ComputeJobResponse(JobResponseCode.FAILURE, "Read failed: " + reason);
            }

            IntegerData result = computeAll(readResult.getData());

            WriteResult writeResult = this.storage.write(outputDestination, result, effectiveDelimiter);
            if (writeResult == null || writeResult.getStatus() != StorageStatus.SUCCESS) {
                String reason = (writeResult == null) ? "no result returned" : writeResult.getMessage();
                return new ComputeJobResponse(JobResponseCode.FAILURE, "Write failed: " + reason);
            }

            return new ComputeJobResponse(JobResponseCode.SUCCESS, "Job completed successfully");
        } catch (IllegalArgumentException e) {
            return new ComputeJobResponse(JobResponseCode.FAILURE, "Invalid input: " + e.getMessage());
        } catch (RuntimeException e) {
            return new ComputeJobResponse(JobResponseCode.FAILURE, "An unexpected error occurred while processing the job");
        }
    }
}