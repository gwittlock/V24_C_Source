/*
var [ fodder | nop | Circular Section | 0 ]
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


public class SL_9110 implements WengMacro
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

			double endAng = 90 - (tot_ang/2);
			double startAng = 90 + (tot_ang/2);

			DbArc topArc = new DbArc(cenX, m_rad, startAng, endAng, Const.CW);
			DbArc btmArc = new DbArc(cenX, m_minorrad, startAng, endAng, Const.CW);
			Point topSP = new Point(topArc.StartPt());
			Point topEP = new Point(topArc.EndPt());
			Point btmSP = new Point(btmArc.StartPt());
			Point btmEP = new Point(btmArc.EndPt());

			DbLine lftline = new DbLine(btmArc.StartPt(), topArc.StartPt());
			DbLine rgtline = new DbLine(topArc.EndPt(),btmArc.EndPt());

			DbProfile arcSection = Editor.Chain(lftline, false, 0.1);

			Point constructSP = new Point(topSP.X(), btmSP.Y(), 0);
			Point constructEP = new Point( topEP.X(), constructSP.Y(), 0);

			DbLine construct = new DbLine (constructSP, constructEP);

			Point constructMid = new Point(construct.MidPt());

			construct.EndPt(constructMid);

			construct.Delete();

			Selector.StateSave();
			Selector.All( false );
			Selector.Profile( true );
			Selector.Add(arcSection);

			if ( type == 0 )
			{
				xref= dx - constructSP.X();
				yref = dy - constructSP.Y();

			}
			else
			{
				xref= dx - constructMid.X();
				yref = dy - constructMid.Y();

			}

			Editor.Move( xref, yref, 0, 0);

			Selector.Flush();
			Selector.StateRestore();


		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}
}

