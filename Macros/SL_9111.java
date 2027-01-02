/*
var [ fodder | nop | Radius Circular Section | 0 ]
var [ CenRad | dbl | Outer Radius | 0]
var [ angle | dbl | Sweep Angle | 0]
var [ CenRad2 | dbl | Inner  Radius | 0]
var [ dir | combo | Direction | 0 | #0;CW |#1;CCW ]
var [ type|combo|Reference Point Type| 0 | #0;Lower Left Corner|#1;Center]
var [ RefPt | c2d | Reference Point | 0 ]
var [ RefPt_x |dbl | Reference Point X | 0. ]
var [ RefPt_y |dbl | Reference Point Y | 0. ]
BEGIN_MACRO
*/
import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;
import Weng.Math.*;


public class SL_9111 implements WengMacro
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
			double m_rad = VarSys.DblGet("CenRad");
			double m_minorrad = VarSys.DblGet("CenRad2");
			double tot_ang = VarSys.DblGet("angle");
			double dx = VarSys.DblGet( "RefPt_x" );
			double dy  = VarSys.DblGet( "RefPt_y" );
			int dir = VarSys.IntGet( "dir");
			int type = VarSys.IntGet( "type" );

			Point cenX = new Point(m_rad, m_rad, 0);
			double xref = 0;
			double yref = 0;
			double xc = 0;
			double yc = 0;
			double offsetVal = ((m_rad - m_minorrad)/2);

			double endAng = 90 - (tot_ang/2);
			double startAng = 90 + (tot_ang/2);

			dir = ((dir == 0) ? Const.CW : Const.CCW);

			DbArc topArc = new DbArc(cenX, m_rad, startAng, endAng, Const.CW);
			DbArc btmArc = new DbArc(cenX, m_minorrad, startAng, endAng, Const.CW);
			DbLine LftLine = new DbLine(cenX, startAng, m_rad + .25);
			DbLine RgtLine = new DbLine( cenX, endAng, m_rad +.25);
			DbCurve Lftoff = LftLine.Offset(offsetVal, Const.RIGHT);
			DbCurve midArc = topArc.Offset(offsetVal, Const.RIGHT);
			DbCurve Rgtoff = RgtLine.Offset(offsetVal, Const.LEFT);

			Point ptA = Solver.Intersect(midArc, true, Rgtoff,true,true);

			Point ptB = Solver.Intersect(midArc, true, Lftoff,true,true);

			DbArc RgtArc = new DbArc(ptA, offsetVal, -1);
			DbArc LftArc = new DbArc(ptB, offsetVal, -1);

			Point arcPtA = Solver.Intersect(LftArc, true, topArc,true,true);
			Point arcPtB = Solver.Intersect(RgtArc, true, topArc,true,true);

			topArc.StartPt(arcPtA);
			topArc.EndPt(arcPtB);

			Point arcPtC = Solver.Intersect(LftArc, true, btmArc,true,true);
			Point arcPtD = Solver.Intersect(RgtArc, true, btmArc,true,true);

			btmArc.StartPt(arcPtC);
			btmArc.EndPt(arcPtD);

			LftArc.StartPt(arcPtC);
			LftArc.EndPt(arcPtA);

			RgtArc.StartPt(arcPtB);
			RgtArc.EndPt(arcPtD);

			Point BtmLineStart, BtmLineEnd, midArcCen, orgin180Line, ll_Corn;

			midArcCen = new Point();

			midArcCen = midArc.MidPt();

			orgin180Line = new Point();

			Solver.LineSAL( LftArc.CenterPt(), (180 * Const.DEG2RAD), offsetVal, orgin180Line );

			BtmLineStart = new Point();
			BtmLineEnd = new Point();

			ll_Corn = new Point(orgin180Line.X(), BtmLineEnd.Y(), 0 );

			Solver.LineTT(RgtArc, true, LftArc, false, BtmLineStart, BtmLineEnd);

			LftLine.Delete();
			RgtLine.Delete();
			Lftoff.Delete();
			Rgtoff.Delete();
			midArc.Delete();

			DbProfile obslot = Editor.Chain(LftArc, false, Const.SMALL);


			Selector.StateSave();
			Selector.All( false );
			Selector.Profile( true );
			Selector.Add(obslot);

			if ( type == 0 )
			{
				xref = dx - ll_Corn.X();
				yref = dy - BtmLineEnd.Y();

			}
			else
			{
				xref = dx - midArcCen.X();
				yref = dy - midArcCen.Y();

			}

			Editor.Move( xref, yref, 0, 0);

			if ( dir == Const.CCW)
			{
				obslot.Reverse();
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

