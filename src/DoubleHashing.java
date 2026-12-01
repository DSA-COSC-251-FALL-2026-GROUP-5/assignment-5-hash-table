class DoubleHashing<T extends Comparable<T>> extends OpenAddressing<T> {

  DoubleHashing() {
    this.table = new UnorderedArray<>(defaultSize);
  }

  DoubleHashing(int size) {
    this.table = new UnorderedArray<>(size);
  }

  public Integer doubleHash(Long hashValue, int r) {
    return r - Math.floorMod(hashValue, r);
  }

  public Integer probe(UnorderedArray<HashEntry<T>> table, String key, int probeNumber) {
    Long hashValue = Util.hash(key, Util.pDefault, Util.mDefault);
    Integer h1 = Math.floorMod(hashValue, table.size());
    Integer h2 = doubleHash(hashValue, table.size() - 1);
    return (h1 + probeNumber * h2) % table.size();
  }
}
