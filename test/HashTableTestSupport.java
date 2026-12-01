import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;

/**
 * Small assertion-based test harness shared by the four hash-table test classes.
 *
 * There is no JUnit dependency: every test body uses Java's built-in assert.
 * Run the suites with assertions enabled, for example:
 *
 *   java -ea -cp test-out LinearProbingTest
 */
final class HashTableTestSupport {

  private HashTableTestSupport() {
  }

  interface Check {
    void run() throws Exception;
  }

  private static int passed;
  private static int failed;
  private static String suiteName = "";

  static void begin(Class<?> clazz) {
    if (!HashTableTestSupport.class.desiredAssertionStatus()) {
      throw new IllegalStateException(
          "Assertions are disabled. Re-run with: java -ea -cp test-out " + clazz.getSimpleName() + "Test");
    }
    suiteName = clazz.getSimpleName();
    passed = 0;
    failed = 0;
    System.out.println("== " + suiteName + " ==");
  }

  static void end() {
    System.out.printf("%s: %d passed, %d failed%n", suiteName, passed, failed);
    if (failed > 0) {
      throw new AssertionError(suiteName + ": " + failed + " test(s) failed");
    }
  }

  static void test(String name, Check check) {
    try {
      check.run();
      passed++;
      System.out.println("  PASS  " + name);
    } catch (AssertionError error) {
      failed++;
      System.out.println("  FAIL  " + name + " -> " + error.getMessage());
    } catch (Throwable throwable) {
      failed++;
      System.out.println("  FAIL  " + name + " -> threw "
          + throwable.getClass().getSimpleName() + ": " + throwable.getMessage());
    }
  }

  // ---------------------------------------------------------------------------
  // Specification checks (assignment.pdf)
  // ---------------------------------------------------------------------------

  static void runSpecTests(Class<?> clazz) {
    String name = clazz.getSimpleName();

    // Requirement 4: all classes are generic.
    test("class is generic", () -> {
      assert clazz.getTypeParameters().length > 0 : name + " has no type parameters";
    });

    // Requirements 1 and 2: the class is a HashTable implementation.
    test("class implements HashTable", () -> {
      assert HashTable.class.isAssignableFrom(clazz) : name + " does not implement HashTable";
    });

    // Requirement 4: constructor(int).
    test("class has a constructor taking an int", () -> {
      assert findConstructor(clazz, int.class) != null : name + " has no constructor(int)";
    });

    // Requirement 4: that constructor initializes the size of the array.
    test("int constructor initializes the backing array size", () -> {
      Constructor<?> constructor = findConstructor(clazz, int.class);
      assert constructor != null : name + " has no constructor(int)";
      Object instance = constructor.newInstance(7);
      int actualSize = capacityOf(clazz, instance);
      assert actualSize == 7 : "new " + name + "(7) produced table size " + actualSize;
    });

    // Requirement 3: UnorderedArray must back every implementation.
    test("class stores data in an UnorderedArray", () -> {
      Field tableField = findField(clazz, "table");
      assert tableField != null : name + " has no 'table' field";
      assert UnorderedArray.class.isAssignableFrom(tableField.getType())
          : "'table' is a " + tableField.getType().getSimpleName() + ", not an UnorderedArray";
    });

    // The assignment says submitted classes must not contain a main method.
    test("class does not declare a main method", () -> {
      for (Method method : clazz.getDeclaredMethods()) {
        if (method.getName().equals("main") && Modifier.isStatic(method.getModifiers())) {
          assert false : name + " declares a main method";
        }
      }
    });

    // Requirement 1(a): insert(String, T) is void.
    test("HashTable.insert(String, T) is public and void", () -> {
      Method insert = HashTable.class.getDeclaredMethod("insert", String.class, Object.class);
      assert Modifier.isPublic(insert.getModifiers()) : "insert is not public";
      assert insert.getReturnType() == void.class : "insert should return void";
    });

    // Requirement 1(b) in the PDF says "void search". That is a typo: a search
    // must return the stored value, so the test checks that it is not void.
    test("HashTable.search(String) is public and returns the value (PDF typo: void)", () -> {
      Method search = HashTable.class.getDeclaredMethod("search", String.class);
      assert Modifier.isPublic(search.getModifiers()) : "search is not public";
      assert search.getReturnType() != void.class : "search must return the stored value, not void";
    });

    // Requirement 1(c): delete(String) is void.
    test("HashTable.delete(String) is public and void", () -> {
      Method delete = HashTable.class.getDeclaredMethod("delete", String.class);
      assert Modifier.isPublic(delete.getModifiers()) : "delete is not public";
      assert delete.getReturnType() == void.class : "delete should return void";
    });

    // Requirement 1(d) in the PDF says "void toString". That is a typo:
    // toString must return a String.
    test("HashTable.toString() is public and returns String (PDF typo: void)", () -> {
      Method toString = HashTable.class.getDeclaredMethod("toString");
      assert Modifier.isPublic(toString.getModifiers()) : "toString is not public";
      assert toString.getReturnType() == String.class : "toString should return String";
    });
  }

