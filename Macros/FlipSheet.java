//mac.fodder | nop | CNC Options | 0
//mac.createcnc|bool|Create CNC|0
//mac.pe | c2d | Move Point | 0
//mac.pe_x | dbl | X | 0.
//mac.pe_y | dbl | Y | 0.
//mac.fodder | nop | Text Options | 0
//mac.FlipTool | dbcrib | Text Tool | None
//mac.text|str|Text|Run Program-Rotate 180-run again
//mac.ps | c2d | Text Anchor Point | 0.
//mac.ps_x | dbl | X | 0.
//mac.ps_y | dbl | Y | 0.
//mac.height | int | Font Size | 30
//mac.fodder | nop | Window Clear Options | 0
//mac.cleartool | dbcrib | Window CLear Tool | None
//mac.profid|ps_entityID|Clear Profile|0
//mac.fodder | nop | Clamp Locations | 0
//mac.clamp1|dbl|CLamp 1|0.0
//mac.clamp2|dbl|CLamp 2|0.0

import Weng.System.*;
import Weng.Access.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.Modeler.*;
import java.util.*;
import java.awt.*;
import javax.swing.*;
import java.awt.event.*;
import java.io.*;
import java.applet.*;

//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
// CadDriver.java
//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
//
public class FlipSheet implements WengMacro
{
	private final boolean DEBUG = true; // Set to "true" to test!


	public void main()
	{
		try
		{
			String sReturn;
			int count = Selector.Count();
			int createcnc = Model.IntGet("createcnc");

			double ps_x = Model.DoubleGet("ps_y");
			double ps_y = Model.DoubleGet("ps_y");
			//String pe_x = Model.StringGet("FlipTool");
			String pe_x = VarSys.StrGet("FlipTool");
			Portal.Execute( "attrib:headget: name=\"$pe_x\"");
			pe_x = Portal.StringGet("val");
			double pe_y = Model.DoubleGet("pe_y");
			double height = Model.DoubleGet("height");
			double clamp1 = Model.DoubleGet("clamp1");
			double clamp2 = Model.DoubleGet("clamp2");

			int profid = Model.IntGet("profid");

			String FlipTool = Model.StringGet("FlipTool");
			String cleartool = Model.StringGet("cleartool");
			String thetext = Model.StringGet("Text");

			Msg.Display("The Value Is < " + pe_x + " > and ps_x  sis < " + ps_x + " >");
			//if(DEBUG) Msg.Display("The Values <" +cleartool  + " " +  FlipTool  + " " +  height  + " " +  pe_x  + " " +  pe_y  + " " +  ps_x  + " " +  ps_y  + " " + clamp1 + " " +  clamp2 + " >");

		}

		catch( Exception e )
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}
}