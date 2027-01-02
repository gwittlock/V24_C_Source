/*
var [ fodder | nop | L Shape | 0 ]
var [ ProfLen | dbl | Height | 0]
var [ ProfWid | dbl | Width | 0]
var [ ProfLen2 | dbl | Horizontal Leg Width | 0]
var [ ProfWid2 | dbl | Vertical Leg width | 0 ]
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


public class SL_9203 implements WengMacro
{
	// This method is called via the Regenerate button.


/*
  __________
 |	  C		|
 |			|
 |			|
 |B		   D|
 |			|_______
 |			    E	|
 |					|F
 |__________________|
 		A
*/
	public void main()
	{
		Execute();
	}

	// This method is called via the Regenerate button.
	static public void Execute()
	{
		try
		{
			double height = VarSys.DblGet("ProfLen");
			double width = VarSys.DblGet("ProfWid");
			double horzLegW = VarSys.DblGet("ProfLen2");
			double vertLegW = VarSys.DblGet("ProfWid2");
			int dir = VarSys.IntGet( "dir");
			int type = VarSys.IntGet( "type" );
			double xref = VarSys.DblGet( "RefPt_x" );
			double yref = VarSys.DblGet( "RefPt_y" );
			double cornerRad = VarSys.DblGet("CornerRad");

			dir = ((dir == 0) ? Const.CW : Const.CCW);

			DbLine LineA = new DbLine(width,0,0, 0,0,0);
			DbLine LineB = new DbLine(0,0,0,0,height,0);
			DbLine LineC = new DbLine(0,height,0, horzLegW,height,0);
			DbLine LineD = new DbLine(horzLegW, height, 0, horzLegW, vertLegW, 0);
			DbLine LineE = new DbLine(horzLegW, vertLegW,0, width, vertLegW,0);
			DbLine LineF = new DbLine(width, vertLegW, 0, width, 0, 0);

			Editor.Blend( LineA, LineB, cornerRad, Const.CW, Const.SMALL );
			Editor.Blend( LineB, LineC, cornerRad, Const.CW, Const.SMALL );
			Editor.Blend( LineC, LineD, cornerRad, Const.CW, Const.SMALL );
			Editor.Blend( LineD, LineE, cornerRad, Const.CCW, Const.SMALL );
			Editor.Blend( LineE, LineF, cornerRad, Const.CW, Const.SMALL );
			Editor.Blend( LineF, LineA, cornerRad, Const.CW, Const.SMALL );


			DbProfile L_Shape = Editor.Chain(LineF, false, Const.SMALL);

			Selector.StateSave();
			Selector.All( false );
			Selector.Profile( true );
			Selector.Add(L_Shape);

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
				L_Shape.Reverse();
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

