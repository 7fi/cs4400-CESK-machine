package jfkbits;

/**
 * Library code found @ https://rosettacode.org/wiki/S-expressions#Java
 * Code is not our oww.
 */
public class StringAtom extends Atom
{
  public String toString()
  {
    // StreamTokenizer hardcodes escaping with \, and doesn't allow \n inside words
    String escaped = name.replace("\\", "\\\\").replace("\n", "\\n").replace("\r", "\\r").replace("\"", "\\\"");
    return "\""+escaped+"\"";
  }

  public StringAtom(String text)
  {
    super(text);
  }
  public String getValue()
  {
    return name;
  }
}