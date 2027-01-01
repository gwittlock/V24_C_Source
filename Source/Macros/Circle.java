
// mac.diam|dbl|Diameter|3
// mac.xcenter|dbl|X Center|0.0
// mac.ycenter|dbl|Y Center|0.0

import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;


public class Circle implements WengMacro
{
	// This method is called via the Regenerate button.
	public void main()
	{
		try
		{
			double radius = Model.DoubleGet( "mac.diam" ) / 2;
			double xc = Model.DoubleGet( "mac.xcenter" );
			double yc = Model.DoubleGet( "mac.ycenter" );
			
			Point pc = new Point( xc, yc, 0. );
			
			DbProfile dbProfile = new DbProfile();
			dbProfile.Append( new DbArc( pc, radius, Const.CW ) );
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}
}

