public class Location {
  private static long counter = 0;
  long number;

  public Location() {
    this.number = counter++;
  }

  public long getNumber() {
    return number;
  }

  @Override
  public String toString() {
    return "Location{" + "number=" + number + '}';
  }

  @Override
  public boolean equals(Object o) {
    if(o instanceof Location) {
      return number == ((Location)o).number;
    }
    return false;
  }
}




// stack of closures
// creating: copy the current environment
