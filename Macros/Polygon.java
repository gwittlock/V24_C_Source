
// mac.nsides|int|Number of Sides|3
// mac.radius|dbl|Circumscribed Radius|1.0
// mac.xc|dbl|X Center|0.0
// mac.yc|dbl|Y Center|0.0

import Weng.System.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.Modeler.*;


public class Polygon implements WengMacro
{
	// This method is called via the Regenerate button.
	public void main()
	{
		try
		{
			double radius = Model.DoubleGet( "mac.radius" );
			double xc = Model.DoubleGet( "mac.xc" );
			double yc = Model.DoubleGet( "mac.yc" );
			int nsides = Model.IntGet( "mac.nsides" );
			
			if (nsides < 3)
			{
				Msg.Display( "Number of Sides must be greater-than-or-equal to 3." );
			}
			else
			{
				DbProfile dbProfile;
				DbLine dbLine;
				UnitVec2d tan;
				double deg;
				int indx;
				
				Point [] pts = new Point[ nsides+1 ];
				
				double delta = Const.TWOPI / ((double) nsides);
				
				for (indx = 0; indx < nsides; ++indx)
				{
					double xp = xc + (radius * Math.cos( indx * delta ));
					double yp = yc + (radius * Math.sin( indx * delta ));
					
					pts[indx] = new Point( xp, yp, 0. );
				}
				
				pts[nsides] = pts[0];
				
				dbProfile = new DbProfile();
				for (indx = 0; indx < nsides; ++indx)
				{
					dbLine = new DbLine( pts[indx], pts[indx+1] );
					dbProfile.Append( dbLine );
				}
				
				dbLine = DbLine.DbLine( dbProfile.Get(0) );
				tan = dbLine.StartTan();
				deg = tan.Radians() * Const.RAD2DEG;
				
				Selector.StateSave();
				Selector.All( true );
				Selector.Add( dbProfile );
				
				Editor.Rotate( xc, yc, -deg, 0 );
				
				Selector.StateRestore();
			}
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}
}

