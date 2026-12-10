package threadharness;

import java.io.File;
import java.nio.file.Paths;

import project.networkapi.ComputeEngineAPI;
import project.networkapi.FileInputSource;
import project.networkapi.FileOutputDestination;
import project.networkapi.ResultDelimiter;


public class TestUser {

	// TODO 3: change the type of this variable to the name you're using for your
	// @NetworkAPI interface; also update the parameter passed to the constructor
	private final ComputeEngineAPI coordinator;

	public TestUser(ComputeEngineAPI coordinator) {
		this.coordinator = coordinator;
	}

	public void run(String outputPath) {
		char delimiter = ';';
		String inputPath = "test" + File.separatorChar + "testInputFile.test";

		// TODO 4: Call the appropriate method(s) on the coordinator to get it to
		// run the compute job specified by inputPath, outputPath, and delimiter
		coordinator.submitJobRequest(
				new FileInputSource(Paths.get(inputPath)),
				new FileOutputDestination(Paths.get(outputPath)),
				new ResultDelimiter(String.valueOf(delimiter)));
	}

}