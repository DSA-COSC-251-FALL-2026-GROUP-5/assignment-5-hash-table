abstract class OpenAddressing<T extends Comparable<T>> implements HashTable<T> {
  // if the amount of deleted items are 20% of the capacity, then remove it by
  // rehashing
  private static final double MAX_TOMBSTONE_FACTOR = 0.2;
  private int deletedAmount = 0;
  protected static final int defaultSize = 13;
  // probing limit is the max that the probeNumber should go to
  // we just set it to the capacity of the hash table because of pigeonhole
  // principle stuff
  // (just need to traverse through the capacity to reach all reachable states)
  private static int probingLimit = defaultSize;

  protected UnorderedArray<HashEntry<T>> table;

  protected double getMaxLoadFactor() {
    return 0.7;
  }

  OpenAddressing() {
    // NOTE: make the default size 13
    this.table = new UnorderedArray<>(defaultSize);
  }


  // this is the probe function
  abstract public Integer probe(UnorderedArray<HashEntry<T>> table, String key, int probeNumber);

  void insertToTable(UnorderedArray<HashEntry<T>> table, HashEntry<T> hashEntry) {
    int mappedIndex = (int) (Util.hash(hashEntry.key, Util.pDefault, Util.mDefault) % table.size());
    int endIndex = mappedIndex;
    int probeNumber = 0;
    // so when we traverse through the chain, we want to keep track of whether
    // we found an entry with the same key (in which case, we override it)
    // or whether the chain contains any deleted entries
    Integer keyEqualsIndex = null;
    Integer deletedIndex = null;
    // traverse through the whole chain
    while (table.get(endIndex) != null && probeNumber < probingLimit) {
      // only probe for 0, 1, 2, ..., probingLimit - 1
      // while it's occupied, continue
      if (table.get(endIndex).isKeyEquals(hashEntry.key)) {
        keyEqualsIndex = endIndex;
      }
      if (table.get(endIndex).deleted) {
        deletedIndex = endIndex;
      }
      probeNumber++;
      endIndex = (mappedIndex + probe(table, hashEntry.key, probeNumber)) % table.size();
    }

    // if we found a key that's equals, override it
    if (keyEqualsIndex != null) {
      table.insertAt(keyEqualsIndex, hashEntry);
      table.get(keyEqualsIndex).deleted = false;
      return;
    }

    // if we found a deletedIndex, then we should replace it (we dealt with the case
    // that the same key exist in the chain already)
    if (deletedIndex != null) {
      deletedAmount--;
      table.insertAt(deletedIndex, hashEntry);
      return;
    }

    if (probeNumber >= probingLimit) {
      // can't insert if our chain doesn't have an empty spot
      // WARNING: this should never happen in the first place (make sure the load
      // factor never reach
      // the point where it has no were else to put the new item)
      return;
    }

    if (table.get(endIndex) == null) {
      table.insertAt(endIndex, hashEntry);
    }
  }

  void rehash(UnorderedArray<HashEntry<T>> oldTable, UnorderedArray<HashEntry<T>> newTable) {
    for (int i = 0; i < oldTable.arr.length; i++) {
      if (oldTable.get(i) == null || oldTable.get(i).deleted) {
        continue;
      }
      insertToTable(newTable, oldTable.get(i));
    }
  }

  public void insert(String key, T value) {
    // insertion for open addressing takes O(1) time amortized
    //
    if (table.occupiedAmount - deletedAmount >= table.size() * getMaxLoadFactor()) {
      // if it's greater than some load factor, increase the size
      int resizeSize = table.nextResizeAmount(table.size());
      probingLimit = resizeSize;
      UnorderedArray<HashEntry<T>> newTable = new UnorderedArray<>(resizeSize);
      rehash(table, newTable);
      this.table = newTable;
    }

    if (deletedAmount >= table.capacity * MAX_TOMBSTONE_FACTOR) {
      // if the amount of tombstones
      UnorderedArray<HashEntry<T>> newTable = new UnorderedArray<>(table.size());
      rehash(table, newTable);
      this.table = newTable;
    }

    HashEntry<T> hashEntry = new HashEntry<>(key, value);
    insertToTable(this.table, hashEntry);
  }

  public HashEntry<T> findEntry(String key) {
    // this takes O(1) time as long as the load factor is reasonable (we make sure
    // the load factor doesn't exceed the max load factor)
    // we say that a hashEntry1.equals(hashEntry2); if they share the same key
    int mappedIndex = (int) (Util.hash(key, Util.pDefault, Util.mDefault) % this.table.size());
    int retrieveIndex = mappedIndex;
    int probeNumber = 0;

    while (table.get(retrieveIndex) != null && !table.get(retrieveIndex).isKeyEquals(key)
        && probeNumber < probingLimit) {
      probeNumber++;
      retrieveIndex = (mappedIndex + probe(this.table, key, probeNumber)) % this.table.size();
    }

    if (table.get(retrieveIndex) == null || probeNumber >= probingLimit) {
      return null;
    }

    return table.get(retrieveIndex);
  }

  public T search(String key) {
    // since searching uses find entry, it should take O(1) time also (for reasonable load factor)
    HashEntry<T> foundEntry = findEntry(key);
    if (foundEntry == null || foundEntry.deleted) {
      return null;
    }
    return foundEntry.value;
  }

  public void delete(String key) {
    // this also takes O(1) time
    HashEntry<T> foundEntry = findEntry(key);
    if (foundEntry == null || foundEntry.deleted) {
      return;
    }
    deletedAmount += 1;
    foundEntry.deleted = true;
  }

  public String toString() {
    // this takes O(n) time because we have to traverse through the entire hash table
    return table.toString();
  }

  public void printInfo() {
    System.out.println(toString());
    System.out.printf("occupiedAmount: %s\r\n", table.occupiedAmount);
    System.out.printf("size: %s\r\n", table.size());
    System.out.printf("deletedAmount: %s\r\n", deletedAmount);
  }
}
