package victor.training.crypto;

import org.junit.jupiter.api.Test;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Random;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

public class Randomness {

  @Test
  public void random_sameSeed_sameSequence() {
    System.out.println("java.util.Random = a formula (LCG): same seed => same 'random' numbers, forever");
    int[] alice = randomInts(new Random(42));
    int[] bob = randomInts(new Random(42));
    assertThat(alice).isEqualTo(bob); // whoever guesses your seed (eg. the startup time) knows all your tokens
  }

  @Test
  public void secureRandom_sameSeed_differentSequence() {
    System.out.println("SecureRandom mixes the seed with OS entropy (/dev/urandom): the seed only adds, never replaces");
    int[] alice = randomInts(new SecureRandom(new byte[]{42}));
    int[] bob = randomInts(new SecureRandom(new byte[]{42}));
    assertThat(alice).isNotEqualTo(bob);
  }

  @Test
  public void secureRandom_sha1prng_sameSeed_sameSequence() throws NoSuchAlgorithmException {
    System.out.println("Trap: SHA1PRNG seeded BEFORE first use becomes deterministic again");
    int[] alice = randomInts(sha1prng(42));
    int[] bob = randomInts(sha1prng(42));
    assertThat(alice).isEqualTo(bob); // => never call setSeed() on a SecureRandom; just new SecureRandom()
  }

  private static SecureRandom sha1prng(int seed) throws NoSuchAlgorithmException {
    SecureRandom secureRandom = SecureRandom.getInstance("SHA1PRNG");
    secureRandom.setSeed(seed);
    return secureRandom;
  }

  private static int[] randomInts(Random random) {
    int[] ints = IntStream.range(0, 5).map(i -> random.nextInt(1000)).toArray();
    System.out.println(random.getClass().getSimpleName() + ": " + Arrays.toString(ints));
    return ints;
  }
}
