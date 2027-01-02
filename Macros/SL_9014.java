/*
var [ fodder | nop | Rectangle | 0. ]
var [ ProfLen | dbl | Length | 3]
var [ ProfWid | dbl | Width | 1.0]
var [ Orient | dbl | Orientation | 0. ]
var [ CornerRad | dbl | Corner radius|0.]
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
var [ fodder | nop | Bottom Slot | 0 ]
var [ DoBottom | combo | Include Bottom Slot | 0 | #0;False |#1;True ]
var [ ProfLen2| dbl | Length | 0]
var [ ProfWid2|dbl|Width|0]
var [ Orient2|dbl|Orientation|0.0]
var [ RefPt2 | c2d | Slot Center Point | 0 ]
var [ RefPt2_x|dbl| Center X|0.0]
var [ RefPt2_y|dbl| Center Y|0.0]
BEGIN_MACRO
*/

import Weng.System.*;
import Weng.Modeler.*;
import Weng.Geometry.*;


//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=

public class SL_9014 implements WengMacro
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
			type = VarSys.IntGet( "type" );
			m_chamfer1 = VarSys.DblGet("m_chamfer1");
			m_offset1 = VarSys.DblGet("m_offset1");
			m_chamfer2 = VarSys.DblGet("m_chamfer2");
			m_offset2 = VarSys.DblGet("m_offset2");
			int dohole = VarSys.IntGet("DoBottom", 0);

			int			idA, idB, idC, idD;

			int dir = Const.CW;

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

		DbProfile rect = Shape.Rectangle( origin, dx, dy, m_rad, dir );
		int indx, count = rect.Count();

		int indxA = 0;
		int indxB = 1;
		int indxC = 2;
		int indxD = 3;

		DbLine curveA = DbLine.DbLine(((DbEntity) rect.Get(indxA)) );
		DbLine curveB = DbLine.DbLine(((DbEntity) rect.Get(indxB)) );
		DbLine curveC = DbLine.DbLine(((DbEntity) rect.Get(indxC)) );
		DbLine curveD = DbLine.DbLine(((DbEntity) rect.Get(indxD)) );

		DbProfile Slot = null;

		Point ptA = new Point( (xc - dx), (yc + dy), 0. );
		Point ptB = new Point( (xc + dx), (yc + dy), 0. );
		Point ptC = new Point( (xc + dx), (yc - dy), 0. );
		Point ptD = new Point( (xc ), (yc), 0. );

		if( dohole == 1)
		{
			Slot = SlotCreate(ptD);
		}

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


		if (Math.abs(orient) > Const.SMALL)
		{
			Selector.StateSave();
			Selector.All( false );
			Selector.Profile( true );

			if (rect != null)
				Selector.Add( rect );

			if (Slot != null)
				Selector.Add( Slot );

			Editor.Rotate( xref, yref, orient, 0 );

			Selector.Flush();
			Selector.StateRestore();
		}
	}
	static private DbProfile SlotCreate(Point offsetpt)
	{
			DbProfile Slot = new DbProfile();
			if (Slot != null)
			{
				double Slotlength = VarSys.DblGet( "ProfLen2" ) / 2;
				double Slotwidth  = VarSys.DblGet( "ProfWid2" ) / 2;
				double orient = VarSys.DblGet( "Orient2" );
				double Slotxcenter = VarSys.DblGet( "RefPt2_x" ) + offsetpt.X();
				double Slotycenter= VarSys.DblGet( "RefPt2_y" ) + offsetpt.Y();

				Point ptA = new Point( (Slotxcenter - Slotlength + Slotwidth), (Slotycenter + Slotwidth), 0. );
				Point ptB = new Point( (Slotxcenter + Slotlength - Slotwidth), (Slotycenter + Slotwidth), 0. );
				Point ptC = new Point( (Slotxcenter + Slotlength - Slotwidth), (Slotycenter - Slotwidth), 0. );
				Point ptD = new Point( (Slotxcenter - Slotlength + Slotwidth), (Slotycenter - Slotwidth), 0. );
				Point pcA = new Point( (Slotxcenter + Slotlength - Slotwidth), Slotycenter , 0. );
				Point pcB = new Point( (Slotxcenter - Slotlength + Slotwidth), Slotycenter, 0. );


				//DbProfile dbProfile = new DbProfile();

				Slot.Append( new DbLine( ptA, ptB ) );
				Slot.Append( new DbArc( ptB, ptC, pcA, Const.CW ) );
				Slot.Append( new DbLine( ptC, ptD ) );
				Slot.Append( new DbArc( ptD, ptA, pcB, Const.CW ) );
				Slot.Reverse();

				Selector.StateSave();
				Selector.Profile( true );
				Selector.Add( Slot );
				Editor.Rotate( Slotxcenter, Slotycenter, orient, 0 );
				Selector.StateRestore();

			}

			return Slot;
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


}