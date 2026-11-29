abstract class OpenAddressing<T extends Comparable<T>> implements HashTable<T>{
  private static final double MAX_LOAD_FACTOR = 0.5;
  // if the amount of deleted items are 20% of the capacity, then remove it by rehashing
  private static final double MAX_TOMBSTONE_FACTOR = 0.3;
  private int deletedAmount = 0;

  UnorderedArray<HashEntry<T>> table;

  OpenAddressing(){
    // NOTE: make the default size 13
    this.table = new UnorderedArray<>(5);
  }

  // this is the probe function
  abstract public Integer probe(String key, int probeNumber);

  void insertToTable(UnorderedArray<HashEntry<T>> table, HashEntry<T> hashEntry){
    int mappedIndex = (int) (Util.hash(hashEntry.key, Util.pDefault, Util.mDefault) % table.size());
    int nullIndex = mappedIndex;
    int probeNumber = 0;
    // so when we traverse through the chain, we want to keep track of whether
    // we found an entry with the same key (in which case, we override it)
    // or whether the chain contains any deleted entries
    Integer keyEqualsIndex = null;
    Integer deletedIndex = null;
    // traverse through the whole chain
    while (table.get(nullIndex) != null){
      // while it's occupied, continue 
      if (table.get(nullIndex).isKeyEquals(hashEntry.key)){
        keyEqualsIndex = nullIndex;
      }
      if (table.get(nullIndex).deleted){
        deletedIndex = nullIndex;
      }
      probeNumber++;
      nullIndex = (mappedIndex + probe(hashEntry.key, probeNumber)) % table.size();
    }

    // WARNING: if the key is deleted, and now we want to insert a new value with the same key, need to deal with that too (replace, but set the deleted to be false)
    
    // if we found a key that's equals, override it
    if (keyEqualsIndex != null){
      table.insertAt(keyEqualsIndex, hashEntry);
      table.get(keyEqualsIndex).deleted = false;
      return;
    }

    // if we found a deletedIndex, then we should replace it (we dealt with the case that the same key exist in the chain already)
    if (deletedIndex != null){
      deletedAmount--;
      table.insertAt(deletedIndex, hashEntry);
      return;
    }

    // it has to be the case now that it's deleted
    // so we just override the tombstone
    table.insertAt(nullIndex, hashEntry);
  }

  void rehash(UnorderedArray<HashEntry<T>> oldTable, UnorderedArray<HashEntry<T>> newTable){
    for (int i = 0; i < oldTable.arr.length; i++){
      if (oldTable.get(i) == null || oldTable.get(i).deleted){
        continue;
      }
      insertToTable(newTable, oldTable.get(i));
    }
  }

  public void insert(String key, T value){
    // insertion for open addressing takes O(1) time amortized
    //
    if (table.occupiedAmount >= table.size()*MAX_LOAD_FACTOR){
      // if it's greater than some load factor, increase the size
      int resizeSize = table.nextResizeAmount(table.size());
      UnorderedArray<HashEntry<T>> newTable = new UnorderedArray<>(resizeSize);
      rehash(table, newTable);
      this.table = newTable;
    }

    if (deletedAmount >= table.capacity*MAX_TOMBSTONE_FACTOR){
      // if the amount of tombstones
      UnorderedArray<HashEntry<T>> newTable = new UnorderedArray<>(table.size());
      rehash(table, newTable);
      this.table = newTable;
    }

    HashEntry<T> hashEntry = new HashEntry<>(key, value);
    insertToTable(this.table, hashEntry);
  }

  public HashEntry<T> findEntry(String key){
    // this takes O(1) time as long as the load factor is reasonable (we make sure the load factor doesn't exceed MAX_LOAD_FACTOR)
    // we say that a hashEntry1.equals(hashEntry2); if they share the same key
    int mappedIndex = (int) (Util.hash(key, Util.pDefault, Util.mDefault) % this.table.size());
    int retrieveIndex = mappedIndex;
    int probeNumber = 0;
    while (table.get(retrieveIndex) != null && !table.get(retrieveIndex).isKeyEquals(key)){
      probeNumber++;
      retrieveIndex = (mappedIndex + probe(key, probeNumber)) % this.table.size();
    }
    if (table.get(retrieveIndex) == null){
      return null;
    }

    return table.get(retrieveIndex);
  }

  public T search(String key){
    HashEntry<T> foundEntry = findEntry(key);
    if (foundEntry == null || foundEntry.deleted){
      return null;
    }
    return foundEntry.value;
  }

  public void delete(String key){
    // this also takes O(1) time
    HashEntry<T> foundEntry = findEntry(key);
    if (foundEntry == null || foundEntry.deleted){
      return;
    }
    deletedAmount += 1;
    foundEntry.deleted = true;
  }

  public String toString(){
    return table.toString();
  }

  public void printInfo(){
    System.out.println(toString());
    System.out.printf("occupiedAmount: %s\r\n", table.occupiedAmount);
    System.out.printf("size: %s\r\n", table.size());
    System.out.printf("deletedAmount: %s\r\n", deletedAmount);
  }
}
