class QuadraticProbing<T extends Comparable<T>> extends OpenAddressing<T> {

  QuadraticProbing() {
    this.table = new UnorderedArray<>(defaultSize);
  }

  QuadraticProbing(int size) {
    this.table = new UnorderedArray<>(size);
  }

  @Override
  protected double getMaxLoadFactor() {
    return 0.49;
  }

  public Integer probe(UnorderedArray<HashEntry<T>> table, String key, int probeNumber) {
    return probeNumber * probeNumber;
  }
}
