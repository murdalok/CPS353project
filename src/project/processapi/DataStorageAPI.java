package project.processapi;

import project.annotations.ProcessAPI;
import project.networkapi.Delimiter;
import project.networkapi.InputSource;
import project.networkapi.OutputDestination;

@ProcessAPI
public interface DataStorageAPI {

    ReadResult read(InputSource input);

    WriteResult write(OutputDestination output, IntegerData data, Delimiter delimiter);
}
