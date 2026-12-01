/**
 * Assertion-based tests for DoubleHashing (no JUnit).
 *
 * Compile:
 *   javac -d test-out $(find src test -name "*.java")
 * Run:
 *   java -ea -cp test-out DoubleHashingTest
 */
public class DoubleHashingTest {

  public static void main(String[] args) {
    HashTableTestSupport.begin(DoubleHashing.class);

    HashTableTestSupport.runSpecTests(DoubleHashing.class);
    HashTableTestSupport.runFunctionalTests(DoubleHashing.class);

    HashTableTestSupport.test("DoubleHashing extends OpenAddressing", () -> {
      assert OpenAddressing.class.isAssignableFrom(DoubleHashing.class)
          : "DoubleHashing should use the OpenAddressing base class";
    });

    HashTableTestSupport.test("probe(table, key, 0) is the primary hash h1", () -> {
      @SuppressWarnings("unchecked")
      DoubleHashing<String> table =
          (DoubleHashing<String>) HashTableTestSupport.createInstance(DoubleHashing.class, 11);
      UnorderedArray<HashEntry<String>> storage = table.table;

      int size = storage.size();
      long hash = Util.hash("key", Util.pDefault, Util.mDefault);
      int expected = (int) Math.floorMod(hash, size);
      assert table.probe(storage, "key", 0) == expected
          : "probe(table, \"key\", 0) returned " + table.probe(storage, "key", 0)
              + ", expected " + expected;
    });

    HashTableTestSupport.test("probe uses the table passed to it, not this.table", () -> {
      @SuppressWarnings("unchecked")
      DoubleHashing<String> table =
          (DoubleHashing<String>) HashTableTestSupport.createInstance(DoubleHashing.class, 11);

      UnorderedArray<HashEntry<String>> small = new UnorderedArray<>(11);
      UnorderedArray<HashEntry<String>> large = new UnorderedArray<>(97);

      long hash = Util.hash("key", Util.pDefault, Util.mDefault);

      int smallExpected = (int) Math.floorMod(
          Math.floorMod(hash, 11) + table.doubleHash(hash, 11 - 1), 11);
      int largeExpected = (int) Math.floorMod(
          Math.floorMod(hash, 97) + table.doubleHash(hash, 97 - 1), 97);

      int smallActual = table.probe(small, "key", 1);
      int largeActual = table.probe(large, "key", 1);

      assert smallActual == smallExpected
          : "probe(smallTable, \"key\", 1) returned " + smallActual
              + ", expected " + smallExpected;
      assert largeActual == largeExpected
          : "probe(largeTable, \"key\", 1) returned " + largeActual
              + ", expected " + largeExpected;
    });

    HashTableTestSupport.test("doubleHash(h, r) returns a step in [1, r] with (h + step) % r == 0", () -> {
      @SuppressWarnings("unchecked")
      DoubleHashing<String> table =
          (DoubleHashing<String>) HashTableTestSupport.createInstance(DoubleHashing.class, 11);

      long[] hashes = { 0L, 1L, 5L, 123L, Util.hash("key", Util.pDefault, Util.mDefault) };
      int[] moduli = { 7, 11, 13, 17 };

      for (long hash : hashes) {
        for (int r : moduli) {
          int step = table.doubleHash(hash, r);
          assert step >= 1 && step <= r
              : "doubleHash(" + hash + ", " + r + ") returned " + step + ", outside [1, " + r + "]";
          assert (hash + step) % r == 0
              : "doubleHash(" + hash + ", " + r + ") returned " + step
                  + ", but (h + step) % r != 0";
        }
      }
    });

    HashTableTestSupport.end();
  }
}
