package project.processapi;

import io.grpc.stub.StreamObserver;
import project.grpc.datastorage.DataStorageServiceGrpc;
import project.grpc.datastorage.ReadReply;
import project.grpc.datastorage.ReadRequest;
import project.grpc.datastorage.WriteReply;
import project.grpc.datastorage.WriteRequest;
import project.networkapi.FileInputSource;
import project.networkapi.FileOutputDestination;
import project.networkapi.ResultDelimiter;
import java.nio.file.Paths;


public class DataStorageServiceImpl extends DataStorageServiceGrpc.DataStorageServiceImplBase {
    private final DataStorageAPI storage;

    public DataStorageServiceImpl(DataStorageAPI storage) {
        this.storage = storage;
    }

    @Override
    public void read(ReadRequest request, StreamObserver<ReadReply> responseObserver) {
        ReadResult result = storage.read(new FileInputSource(Paths.get(request.getFilePath())));

        ReadReply.Builder reply = ReadReply.newBuilder()
                .setSuccess(result.getStatus() == StorageStatus.SUCCESS)
                .setMessage(result.getMessage());
        if (result.getStatus() == StorageStatus.SUCCESS) {
            reply.addAllNumbers(result.getData().getIntegers());
        }

        responseObserver.onNext(reply.build());
        responseObserver.onCompleted();
    }

    @Override
    public void write(WriteRequest request, StreamObserver<WriteReply> responseObserver) {
        WriteResult result = storage.write(
                new FileOutputDestination(Paths.get(request.getFilePath())),
                new IntegerDataset(request.getNumbersList()),
                new ResultDelimiter(request.getDelimiter()));

        WriteReply reply = WriteReply.newBuilder()
                .setSuccess(result.getStatus() == StorageStatus.SUCCESS)
                .setMessage(result.getMessage())
                .build();

        responseObserver.onNext(reply);
        responseObserver.onCompleted();
    }
}