
// mac.dx|dbl|Length|3
// mac.dy|dbl|Width|1.0
// mac.orient|dbl|Orientation|0.0
// mac.type|combo|Reference Point Type|Lower Left Corner|Center
// mac.xp|dbl|Reference Point X|0.0
// mac.yp|dbl|Reference Point Y|0.0

import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;


public class Rectangle implements WengMacro
{
	// This method is called via the Regenerate button.
	public void main()
	{
		try
		{
			double xc, yc;

			double dx = Model.DoubleGet( "mac.dx" ) / 2;
			double dy  = Model.DoubleGet( "mac.dy" ) / 2;
			double orient = Model.DoubleGet( "mac.orient" );
			String type = Model.StringGet( "mac.type" );
			double xref = Model.DoubleGet( "mac.xp" );
			double yref = Model.DoubleGet( "mac.yp" );

			//Msg.Display("The Type Is " + type);

			if ( type.equalsIgnoreCase( "Lower Left Corner" ) )
			{
				xc = xref + dx;
				yc = yref + dy;
			}
			else
			{
				xc = xref;
				yc = yref;
			}

			//Msg.Display ( "The xref is " + xref + " and the yref is " + yref );
			//Msg.Display ( "The dx is " + dx + " and the dy is " + dy );
			//Msg.Display ( "The xc is " + xc + " and the yc is " + yc );

			Point ptA = new Point( (xc - dx), (yc + dy), 0. );
			Point ptB = new Point( (xc + dx), (yc + dy), 0. );
			Point ptC = new Point( (xc + dx), (yc - dy), 0. );
			Point ptD = new Point( (xc - dx), (yc - dy), 0. );

			DbProfile dbProfile = new DbProfile();
			dbProfile.Append( new DbLine( ptA, ptB ) );
			dbProfile.Append( new DbLine( ptB, ptC ) );
			dbProfile.Append( new DbLine( ptC, ptD ) );
			dbProfile.Append( new DbLine( ptD, ptA ) );

			Selector.StateSave();
			Selector.All( true );
			Selector.Add( dbProfile );
			Editor.Rotate( xref, yref, orient, 0 );
			Selector.StateRestore();
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}
}

