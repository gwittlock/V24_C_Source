/*
var [ fodder | nop | Hat Shape| 0 ]
var [ ProfLen | dbl | Width | 0 ]
var [ ProfWid | dbl | Height | 0 ]
var [ CornerRad | dbl | Corner Radius | 0 ]
var [ dir | combo | Direction | 0 | #0;CW |#1;CCW ]
var [ fodder | nop| Left Notch | 0 ]
var [ LegLen | dbl | Width | 0 ]
var [ LegWid | dbl | height | 0 ]
var [ fodder | nop| Right Notch | 0 ]
var [ LegLen2 | dbl | Width | 0 ]
var [ LegWid2 | dbl | height | 0 ]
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


public class SL_9210 implements WengMacro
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
			double x_width = VarSys.DblGet("ProfLen");
			double y_height = VarSys.DblGet("ProfWid");
			double l_width = VarSys.DblGet("LegLen");
			double l_height = VarSys.DblGet("LegWid");
			double r_width = VarSys.DblGet("LegLen2");
			double r_height = VarSys.DblGet("LegWid2");
			double cornerRad = VarSys.DblGet("CornerRad");

			int type = VarSys.IntGet( "type" );
			double xp = VarSys.DblGet("RefPt_x");
			double yp = VarSys.DblGet("RefPt_y");

			xref = xp;
			yref = yp;

			int dir = VarSys.IntGet( "dir");

			Point ptA = new Point( x_width, 0,0);
			Point ptB = new Point( 0,0,0);
			Point ptC = new Point( 0, (y_height - l_height), 0);
			Point ptD = new Point( l_width, ptC.Y(), 0);
			Point ptE = new Point( ptD.X(), y_height, 0);
			Point ptF = new Point( (x_width - r_width), ptE.Y(), 0);
			Point ptG = new Point( ptF.X(), y_height- r_height, 0);
			Point ptH = new Point( x_width, ptG.Y(), 0);
			Point ptJ = new Point( ptH.X(), 0, 0);


			DbLine lineA = new DbLine(ptA, ptB);
			DbLine lineB = new DbLine(ptB, ptC);
			DbLine lineC = new DbLine(ptC, ptD);
			DbLine lineD = new DbLine(ptD, ptE);
			DbLine lineE = new DbLine(ptE, ptF);
			DbLine lineF = new DbLine(ptF, ptG);
			DbLine lineG = new DbLine(ptG, ptH);
			DbLine lineH = new DbLine(ptH, ptJ);

			DbProfile Hat = Editor.Chain(lineA, false, Const.SMALL);

			if(cornerRad != 0)
			{

			Editor.Blend( lineA, lineB, cornerRad, Const.CW, Const.SMALL );
			Editor.Blend( lineB, lineC, cornerRad, Const.CW, Const.SMALL );
			Editor.Blend( lineC, lineD, cornerRad, Const.CCW, Const.SMALL );
			Editor.Blend( lineD, lineE, cornerRad, Const.CW, Const.SMALL );
			Editor.Blend( lineE, lineF, cornerRad, Const.CW, Const.SMALL );
			Editor.Blend( lineF, lineG, cornerRad, Const.CCW, Const.SMALL );
			Editor.Blend( lineG, lineH, cornerRad, Const.CW, Const.SMALL );
			Editor.Blend( lineH, lineA, cornerRad, Const.CW, Const.SMALL );
			}

			Selector.StateSave();
			Selector.All( false );
			Selector.Profile( true );
			Selector.Arc(true);
			Selector.Add(Hat);


			if ( type == 0 )
			{

				xref = xp;
				yref = yp;

			}
			else
			{

				xref = xp - (x_width / 2);
				yref = yp - (y_height / 2);

			}

			Editor.Move( xref, yref, 0, 0);

			if ( dir == Const.CCW)
			{
				Hat.Reverse();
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

