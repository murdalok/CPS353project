package project.networkapi;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import project.conceptualapi.ComputationHandler;
import project.processapi.DataStorageAPI;
import project.processapi.DataStoreClient;
import project.processapi.DataStoreServer;
import java.io.IOException;

public class ComputeEngineServer {
    public static final int PORT = 50051;

    public static void main(String[] args) throws IOException, InterruptedException {
        // Reads and writes go to the data store process over gRPC
        DataStorageAPI dataStore = new DataStoreClient("localhost", DataStoreServer.PORT);
        ComputeEngineAPI computeEngine = new MultiThreadedJobHandler(dataStore, new ComputationHandler());

        Server server = ServerBuilder.forPort(PORT)
                .addService(new ComputeEngineServiceImpl(computeEngine))
                .build()
                .start();

        System.out.println("Compute engine server started on port " + PORT);

        // Keep running until the program is stopped
        server.awaitTermination();
    }
}