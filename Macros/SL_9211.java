/*
var [ fodder | nop | OutSide Profile | 0. ]
var [ ProfLen | dbl | Width | 0. ]
var [ ProfWid | dbl | Height | 0. ]
var [ CenRad | dbl | Radius | 0.]
var [ CenPt_y | dbl| Radius Y Cen. | 0.]
var [ CornerRad | dbl | Corner radius|0.]
var [ fodder | nop | Reference Point | 0. ]
var [ type|combo|Reference Point Type| 0 | #0;Lower Left Corner|#1;Center]
var [ RefPt | c2d | Reference Point Location| 0 ]
var [ RefPt_x |dbl | Reference Point X | 0. ]
var [ RefPt_y |dbl | Reference Point Y | 0. ]
var [ fodder | nop | Bottom Slot | 0 ]
var [ DoBottom | combo | Include Bottom Slot | 0 | #0;False |#1;True ]
var [ ProfLen2| dbl | Length | 0]
var [ ProfWid2|dbl|Width|0]
var [ Orient|dbl|Orientation|0.0]
var [ RefPt2_x|dbl|X Center|0.0]
var [ RefPt2_y|dbl|Y Center|0.0]
BEGIN_MACRO
*/


import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;
import Weng.Math.*;


public class SL_9211 implements WengMacro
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
			double vert_leg = VarSys.DblGet( "ProfWid" , 0.);
			//double rad_y = VarSys.DblGet("CenPt_y");
			double ll_x = VarSys.DblGet("RefPt_x", 0.);
			double ll_y = VarSys.DblGet("RefPt_y", 0.);
			double corn_rad = VarSys.DblGet("CornerRad", 0);
			int dohole = VarSys.IntGet("DoBottom", 0);
			int type = VarSys.IntGet( "type" );
			double top_rad  = VarSys.DblGet("CenRad");
			double top_rad_y = VarSys.DblGet("CenPt_y");
			double xc = VarSys.DblGet( "RefPt2_x" );
			double yc = VarSys.DblGet( "RefPt2_y" );

			double top_rad_x = horz_leg / 2;

			double short_leg = (horz_leg - (top_rad * 2)) / 2;
			double return_leg = vert_leg - top_rad_y;

			double xref = 0;
			double yref = 0;
			double slotX = 0;
			double slotY = 0;



			Point dbPoint, pt1, pt2, pt3, pt4, pt5, pt6, pt7, pt8, pt9, cir_start, cir_end, intersect1;

			pt1 = new Point( horz_leg, vert_leg, 0);
			pt2 = new Point( horz_leg, 0, 0);
			pt3 = new Point( 0, 0, 0);
			pt4 = new Point( 0, vert_leg, 0);

			pt5 = new Point( short_leg, vert_leg, 0);

			pt9 = new Point( (horz_leg /2 ), top_rad_y, 0);

			if( top_rad_y > vert_leg)
			{
				Point intTemp = new Point(pt5.X() + top_rad/2, pt5.Y(), 0);

				DbArc dbArcfoo = new DbArc(pt9, top_rad, 160, 270, Const.CCW);
				DbLine dbLinefoo= new DbLine(pt4, intTemp);

				intersect1 = Solver.Intersect( dbLinefoo, false,dbArcfoo, true, true );
				short_leg = intersect1.X();

				pt5.X(short_leg);

				dbArcfoo.Delete();
				dbLinefoo.Delete();
			}

			pt6 = new Point( short_leg, (vert_leg -return_leg), 0);
			pt7 = new Point( (horz_leg - short_leg), (vert_leg -return_leg), 0);

			pt8 = new Point( (horz_leg - short_leg), vert_leg, 0);

			DbLine dbLineA = new DbLine(pt1, pt2);
			DbLine dbLineB = new DbLine(pt2, pt3);
			DbLine dbLineC = new DbLine(pt3, pt4);
			DbLine dbLineD = new DbLine(pt4, pt5);

			cir_start = new Point(pt5);
			cir_end = new Point(pt8);


			if(top_rad_y > vert_leg)
			{
				DbArc dbArcA = new DbArc(cir_start, cir_end, pt9, Const.CCW);
				DbLine dbLineG = new DbLine(pt8, pt1);
			}
			else
			{

				DbLine dbLineE = new DbLine(pt5, pt6);
				DbArc dbArcA = new DbArc(pt6, pt7, pt9, Const.CCW);
				DbLine dbLineF= new DbLine(pt7, pt8);
				DbLine dbLineG = new DbLine(pt8, pt1);
			}

			dbProfileA = Editor.Chain( dbLineB, true, Const.SMALL );

			Editor.Blend( dbLineA, dbLineB, corn_rad, Const.CW, Const.SMALL );
			Editor.Blend( dbLineB, dbLineC, corn_rad, Const.CW, Const.SMALL );

			if ( type == 0 )
			{
				xref = ll_x;
				yref = ll_y;
			}
			else
			{
				xref = ll_x - (horz_leg / 2);
				yref = ll_y - ( vert_leg / 2);


			}

			if( dohole == 1)
			{

				 dbProfileB = DoSlot( xc, yc );
			}

			Selector.StateSave();
			Selector.Profile( true );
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
	static private DbProfile DoSlot( double xc, double yc)
	{
			double dx = VarSys.DblGet( "ProfLen2" ) / 2;
			double dy  = VarSys.DblGet( "ProfWid2" ) / 2;
			double orient = VarSys.DblGet( "Orient" );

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
			Selector.Profile( true );
			Selector.Add( dbProfileB );

			Editor.Rotate( xc, yc, orient, 0 );

			Selector.StateRestore();

			return dbProfileB;
	}

	private static DbProfile dbProfileA = null;
	private static DbProfile dbProfileB = null;

}
