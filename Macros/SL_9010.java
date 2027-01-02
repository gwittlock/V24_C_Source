/*
var [ fodder | nop | Rectangle  With Chamfer| 0 ]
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
var [ fodder | nop | Chamfer |0. ]
var [ m_chamfer1 |dbl | Angle | 0. ]
var [ m_offset1 |dbl | Setback| 0. ]
BEGIN_MACRO
*/

import Weng.System.*;
import Weng.Modeler.*;
import Weng.Geometry.*;


//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=

public class SL_9010 implements WengMacro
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
		DbLine chamfer = null;

		Point origin = new Point( xc, yc, 0);

		DbProfile rect = Shape.Rectangle( origin, dx, dy, 0, -1 );
		int indx, count = rect.Count();

		//m_chamfer1 = 45.;
		//m_offset1 = 2.0;

		int indxA = 0;
		int indxB = 1;
		int indxC = 2;
		int indxD = 3;

		DbProfile dbProfileA = new DbProfile();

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


			//solve for the upper right corner
			okay = Solver.Chamfer( curveB, curveC, radians,
								m_offset1, onseg, ps, pe, solnEnds );

			if ( okay )
			{
				chamfer = Editor.Chamfer(
							curveC, false, pe.X(), pe.Y(),
							curveB, true,  ps.X(), ps.Y() );
          	}

			//solve for the lower right corner
			okay = Solver.Chamfer( curveD, curveC, radians,
								m_offset1, onseg, ps, pe, solnEnds );

			if ( okay )
			{
				chamfer = Editor.Chamfer(
							curveD, false, ps.X(), ps.Y(),
							curveC, true,  pe.X(), pe.Y() );
          	}

			//solver for the lower left corner
			okay = Solver.Chamfer( curveD, curveA, radians,
								m_offset1, onseg, ps, pe, solnEnds );

			if ( okay )
			{
				chamfer = Editor.Chamfer(
							curveA, false, pe.X(), pe.Y(),
							curveD, true,  ps.X(), ps.Y() );
          	}

          	dbProfileA = Editor.Chain(curveA, false, Const.SMALL);
		}
			if(m_rad > 0)
			{
				indxA = 0;

				while (indxA < dbProfileA.Count())
				{
					indxB = indxA + 1;
					if (indxB == dbProfileA.Count())
						indxB = 0;

					DbCurve curveE = DbCurve.DbCurve( dbProfileA.Get(indxA) );
					DbCurve curveF = DbCurve.DbCurve( dbProfileA.Get(indxB) );

					Editor.Blend( curveE, curveF, m_rad, Const.CW, Const.SMALL );

						++indxA;

					++indxA;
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

			if (rect != null)
				Selector.Add( rect );
			Editor.Rotate( xref, yref, orient, 0 );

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
	static 	private double m_chamfer1;
	static 	private double m_offset1;
	static 	private int dir;
	static 	private int type;
	static 	private int	idA;
	static 	private int idB;
	static 	private int idC;
	static 	private int idD;


}