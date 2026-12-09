package integration;

import project.networkapi.Delimiter;
import project.networkapi.InputSource;
import project.networkapi.OutputDestination;
import project.processapi.DataStorageAPI;
import project.processapi.IntegerData;
import project.processapi.ReadResult;
import project.processapi.WriteResult;

public class InMemoryDataStorage implements DataStorageAPI {

    @Override
    public ReadResult read(InputSource input) {
        InMemoryInputSource source = (InMemoryInputSource) input;
        return ReadResult.success(new InMemoryIntegerData(source.getInput()));
    }

    @Override
    public WriteResult write(OutputDestination output, IntegerData data, Delimiter delimiter) {
        InMemoryOutputDestination destination = (InMemoryOutputDestination) output;
        for (int number : data.getIntegers()) {
            destination.getOutput().add(Integer.toString(number));
        }
        return WriteResult.success();
    }
}