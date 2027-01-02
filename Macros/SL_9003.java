/*
var [ fodder | nop | Outside Rectangle | 0. ]
var [ ProfLen | dbl | Length | 0. ]
var [ ProfWid | dbl | Width | 0. ]
var [ Orient | dbl | Orientation | 0. ]
var [ CornerRad | dbl | Corner radius|0.]
var [ dir | combo | Direction | 0 | #0;CW |#1;CCW ]
var [ fodder | nop | Reference Location | 0. ]
var [ type|combo|Reference Point Type| 0 | #0;Lower Left Corner|#1;Center]
var [ RefPt | c2d | Reference Point | 0 ]
var [ RefPt_x |dbl | Reference Point X | 0. ]
var [ RefPt_y |dbl | Reference Point Y | 0. ]
var [ fodder | nop | Inside Rectangle | 0. ]
var [ ProfLen2 | dbl | Length | 0. ]
var [ ProfWid2 | dbl | Width | 0. ]
var [ Orient2 | dbl | Orientation | 0. ]
var [ CornerRad2 | dbl | Corner radius|0.]
var [ dir2 | combo | Direction | 0 | #0;CW |#1;CCW ]
var [ fodder | nop | Reference Location | 0. ]
var [ type2|combo|Reference Point Type| 0 | #0;Lower Left Corner|#1;Center]
var [ RefPt2 | c2d | Reference Point | 0 ]
var [ RefPt2_x |dbl | Reference Point X | 0. ]
var [ RefPt2_y |dbl | Reference Point Y | 0. ]
BEGIN_MACRO
*/

import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;

//This macro creates a Rectangle with or without Radius corners. A negative value for the
//corner radius will produce a concave corner
public class SL_9003 implements WengMacro
{
	public void main()
	{
		Execute();
	}

	// This method is called via the Regenerate button.
	static public void Execute()
	{
		try
		{
			DoOutsideRect();
			DoInsideRect();
		}


		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}

	}




	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Data declarations.
	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=

static private void DoOutsideRect()
{
			dx = VarSys.DblGet( "ProfLen" );
			dy  = VarSys.DblGet( "ProfWid" );
			orient = VarSys.DblGet( "Orient" );
			xref = VarSys.DblGet( "RefPt_x" );
			yref = VarSys.DblGet( "RefPt_y" );
			m_rad = VarSys.DblGet( "CornerRad");
			dir = VarSys.IntGet( "dir");
			type = VarSys.IntGet( "type" );

			dir = ((dir == 0) ? Const.CW : Const.CCW);


			if ( type == 0 )
			{
				xc = xref;
				yc = yref;

			}
			else
			{
				xc = xref - (dx / 2);
				yc = yref - (dy / 2);

			}

			origin = new Point( xc, yc, 0);

			DbProfile rect = Shape.Rectangle( origin, dx, dy, m_rad, dir );

			if (Math.abs(orient) > Const.SMALL)
			{
				Selector.StateSave();
				Selector.All( false );
				Selector.Profile( true );

				if (rect != null)
					Selector.Add( rect );

				Editor.Rotate( xref, yref, orient, 0 );

				Selector.Flush();
				Selector.StateRestore();
			}

}

static private void DoInsideRect()
{
			dx2 = VarSys.DblGet( "ProfLen2" );
			dy2  = VarSys.DblGet( "ProfWid2" );
			orient2 = VarSys.DblGet( "Orient2" );
			xref2 = VarSys.DblGet( "RefPt2_x" );
			yref2 = VarSys.DblGet( "RefPt2_y" );
			m_rad2 = VarSys.DblGet( "CornerRad2");
			dir2 = VarSys.IntGet( "dir2");
			type2 = VarSys.IntGet( "type2" );

			dir2 = ((dir2 == 0) ? Const.CW : Const.CCW);



			if ( type2 == 0 )
			{

				xc2 = xref2 + origin.X();
				yc2 = yref2 + origin.Y();

			}
			else
			{

				xc2 = xref2 - (dx2 / 2) + origin.X();
				yc2 = yref2 - (dy2 / 2) + origin.Y();
			}

			origin2 = new Point( xc2, yc2, 0);

			DbProfile rect2 = Shape.Rectangle( origin2, dx2, dy2, m_rad2, dir2 );

			if (Math.abs(orient2) > Const.SMALL)
			{
				Selector.StateSave();
				Selector.All( false );
				Selector.Profile( true );

				if (rect2 != null)
					Selector.Add( rect2 );

				Editor.Rotate( xref2, yref2, orient2, 0 );

				Selector.Flush();
				Selector.StateRestore();
			}

}
	static 	private double xc;
	static 	private double yc;
	static 	private double dx;
	static 	private double dy;
	static 	private double orient;
	static 	private double xref;
	static 	private double yref;
	static 	private double m_rad;
	static 	private int dir;
	static 	private int type;
	static 	private double xc2;
	static 	private double yc2;
	static 	private double dx2;
	static 	private double dy2;
	static 	private double orient2;
	static 	private double xref2;
	static 	private double yref2;
	static 	private double m_rad2;
	static 	private int dir2;
	static 	private int type2;
	static  private Point origin;
	static  private Point origin2;

}
