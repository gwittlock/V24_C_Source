/*
var [ fodder | nop | OutSide Profile Major | 0. ]
var [ ArcDia | dbl | Major Dia. | 0. ]
var [ CenPt | c2d | Major Center Point | 0 ]
var [ CenPt_x | dbl | Major X Cen. | 0. ]
var [ CenPt_y | dbl | Major Y Cen. | 0. ]
var [ fodder | nop | OutSide Profile Minor | 0. ]
var [ ArcDia2 | dbl | Minor Dia. | 0. ]
var [ CenPt2 | c2d | Minor Center Point | 0 ]
var [ CenPt2_x | dbl | Minor X Cen. | 0. ]
var [ CenPt2_y | dbl | Minor Y Cen|0.]
var [ fodder | nop | Inside Cuts | 0. ]
var [ HoleDia | dbl | Major Hole Dia. |0]
var [ HoleDia2 | dbl | Minor Hole Dia. |0]
BEGIN_MACRO
*/


import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;
import Weng.Math.*;


public class SL_9202 implements WengMacro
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
			Point MajorCen, MinorCen, TopLineStart, TopLineEnd, BtmLineStart, BtmLineEnd;

			double major_dia = VarSys.DblGet("ArcDia", 0.);
			double major_dia_x = VarSys.DblGet("CenPt_x", 0.);
			double major_dia_y = VarSys.DblGet("CenPt_y", 0.);
			double minor_dia = VarSys.DblGet("ArcDia2", 0.);
			double minor_dia_x = VarSys.DblGet("CenPt2_x", 0.);
			double minor_dia_y = VarSys.DblGet("CenPt2_y", 0.);
			double major_hole_dia = VarSys.DblGet("HoleDia");
			double minor_hole_dia = VarSys.DblGet("HoleDia2");
			double major_rad = major_dia/2;
			double minor_rad = minor_dia/2;
			double major_hole_rad = major_hole_dia / 2;
			double minor_hole_rad = minor_hole_dia / 2;

			MajorCen = new Point(major_dia_x, major_dia_y, 0);
			MinorCen = new Point(minor_dia_x, minor_dia_y, 0);

			DbArc dbMajorArc = new DbArc(MajorCen, major_dia/2, 290, 60, -1);
			DbArc dbMinorArc = new DbArc(MinorCen, minor_dia/2, 60, 290, -1);

			TopLineStart = new Point();
			TopLineEnd = new Point();

			Solver.LineTT(dbMajorArc, true, dbMinorArc, false, TopLineStart, TopLineEnd);
			DbLine dbLineA = new DbLine(TopLineStart, TopLineEnd);

			BtmLineStart = new Point();
			BtmLineEnd = new Point();

			Solver.LineTT(dbMinorArc, true, dbMajorArc, false, BtmLineStart, BtmLineEnd);
			DbLine dbLineB = new DbLine(BtmLineStart, BtmLineEnd);


			dbMajorArc.StartPt(BtmLineEnd);
			dbMajorArc.EndPt(TopLineStart);

			dbMinorArc.StartPt(TopLineEnd);
			dbMinorArc.EndPt(BtmLineStart);

			DbArc dbArcHoleMaj = new DbArc(MajorCen, major_hole_rad, Const.CCW );
			DbArc dbArcHoleMin = new DbArc(MinorCen, minor_hole_rad, Const.CCW );

		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}
}

