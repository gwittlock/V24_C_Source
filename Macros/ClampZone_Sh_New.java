// mac.myxload|dbl|load position|0.0
// mac.clamp1|int|Clamp 1 Station No|8
// mac.clamp2|int|Clamp 2 Station No|18
// mac.loadt|combo|Load Type|~Pin|Auto


import Weng.System.*;
import Weng.Modeler.*;

public class ClampZone_Sh_New implements WengMacro
{

	public ClampZone_Sh_New()
	{

	}


	public void main()
	{
		try
		{
			ClampZone_Sh_New Clzoneshnew = new ClampZone_Sh_New();

			Clzoneshnew.Execute();
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}




	public void Execute()
	{
	int clamp1, clamp2, clamp3;
	double myxload;
	double startclamp;
	clamp1 = Model.IntGet("mac.clamp1");
	clamp2 = Model.IntGet("mac.clamp2");
	myxload = Model.DoubleGet("mac.myxload");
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
				clpoint = 96-Model.DoubleGet("Length");
				startclamp = -7.08711 - clpoint;//was -7.08711
			}
			else
			{
				startclamp = -7.08711;//was -7.08711
			}	
				
				pos1 = startclamp + ((130/25.4) * clamp1) + myxload;
				pos2 = startclamp + ((130/25.4) * clamp2) + myxload;
				Portal.Execute( "Create:Clamp: num=2,x1=" + pos1 + ",y1=0,x2=" + pos2 + ",y2=0");

		}
		catch( Exception e )
		{
			ExceptionPrinter.StackTracePrint( e );
			Msg.Display( "Failed." );
		}
	Selector.Flush();
	}
}
