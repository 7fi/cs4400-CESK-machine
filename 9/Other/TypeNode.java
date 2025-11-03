import java.util.Map;

public class TypeNode implements iType{

  String typeName;

  public TypeNode(String typeName){
    if(!typeName.equals("Number") && !typeName.equals("Shape")){
      //error that should have been caught in xparse
      System.err.println("how did we get here?!");
    }
    this.typeName = typeName;
  }

  @Override
  public void validate(Environment env, ValidationResult vr) {

  }

  @Override
  public iASTNode deepCopy() {
    return null;
  }

  @Override
  public void link(Map<iVariable, iVariable> old2New, iVariable prefix) {

  }

  @Override
  public String toString() {
    return typeName;
  }
}
