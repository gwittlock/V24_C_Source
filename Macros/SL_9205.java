/*
var [ fodder | nop |Radius U Shape | 0 ]
var [ ProfWid | dbl | Height | 0]
var [ ProfLen | dbl | Width | 0]
var [ LegWid | dbl | Left Leg Width | 0]
var [ LegWid2 | dbl | Right Leg width | 0 ]
var [ LegDepth | dbl | Leg Depth | 0 ]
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


public class SL_9205 implements WengMacro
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
			double height = VarSys.DblGet("ProfWid");
			double width = VarSys.DblGet("ProfLen");
			double Leftleg = VarSys.DblGet("LegWid");
			double Rightleg = VarSys.DblGet("LegWid2");
			double LegDepth = VarSys.DblGet("LegDepth");
			int dir = VarSys.IntGet( "dir");
			int type = VarSys.IntGet( "type" );
			double xref = VarSys.DblGet( "RefPt_x" );
			double yref = VarSys.DblGet( "RefPt_y" );
			double cornerRad = VarSys.DblGet("CornerRad");

			double btmRad = ( width / 2);
			dir = ((dir == 0) ? Const.CW : Const.CCW);

/*
  __________			 ___________
 |	  C		|			|   G		|
 |			|			|			|
 |			|			|F			|H
 |B		   D|			|			|
 |			|___________|			|
 |			          E				|
 |									|
 |__________________________________|
 		A
*/
			Point ptA = new Point( 0, btmRad, 0);
			Point ptB = new Point( 0, height, 0);
			Point ptC = new Point( (ptB.X() + Leftleg), ptB.Y(), 0);
			Point ptD = new Point( ptC.X(), (height - LegDepth), 0);
			Point ptE = new Point( (width - Rightleg), ptD.Y(), 0);
			Point ptF = new Point( ptE.X(), height, 0);
			Point ptG = new Point( width, height, 0);
			Point ptH = new Point( width, btmRad, 0);
			Point arcCen = new Point( ( width / 2), btmRad, 0);

			//DbLine LineA = new DbLine(ptH, ptA);
			DbLine LineB = new DbLine(ptA, ptB);
			DbLine LineC = new DbLine(ptB, ptC);
			DbLine LineD = new DbLine(ptC, ptD);
			DbLine LineE = new DbLine(ptD, ptE);
			DbLine LineF = new DbLine(ptE, ptF);
			DbLine LineG = new DbLine(ptF, ptG);
			DbLine LineH = new DbLine(ptG, ptH);
			DbArc btmArc = new DbArc(ptH, ptA, arcCen, Const.CW);

			//Editor.Blend( LineA, LineB, cornerRad, Const.CW, Const.SMALL );
			Editor.Blend( LineB, LineC, cornerRad, Const.CW, Const.SMALL );
			Editor.Blend( LineC, LineD, cornerRad, Const.CW, Const.SMALL );
			Editor.Blend( LineD, LineE, cornerRad, Const.CCW, Const.SMALL );
			Editor.Blend( LineE, LineF, cornerRad, Const.CCW, Const.SMALL );
			Editor.Blend( LineF, LineG, cornerRad, Const.CW, Const.SMALL );
			Editor.Blend( LineG, LineH, cornerRad, Const.CW, Const.SMALL );
			//Editor.Blend( LineH, LineA, cornerRad, Const.CW, Const.SMALL );


			DbProfile U_Shape = Editor.Chain(LineF, false, Const.SMALL);

			Selector.StateSave();
			Selector.All( false );
			Selector.Profile( true );
			Selector.Add(U_Shape);

			if ( type == 0 )
			{
				xref = xref;
				yref = yref;

			}
			else
			{
				xref = xref - (width / 2);
				yref = yref - (height / 2);

			}

			Editor.Move( xref, yref, 0, 0);

			if ( dir == Const.CCW)
			{
				U_Shape.Reverse();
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

