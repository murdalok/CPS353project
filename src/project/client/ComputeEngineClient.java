package project.client;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.StatusRuntimeException;
import project.grpc.computeengine.ComputeEngineServiceGrpc;
import project.grpc.computeengine.JobReply;
import project.grpc.computeengine.JobRequest;
import project.networkapi.ComputeEngineServer;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ComputeEngineClient {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        JobRequest request = askForJob(scanner);
        if (request != null) {
            sendJob(request);
        }
    }

    private static JobRequest askForJob(Scanner scanner) {
        JobRequest.Builder request = JobRequest.newBuilder();

        System.out.print("Read numbers from a file (f) or type them in (t)? ");
        String choice = scanner.nextLine().trim();

        if (choice.equalsIgnoreCase("f")) {
            System.out.print("Input file path: ");
            request.setInputFile(toAbsolutePath(scanner.nextLine()));
        } else if (choice.equalsIgnoreCase("t")) {
            System.out.print("Enter numbers separated by commas (example: 1,10,25): ");
            List<Integer> numbers = parseNumbers(scanner.nextLine());
            if (numbers == null) {
                System.out.println("Those weren't all whole numbers. Please try again.");
                return null;
            }
            request.addAllNumbers(numbers);
        } else {
            System.out.println("Please enter f or t.");
            return null;
        }

        System.out.print("Output file path: ");
        request.setOutputFile(toAbsolutePath(scanner.nextLine()));

        System.out.print("Delimiter (press Enter for the default ';'): ");
        request.setDelimiter(scanner.nextLine());

        return request.build();
    }

    private static void sendJob(JobRequest request) {
        ManagedChannel channel = ManagedChannelBuilder.forAddress("localhost", ComputeEngineServer.PORT)
                .usePlaintext()
                .build();
        try {
            System.out.println("Running job...");
            JobReply reply = ComputeEngineServiceGrpc.newBlockingStub(channel).submitJob(request);

            if (reply.getSuccess()) {
                System.out.println("Job succeeded! Results written to " + request.getOutputFile());
            } else {
                System.out.println("Job failed: " + reply.getMessage());
            }
        } catch (StatusRuntimeException e) {
            System.out.println("Could not reach the compute engine server. Is it running?");
        } finally {
            channel.shutdown();
        }
    }

    // Returns null if any value isn't a whole number
    private static List<Integer> parseNumbers(String line) {
        List<Integer> numbers = new ArrayList<>();
        try {
            for (String part : line.split(",")) {
                numbers.add(Integer.parseInt(part.trim()));
            }
        } catch (NumberFormatException e) {
            return null;
        }
        return numbers;
    }

    // Turns a relative path into a full path, so the servers find the same file the user meant.
    // Also removes quotes, which Windows adds when you use "Copy as path".
    private static String toAbsolutePath(String path) {
        return Paths.get(path.trim().replace("\"", "")).toAbsolutePath().toString();
    }
}