
// mac.clamp1|int|Clamp 1 Station No|8
// mac.clamp2|int|Clamp 2 Station No|18
// mac.loadt|combo|Load Type|~Pin|Auto


import Weng.System.*;
import Weng.Modeler.*;

public class ClampZone_Sh implements WengMacro
{

	public ClampZone_Sh()
	{

	}


	public void main()
	{
		try
		{
			ClampZone_Sh Clzonesh = new ClampZone_Sh();

			Clzonesh.Execute();
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}




	public void Execute()
	{
	int clamp1, clamp2, clamp3;
	clamp1 = Model.IntGet("mac.clamp1");
	clamp2 = Model.IntGet("mac.clamp2");
	String loadt = Model.StringGet("mac.loadt");
	//		Msg.Display("----" + loadt);
	double pos1, pos2, pos3;
	double clpoint = 0.0;
		Model.IntSet("cg.clamp1",clamp1);
		Model.IntSet("cg.clamp2",clamp2);

	String mach = Model.StringGet("MachCfg");

		try
		{
			if( loadt.equalsIgnoreCase("1"))
			{
				clpoint = 94.875-Model.DoubleGet("Length");
			}
			Msg.Display("----" +Model.StringGet("mac.loadt") );
				double startclamp = -7.08711 - clpoint;//was -7.08711
				pos1 = startclamp + ((130/25.4) * clamp1);
				pos2 = startclamp + ((130/25.4) * clamp2);
				Portal.Execute( "Create:Clamp: num=2,x1=" + pos1 + ",y1=0,x2=" + pos2 + ",y2=0");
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
