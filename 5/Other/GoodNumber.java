public class GoodNumber implements Expression {
  public double value;
  GoodNumber(double v) {
    boolean withinRange = v >= -1000.0 && v <= 1000.0;

    if (!withinRange) {
      System.out.print("\"run-time error\"");
      System.exit(1);
    }

    this.value = v;
  }

  public String  toString() {
    return Double.toString(value);
  }

  public boolean isValid(Environment env) {
    return true;
  }
}