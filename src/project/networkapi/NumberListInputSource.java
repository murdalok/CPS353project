package project.networkapi;

import java.nio.file.Path;
import java.util.List;

public class NumberListInputSource implements InputSource {
    private final List<Integer> numbers;

    public NumberListInputSource(List<Integer> numbers) {
        this.numbers = List.copyOf(numbers);
    }

    public List<Integer> getNumbers() {
        return numbers;
    }

    @Override
    public Path getPath() {
        // There's no file for typed-in numbers
        return null;
    }
}