  // ---------------------------------------------------------------------------
  // Behaviour checks (insert / search / delete / toString)
  // ---------------------------------------------------------------------------

  static void runFunctionalTests(Class<?> clazz) {
    test("insert then search returns the stored value", () -> {
      HashTable<String> table = create(clazz, 11);
      table.insert("alpha", "one");
      assert "one".equals(table.search("alpha"))
          : "search(\"alpha\") returned " + table.search("alpha");
    });

    test("search for an absent key returns null", () -> {
      HashTable<String> table = create(clazz, 11);
      assert table.search("missing") == null
          : "search(\"missing\") returned " + table.search("missing");
    });

    test("inserting the same key replaces its value", () -> {
      HashTable<String> table = create(clazz, 11);
      table.insert("alpha", "one");
      table.insert("alpha", "two");
      assert "two".equals(table.search("alpha"))
          : "search(\"alpha\") returned " + table.search("alpha");
    });

    test("delete removes the key", () -> {
      HashTable<String> table = create(clazz, 11);
      table.insert("alpha", "one");
      table.delete("alpha");
      assert table.search("alpha") == null
          : "search(\"alpha\") returned " + table.search("alpha") + " after delete";
    });

    test("deleting an absent key is a no-op", () -> {
      HashTable<String> table = create(clazz, 11);
      table.insert("alpha", "one");
      table.delete("missing");
      assert "one".equals(table.search("alpha"))
          : "delete of an absent key broke an existing entry";
    });

    test("insert after delete works", () -> {
      HashTable<String> table = create(clazz, 11);
      table.insert("alpha", "one");
      table.delete("alpha");
      table.insert("alpha", "two");
      assert "two".equals(table.search("alpha"))
          : "search(\"alpha\") returned " + table.search("alpha");
    });

    test("toString reports inserted entries", () -> {
      HashTable<String> table = create(clazz, 11);
      table.insert("alpha", "one");
      String text = table.toString();
      assert text != null : "toString returned null";
      assert text.contains("alpha") : "toString does not contain the key: " + text;
      assert text.contains("one") : "toString does not contain the value: " + text;
    });

    test("toString works on an empty table", () -> {
      HashTable<String> table = create(clazz, 11);
      String text = table.toString();
      assert text != null : "toString returned null";
      assert text.startsWith("[") && text.endsWith("]")
          : "toString is not bracketed: " + text;
    });

    test("works with Integer values", () -> {
      HashTable<Integer> table = create(clazz, 11);
      table.insert("answer", 42);
      assert Integer.valueOf(42).equals(table.search("answer"))
          : "search(\"answer\") returned " + table.search("answer");
    });

    test("handles colliding keys", () -> {
      HashTable<String> table = create(clazz, 11);
      int capacity = capacityOf(clazz, table);
      String[] pair = findCollidingKeys(capacity);

      table.insert(pair[0], "first");
      table.insert(pair[1], "second");

      assert "first".equals(table.search(pair[0]))
          : "lost colliding key " + pair[0];
      assert "second".equals(table.search(pair[1]))
          : "lost colliding key " + pair[1];
    });

    test("deleting one colliding key keeps the other", () -> {
      HashTable<String> table = create(clazz, 11);
      int capacity = capacityOf(clazz, table);
      String[] pair = findCollidingKeys(capacity);

      table.insert(pair[0], "first");
      table.insert(pair[1], "second");
      table.delete(pair[0]);

      assert table.search(pair[0]) == null : "deleted key " + pair[0] + " is still found";
      assert "second".equals(table.search(pair[1]))
          : "deleting " + pair[0] + " also lost " + pair[1];
    });

    test("bulk insert/search (exercises probing and resizing)", () -> {
      HashTable<String> table = create(clazz, 7);
      String[] keys = new String[40];

      for (int i = 0; i < keys.length; i++) {
        keys[i] = "bulk-" + i;
        table.insert(keys[i], "value-" + i);
      }

      for (int i = 0; i < keys.length; i++) {
        assert ("value-" + i).equals(table.search(keys[i]))
            : "search(\"" + keys[i] + "\") returned " + table.search(keys[i]);
      }
    });

    test("bulk delete/search (exercises tombstones)", () -> {
      HashTable<String> table = create(clazz, 7);
      String[] keys = new String[30];

      for (int i = 0; i < keys.length; i++) {
        keys[i] = "tombstone-" + i;
        table.insert(keys[i], "value-" + i);
      }

      for (int i = 0; i < keys.length; i += 2) {
        table.delete(keys[i]);
      }

      for (int i = 0; i < keys.length; i++) {
        String expected = i % 2 == 0 ? null : "value-" + i;
        assert java.util.Objects.equals(expected, table.search(keys[i]))
            : "search(\"" + keys[i] + "\") returned " + table.search(keys[i])
                + " (expected " + expected + ")";
      }
    });
  }

