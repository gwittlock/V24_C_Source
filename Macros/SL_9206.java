/*
var [ fodder | nop |Full U Shape | 0 ]
var [ ProfWid | dbl | Height | 0]
var [ ProfLen | dbl | Width | 0]
var [ LegWid | dbl | Leg Width | 0]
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


public class SL_9206 implements WengMacro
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
			int dir = VarSys.IntGet( "dir");
			int type = VarSys.IntGet( "type" );
			double xref = VarSys.DblGet( "RefPt_x" );
			double yref = VarSys.DblGet( "RefPt_y" );
			double cornerRad = VarSys.DblGet("CornerRad");

			double btmRad = ( width / 2);
			double innerRad = ( (width - ( Leftleg * 2)) / 2);
			dir = ((dir == 0) ? Const.CW : Const.CCW);

			Point ptA = new Point( 0, btmRad, 0);
			Point ptB = new Point( 0, height, 0);
			Point ptC = new Point( (ptB.X() + Leftleg), ptB.Y(), 0);
			Point ptD = new Point( ptC.X(), btmRad, 0);
			Point ptE = new Point( (width - Leftleg),btmRad, 0);
			Point ptF = new Point( (width - Leftleg), height, 0);
			Point ptG = new Point( width, height, 0);
			Point ptH = new Point( width, btmRad, 0);
			Point arcCen = new Point( ( width / 2), btmRad, 0);


			DbLine LineB = new DbLine(ptA, ptB);
			DbLine LineC = new DbLine(ptB, ptC);
			DbLine LineD = new DbLine(ptC, ptD);
			DbLine LineF = new DbLine(ptE, ptF);
			DbLine LineG = new DbLine(ptF, ptG);
			DbLine LineH = new DbLine(ptG, ptH);
			DbArc btmArc = new DbArc(ptH, ptA, arcCen, Const.CW);
			DbArc innerArc = new DbArc( arcCen, innerRad, 0, 180, Const.CW);

			Editor.Blend( LineB, LineC, cornerRad, Const.CW, Const.SMALL );
			Editor.Blend( LineC, LineD, cornerRad, Const.CW, Const.SMALL );
			Editor.Blend( LineF, LineG, cornerRad, Const.CW, Const.SMALL );
			Editor.Blend( LineG, LineH, cornerRad, Const.CW, Const.SMALL );


			DbProfile Full_U_Shape = Editor.Chain(LineB, false, Const.SMALL);

			Selector.StateSave();
			Selector.All( false );
			Selector.Profile( true );
			Selector.Add(Full_U_Shape);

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

