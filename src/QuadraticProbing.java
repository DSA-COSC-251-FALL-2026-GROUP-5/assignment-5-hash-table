class QuadraticProbing<T extends Comparable<T>> extends OpenAddressing<T> {

  @Override
  protected double getMaxLoadFactor() {
    return 0.49;
  }

  public Integer probe(String key, int probeNumber) {
    return probeNumber * probeNumber;
  }
}
