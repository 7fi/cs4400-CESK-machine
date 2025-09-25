public class VariableNode implements Variable {
  String name;
  VariableNode(String n) { this.name = n; }
  public String toString() { return name; }

  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o instanceof VariableNode) {
      return this.name.equals(((VariableNode)o).name);
    }
    return false;
  }
  public int hashCode() {
    return this.name.hashCode();
  }
}