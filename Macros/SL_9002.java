/*
var [ fodder | nop | Rectangle | 0 ]
var [ ProfLen | dbl | Length | 3]
var [ ProfWid | dbl | Width | 1.0]
var [ dir | combo | Direction | 0 | #0;CW | #1;CCW]
var [ CornerRad | dbl | Corner Radius | 0]
var [ Orient | dbl | Orientation | 0.0]
var [ fodder | nop | Reference Location | 0 ]
var [ type | combo | Reference Point Type | 0 | #0;Lower Left Corner | #1;Center]
var [ RefPt | c2d | Reference Point | 0 ]
var [ RefPt_x | dbl | Reference Point X | 0.0]
var [ RefPt_y | dbl | Reference Point Y | 0.0]
var [ fodder | nop | Inside Circle | 0 ]
var [ CenRad | dbl | Radius | 0]
var [ CenPt | c2d | Insdie Circle Center Point | 0 ]
var [ CenPt_x | dbl | X Cen. | 0 ]
var [ CenPt_y | dbl | Y Cen. | 0 ]
BEGIN_MACRO
*/


import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;

//This macro creates a Rectangle with or without Radius corners. A negative value for the
//corner radius will produce a concave corner. It also creates a hole in each of the corners
//And it creates a center hole if so desired
public class SL_9002 implements WengMacro
{

	public void main()
	{
		Execute();
	}


	// This method is called via the Regenerate button.
	static public void Execute()
	{
		Msg.DiagnosticsEnable( true );
		try
		{
			// TODO: You really should validate *all* parameters
			// before allowing any entities to be created.

			double xdim = VarSys.DblGet( "ProfLen", 0. );
			double ydim = VarSys.DblGet( "ProfWid", 0. );
			double orient = VarSys.DblGet( "Orient", 0. );
			double xref = VarSys.DblGet( "RefPt_x", 0. );
			double yref = VarSys.DblGet( "RefPt_y", 0. );
			int type = VarSys.IntGet( "type", 0 );
			double cenX = VarSys.DblGet("CenPt_x", 0.);
			double cenY = VarSys.DblGet("CenPt_y", 0.);
			double cornerRad = VarSys.DblGet("CornerRad");

			int dir = VarSys.IntGet("dir", 0);
			dir = ((dir == 0) ? Const.CW : Const.CCW);

			if ( type == 0 )
			{
				xc = xref;
				yc = yref;

				arcX = cenX + xref;
				arcY = cenY + yref;

			}
			else
			{
				xc = xref - (xdim / 2);
				yc = yref - (ydim / 2);

				arcX =  xc + (xdim/2);
				arcY = yc + (ydim/2);



			}

			Point origin = new Point( xc, yc, 0. );

			// REVIEW: weng java doc
			DbProfile rect = Shape.Rectangle( origin, xdim, ydim, cornerRad, dir );

			DbArc circle = null;

			double arcRad = VarSys.DblGet("CenRad", 0.);

			if (arcRad > Const.SMALL)
			{
				Point ArcCen = new Point(arcX, arcY, 0);
				circle = new DbArc( ArcCen, arcRad, Const.CCW );
			}


			if (Math.abs(orient) > Const.SMALL)
			{
				Selector.StateSave();
				Selector.All( false );
				Selector.Line(true);
				Selector.Arc(true);
				Selector.Profile( true );
				Selector.Feature( true );

				if (rect != null)
					Selector.Add( rect );

				if (circle != null)
					Selector.Add( circle );

				Editor.Rotate( xref, yref, orient, 0 );

				Selector.Flush();
				Selector.StateRestore();
			}
		}


		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}


	static private double xc;
	static private double yc;
	static private double dx;
	static private double dy;
	static private double arcX;
	static private double arcY;
	static private double ll_x;
	static private double ll_y;
}




