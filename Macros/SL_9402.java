/*
var [ fodder | nop | Obround/Slot | 0 ]
var [ ProfLen | dbl| Length | 3 ]
var [ ProfWid | dbl | Width | 1.0 ]
var [ Orient | dbl | Orientation | 0.0 ]
var [ dir | combo | Direction | 0 | #0;CW | #1;CCW]
var [ CenPt | c2d | Left Hole | 0 ]
var [ CenPt_x | dbl | Center X | 0 ]
var [ CenPt_y | dbl | Center Y | 0 ]
var [ CenRad | dbl | Radius | 0 ]
var [ CenPt2 | c2d | Right Hole | 0 ]
var [ CenPt2_x | dbl | Center X | 0 ]
var [ CenPt2_y | dbl | Center Y | 0 ]
var [ CenRad2 | dbl | Radius | 0 ]
var [ fodder | nop | Reference Point | 0. ]
var [ type|combo|Reference Point Type| 0 | #0;Lower Left Corner|#1;Center]
var [ RefPt | c2d | Reference Point | 0 ]
var [ RefPt_x |dbl | Reference Point X | 0. ]
var [ RefPt_y |dbl | Reference Point Y | 0. ]
BEGIN_MACRO
*/
import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;


public class SL_9402 implements WengMacro
{
	public void main()
	{
		Execute();
	}

	// This method is called via the Regenerate button.
	static public void Execute()
	{
		try
		{
			double dx = VarSys.DblGet( "ProfLen" );
			double dy  = VarSys.DblGet( "ProfWid" );
			double orient = VarSys.DblGet( "Orient" );
			double xp = VarSys.DblGet( "RefPt_x" );
			double yp = VarSys.DblGet( "RefPt_y" );
			double cenX = VarSys.DblGet( "CenPt_x" );
			double cenY = VarSys.DblGet( "CenPt_y" );
			double rad = VarSys.DblGet( "CenRad" );
			double cenX1 = VarSys.DblGet( "CenPt2_x" );
			double cenY1 = VarSys.DblGet( "CenPt2_y" );
			double rad2 = VarSys.DblGet( "CenRad2" );
			int type = VarSys.IntGet( "type" );
			int dir = VarSys.IntGet("dir");
			double xc = dx / 2;
			double yc = dy / 2;

			DbArc dbArcLeft = null;
			DbArc dbArcRight = null;

			dir = ((dir == 0) ? Const.CW : Const.CCW);

			Point ptA = new Point( dx - yc, 0, 0. );
			Point ptB = new Point( (dy / 2), 0, 0. );
			Point ptC = new Point( (dy / 2), dy , 0. );
			Point ptD = new Point( dx - yc, dy, 0. );
			Point pcA = new Point( ( dy / 2 ), yc, 0. );
			Point pcB = new Point( dx - yc, yc, 0. );

			DbProfile dbProfile = new DbProfile();
			dbProfile.Append( new DbLine( ptA, ptB ) );
			dbProfile.Append( new DbArc( ptB, ptC, pcA, Const.CW ) );
			dbProfile.Append( new DbLine( ptC, ptD ) );
			dbProfile.Append( new DbArc( ptD, ptA, pcB, Const.CW ) );

			if( rad > 0)
			{
					Point dbLeftArcCen = new Point(cenX, cenY, 0);
					dbArcLeft = new  DbArc( dbLeftArcCen, rad, Const.CCW);
			}

			if( rad2 > 0)
			{
					Point dbRightArcCen = new Point(cenX1, cenY1, 0);
					dbArcRight = new  DbArc( dbRightArcCen, rad2, Const.CCW);

			}

			if ( type == 0 )
			{
				xc = xp;
				yc = yp;

			}
			else
			{
				xc = xp - xc;
				yc = yp - (dy / 2);
			}

			Selector.StateSave();
			Selector.Profile( true );
			Selector.Arc(true);
			Selector.Add( dbProfile );

			if( dbArcLeft != null) Selector.Add(dbArcLeft);
			if(dbArcRight != null) Selector.Add(dbArcRight);

			Editor.Move( xc, yc, 0, 0);

			Editor.Rotate( xc, yc, orient, 0 );


			Selector.StateRestore();

			if(dir == 1)
			{
				dbProfile.Reverse();
			}

		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}
}

