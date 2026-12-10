package project.processapi;

import project.networkapi.Delimiter;
import project.networkapi.InputSource;
import project.networkapi.OutputDestination;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class DataStorage implements DataStorageAPI {

    @Override
    public ReadResult read(InputSource input) {
        try {
            if (input == null || input.getPath() == null) {
                return ReadResult.failure("input can not be null");
            }
            Path path = input.getPath();
            if (!Files.isRegularFile(path)) {
                return ReadResult.failure("Input is not an existing file: " + path);
            }
            if (!Files.isReadable(path)) {
                return ReadResult.failure("Input file is not readable: " + path);
            }

            List<Integer> integers = new ArrayList<>();
            for (String line : Files.readAllLines(path)) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty()) {
                    integers.add(Integer.parseInt(trimmed));
                }
            }
            return ReadResult.success(new IntegerDataset(integers));

        } catch (NumberFormatException e) {
            return ReadResult.failure("Input file contains a non-integer value: " + e.getMessage());
        } catch (IOException e) {
            return ReadResult.failure("Failed to read file: " + e.getMessage());
        } catch (RuntimeException e) {
            return ReadResult.failure("Unexpected error while reading: " + e.getMessage());
        }
    }

    @Override
    public WriteResult write(OutputDestination output, IntegerData data, Delimiter delimiter) {
        try {
            if (output == null || output.getPath() == null) {
                return WriteResult.failure("output can not be null");
            }
            if (data == null || data.getIntegers() == null) {
                return WriteResult.failure("data can not be null");
            }
            if (delimiter == null || delimiter.getDelimiter() == null) {
                return WriteResult.failure("delimiter can not be null");
            }

            List<String> results = new ArrayList<>();
            for (int number : data.getIntegers()) {
                results.add(Integer.toString(number));
            }
            Files.writeString(output.getPath(), String.join(delimiter.getDelimiter(), results));
            return WriteResult.success();

        } catch (IOException e) {
            return WriteResult.failure("Failed to write to file: " + e.getMessage());
        } catch (RuntimeException e) {
            return WriteResult.failure("Unexpected error while writing: " + e.getMessage());
        }
    }
}