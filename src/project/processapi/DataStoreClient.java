package project.processapi;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.StatusRuntimeException;
import project.grpc.datastorage.DataStorageServiceGrpc;
import project.grpc.datastorage.ReadReply;
import project.grpc.datastorage.ReadRequest;
import project.grpc.datastorage.WriteReply;
import project.grpc.datastorage.WriteRequest;
import project.networkapi.Delimiter;
import project.networkapi.InputSource;
import project.networkapi.NumberListInputSource;
import project.networkapi.OutputDestination;


public class DataStoreClient implements DataStorageAPI {
    private final DataStorageServiceGrpc.DataStorageServiceBlockingStub stub;

    public DataStoreClient(String host, int port) {
        ManagedChannel channel = ManagedChannelBuilder.forAddress(host, port)
                .usePlaintext()
                .build();
        this.stub = DataStorageServiceGrpc.newBlockingStub(channel);
    }

    @Override
    public ReadResult read(InputSource input) {
        if (input == null) {
            return ReadResult.failure("input can not be null");
        }
        // Typed-in numbers have no file, so there's nothing to ask the data store for
        if (input instanceof NumberListInputSource) {
            NumberListInputSource numberInput = (NumberListInputSource) input;
            return ReadResult.success(new IntegerDataset(numberInput.getNumbers()));
        }
        if (input.getPath() == null) {
            return ReadResult.failure("input path can not be null");
        }

        try {
            ReadRequest request = ReadRequest.newBuilder()
                    .setFilePath(input.getPath().toString())
                    .build();
            ReadReply reply = stub.read(request);

            if (!reply.getSuccess()) {
                return ReadResult.failure(reply.getMessage());
            }
            return ReadResult.success(new IntegerDataset(reply.getNumbersList()));
        } catch (StatusRuntimeException e) {
            return ReadResult.failure("Could not reach the data store: " + e.getMessage());
        }
    }

    @Override
    public WriteResult write(OutputDestination output, IntegerData data, Delimiter delimiter) {
        if (output == null || output.getPath() == null) {
            return WriteResult.failure("output can not be null");
        }
        if (data == null || data.getIntegers() == null) {
            return WriteResult.failure("data can not be null");
        }
        if (delimiter == null || delimiter.getDelimiter() == null) {
            return WriteResult.failure("delimiter can not be null");
        }

        try {
            WriteRequest request = WriteRequest.newBuilder()
                    .setFilePath(output.getPath().toString())
                    .addAllNumbers(data.getIntegers())
                    .setDelimiter(delimiter.getDelimiter())
                    .build();
            WriteReply reply = stub.write(request);

            if (!reply.getSuccess()) {
                return WriteResult.failure(reply.getMessage());
            }
            return WriteResult.success();
        } catch (StatusRuntimeException e) {
            return WriteResult.failure("Could not reach the data store: " + e.getMessage());
        }
    }
}