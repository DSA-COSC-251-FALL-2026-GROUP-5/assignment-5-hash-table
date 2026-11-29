abstract class OpenAddressing<T extends Comparable<T>> implements HashTable<T>{
  private static final double MAX_LOAD_FACTOR = 0.5;
  // if the amount of deleted items are 20% of the capacity, then remove it by rehashing
  private static final double MAX_TOMBSTONE_FACTOR = 0.2;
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
    int insertionIndex = mappedIndex;
    int probeNumber = 0;
    while (table.get(insertionIndex) != null){
      // while it's occupied, continue 
      probeNumber++;
      insertionIndex = (mappedIndex + probe(hashEntry.key, probeNumber)) % table.size();
    }
    table.insertAt(insertionIndex, hashEntry);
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

  public T search(String key){
    // this takes O(1) time as long as the load factor is reasonable (we make sure the load factor doesn't exceed MAX_LOAD_FACTOR)
    HashEntry<T> hashEntry = new HashEntry<>(key,null);
    // we say that a hashEntry1.equals(hashEntry2); if they share the same key
    int mappedIndex = (int) (Util.hash(hashEntry.key, Util.pDefault, Util.mDefault) % this.table.size());
    int retrieveIndex = mappedIndex;
    int probeNumber = 0;
    while (table.get(retrieveIndex) != null && table.get(retrieveIndex).compareTo(hashEntry) != 0){
      probeNumber++;
      retrieveIndex = (mappedIndex + probe(hashEntry.key, probeNumber)) % this.table.size();
    }

    if (table.get(retrieveIndex) == null || table.get(retrieveIndex).deleted){
      return null;
    }

    return table.get(retrieveIndex).value;
  }

  public void delete(String key){

  }

  public String toString(){
    return table.toString();
  }
}
