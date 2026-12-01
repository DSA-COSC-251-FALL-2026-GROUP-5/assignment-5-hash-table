/**
 * Assertion-based tests for QuadraticProbing (no JUnit).
 *
 * Compile:
 *   javac -d test-out $(find src test -name "*.java")
 * Run:
 *   java -ea -cp test-out QuadraticProbingTest
 */
public class QuadraticProbingTest {

  public static void main(String[] args) {
    HashTableTestSupport.begin(QuadraticProbing.class);

    HashTableTestSupport.runSpecTests(QuadraticProbing.class);
    HashTableTestSupport.runFunctionalTests(QuadraticProbing.class);

    HashTableTestSupport.test("QuadraticProbing extends OpenAddressing", () -> {
      assert OpenAddressing.class.isAssignableFrom(QuadraticProbing.class)
          : "QuadraticProbing should use the OpenAddressing base class";
    });

    HashTableTestSupport.test("probe(table, key, i) is quadratic: f(k, i) = i^2", () -> {
      @SuppressWarnings("unchecked")
      QuadraticProbing<String> table =
          (QuadraticProbing<String>) HashTableTestSupport.createInstance(QuadraticProbing.class, 11);
      UnorderedArray<HashEntry<String>> storage = table.table;

      for (int i = 0; i < 6; i++) {
        int expected = i * i;
        assert table.probe(storage, "key", i) == expected
            : "probe(table, \"key\", " + i + ") returned " + table.probe(storage, "key", i)
                + ", expected " + expected;
      }
    });

    HashTableTestSupport.end();
  }
}
