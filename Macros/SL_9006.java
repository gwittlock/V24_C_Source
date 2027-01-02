/*
var [ fodder | nop | Rectangle | 0. ]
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
var [ fodder | nop | Inside Rectangle | 0 ]
var [ ProfLen2 | dbl | Length | 0 ]
var [ ProfWid2 | dbl | Width | 0 ]
var [ CornerRad2 | dbl | Rad | 0 ]
var [ fodder | nop | Corner Holes | 0 ]
var [ DoBottom | combo | Include Corner Holes | 0 | #0;False |#1;True ]
var [ CenRad | dbl | Radius | 0 ]
var [ CenPt | c2d | First Hole Center Point | 0 ]
var [ CenPt_x  | dbl | Center X | 0 ]
var [ CenPt_y  | dbl | Center Y |0 ]

BEGIN_MACRO
*/

import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;

//This macro creates a Rectangle with or without Radius corners. A negative value for the
//corner radius will produce a concave corner. It also creates a hole in each of the corners
//it aslo creates a rectangle in the center
public class SL_9006 implements WengMacro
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
			int dohole = VarSys.IntGet("DoBottom", 0);
			IRRad = VarSys.DblGet("CornerRad2", 0);

			IRlength = VarSys.DblGet("ProfLen2",0);
			IRwidth = VarSys.DblGet("ProfWid2",0);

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

			ll_corner = new Point(xc, yc, 0);

			Point origin = new Point( xc, yc, 0);
			DbProfile rect = Shape.Rectangle( origin, dx, dy, m_rad, dir );


			DbFeature cornerHoles = null;
			if( dohole == 1)
			{

				btmRad = VarSys.DblGet("CenRad", 0);
				btmX = VarSys.DblGet("CenPt_x", 0);
				btmY = VarSys.DblGet("CenPt_y", 0);

				cornerHoles = CornerHolesCreate(ll_corner, dx, dy, btmX, btmY, btmRad);
			}


			DbProfile IRrect = null;
			if(IRwidth >= 0)
			{

				double TempX, TempY;

				TempX = (dx- IRlength) / 2;

				TempY = (dy -IRwidth) / 2;

				Point IRorigin = new Point( xc + TempX, yc + TempY, 0);

				IRrect = Shape.Rectangle( IRorigin, IRlength, IRwidth, IRRad, dir );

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

				if(IRrect != null)
					Selector.Add(IRrect);

				if (cornerHoles != null)
					Selector.Add( cornerHoles );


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

	// Where 'origin' is lower-left corner of rectangle
	//       'xdim' is x-dimension of rectangle
	//       'ydim' is y-dimension of rectangle
	//       'dx' is offset from rectangle corner
	//       'dy' is offset from rectangle corner
	//       'rad' is hole radius
	static private DbFeature CornerHolesCreate(
		Point origin, double xdim, double ydim, double dx, double dy, double rad )
	{
		DbFeature cornerHoles = new DbFeature();
		if (cornerHoles != null)
		{
			double xo = origin.X();
			double yo = origin.Y();
			double zo = origin.Z();

			Point pc = new Point( (xo+dx), (yo+dy), zo );
			DbArc hole = new DbArc( pc, rad, Const.CCW );
			cornerHoles.Append( hole );

			pc = new Point( (xo+dx), (yo+ydim-dy), zo );
			hole = new DbArc( pc, rad, Const.CCW );
			cornerHoles.Append( hole );

			pc = new Point( (xo+xdim-dx), (yo+ydim-dy), zo );
			hole = new DbArc( pc, rad, Const.CCW );
			cornerHoles.Append( hole );

			pc = new Point( (xo+xdim-dx), (yo+dy), zo );
			hole = new DbArc( pc, rad, Const.CCW );
			cornerHoles.Append( hole );
		}

		return cornerHoles;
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
	static private double IRlength;
	static private double IRwidth;
	static private double IRRad;
	static private double btmX;
	static private double btmY;
	static private double btmRad;
	static private Point ll_corner;
	static private int dir;
	static private int type;
	static private int	idA;
	static private int idB;
	static private int idC;
	private int idD;

}
