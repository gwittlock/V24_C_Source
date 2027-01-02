/*
var [ fodder | nop | Rectangle | 0. ]
var [ ProfLen | dbl | Length | 3]
var [ ProfWid | dbl | Width | 1.0]
var [ Orient | dbl | Orientation | 0. ]
var [ CornerRad | dbl | Corner radius|0.]
var [ dir | combo | Direction | 0 | #0;CW | #1;CCW]
var [ fodder | nop | Reference Location | 0. ]
var [ type|combo|Reference Point Type| 0 | #0;Lower Left Corner|#1;Center]
var [ RefPt | c2d | Reference Point | 0 ]
var [ RefPt_x | dbl | Reference Point X | 0.0]
var [ RefPt_y | dbl | Reference Point Y | 0.0]
var [ fodder | nop | Upper Left Corner | 0. ]
var [ m_chamfer1 |dbl | Angle | 0. ]
var [ m_offset1 |dbl | Setback| 0. ]
var [ fodder | nop | Upper Right Corner | 0. ]
var [ m_chamfer2 |dbl | Angle | 0. ]
var [ m_offset2 |dbl | Setback| 0. ]
var [ fodder | nop | Inside Circle | 0 ]
var [ cenRad | dbl | Radius | 0]
var [ CenPt | c2d | Inside Circle Center | 0 ]
var [ CenPt_x | dbl | X Cen. | 0 ]
var [ CenPt_y | dbl | Y Cen. | 0 ]
var [ fodder | nop | Corner Holes | 0 ]
var [ DoBottom | combo | Include Corner Holes | 0 | #0;False |#1;True ]
var [ CenRad2 | dbl | Radius | 0 ]
var [ CenPt2 | c2d | First Hole Center Point | 0 ]
var [ CenPt2_x  | dbl | Center X | 0 ]
var [ CenPt2_y  | dbl | Center Y |0 ]
BEGIN_MACRO
*/

import Weng.System.*;
import Weng.Modeler.*;
import Weng.Geometry.*;


//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=

public class SL_9013 implements WengMacro
{

	public void main()	{
		Execute();
	}

