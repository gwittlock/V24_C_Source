/*
var [ fodder | nop | Outer Circle | 0 ]
var [ CenRad | dbl | Radius | 0]
var [ RefPt | c2d | Center Point | 0 ]
var [ RefPt_x |dbl | Center Point X | 0. ]
var [ RefPt_y |dbl | Center Point Y | 0. ]
var [ fodder | nop | Inside Circle | 0 ]
var [ CenRad2 | dbl | Radius | 0]
BEGIN_MACRO
*/
import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;


public class SL_9101 implements WengMacro
{
	// This method is called via the Regenerate button.
	public void main()
	{
		Execute();
	}

	// This method is called via the Regenerate button.
	static public void Execute()
	{
		try
		{
			double radius = VarSys.DblGet( "CenRad");
			double xc = VarSys.DblGet( "RefPt_x");
			double yc = VarSys.DblGet( "RefPt_y");
			double minorrad = VarSys.DblGet( "CenRad2");


			Point pc = new Point( xc, yc, 0. );

			DbArc dbArcA = new DbArc( pc, radius, Const.CW );
			DbArc dbArcB = new DbArc( pc, minorrad, Const.CCW );

		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}
}

