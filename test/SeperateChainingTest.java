/**
 * Assertion-based tests for SeperateChaining (no JUnit).
 *
 * Compile:
 *   javac -d test-out $(find src test -name "*.java")
 * Run:
 *   java -ea -cp test-out SeperateChainingTest
 */
public class SeperateChainingTest {

  public static void main(String[] args) {
    HashTableTestSupport.begin(SeperateChaining.class);

    HashTableTestSupport.runSpecTests(SeperateChaining.class);
    HashTableTestSupport.runFunctionalTests(SeperateChaining.class);

    HashTableTestSupport.test("colliding keys are stored in the same UnorderedArray chain", () -> {
      HashTable<String> table = HashTableTestSupport.create(SeperateChaining.class, 11);
      int capacity = HashTableTestSupport.capacityOf(SeperateChaining.class, table);
      String[] pair = HashTableTestSupport.findCollidingKeys(capacity);

      table.insert(pair[0], "first");
      table.insert(pair[1], "second");

      Object outer = HashTableTestSupport.tableOf(SeperateChaining.class, table);
      assert outer instanceof UnorderedArray : "the table should be an UnorderedArray";

      UnorderedArray<?> outerArray = (UnorderedArray<?>) outer;
      int bucket = HashTableTestSupport.bucketOf(pair[0], capacity);
      Object chain = outerArray.get(bucket);

      assert chain instanceof UnorderedArray
          : "bucket " + bucket + " should contain a chain (UnorderedArray), found "
              + (chain == null ? "null" : chain.getClass().getSimpleName());
      assert ((UnorderedArray<?>) chain).count() == 2
          : "expected 2 entries in bucket " + bucket + ", found "
              + ((UnorderedArray<?>) chain).count();
    });

    HashTableTestSupport.end();
  }
}
