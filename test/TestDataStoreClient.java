import io.grpc.Server;
import io.grpc.ServerBuilder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import project.networkapi.FileInputSource;
import project.networkapi.FileOutputDestination;
import project.networkapi.NumberListInputSource;
import project.networkapi.ResultDelimiter;
import project.processapi.DataStorage;
import project.processapi.DataStorageServiceImpl;
import project.processapi.DataStoreClient;
import project.processapi.IntegerDataset;
import project.processapi.ReadResult;
import project.processapi.StorageStatus;
import project.processapi.WriteResult;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TestDataStoreClient {

    // A port where nothing is running
    private static final int UNUSED_PORT = 50099;

    @Test
    public void testTypedNumbersDoNotNeedServer() {
        DataStoreClient client = new DataStoreClient("localhost", UNUSED_PORT);

        ReadResult result = client.read(new NumberListInputSource(List.of(1, 10, 25)));

        assertEquals(StorageStatus.SUCCESS, result.getStatus());
        assertEquals(List.of(1, 10, 25), result.getData().getIntegers());
    }

    @Test
    public void testReadWithNoServerReturnsFailure(@TempDir Path tempDir) {
        DataStoreClient client = new DataStoreClient("localhost", UNUSED_PORT);

        ReadResult result = client.read(new FileInputSource(tempDir.resolve("input.txt")));

        // network error comes back as a FAILURE status
        assertEquals(StorageStatus.FAILURE, result.getStatus());
    }

    @Test
    public void testWriteWithNoServerReturnsFailure(@TempDir Path tempDir) {
        DataStoreClient client = new DataStoreClient("localhost", UNUSED_PORT);

        WriteResult result = client.write(
                new FileOutputDestination(tempDir.resolve("output.txt")),
                new IntegerDataset(List.of(2, 29, 97)),
                new ResultDelimiter());

        assertEquals(StorageStatus.FAILURE, result.getStatus());
    }

    @Test
    public void testReadAndWriteThroughRealServer(@TempDir Path tempDir) throws Exception {
        // Start a real data store server
        // Port 0 means any free port.
        Server server = ServerBuilder.forPort(0)
                .addService(new DataStorageServiceImpl(new DataStorage()))
                .build()
                .start();

        try {
            DataStoreClient client = new DataStoreClient("localhost", server.getPort());

            Path inputPath = tempDir.resolve("input.txt");
            Files.writeString(inputPath, "1\n10\n25");
            ReadResult readResult = client.read(new FileInputSource(inputPath));
            assertEquals(StorageStatus.SUCCESS, readResult.getStatus());
            assertEquals(List.of(1, 10, 25), readResult.getData().getIntegers());

            Path outputPath = tempDir.resolve("output.txt");
            WriteResult writeResult = client.write(
                    new FileOutputDestination(outputPath),
                    new IntegerDataset(List.of(2, 29, 97)),
                    new ResultDelimiter());
            assertEquals(StorageStatus.SUCCESS, writeResult.getStatus());
            assertEquals("2;29;97", Files.readString(outputPath));
        } finally {
            server.shutdown();
        }
    }
}