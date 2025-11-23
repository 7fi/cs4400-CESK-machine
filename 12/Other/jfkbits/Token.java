package jfkbits;
import java.io.StreamTokenizer;

/**
 * Library code found @ https://rosettacode.org/wiki/S-expressions#Java
 * Code is not our oww.
 */
public class Token
{
  public static final int SYMBOL = StreamTokenizer.TT_WORD;
  public int type;
  public String text;
  public int line;

  public Token(StreamTokenizer tzr)
  {
    this.type = tzr.ttype;
    this.text = tzr.sval;
    this.line = tzr.lineno();
  }

  public String toString()
  {
    switch(this.type)
    {
      case SYMBOL:
      case '"':
        return this.text;
      default:
        return String.valueOf((char)this.type);
    }
  }
}