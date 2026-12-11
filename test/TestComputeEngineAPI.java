import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import project.conceptualapi.ComputationAPI;
import project.networkapi.JobHandler;
import project.networkapi.Delimiter;
import project.networkapi.InputSource;
import project.networkapi.JobResponse;
import project.networkapi.JobResponseCode;
import project.networkapi.MultiThreadedJobHandler;
import project.networkapi.OutputDestination;
import project.processapi.DataStorageAPI;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class TestComputeEngineAPI {

    @Test
    public void testSubmitJobRequest() {

        DataStorageAPI storage = Mockito.mock(DataStorageAPI.class);

        ComputationAPI computation = Mockito.mock(ComputationAPI.class);

        InputSource inputSource = Mockito.mock(InputSource.class);

        OutputDestination outputDestination = Mockito.mock(OutputDestination.class);

        Delimiter delimiter = Mockito.mock(Delimiter.class);

        JobHandler jobHandler = new JobHandler(storage, computation);

        JobResponse response = jobHandler.submitJobRequest(inputSource, outputDestination, delimiter);

        assertNotNull(response);
    }

    @Test
    public void testNullInputSourceReturnsInvalid() {
        DataStorageAPI storage = Mockito.mock(DataStorageAPI.class);
        ComputationAPI computation = Mockito.mock(ComputationAPI.class);
        OutputDestination outputDestination = Mockito.mock(OutputDestination.class);
        Delimiter delimiter = Mockito.mock(Delimiter.class);

        JobHandler jobHandler = new JobHandler(storage, computation);

        JobResponse response = jobHandler.submitJobRequest(null, outputDestination, delimiter);

        assertEquals(JobResponseCode.INVALID, response.getResponseCode());
    }

    @Test
    public void testMultiThreadedSubmitJobRequest() {
        DataStorageAPI storage = Mockito.mock(DataStorageAPI.class);
        ComputationAPI computation = Mockito.mock(ComputationAPI.class);
        InputSource inputSource = Mockito.mock(InputSource.class);
        OutputDestination outputDestination = Mockito.mock(OutputDestination.class);
        Delimiter delimiter = Mockito.mock(Delimiter.class);

        MultiThreadedJobHandler jobHandler = new MultiThreadedJobHandler(storage, computation);

        JobResponse response = jobHandler.submitJobRequest(inputSource, outputDestination, delimiter);

        assertNotNull(response);
    }
}