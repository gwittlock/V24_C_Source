/*
var [ fodder | nop | Polygon | 0. ]
var [cnt| int | Number of Sides | 3 ]
var[ CenRad| dbl | Circumscribed Radius |1.0 ]
var [ dir | combo | Direction | 0 | #0;CW |#1;CCW ]
var [ RefPt | c2d | Center Point Location| 0 ]
var [ RefPt_x |dbl | Center X | 0. ]
var [ RefPt_y |dbl | Center Y | 0. ]
BEGIN_MACRO
*/
import Weng.System.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.Modeler.*;


public class SL_9215 implements WengMacro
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
			double radius = VarSys.DblGet("CenRad" );
			double xc = VarSys.DblGet("RefPt_x" );
			double yc = VarSys.DblGet("RefPt_y" );
			int nsides = VarSys.IntGet("cnt" );
			int dir = VarSys.IntGet( "dir");

			dir = ((dir == 0) ? Const.CW : Const.CCW);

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

				if ( dir == Const.CW)
				{
					dbProfile.Reverse();
				}
			}
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}
}

