/*
var [ fodder | nop | Rectangle | 0. ]
var [ ProfLen | dbl | Length | 0. ]
var [ ProfWid | dbl | Width | 0. ]
var [ Orient | dbl | Orientation | 0. ]
var [ CornerRad | dbl | Corner radius|0.]
var [ dir | combo | Direction | 0 | #0;CW |#1;CCW ]
var [ fodder | nop | Reference Point | 0. ]
var [ type|combo|Reference Point Type| 0 | #0;Lower Left Corner|#1;Center]
var [ RefPt | c2d | Reference Point | 0 ]
var [ RefPt_x |dbl | Reference Point X | 0. ]
var [ RefPt_y |dbl | Reference Point Y | 0. ]
BEGIN_MACRO
*/

import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;

//This macro creates a Rectangle with or without Radius corners. A negative value for the
//corner radius will produce a concave corner
public class SL_9001 implements WengMacro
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

			Point origin = new Point( xc, yc, 0);
			//DoNormalRect( orgin, dx, dy, m_rad, dir);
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


		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}

	}




	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Data declarations.
	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=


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
	static 	private int	idA;
	static 	private int idB;
	static 	private int idC;
	static 	private int idD;

}
