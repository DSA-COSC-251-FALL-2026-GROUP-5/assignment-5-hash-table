class Debug{
  public static void scenario1(){
    /*
    UnorderedArray<HashEntry<Integer>> unorderedArray = new UnorderedArray<>(10);
    unorderedArray.insertAt(1, new HashEntry<Integer>("hello", 2));
    unorderedArray.printArray();
    */
    /*
    System.out.println(Util.hash("hello", Util.pDefault, Util.mDefault) % 5);
    System.out.println(Util.hash("world", Util.pDefault, Util.mDefault) % 5);
    System.out.println(Util.hash("foo", Util.pDefault, Util.mDefault) % 5);
    System.out.println(Util.hash("bar", Util.pDefault, Util.mDefault) % 5);
    */

    LinearProbing<Integer> linearProbing = new LinearProbing<>();
    linearProbing.insert("hello", 0);
    linearProbing.insert("foo", 2);

    linearProbing.insert("world", 3);
    linearProbing.insert("lol", 4);
    //linearProbing.insert("ok", 5);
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

  public static void scenario2(){
    LinearProbing<Integer> linearProbing = new LinearProbing<>();
    linearProbing.insert("hello", 0);
    linearProbing.insert("world", 1);
    linearProbing.insert("hello", 2);
    //linearProbing.insert("hello", 0);
    //linearProbing.insert("hello", 0);
    linearProbing.printInfo(); 
    linearProbing.delete("hello");
    linearProbing.printInfo(); 
    linearProbing.insert("lol", 3);
    linearProbing.printInfo(); 
  }

  public static void main(String[] args) {
    scenario2();
  }
}
