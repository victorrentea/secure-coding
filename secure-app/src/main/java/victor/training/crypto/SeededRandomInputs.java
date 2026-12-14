package victor.training.crypto;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

public class SeededRandomInputs {

  // String Calculator kata: "1,2\n3" => 6; "//;\n1;2" => 3; numbers > 1000 are ignored
  static int add(String numbers) {
    if (numbers.isEmpty()) {
      return 0;
    }
    String delimiters = "[,\n]";
    if (numbers.startsWith("//")) {
      delimiters = Pattern.quote(numbers.substring(2, 3));
      numbers = numbers.substring(4);
    }
    return Arrays.stream(numbers.split(delimiters))
        .mapToInt(Integer::parseInt)
        .filter(n -> n <= 1000)
        .sum();
  }

  @Test
  public void sameSeed_sameInputs_sameOutputs() {
    long seed = 42; // System.nanoTime() would give new inputs at every run; print it to replay a failure
    System.out.println("Run #1 with seed " + seed);
    List<String> run1 = calculateRandomInputs(new Random(seed));
    System.out.println("Run #2 with seed " + seed);
    List<String> run2 = calculateRandomInputs(new Random(seed));
    assertThat(run1).isEqualTo(run2); // and the same lines print at every rerun of this test, on any machine
  }

  private static List<String> calculateRandomInputs(Random random) {
    List<String> results = new ArrayList<>();
    for (int i = 0; i < 5; i++) {
      String input = randomInput(random);
      String line = input.replace("\n", "\\n") + " => " + add(input);
      System.out.println("  " + line);
      results.add(line);
    }
    return results;
  }

  private static String randomInput(Random random) {
    String delimiter = List.of(",", "\n", ";", "*").get(random.nextInt(4));
    String header = delimiter.equals(",") || delimiter.equals("\n") ? "" : "//" + delimiter + "\n";
    String numbers = IntStream.range(0, 1 + random.nextInt(4))
        .mapToObj(n -> String.valueOf(random.nextInt(1200)))
        .collect(Collectors.joining(delimiter));
    return header + numbers;
  }
}
