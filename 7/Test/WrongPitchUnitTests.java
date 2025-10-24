import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
public class WrongPitchUnitTests {

  @Test
  void goodPitchSituationWhereVariablesWithSameNameInMethodAndOuterScopeDontShadow() {
    CESKState cesk = new CESKState();
    Environment globalEnv = new Environment();
    BlockNode outerBlock = new BlockNode(new ArrayList<>(), new ArrayList<>());
    Closure outerKlosure = new Closure(outerBlock, globalEnv);
    VariableNode xThatExistsInOuterScope = new VariableNode("x");
    globalEnv.put(xThatExistsInOuterScope);
    cesk.kontinuation.push(outerKlosure);
    cesk.storeVar(xThatExistsInOuterScope, new GoodNumber(1.0));

    Environment methodEnv = new Environment(globalEnv);
    BlockNode methodBlock = new BlockNode(new ArrayList<>(), new ArrayList<>());

    // Param x (same name), value 2.0 in method env
    VariableNode xParam = new VariableNode("x");
    methodEnv.put(xParam);

    // finalExpression = (x + x) to force variable capture/renaming at PITCH
    iExpression added = new AddOp(xParam, xParam);

    // Push method frame on top (so it's current)
    Closure methodClosure = new Closure(methodBlock, methodEnv, added);
    cesk.kontinuation.push(methodClosure);
    cesk.storeVar(xParam, new GoodNumber(2.0));

    int before = cesk.kontinuation.size();

    // execute the good PITCH rule
    cesk = new Search().step(cesk);

    // method frame popped
    assertEquals(before - 1, cesk.kontinuation.size(), "PITCH popped one closure");

    // outter x unchanged (1.0)
    GoodNumber outterX = (GoodNumber) cesk.evaluateVar(xThatExistsInOuterScope);
    assertEquals(1.0, outterX.value, "outer x must remain 1.0");


    VariableNode renamedX = new VariableNode("_x");
    Location renamedLoc = cesk.getEnvironment().get(renamedX);
    assertNotNull(renamedLoc, "inner x now has a new name and a valid location");

    GoodNumber renamedVal = (GoodNumber) cesk.store.get(renamedLoc);
    assertEquals(2.0, renamedVal.value, "new x should be the result of the method so _x = 2.0");

    // distinct locations (no aliasing between x and _x)
    Location xThatExistsInOutterScopesLocation = cesk.getEnvironment().get(xThatExistsInOuterScope);
    assertNotEquals(xThatExistsInOutterScopesLocation, renamedLoc, "inner x, _x, has a new location from the outer x that called method");
  }


}