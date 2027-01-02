/*
var [ fodder | nop | Double D Shape | 0 ]
var [ CenRad | dbl | Diameter | 3]
var [ ProfWid | dbl | Width | 1.0]
var [ orient | dbl | Orientation | 0.0]
var [ dir | combo | Direction | 0 | #0;CW | #1;CCW]
var [ fodder | nop | Center Location | 0 ]
var [ RefPt_x | dbl | X Center | 0.0]
var [ RefPt_Y | dbl | Y Center | 0.0]
BEGIN_MACRO
*/

import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;


public class SL_9113 implements WengMacro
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
			double rad = VarSys.DblGet("Cenrad" ) / 2;
			double dy  = VarSys.DblGet("ProfWid" ) / 2;
			double dx  = Math.sqrt( (rad * rad) - (dy * dy) );

			double orient = VarSys.DblGet("orient" );
			double xc = VarSys.DblGet("RefPt_x" );
			double yc = VarSys.DblGet("RefPt_Y" );

			int dir = VarSys.IntGet("dir", 0);
			dir = ((dir == 0) ? Const.CW : Const.CCW);


			Point ptA = new Point( (xc - dx), (yc + dy), 0. );
			Point ptB = new Point( (xc + dx), (yc + dy), 0. );
			Point ptC = new Point( (xc + dx), (yc - dy), 0. );
			Point ptD = new Point( (xc - dx), (yc - dy), 0. );
			Point pc  = new Point( xc, yc, 0. );

			DbProfile dbProfile = new DbProfile();
			dbProfile.Append( new DbLine( ptA, ptB ) );
			dbProfile.Append( new DbArc( ptB, ptC, pc, Const.CW ) );
			dbProfile.Append( new DbLine( ptC, ptD ) );
			dbProfile.Append( new DbArc( ptD, ptA, pc, Const.CW ) );

			Selector.StateSave();
			Selector.All( true );
			Selector.Add( dbProfile );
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

