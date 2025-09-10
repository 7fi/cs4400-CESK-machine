package jfkbits;

import jfkbits.LispParser.Expr;

/**
 * Library code found @ https://rosettacode.org/wiki/S-expressions#Java
 * Code is not our oww.
 */
public class Atom implements Expr
{
  String name;
  public String toString()
  {
    return name;
  }
  public Atom(String text)
  {
    name = text;
  }

}