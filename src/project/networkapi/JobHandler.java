package project.networkapi;

import project.conceptualapi.ComputationAPI;
import project.processapi.DataStorageAPI;
import project.processapi.IntegerData;

public class JobHandler extends AbstractJobHandler implements ComputeEngineAPI {

    public JobHandler(DataStorageAPI storage, ComputationAPI computation) {
        super(storage, computation);
    }

    @Override
    protected IntegerData computeAll(IntegerData input) {
        return getComputation().compute(input);
    }
}