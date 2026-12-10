import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mockito;
import project.processapi.DataStorage;
import project.networkapi.Delimiter;
import project.networkapi.InputSource;
import project.networkapi.OutputDestination;
import project.processapi.IntegerData;
import project.processapi.ReadResult;
import project.processapi.StorageStatus;
import project.processapi.WriteResult;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;


public class TestDataStorageAPI {

    @Test
    public void testRead(@TempDir Path tempDir) throws IOException {
        Path inputPath = tempDir.resolve("input.txt");
        Files.writeString(inputPath, "1\n10\n25");

        InputSource input = Mockito.mock(InputSource.class);
        Mockito.when(input.getPath()).thenReturn(inputPath);

        ReadResult result = new DataStorage().read(input);

        assertEquals(StorageStatus.SUCCESS, result.getStatus());
        assertEquals(List.of(1, 10, 25), result.getData().getIntegers());
    }

    @Test
    public void testWrite(@TempDir Path tempDir) throws IOException {
        OutputDestination output = Mockito.mock(OutputDestination.class);
        IntegerData data = Mockito.mock(IntegerData.class);
        Delimiter delimiter = Mockito.mock(Delimiter.class);
        Path outputPath = tempDir.resolve("output.txt");

        Mockito.when(output.getPath()).thenReturn(outputPath);
        Mockito.when(data.getIntegers()).thenReturn(List.of(2, 29, 97));
        Mockito.when(delimiter.getDelimiter()).thenReturn(";");

        WriteResult result = new DataStorage().write(output, data, delimiter);

        assertEquals(StorageStatus.SUCCESS, result.getStatus());
        assertEquals("2;29;97", Files.readString(outputPath));
    }

    @Test
    public void testReadMissingFileReturnsFailure(@TempDir Path tempDir) {
        InputSource input = Mockito.mock(InputSource.class);
        Mockito.when(input.getPath()).thenReturn(tempDir.resolve("nope.txt"));

        // No exception: DataStorage reports the problem as a status
        assertEquals(StorageStatus.FAILURE, new DataStorage().read(input).getStatus());
    }

    @Test
    public void testWriteNullDelimiterReturnsFailure(@TempDir Path tempDir) {
        OutputDestination output = Mockito.mock(OutputDestination.class);
        Mockito.when(output.getPath()).thenReturn(tempDir.resolve("out.txt"));
        IntegerData data = Mockito.mock(IntegerData.class);
        Mockito.when(data.getIntegers()).thenReturn(List.of(2));

        assertEquals(StorageStatus.FAILURE, new DataStorage().write(output, data, null).getStatus());
    }
}