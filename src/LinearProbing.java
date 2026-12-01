class LinearProbing<T extends Comparable<T>> extends OpenAddressing<T>{

  LinearProbing() {
    // NOTE: make the default size 13
    this.table = new UnorderedArray<>(defaultSize);
  }


  LinearProbing(int size) {
    this.table = new UnorderedArray<>(size);
  }

  public Integer probe(UnorderedArray<HashEntry<T>> table, String key, int probeNumber){
    return probeNumber;
  }
}
