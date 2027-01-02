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
var [ fodder | nop | Bottom Holes | 0 ]
var [ DoBottom | combo | Include Bottom Holes | 0 | #0;False |#1;True ]
var [ CenRad2 | dbl | Radius | 0 ]
var [ CenPt2_x  | dbl | Center X | 0 ]
var [ CenPt2_y  | dbl | Center Y |0 ]
BEGIN_MACRO
*/


import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;
import Weng.Math.*;


public class SL_9212 implements WengMacro
{
	// This method is called via the Regenerate button.
	public void main()
	{
		try
		{
			double horz_leg = VarSys.DblGet( "ProfLen" , 0.) ;
			double vert_leg = VarSys.DblGet( "ProfWid" , 0.);
			double ll_x = VarSys.DblGet("RefPt_x", 0.);
			double ll_y = VarSys.DblGet("RefPt_y", 0.);
			double corn_rad = VarSys.DblGet("CornerRad", 0);
			int type = VarSys.IntGet( "type" );
			int dohole = VarSys.IntGet("DoBottom", 0);
			double top_rad  = VarSys.DblGet("CenRad");
			double top_rad_y = VarSys.DblGet("CenPt_y");
			double top_rad_x = horz_leg / 2;
			double short_leg = (horz_leg - (top_rad * 2)) / 2;
			double return_leg = vert_leg - top_rad_y;
			double xref = 0;
			double yref = 0;

			Point dbPoint, pt1, pt2, pt3, pt4, pt5, pt6, pt7, pt8, pt9, cir_start, cir_end, intersect1;
			Point cenC, cenD;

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

			Selector.StateSave();
			Selector.Profile( true );
			Selector.Arc( true );
			Selector.Add( dbProfileA );


			if( dohole == 1)
			{
				double btm_hole_rad = VarSys.DblGet("CenRad2", 0);
				double btm_hole_X = VarSys.DblGet("CenPt2_x", 0);
				double btm_hole_Y = VarSys.DblGet("CenPt2_y", 0);

				cenC = new Point( btm_hole_X,  btm_hole_Y, 0);

				cenD = new Point( horz_leg - btm_hole_X, cenC.Y(), 0);

				DbArc dbArc2 = new DbArc(cenC, btm_hole_rad, Const.CCW);
				DbArc dbArc3 = new DbArc(cenD, btm_hole_rad, Const.CCW);

				Selector.Add(dbArc2);
				Selector.Add(dbArc3);

			}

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

			Editor.Move( xref, yref, 0, 0 );
			Selector.StateRestore();


		}

		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}

	}

	private static DbProfile dbProfileA = null;
	private static DbProfile dbProfileB = null;

}
