/*
var [ fodder | nop | Enter Clamp Stations | 0 ]
var [ clamp1  | int | Clamp Station No. | 5 ]
var [ clamp2  | int | Clamp Station No. | 10 ]
var [ clamp3  | int | Clamp Station No. | 0 ]
BEGIN_MACRO
*/

import Weng.System.*;
import Weng.Modeler.*;

public class ClampZone_S implements WengMacro
{

	public ClampZone_S()
	{

	}


	public void main()
	{
		try
		{
			ClampZone_S Clzone = new ClampZone_S();

			Clzone.Execute();
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}




	public void Execute()
	{
	int clamp1, clamp2, clamp3;
	clamp1 = VarSys.IntGet("clamp1");
	clamp2 = VarSys.IntGet("clamp2");
	clamp3 = VarSys.IntGet("clamp3");
	double pos1, pos2, pos3;



	String mach = Model.StringGet("MachCfg");

		try
		{
			if ( mach.equalsIgnoreCase("G&W") )
			{

				double startclamp = -15.9449;
				pos1 = startclamp + ((130/25.4) * clamp1);
				pos2 = startclamp + ((130/25.4) * clamp2);
				pos3 = startclamp + ((130/25.4) * clamp3);
				Portal.Execute( "Create:Clamp: num=3,x1=" + pos1 + ",y1=0,x2=" + pos2 + ",y2=0,x3=" + pos3 + ",y3=0");
			}

			if ( mach.equalsIgnoreCase("Spero") )
			{
				double startclamp = -15.9449;
				pos1 = startclamp + ((130/25.4) * clamp1);
				pos2 = startclamp + ((130/25.4) * clamp2);
				Portal.Execute( "Create:Clamp: num=2,x1=" + pos1 + ",y1=0,x2=" + pos2 + ",y2=0");
			}
			if ( mach.equalsIgnoreCase("Diamond") )
			{
				double startclamp = -7.08711;
				pos1 = startclamp + ((130/25.4) * clamp1);
				pos2 = startclamp + ((130/25.4) * clamp2);
				Portal.Execute( "Create:Clamp: num=2,x1=" + pos1 + ",y1=0,x2=" + pos2 + ",y2=0");

			}
			if ( mach.equalsIgnoreCase("Trumpf 500") )
			{
				double startclamp = -5.9055;
				pos1 = startclamp + ((130/25.4) * clamp1);
				pos2 = startclamp + ((130/25.4) * clamp2);
				Portal.Execute( "Create:Clamp: num=2,x1=" + pos1 + ",y1=0,x2=" + pos2 + ",y2=0");
			}
			if ( mach.equalsIgnoreCase("Trumpf 260") )
			{
				double startclamp = -5.9055;
				pos1 = startclamp + ((130/25.4) * clamp1);
				pos2 = startclamp + ((130/25.4) * clamp2);
				Portal.Execute( "Create:Clamp: num=2,x1=" + pos1 + ",y1=0,x2=" + pos2 + ",y2=0");
			}
//Msg.Display( "ClampDriver.java is running" );
		}
		catch( Exception e )
		{
			ExceptionPrinter.StackTracePrint( e );
			Msg.Display( "Failed." );
		}
	Selector.Flush();
	}
}