	static public void Execute()
	{
		try
		{
			RectangleCreate();

			//CounterCreate();
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}

	static private void RectangleCreate()
	{


			dx = VarSys.DblGet( "ProfLen" );
			dy  = VarSys.DblGet( "ProfWid" );
			orient = VarSys.DblGet( "Orient" );
			xref = VarSys.DblGet( "RefPt_x" );
			yref = VarSys.DblGet( "RefPt_y" );
			m_rad = VarSys.DblGet( "CornerRad");
			dir = VarSys.IntGet( "dir");
			type = VarSys.IntGet( "type" );
			m_chamfer1 = VarSys.DblGet("m_chamfer1");
			m_offset1 = VarSys.DblGet("m_offset1");
			m_chamfer2 = VarSys.DblGet("m_chamfer2");
			m_offset2 = VarSys.DblGet("m_offset2");
			double cenX = VarSys.DblGet("CenPt_x", 0.);
			double cenY = VarSys.DblGet("CenPt_y", 0.);

			boolean doCornerHoles = (VarSys.IntGet("DoBottom", 0) != 0);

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
				xc = xref - (dx / 2);
				yc = yref - (dy / 2);

				arcX = xc + cenX;
				arcY = yc + cenY;

			}
		DbLine chamfer = null;

		Point origin = new Point( xc, yc, 0);

		DbProfile rect = Shape.Rectangle( origin, dx, dy, m_rad, -1 );
		int indx, count = rect.Count();

		DbArc circle = null;

		double arcRad = VarSys.DblGet("cenRad", 0.);

		if (arcRad > Const.SMALL)
		{
			Point ArcCen = new Point(arcX, arcY, 0);
			circle = new DbArc( ArcCen, arcRad, Const.CCW );
		}

		DbFeature cornerHoles = null;
		if ( doCornerHoles )
		{
			double rad = VarSys.DblGet("CenRad2", 0);
			double xdim = VarSys.DblGet("CenPt2_x", 0);
			double ydim = VarSys.DblGet("CenPt2_y", 0);

			cornerHoles = CornerHolesCreate( origin, dx, dy, xdim, ydim, rad );
		}

		int indxA = 0;
		int indxB = 1;
		int indxC = 2;
		int indxD = 3;

		DbLine curveA = DbLine.DbLine(((DbEntity) rect.Get(indxA)) );
		DbLine curveB = DbLine.DbLine(((DbEntity) rect.Get(indxB)) );
		DbLine curveC = DbLine.DbLine(((DbEntity) rect.Get(indxC)) );
		DbLine curveD = DbLine.DbLine(((DbEntity) rect.Get(indxD)) );

		if ( (m_chamfer1 > Const.SMALL) &&
			 (m_chamfer1 < (90. - Const.SMALL)) &&
			 (m_offset1 > Const.SMALL) )
		{

			double radians = m_chamfer1 * Const.DEG2RAD;

			boolean onseg = false;

			Point ps = new Point();
			Point pe = new Point();

			boolean [] solnEnds = new boolean[2];

			solnEnds[0] = true;
			solnEnds[1] = false;


			//solver for the upper left corner
			boolean okay = Solver.Chamfer( curveB, curveA, radians,
								m_offset1, onseg, ps, pe, solnEnds );

			if ( okay )
			{
				chamfer = Editor.Chamfer(
							curveB, false, ps.X(), ps.Y(),
							curveA, true,  pe.X(), pe.Y() );
          	}

			radians = m_chamfer2 * Const.DEG2RAD;

			//solve for the upper right corner
			okay = Solver.Chamfer( curveC, curveB, radians,
								m_offset2, onseg, ps, pe, solnEnds );

			if ( okay )
			{
				chamfer = Editor.Chamfer(
							curveC, false, ps.X(), ps.Y(),
							curveB, true,  pe.X(), pe.Y() );
          	}
		}

		if (dir == 1)
		{
			rect.Reverse();
		}

		if (Math.abs(orient) > Const.SMALL)
		{
			Selector.StateSave();
			Selector.All( false );
			Selector.Profile( true );
			Selector.Arc(true);
			Selector.Feature( true );

			if (rect != null)
				Selector.Add( rect );

			if (cornerHoles != null)
				Selector.Add( cornerHoles );

			if (circle != null)
				Selector.Add( circle );


			Editor.Rotate( xref, yref, orient, 0 );

			Selector.Flush();
			Selector.StateRestore();
		}
	}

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

			//pc = new Point( (xo+dx), (yo+ydim-dy), zo );
			//hole = new DbArc( pc, rad, Const.CCW );
			//cornerHoles.Append( hole );

			//pc = new Point( (xo+xdim-dx), (yo+ydim-dy), zo );
			//hole = new DbArc( pc, rad, Const.CCW );
			//cornerHoles.Append( hole );

			pc = new Point( (xo+xdim-dx), (yo+dy), zo );
			hole = new DbArc( pc, rad, Const.CCW );
			cornerHoles.Append( hole );
		}

		return cornerHoles;
	}

	static 	private double xc;
	static 	private double yc;
	static 	private double dx;
	static 	private double dy;
	static 	private double orient;
	static 	private double xref;
	static 	private double yref;
	static 	private double m_rad;
	static 	private double m_chamfer1;
	static 	private double m_offset1;
	static 	private double m_chamfer2;
	static 	private double m_offset2;
	static 	private int dir;
	static 	private int type;
	static 	private int	idA;
	static 	private int idB;
	static 	private int idC;
	static 	private int idD;
	static 	private double xdim;
	static 	private double ydim;
	static  private double arcRad;
	static private double arcX;
	static private double arcY;



}