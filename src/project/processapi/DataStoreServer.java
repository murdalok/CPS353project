package project.processapi;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import java.io.IOException;


public class DataStoreServer {
    public static final int PORT = 50052;

    public static void main(String[] args) throws IOException, InterruptedException {
        Server server = ServerBuilder.forPort(PORT)
                .addService(new DataStorageServiceImpl(new DataStorage()))
                .build()
                .start();

        System.out.println("Data store server started on port " + PORT);

        // Keep running until the program is stopped
        server.awaitTermination();
    }
}