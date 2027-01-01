
// mac.dx|dbl|Delta X|3
// mac.dy|dbl|Delta Y|3
// mac.orient|dbl|Orientation|0.0
// mac.xcenter|dbl|X Center|0.0
// mac.ycenter|dbl|Y Center|0.0

import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;


public class Diamond implements WengMacro
{
	// This method is called via the Regenerate button.
	public void main()
	{
		try
		{
			double dx = Model.DoubleGet( "mac.dx" ) / 2;
			double dy  = Model.DoubleGet( "mac.dy" ) / 2;
			double orient = Model.DoubleGet( "mac.orient" );
			double xc = Model.DoubleGet( "mac.xcenter" );
			double yc = Model.DoubleGet( "mac.ycenter" );
			
			Point ptA = new Point( (xc - dx), yc, 0. );
			Point ptB = new Point( xc, (yc + dy), 0. );
			Point ptC = new Point( (xc + dx), yc, 0. );
			Point ptD = new Point( xc, (yc - dy), 0. );
			Point pc = new Point( xc, yc, 0. );
			
			DbProfile dbProfile = new DbProfile();
			dbProfile.Append( new DbLine( ptA, ptB ) );
			dbProfile.Append( new DbLine( ptB, ptC ) );
			dbProfile.Append( new DbLine( ptC, ptD ) );
			dbProfile.Append( new DbLine( ptD, ptA ) );
			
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

