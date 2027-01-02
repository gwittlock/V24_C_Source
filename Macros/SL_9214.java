/*
var [ fodder | nop | OutSide Profile | 0. ]
var [ ProfLen | dbl | Width | 0. ]
var [ LegWid | dbl | Leg | 0. ]
var [ CenRad | dbl | Radius | 0. ]
var [ CenPt_y | dbl | Radius Center Y | 0. ]
var [ CornerRad | dbl | Corner radius|0.]
var [ fodder | nop | Reference Point | 0. ]
var [ type|combo|Reference Point Type| 0 | #0;Lower Left Corner|#1;Center]
var [ RefPt | c2d | Reference Point Location| 0 ]
var [ RefPt_x |dbl | Reference Point X | 0. ]
var [ RefPt_y |dbl | Reference Point Y | 0. ]
var [ fodder | nop | Upper Hole | 0 ]
var [ CenRad2 | dbl | Radius | 0. ]
var [ fodder | nop | Bottom Slot | 0 ]
var [ DoBottom | combo | Include Bottom Slot | 0 | #0;False |#1;True ]
var [ ProfLen2| dbl | Length | 0]
var [ ProfWid2| dbl | Width | 0]
var [ Orient | dbl | Orientation | 0.0]
var [ CenPt2_x | dbl | X Center | 0.0 ]
var [ CenPt2_y | dbl | Y Center | 0.0 ]
BEGIN_MACRO
*/


import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;
import Weng.Math.*;


public class SL_9214 implements WengMacro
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
			double horz_leg = VarSys.DblGet( "ProfLen" , 0.) ;
			double vert_leg = VarSys.DblGet( "LegWid" , 0.);
			double top_rad = VarSys.DblGet( "CenRad" , 0.);
			double top_rad_x = horz_leg / 2;
			double top_rad_y = VarSys.DblGet("CenPt_y", 0.);
			double ll_x = VarSys.DblGet("RefPt_x", 0.);
			double ll_y = VarSys.DblGet("RefPt_y", 0.);
			double corn_rad = VarSys.DblGet("CornerRad", 0);
			double circle_rad = VarSys.DblGet("CenRad2", 0);
			int dohole = VarSys.IntGet("DoBottom", 0);
			int type = VarSys.IntGet( "type" );
			double xref = 0;
			double yref = 0;


			Point dbPoint;
			Point cenA, cenB, cenC, cenD, ang_line_start, ang_line_end;

			DbLine dbLineA = new DbLine(horz_leg, vert_leg, 0, horz_leg, 0, 0);

			DbLine dbLineB = new DbLine( horz_leg, 0, 0, 0, 0, 0);

			DbLine dbLineC = new DbLine( 0, 0, 0, 0, vert_leg, 0);

			dbPoint = new Point( top_rad_x, top_rad_y, 0);

			cenA = new Point(top_rad_x, top_rad_y, 0);

			DbArc dbTopArc = new DbArc(cenA, top_rad, 190, 350, -1);

			ang_line_start = new Point();


			Solver.LineST(dbLineC.StartPt(),dbTopArc,false,ang_line_start);
			DbLine dbLineD = new DbLine(ang_line_start,dbLineC.EndPt());


			ang_line_end = new Point();

			Solver.LineST(dbLineA.StartPt(),dbTopArc,true,ang_line_end);
			DbLine dbLineE = new DbLine(ang_line_end,dbLineA.StartPt());

			dbTopArc.StartPt(ang_line_start);
			dbTopArc.EndPt(ang_line_end);

			Editor.Blend( dbLineA, dbLineB, corn_rad, Const.CW, Const.SMALL );
			Editor.Blend( dbLineB, dbLineC, corn_rad, Const.CW, Const.SMALL );

			dbProfileA = Editor.Chain( dbLineB, true, Const.SMALL );

			DbArc dbTopCircle = new DbArc(cenA, circle_rad, Const.CW);

 			//Msg.Display("The do Hole is " + dohole);

			if( dohole == 1)
			{
				dbProfileB = DoSlot();
			}

			if ( type == 0 )
			{
				xref = ll_x;
				yref = ll_y;
			}
			else
			{
				xref = (ll_x - (horz_leg / 2));
				yref = (ll_y - (( top_rad_y + top_rad) / 2));


			}

			Selector.StateSave();
			Selector.Profile( true );
			Selector.Arc(true);
			Selector.Add( dbTopCircle);
			Selector.Add( dbProfileA );
			Selector.Add( dbProfileB);

			if(dbProfileB != null)
			{
				Selector.Add(dbProfileB);
			}

			Editor.Move(xref, yref, 0, 0);

			Selector.StateRestore();


		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}

	static private DbProfile DoSlot()
	{
			double dx = VarSys.DblGet( "ProfLen2" ) / 2;
			double dy  = VarSys.DblGet( "ProfWid2" ) / 2;
			double orient = VarSys.DblGet( "Orient" );
			double xc = VarSys.DblGet( "CenPt2_x" );
			double yc = VarSys.DblGet( "CenPt2_y" );

			Point ptA = new Point( (xc - dx + dy), (yc + dy), 0. );
			Point ptB = new Point( (xc + dx - dy), (yc + dy), 0. );
			Point ptC = new Point( (xc + dx - dy), (yc - dy), 0. );
			Point ptD = new Point( (xc - dx + dy), (yc - dy), 0. );
			Point pcA = new Point( (xc + dx - dy), yc, 0. );
			Point pcB = new Point( (xc - dx + dy), yc, 0. );


			DbProfile dbProfileB = new DbProfile();
			dbProfileB.Append( new DbLine( ptA, ptB ) );
			dbProfileB.Append( new DbArc( ptB, ptC, pcA, Const.CW ) );
			dbProfileB.Append( new DbLine( ptC, ptD ) );
			dbProfileB.Append( new DbArc( ptD, ptA, pcB, Const.CW ) );
			dbProfileB.Reverse();

			Selector.StateSave();
			Selector.All( true );
			Selector.Add( dbProfileB );
			Editor.Rotate( xc, yc, orient, 0 );
			Selector.StateRestore();

			return dbProfileB;
	}

	private static DbProfile dbProfileA = null;
	private static DbProfile dbProfileB = null;
}

