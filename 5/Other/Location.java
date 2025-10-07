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
}




// stack of closures
// creating: copy the current environment
