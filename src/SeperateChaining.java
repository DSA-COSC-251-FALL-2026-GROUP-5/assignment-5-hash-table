class SeperateChaining<T extends Comparable<T>> implements HashTable<T>{

  // for this partiular implementation, we will use a dynamic array for chaining
  // NOTE: right now, our UnorderedArray can behave as a normal array, or as a dynamic array (if you discipline yourself to use the right methods)
  // in our case, the outer UnorderedArray behaves as a regular random access array, while the inner array acts as a typical dynamic array
  
  final int defaultTableSize = 10;
  final int defaultKeyChainSize = 1;
  UnorderedArray<UnorderedArray<HashEntry<T>>> table;

  /*
  SeperateChaining{
  }
  */

  SeperateChaining(){
    this.table = new UnorderedArray<>(defaultTableSize);
  }

  SeperateChaining(int size){
    this.table = new UnorderedArray<>(size);
  }

  final double MAX_LOAD_FACTOR = 0.7;
  int amountOfItems = 0;

  public Integer findKeyIndex(String key, UnorderedArray<HashEntry<T>> keyChain){
    // given a key, and a key chain, we want to return the index in which the the key belongs in the keychain?
    if (keyChain == null){
      return null;
    }

    for(int i = 0; i < keyChain.occupiedAmount; i++){
      if (keyChain.get(i).isKeyEquals(key)){
        return i;
      }
    }
    return null;
  }

  public void insert(String key, T value){
    // this takes O(1) time becuse we're accessing a random access array
    HashEntry<T> hashEntry = new HashEntry<>(key, value);
    int mappedIndex = (int) (Util.hash(key, Util.pDefault, Util.mDefault) % table.size());
    if (table.arr[mappedIndex] == null){
      // if it's null, creaet a new array and put our stuff in
       table.insertAt(mappedIndex, new UnorderedArray<>(defaultKeyChainSize));
    }

    // otherwise, we first want to search for whether the key already exists in the key chain.
    UnorderedArray<HashEntry<T>> keyChain = table.get(mappedIndex);
    Integer indexOfKey = findKeyIndex(key, keyChain);
    if (indexOfKey == null){
      // if we can't find it
      table.get(mappedIndex).insert(hashEntry);
      return;
    }
    // otherwise, just go to that index and override the value
    table.get(mappedIndex).get(indexOfKey).value = value;
  }

  public T search(String key){
    // this takes O(1) time amortized when load factor is small enough (we try to maintain a small load factor)
    int mappedIndex = (int) (Util.hash(key, Util.pDefault, Util.mDefault) % table.size());
    UnorderedArray<HashEntry<T>> keyChain = table.get(mappedIndex);
    Integer keyIndex = findKeyIndex(key, keyChain);
    if (keyIndex == null){
      return null;
    }
    return table.get(mappedIndex).get(keyIndex).value;
  }

  public void delete(String key){
    // this also takes O(1)
    int mappedIndex = (int) (Util.hash(key, Util.pDefault, Util.mDefault) % table.size());
    UnorderedArray<HashEntry<T>> keyChain = table.get(mappedIndex);
    Integer keyIndex = findKeyIndex(key, keyChain);
    if (keyIndex == null){
      return;
    }
    table.get(mappedIndex).deleteAtIndex(keyIndex);
  }

  public String toString(){
    // this takes O(n) time because we have to traverse through the entire hash table
    return table.toString();
  }
}
