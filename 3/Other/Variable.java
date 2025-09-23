public class Variable implements Expression {
  String name;
  Variable(String n) { this.name = n; }
  public String toString() { return name; }

  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o instanceof Variable) {
      return this.name.equals(((Variable)o).name);
    }
    return false;
  }
  public int hashCode() {
    return this.name.hashCode();
  }
}