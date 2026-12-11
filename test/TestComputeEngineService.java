import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import project.conceptualapi.ComputationHandler;
import project.grpc.computeengine.ComputeEngineServiceGrpc;
import project.grpc.computeengine.JobReply;
import project.grpc.computeengine.JobRequest;
import project.networkapi.ComputeEngineServiceImpl;
import project.networkapi.JobHandler;
import project.networkapi.MultiThreadedJobHandler;
import project.processapi.DataStorage;
import project.processapi.DataStorageServiceImpl;
import project.processapi.DataStoreClient;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TestComputeEngineService {

    @Test
    public void testTypedNumbersJob(@TempDir Path tempDir) throws Exception {
        Server dataStoreServer = ServerBuilder.forPort(0)
                .addService(new DataStorageServiceImpl(new DataStorage()))
                .build()
                .start();
        Server computeServer = ServerBuilder.forPort(0)
                .addService(new ComputeEngineServiceImpl(new JobHandler(
                        new DataStoreClient("localhost", dataStoreServer.getPort()),
                        new ComputationHandler())))
                .build()
                .start();
        ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", computeServer.getPort())
                .usePlaintext()
                .build();

        try {
            Path outputPath = tempDir.resolve("output.txt");
            JobRequest request = JobRequest.newBuilder()
                    .addAllNumbers(List.of(1, 10, 25))
                    .setOutputFile(outputPath.toString())
                    .build();

            JobReply reply = ComputeEngineServiceGrpc.newBlockingStub(channel).submitJob(request);

            assertTrue(reply.getSuccess(), reply.getMessage());
            assertEquals("2;29;97", Files.readString(outputPath));
        } finally {
            channel.shutdown();
            computeServer.shutdown();
            dataStoreServer.shutdown();
        }
    }

    @Test
    public void testNoInputReturnsFailure(@TempDir Path tempDir) throws Exception {
        Server server = ServerBuilder.forPort(0)
                .addService(new ComputeEngineServiceImpl(
                        new JobHandler(new DataStorage(), new ComputationHandler())))
                .build()
                .start();
        ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", server.getPort())
                .usePlaintext()
                .build();

        try {
            JobRequest request = JobRequest.newBuilder()
                    .setOutputFile(tempDir.resolve("output.txt").toString())
                    .build();

            JobReply reply = ComputeEngineServiceGrpc.newBlockingStub(channel).submitJob(request);

            assertFalse(reply.getSuccess());
        } finally {
            channel.shutdown();
            server.shutdown();
        }
    }

    @Test
    public void testFullSystemWithBothServers(@TempDir Path tempDir) throws Exception {
        // Data store server
        Server dataStoreServer = ServerBuilder.forPort(0)
                .addService(new DataStorageServiceImpl(new DataStorage()))
                .build()
                .start();
        // Compute engine server that talks to the data store server
        Server computeServer = ServerBuilder.forPort(0)
                .addService(new ComputeEngineServiceImpl(new MultiThreadedJobHandler(
                        new DataStoreClient("localhost", dataStoreServer.getPort()),
                        new ComputationHandler())))
                .build()
                .start();
        ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", computeServer.getPort())
                .usePlaintext()
                .build();

        try {
            Path inputPath = tempDir.resolve("input.txt");
            Files.writeString(inputPath, "1\n15\n10\n5\n2\n3\n8");
            Path outputPath = tempDir.resolve("output.txt");
            JobRequest request = JobRequest.newBuilder()
                    .setInputFile(inputPath.toString())
                    .setOutputFile(outputPath.toString())
                    .setDelimiter(",")
                    .build();

            JobReply reply = ComputeEngineServiceGrpc.newBlockingStub(channel).submitJob(request);

            assertTrue(reply.getSuccess());
            assertEquals("2,47,29,11,3,5,19", Files.readString(outputPath));
        } finally {
            channel.shutdown();
            computeServer.shutdown();
            dataStoreServer.shutdown();
        }
    }
}