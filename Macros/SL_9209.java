/*
var [ fodder | nop | Outer Circle| 0 ]
var [ CenRad | dbl | Radius | 0 ]
var [ fodder | nop | Inner Circle | 0 ]
var [ CenRad2 | dbl | Radius | 0 ]
var [ CenPt | c2d | Outer Circle Center | 0 ]
var [ CenPt_x | dbl | Center X | 0 ]
var [ CenPt_y | dbl | Center Y | 0]
var [ fodder | nop| Right Notch | 0 ]
var [ TabWid | dbl | tab width | 0 ]
var [ fodder | nop| Corner Radius | 0 ]
var [ CornerRad | dbl | Corner Radius | 0 ]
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


public class SL_9209 implements WengMacro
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
			double xref, yref;
			double outerRad = VarSys.DblGet("CenRad");
			double innerRad = VarSys.DblGet("CenRad2");
			double cenX = VarSys.DblGet("CenPt_x");
			double cenY = VarSys.DblGet("CenPt_y");
			double tabWidth = VarSys.DblGet("TabWid");
			double CornerRad = VarSys.DblGet("CornerRad");
			double tabHalf = tabWidth/2;
			int type = VarSys.IntGet( "type" );
			double xp = VarSys.DblGet("RefPt_x");
			double yp = VarSys.DblGet("RefPt_y");

			xref = xp;
			yref = yp;

			int dir = VarSys.IntGet( "dir");

			Point origin = new Point( cenX, cenY, 0);



			DbArc outside = new DbArc(origin, outerRad, Const.CW);

			DbLine tabA = new DbLine((cenX - tabHalf), 0, 0, (cenX + tabHalf), 0 ,0);
			DbLine tabB = new DbLine(tabA.StartPt(), 90, cenY);
			DbLine tabC = new DbLine(tabA.EndPt(), 90, cenY);

			Point ptA = Solver.Intersect(outside, true, tabB,true,true);
			tabB.EndPt(ptA);

			Point ptB = Solver.Intersect(outside, true, tabC,true,true);
			tabC.EndPt(ptB);

			outside.EndPt(ptB);
			outside.StartPt(ptA);

			Point midLine = new Point(tabA.MidPt());
			Point obroundStart = new Point(tabB.StartPt());
			Point obroundEnd = new Point(tabC.StartPt());

			DbArc obroundRad = new DbArc(tabC.StartPt(), tabB.StartPt(), midLine, Const.CW);

			Point outsideCirMid = new Point(outside.MidPt());
			Point insideCirMid = new Point(obroundRad.MidPt());

			double profileMidY = ((cenY + tabWidth) / 2);

			DbArc inside = new DbArc(origin, innerRad, Const.CCW);

			Point profileMid = new Point( outsideCirMid.X(), profileMidY, 0);

			tabA.Delete();


			DbProfile Tab_Circle = Editor.Chain(tabB, false, Const.SMALL);

			Editor.Blend( tabB, outside, CornerRad, Const.CCW, Const.SMALL );
			Editor.Blend( tabC, outside, CornerRad, Const.CW, Const.SMALL );

			Selector.StateSave();
			Selector.All( false );
			Selector.Profile( true );
			Selector.Arc(true);
			Selector.Add(Tab_Circle);
			Selector.Add(inside);

			if ( type == 0 )
			{

				xref = ( xref - (origin.X() - outerRad));
				yref = ( yp + (tabWidth / 2));

			}
			else
			{

				xref = xp - cenX;
				yref = yp - (profileMid.Y());

			}

			Editor.Move( xref, yref, 0, 0);

			if ( dir == Const.CCW)
			{
				Tab_Circle.Reverse();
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

