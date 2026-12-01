/**
 * Assertion-based tests for LinearProbing (no JUnit).
 *
 * Compile:
 *   javac -d test-out $(find src test -name "*.java")
 * Run:
 *   java -ea -cp test-out LinearProbingTest
 */
public class LinearProbingTest {

  public static void main(String[] args) {
    HashTableTestSupport.begin(LinearProbing.class);

    HashTableTestSupport.runSpecTests(LinearProbing.class);
    HashTableTestSupport.runFunctionalTests(LinearProbing.class);

    HashTableTestSupport.test("LinearProbing extends OpenAddressing", () -> {
      assert OpenAddressing.class.isAssignableFrom(LinearProbing.class)
          : "LinearProbing should use the OpenAddressing base class";
    });

    HashTableTestSupport.test("probe(table, key, i) is linear: f(k, i) = i", () -> {
      @SuppressWarnings("unchecked")
      LinearProbing<String> table =
          (LinearProbing<String>) HashTableTestSupport.createInstance(LinearProbing.class, 11);
      UnorderedArray<HashEntry<String>> storage = table.table;

      for (int i = 0; i < 6; i++) {
        assert table.probe(storage, "key", i) == i
            : "probe(table, \"key\", " + i + ") returned " + table.probe(storage, "key", i)
                + ", expected " + i;
      }
    });

    HashTableTestSupport.end();
  }
}
