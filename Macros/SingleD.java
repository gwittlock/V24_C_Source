
// mac.diam|dbl|Diameter|3
// mac.width|dbl|Width|1.0
// mac.orient|dbl|Orientation|0.0
// mac.xcenter|dbl|X Center|0.0
// mac.ycenter|dbl|Y Center|0.0

import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;


public class SingleD implements WengMacro
{
	// This method is called via the Regenerate button.
	public void main()
	{
		try
		{
			double rad = Model.DoubleGet( "mac.diam" ) / 2;
			double wid = Model.DoubleGet( "mac.width" );
			double dy = rad - wid;
			double dx = Math.sqrt( (rad * rad) - (dy * dy) );

			double orient = Model.DoubleGet( "mac.orient" );
			double xc = Model.DoubleGet( "mac.xcenter" );
			double yc = Model.DoubleGet( "mac.ycenter" );

			Point ptA = new Point( (xc + dx), (yc + dy), 0. );
			Point ptB = new Point( (xc - dx), (yc + dy), 0. );
			Point pc  = new Point( xc, yc, 0. );
			
			DbProfile dbProfile = new DbProfile();
			dbProfile.Append( new DbLine( ptA, ptB ) );
			dbProfile.Append( new DbArc( ptB, ptA, pc, Const.CW ) );
			
			Selector.StateSave();
			Selector.All( true );
			Selector.Add( dbProfile );
			Editor.Rotate( xc, yc, orient, 0 );
			Selector.StateRestore();
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}
}

