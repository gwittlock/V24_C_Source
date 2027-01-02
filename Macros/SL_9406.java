/*
var [ fodder | nop | 1 Staright Side Obround/Slot | 0 ]
var [ ProfLen | dbl| Length | 3 ]
var [ ProfWid | dbl | Width | 1.0 ]
var [ Orient | dbl | Orientation | 0.0 ]
var [ dir | combo | Direction | 0 | #0;CW | #1;CCW]
var [ fodder | nop | Inside Offeset | 0 ]
var [ offset | dbl | Offset | 0 ]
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


public class SL_9406 implements WengMacro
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
			double offset = VarSys.DblGet("offset");
			int type = VarSys.IntGet( "type" );
			int dir = VarSys.IntGet("dir");
			double xc = dx / 2;
			double yc = dy / 2;

			DbProfile offsetprof = null;

			dir = ((dir == 0) ? Const.CW : Const.CCW);

			Point ptA = new Point( dx - yc, 0, 0. );
			Point ptB = new Point( (0), 0, 0. );
			Point ptC = new Point( (0), dy , 0. );
			Point ptD = new Point( dx - yc, dy, 0. );
			Point pcA = new Point( ( dy / 2 ), yc, 0. );
			Point pcB = new Point( dx - yc, yc, 0. );

			DbProfile dbProfile = new DbProfile();
			dbProfile.Append( new DbLine( ptA, ptB ) );
			dbProfile.Append( new DbLine( ptB, ptC ) );
			dbProfile.Append( new DbLine( ptC, ptD ) );
			dbProfile.Append( new DbArc( ptD, ptA, pcB, Const.CW ) );

			if( offset > 0)
			{
				DbFeature results = dbProfile.Offset( Const.RIGHT, offset, 60, 0);
				offsetprof = DbProfile.DbProfile( results.Get(0) );
				results.BenignFlush();
				results.Delete();

				Selector.StateSave();
				Selector.All( true );
				Selector.Add( offsetprof );

				Editor.Rotate(( dx / 2), ( dy / 2), 180, 0);

				Selector.StateRestore();

				offsetprof.Reverse();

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
			Selector.All( true );
			Selector.Add( dbProfile );

			if( offsetprof != null) Selector.Add( offsetprof);

			Editor.Move( xc, yc, 0, 0);

			Editor.Rotate( xc, yc, orient, 0 );


			Selector.StateRestore();

			if(dir == 1)
			{
				dbProfile.Reverse();
				offsetprof.Reverse();
			}

		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}
}

