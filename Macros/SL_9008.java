/*
var [ fodder | nop | Rectangle | 0. ]
var [ ProfLen | dbl | Length | 0. ]
var [ ProfWid | dbl | Width | 0. ]
var [ Orient | dbl | Orientation | 0. ]
var [ CornerRad | dbl | Corner radius|0.]
var [ fodder | nop | Reference Location | 0. ]
var [ type|combo|Reference Point Type| 0 | #0;Lower Left Corner|#1;Center]
var [ RefPt | c2d | Reference Point | 0 ]
var [ RefPt_x | dbl | Reference Point X | 0.0]
var [ RefPt_y | dbl | Reference Point Y | 0.0]
var [ fodder | nop | Grid pattern | 0. ]
var [ HoleDIa | dbl |Hole Diameter | 0]
var [ CenPt | c2d | First Hole Center Point | 0 ]
var [ CenPt_x  |dbl | Center X | 0]
var [ CenPt_y  |dbl | Center Y | 0]
var [ spacing_x | dbl | X Spacing |0 ]
var [ spacing_y | dbl | Y Spacing |0]
var [ qty_x | int | Number of Columns | 0 ]
var [ qty_y | int | Number of Rows | 0]
BEGIN_MACRO
*/

import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;


public class SL_9008 implements WengMacro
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
			type = VarSys.IntGet( "type" );

			dir = ( Const.CW);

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

			DbFeature gridHoles = null;

			double GP_Dia = VarSys.DblGet("HoleDia");
			double FirstX = VarSys.DblGet("CenPt_x");
			double FirstY = VarSys.DblGet("CenPt_y");
			double GP_Xspc = VarSys.DblGet("spacing_x");
			double GP_Yspc = VarSys.DblGet("spacing_y");
			int GP_Cols = VarSys.IntGet("qty_x");
			int GP_Rows = VarSys.IntGet("qty_y");

			gridHoles = GridHolesCreate( origin, FirstX, FirstY, GP_Cols, GP_Rows, GP_Xspc, GP_Yspc, GP_Dia / 2 );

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

	static private DbFeature GridHolesCreate(
		Point origin, double stX, double stY, int cols, int rows, double xSpace, double ySpace, double rad )
	{
		DbFeature gridHoles = new DbFeature();
		if (gridHoles != null)
		{
			double xo = origin.X();
			double yo = origin.Y();
			double zo = origin.Z();
			int Xindx, Yindx;

			Point pc = new Point( (xo+stX), (yo+stY), zo );

			for(Yindx = 0; Yindx < rows; ++Yindx)
			{


				for(Xindx = 0; Xindx < cols; ++Xindx)
				{

					DbArc hole = new DbArc( pc, rad, Const.CCW );
					gridHoles.Append( hole );

					pc.X(pc.X() + xSpace);

				}

				pc.X(xo+stX);
				pc.Y(pc.Y() + ySpace);

			}

		}

		return gridHoles;
	}



	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Data declarations.
	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=


	static private double xc;
	static private double yc;
	static private double dx;
	static private double dy;
	static private double orient;
	static private double xref;
	static private double yref;
	static private double m_rad;
	static private int dir;
	static private int type;
	static private int	idA;
	static private int idB;
	static private int idC;
	static private int idD;

}