  // ---------------------------------------------------------------------------
  // Reflection/instantiation helpers
  // ---------------------------------------------------------------------------

  @SuppressWarnings("unchecked")
  static <T> HashTable<T> create(Class<?> clazz, int requestedSize) {
    return (HashTable<T>) createInstance(clazz, requestedSize);
  }

  static Object createInstance(Class<?> clazz, int requestedSize) {
    try {
      Constructor<?> intConstructor = findConstructor(clazz, int.class);
      if (intConstructor != null) {
        return intConstructor.newInstance(requestedSize);
      }
      Constructor<?> noArgConstructor = findConstructor(clazz);
      assert noArgConstructor != null : clazz.getSimpleName() + " has no usable constructor";
      return noArgConstructor.newInstance();
    } catch (ReflectiveOperationException exception) {
      throw new AssertionError("could not instantiate " + clazz.getName(), exception);
    }
  }

  static Constructor<?> findConstructor(Class<?> clazz, Class<?>... parameterTypes) {
    try {
      Constructor<?> constructor = clazz.getDeclaredConstructor(parameterTypes);
      constructor.setAccessible(true);
      return constructor;
    } catch (NoSuchMethodException exception) {
      return null;
    }
  }

  static Field findField(Class<?> clazz, String fieldName) {
    Class<?> current = clazz;
    while (current != null && current != Object.class) {
      try {
        return current.getDeclaredField(fieldName);
      } catch (NoSuchFieldException exception) {
        current = current.getSuperclass();
      }
    }
    return null;
  }

  static Object tableOf(Class<?> clazz, Object instance) {
    Field field = findField(clazz, "table");
    assert field != null : clazz.getSimpleName() + " has no 'table' field";
    field.setAccessible(true);
    try {
      return field.get(instance);
    } catch (IllegalAccessException exception) {
      throw new AssertionError(exception);
    }
  }

  static int capacityOf(Class<?> clazz, Object instance) {
    Object table = tableOf(clazz, instance);
    assert table instanceof UnorderedArray
        : clazz.getSimpleName() + "'s table is not an UnorderedArray";
    return ((UnorderedArray<?>) table).size();
  }

  static int bucketOf(String key, int capacity) {
    return (int) (Util.hash(key, Util.pDefault, Util.mDefault) % capacity);
  }

  /** Returns two different keys that land in the same bucket for this capacity. */
  static String[] findCollidingKeys(int capacity) {
    Map<Integer, String> firstKeyByBucket = new HashMap<>();
    for (int i = 0; i < 100_000; i++) {
      String key = "collision-" + i;
      int bucket = bucketOf(key, capacity);
      String previous = firstKeyByBucket.putIfAbsent(bucket, key);
      if (previous != null) {
        return new String[] { previous, key };
      }
    }
    throw new AssertionError("could not find two colliding keys for capacity " + capacity);
  }
}
