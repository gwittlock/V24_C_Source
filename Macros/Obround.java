
// mac.length|dbl|Length|3
// mac.width|dbl|Width|1.0
// mac.orient|dbl|Orientation|0.0
// mac.xcenter|dbl|X Center|0.0
// mac.ycenter|dbl|Y Center|0.0

import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;


public class Obround implements WengMacro
{
	// This method is called via the Regenerate button.
	public void main()
	{
		try
		{
			double dx = Model.DoubleGet( "mac.length" ) / 2;
			double dy  = Model.DoubleGet( "mac.width" ) / 2;
			double orient = Model.DoubleGet( "mac.orient" );
			double xc = Model.DoubleGet( "mac.xcenter" );
			double yc = Model.DoubleGet( "mac.ycenter" );
			
			Point ptA = new Point( (xc - dx + dy), (yc + dy), 0. );
			Point ptB = new Point( (xc + dx - dy), (yc + dy), 0. );
			Point ptC = new Point( (xc + dx - dy), (yc - dy), 0. );
			Point ptD = new Point( (xc - dx + dy), (yc - dy), 0. );
			Point pcA = new Point( (xc + dx - dy), yc, 0. );
			Point pcB = new Point( (xc - dx + dy), yc, 0. );
			
			DbProfile dbProfile = new DbProfile();
			dbProfile.Append( new DbLine( ptA, ptB ) );
			dbProfile.Append( new DbArc( ptB, ptC, pcA, Const.CW ) );
			dbProfile.Append( new DbLine( ptC, ptD ) );
			dbProfile.Append( new DbArc( ptD, ptA, pcB, Const.CW ) );
			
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

