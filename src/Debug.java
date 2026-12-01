class Debug {
  public static void scenario1() {
    /*
     * UnorderedArray<HashEntry<Integer>> unorderedArray = new UnorderedArray<>(10);
     * unorderedArray.insertAt(1, new HashEntry<Integer>("hello", 2));
     * unorderedArray.printArray();
     */
    /*
     * System.out.println(Util.hash("hello", Util.pDefault, Util.mDefault) % 5);
     * System.out.println(Util.hash("world", Util.pDefault, Util.mDefault) % 5);
     * System.out.println(Util.hash("foo", Util.pDefault, Util.mDefault) % 5);
     * System.out.println(Util.hash("bar", Util.pDefault, Util.mDefault) % 5);
     */

    LinearProbing<Integer> linearProbing = new LinearProbing<>();
    linearProbing.insert("hello", 0);
    linearProbing.insert("foo", 2);

    linearProbing.insert("world", 3);
    linearProbing.insert("lol", 4);
    // linearProbing.insert("ok", 5);
    System.out.println(linearProbing.toString());
    System.out.printf("occupiedAmount: %s\r\n", linearProbing.table.occupiedAmount);

    System.out.printf("%s: %s\r\n", "hello", linearProbing.search("hello"));
    System.out.printf("%s: %s\r\n", "world", linearProbing.search("world"));
    System.out.printf("%s: %s\r\n", "foo", linearProbing.search("foo"));
    System.out.printf("%s: %s\r\n", "cool", linearProbing.search("cool"));

    linearProbing.delete("hello");
    System.out.println("after deleting hello");
    System.out.printf("%s: %s\r\n", "hello", linearProbing.search("hello"));
    System.out.printf("%s: %s\r\n", "world", linearProbing.search("world"));
    System.out.printf("%s: %s\r\n", "foo", linearProbing.search("foo"));
    System.out.printf("%s: %s\r\n", "cool", linearProbing.search("cool"));
  }

  public static void scenario2() {
    LinearProbing<Integer> linearProbing = new LinearProbing<>();
    linearProbing.insert("hello", 0);
    linearProbing.insert("world", 1);
    linearProbing.insert("hello", 2);
    // linearProbing.insert("hello", 0);
    // linearProbing.insert("hello", 0);
    linearProbing.printInfo();
    linearProbing.delete("hello");
    linearProbing.printInfo();
    linearProbing.insert("lol", 3);
    linearProbing.printInfo();
  }

  public static void scenario3() {
    QuadraticProbing<Integer> quadraticProbing = new QuadraticProbing<>();
    quadraticProbing.insert("hello", 0);
    quadraticProbing.insert("world", 1);
    quadraticProbing.insert("lol", 2);
    quadraticProbing.insert("foo", 3);
    quadraticProbing.printInfo();
    System.out.println(quadraticProbing.search("hello"));
    System.out.println(quadraticProbing.search("world"));
    System.out.println(quadraticProbing.search("lol"));
    System.out.println(quadraticProbing.search("foo"));
  }

  public static void scenario4() {
    DoubleHashing<Integer> doubleHashing = new DoubleHashing<>();
    doubleHashing.insert("hello", 0);
    doubleHashing.insert("world", 1);
    doubleHashing.insert("lol", 2);
    doubleHashing.insert("foo", 3);
    doubleHashing.printInfo();
    System.out.println(doubleHashing.search("hello"));
    System.out.println(doubleHashing.search("world"));
    System.out.println(doubleHashing.search("lol"));
    System.out.println(doubleHashing.search("foo"));
    doubleHashing.delete("hello");
    doubleHashing.delete("lol");
    doubleHashing.printInfo();
  }

  public static void scenario5(){
    SeperateChaining<Integer> seperateChaining = new SeperateChaining<>();
    seperateChaining.insert("hello", 0);
    seperateChaining.insert("world", 1);
    seperateChaining.insert("lol", 2);
    seperateChaining.insert("foo", 3);
    System.out.println(seperateChaining);
    System.out.println(seperateChaining.search("hello"));
    System.out.println(seperateChaining.search("world"));
    System.out.println(seperateChaining.search("lol"));
    System.out.println(seperateChaining.search("foo"));
    seperateChaining.delete("hello");
    seperateChaining.delete("lol");
    seperateChaining.search("bar");
    System.out.println(seperateChaining);
  }

  public static void main(String[] args) {
    // scenario1();
    // scenario2();
    scenario4();
    //scenario5();
  }
}
