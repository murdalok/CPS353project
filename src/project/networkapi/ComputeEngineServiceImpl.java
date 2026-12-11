package project.networkapi;

import io.grpc.stub.StreamObserver;
import project.grpc.computeengine.ComputeEngineServiceGrpc;
import project.grpc.computeengine.JobReply;
import project.grpc.computeengine.JobRequest;
import java.nio.file.Paths;

public class ComputeEngineServiceImpl extends ComputeEngineServiceGrpc.ComputeEngineServiceImplBase {
    private final ComputeEngineAPI computeEngine;

    public ComputeEngineServiceImpl(ComputeEngineAPI computeEngine) {
        this.computeEngine = computeEngine;
    }

    @Override
    public void submitJob(JobRequest request, StreamObserver<JobReply> responseObserver) {
        responseObserver.onNext(runJob(request));
        responseObserver.onCompleted();
    }

    private JobReply runJob(JobRequest request) {
        // The user gives an input file or typed in numbers
        InputSource input;
        if (!request.getInputFile().isEmpty()) {
            input = new FileInputSource(Paths.get(request.getInputFile()));
        } else if (request.getNumbersCount() > 0) {
            input = new NumberListInputSource(request.getNumbersList());
        } else {
            return buildReply(false, "No input given: provide an input file or some numbers");
        }

        if (request.getOutputFile().isEmpty()) {
            return buildReply(false, "No output file given");
        }
        OutputDestination output = new FileOutputDestination(Paths.get(request.getOutputFile()));

        // An empty delimiter becomes null, and the job handler uses the default for null
        Delimiter delimiter = request.getDelimiter().isEmpty()
                ? null
                : new ResultDelimiter(request.getDelimiter());

        JobResponse response = computeEngine.submitJobRequest(input, output, delimiter);
        return buildReply(response.getResponseCode().success(), response.getMessage());
    }

    private static JobReply buildReply(boolean success, String message) {
        return JobReply.newBuilder()
                .setSuccess(success)
                .setMessage(message)
                .build();
    }
}