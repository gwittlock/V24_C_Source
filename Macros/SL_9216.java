/*
var [ fodder | nop | User Defined Shape Using 8 Points | 0 ]
var [ CornerRad | dbl | Corner radius|0.]
var [ dir | combo | Direction | 0 | #0;CW |#1;CCW ]
var [ ps | c2d | Point 1 Location | 0 ]
var [ ps_x | dbl | Reference Point X | 0]
var [ ps_y | dbl | Reference Point Y | 0]
var [ ps2 | c2d | Point 2 Location | 0 ]
var [ ps2_x | dbl | Reference Point X | 0]
var [ ps2_y | dbl | Reference Point Y | 0]
var [ ps3 | c2d | Point 3 Location | 0 ]
var [ ps3_x | dbl | Reference Point X | 0]
var [ ps3_y | dbl | Reference Point Y | 0]
var [ ps4 | c2d | Point 4 Location | 0 ]
var [ ps4_x | dbl | Reference Point X | 0]
var [ ps4_y | dbl | Reference Point Y | 0]
var [ ps5 | c2d | Point 5 Location | 0 ]
var [ ps5_x | dbl | Reference Point X | 0]
var [ ps5_y | dbl | Reference Point Y | 0]
var [ ps6 | c2d | Point 6 Location | 0 ]
var [ ps6_x | dbl | Reference Point X | 0]
var [ ps6_y | dbl | Reference Point Y | 0]
var [ ps7 | c2d | Point 7 Location | 0 ]
var [ ps7_x | dbl | Reference Point X | 0]
var [ ps7_y | dbl | Reference Point Y | 0]
var [ ps8 | c2d | Point 8 Location | 0 ]
var [ ps8_x | dbl | Reference Point X | 0]
var [ ps8_y | dbl | Reference Point Y | 0]
var [ fodder | nop | Reference Point | 0. ]
var [ type|combo|Reference Point Type| 0 | #0;Lower Left Corner|#1;Center]
var [ RefPt | c2d | Reference Point Location| 0 ]
var [ RefPt_x |dbl | Reference Point X | 0. ]
var [ RefPt_y |dbl | Reference Point Y | 0. ]
BEGIN_MACRO
*/
import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;
import Weng.Math.*;


public class SL_9216 implements WengMacro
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
			double psX = VarSys.DblGet("ps_X");
			double psY = VarSys.DblGet("ps_Y");
			double psX2 = VarSys.DblGet("ps2_X");
			double psY2 = VarSys.DblGet("ps2_Y");
			double psX3 = VarSys.DblGet("ps3_X");
			double psY3 = VarSys.DblGet("ps3_Y");
			double psX4 = VarSys.DblGet("ps4_X");
			double psY4 = VarSys.DblGet("ps4_Y");
			double psX5 = VarSys.DblGet("ps5_X");
			double psY5 = VarSys.DblGet("ps5_Y");
			double psX6 = VarSys.DblGet("ps6_X");
			double psY6 = VarSys.DblGet("ps6_Y");
			double psX7 = VarSys.DblGet("ps7_X");
			double psY7 = VarSys.DblGet("ps7_Y");
			double psX8 = VarSys.DblGet("ps8_X");
			double psY8 = VarSys.DblGet("ps8_Y");
			int dir = VarSys.IntGet( "dir");
			int type = VarSys.IntGet( "type" );
			double xref = VarSys.DblGet( "RefPt_x" );
			double yref = VarSys.DblGet( "RefPt_y" );
			double m_rad = VarSys.DblGet("CornerRad");

			DbProfile User_Shape = new DbProfile();

			Point pt1 = new Point(psX, psY, 0);
			Point pt2 = new Point(psX2, psY2, 0);
			Point pt3 = new Point(psX3, psY3, 0);
			Point pt4 = new Point(psX4, psY4, 0);
			Point pt5 = new Point(psX5, psY5, 0);
			Point pt6 = new Point(psX6, psY6, 0);
			Point pt7 = new Point(psX7, psY7, 0);
			Point pt8 = new Point(psX8, psY8, 0);


			User_Shape.Append( new DbLine( pt1, pt2 ) );
			User_Shape.Append(new DbLine( pt2, pt3 ) );
			User_Shape.Append(new DbLine( pt3, pt4 ) );
			User_Shape.Append(new DbLine( pt4, pt5 ) );
			User_Shape.Append(new DbLine( pt5, pt6 ) );
			User_Shape.Append(new DbLine( pt6, pt7 ) );
			User_Shape.Append(new DbLine( pt7, pt8 ) );
			User_Shape.Append(new DbLine( pt8, pt1 ) );

			if(m_rad > 0)
			{
				int indxA = 0;

				while (indxA < User_Shape.Count())
				{
					int indxB = indxA + 1;
					if (indxB == User_Shape.Count())
						indxB = 0;

					DbCurve curveA = DbCurve.DbCurve( User_Shape.Get(indxA) );
					DbCurve curveB = DbCurve.DbCurve( User_Shape.Get(indxB) );

					if( m_rad > 0)
					{
						Editor.Blend( curveA, curveB, m_rad, Const.CW, Const.SMALL );
					}

						++indxA;

					++indxA;
				}
			}

			dir = ((dir == 0) ? Const.CW : Const.CCW);


			Selector.StateSave();
			Selector.All( false );
			Selector.Profile( true );
			Selector.Add(User_Shape);

			if ( type == 0 )
			{
				xref = xref;
				yref = yref;

			}
			else
			{
				xref = xref - (pt8.X() / 2);
				yref = yref - (pt5.Y() / 2);

			}

			Editor.Move( xref, yref, 0, 0);

			if ( dir == Const.CCW)
			{
				User_Shape.Reverse();
			}


			Selector.Flush();
			Selector.StateRestore();


		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}
}

