/*
var [ fodder | nop | U Shape with Tabs| 0 ]
var [ ProfLen | dbl | Width | 0]
var [ CenRad | dbl | Outer Radius | 0 ]
var [ CenRad2 | dbl | Inner Radius | 0]
var [ LegWid | dbl | Tab Height | 0]
var [ CornerRad | dbl | Corner radius|0.]
var [ dir | combo | Direction | 0 | #0;CW |#1;CCW ]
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


public class SL_9207 implements WengMacro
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
			double width = VarSys.DblGet("ProfLEn");
			double OuterRad = VarSys.DblGet("CenRad");
			double InnerRad = VarSys.DblGet("CenRad2");
			double tabHeight = VarSys.DblGet("LegWid");
			int dir = VarSys.IntGet( "dir");
			int type = VarSys.IntGet( "type" );
			double xref = VarSys.DblGet( "RefPt_x" );
			double yref = VarSys.DblGet( "RefPt_y" );
			double cornerRad = VarSys.DblGet("CornerRad");

			dir = ((dir == 0) ? Const.CW : Const.CCW);
			Point arcCen = new Point( 0, 0, 0);
			Point ll_corn = new Point( -(width/2), 0, 0);
			Point ul_corn = new Point( ll_corn.X(), tabHeight, 0);
			Point ur_corn = new Point( 0, tabHeight, 0);

			DbArc innerArc = new DbArc( arcCen, InnerRad, 180, 0, Const.CW);
			DbArc outerArc = new DbArc( arcCen, OuterRad, 180, 0, Const.CW);
			DbLine LineA = new DbLine( arcCen, ll_corn);

			DbLine LineB = new DbLine( ll_corn, ul_corn);
			DbLine LineC = new DbLine( ul_corn, ur_corn );

			Point ptA = Solver.Intersect(innerArc, false, LineC, true ,true);
			Point ptB = Solver.Intersect(outerArc, false, LineC, true ,true);
			Point ptC = new Point( ptA.X(), 0, 0);

			DbLine LineD = new DbLine(ptA, ptC);

			innerArc.StartPt(ptA);
			outerArc.StartPt(ptB);
			LineC.EndPt(ptB);
			LineA.StartPt(ptC);

			Point lr_corn = new Point(( width/2), 0, 0);
			Point ru_corn = new Point( lr_corn.X(), tabHeight, 0);
			Point rul_corn = new Point(0, ru_corn.Y(), 0);

			DbLine LineE = new DbLine(arcCen, lr_corn);
			DbLine LineF = new DbLine(LineE.EndPt(), ru_corn);
			DbLine LineG = new DbLine( ru_corn, rul_corn);

			Point ptD = Solver.Intersect(innerArc, true, LineG, true ,true);
			Point ptE = Solver.Intersect(outerArc, true, LineG, true ,true);
			Point ptF = new Point( ptD.X(), 0, 0);

			innerArc.EndPt(ptD);
			outerArc.EndPt(ptE);
			LineE.StartPt(ptF);
			LineG.EndPt(ptE);

			DbLine LineH = new DbLine(ptD, ptF);

			DbProfile Full_U_Shape = Editor.Chain(LineB, false, Const.SMALL);

			Editor.Blend( LineA, LineB, cornerRad, Const.CW, Const.SMALL );
			Editor.Blend( LineB, LineC, cornerRad, Const.CW, Const.SMALL );
			Editor.Blend( LineC, outerArc, cornerRad, Const.CCW, Const.SMALL );
			Editor.Blend( LineD, innerArc, cornerRad, Const.CW, Const.SMALL );
			Editor.Blend( LineD, LineA, cornerRad, Const.CW, Const.SMALL );
			Editor.Blend( outerArc, LineG, cornerRad, Const.CCW, Const.SMALL );
			Editor.Blend( LineG, LineF, cornerRad, Const.CW, Const.SMALL );
			Editor.Blend( LineF, LineE, cornerRad, Const.CW, Const.SMALL );
			Editor.Blend( LineE, LineH, cornerRad, Const.CW, Const.SMALL );
			Editor.Blend( LineH, innerArc, cornerRad, Const.CCW, Const.SMALL );

			//DbProfile Full_U_Shape = Editor.Chain(LineB, false, Const.SMALL);

			Selector.StateSave();
			Selector.All( false );
			Selector.Profile( true );
			Selector.Add(Full_U_Shape);

			if ( type == 0 )
			{
				xref = xref + (width/2);
				yref = yref;

			}
			else
			{
				xref = xref;
				yref = yref;

			}

			Editor.Move( xref, yref, 0, 0);

			if ( dir == Const.CCW)
			{
				Full_U_Shape.Reverse();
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

