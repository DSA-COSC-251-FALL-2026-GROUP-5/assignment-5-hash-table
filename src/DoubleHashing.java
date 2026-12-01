class DoubleHashing<T extends Comparable<T>> extends OpenAddressing<T> {
  public Integer doubleHash(Long hashValue, int r) {
    return r - Math.floorMod(hashValue, r);
  }

  public Integer probe(String key, int probeNumber) {
    Long hashValue = Util.hash(key, Util.pDefault, Util.mDefault);
    Integer h1 = Math.floorMod(hashValue, this.table.size());
    Integer h2 = doubleHash(hashValue, this.table.size() - 1);
    return (h1 + probeNumber * h2) % this.table.size();
  }
}
