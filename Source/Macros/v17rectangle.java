/*
var [ ps | c3d | Lower Left Corner | 0. ]
var [ ps_x | dbl | X | 0. ]
var [ ps_y | dbl | Y | 0. ]
var [ ps_z | dbl | Z | 0. ]
var [ fodder | nop | Misc. | 0 ]
var [ dx  | dbl | DX | 0. ]
var [ dy  | dbl | DY | 0. ]
var [ rad | dbl | Radius | 0. ]
BEGIN_MACRO
*/

import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;

public class v17rectangle implements WengMacro
{
	static final boolean DEBUG = false;
	
	public void main()
	{
		DbProfile	dbProfile;
		DbLine		dbLineA;
		DbLine		dbLineB;
		DbLine		dbLineC;
		DbLine		dbLineD;
		DbArc		dbArcA;
		DbArc		dbArcB;
		DbArc		dbArcC;
		DbArc		dbArcD;
		Point		ps;
		Point		pe;
		double		xll, yll, zll;
		double		dx, dy, rad;
		
		try
		{
			Msg.DiagnosticsEnable( DEBUG );
			
			Msg.Diagnostic( "MacroTest is running." );
			
			xll = VarSys.DblGet("ps_x",0.);
			yll = VarSys.DblGet("ps_y",0.);
			zll = VarSys.DblGet("ps_z",0.);
			dx  = VarSys.DblGet("dx",0.);
			dy  = VarSys.DblGet("dy",0.);
			rad = VarSys.DblGet("rad",0.);
			
			// Model.New();
			
			// Entities now created on active layer.
			// Model.ActiveLayerSet("FOOBAR");
			
			// the lines.
			
			dbLineA = new DbLine(
				xll, (yll + rad), zll,
				xll, (yll + dy - rad), zll );

			dbLineB = new DbLine(
				(xll + rad), (yll + dy), zll,
				(xll + dx - rad), (yll + dy), zll );
				
			dbLineC = new DbLine(
				(xll + dx), (yll + dy - rad), zll,
				(xll + dx), (yll + rad), zll );
				
			dbLineD = new DbLine(
				(xll + dx - rad), yll, zll,
				(xll + rad), yll, zll );
			
			if (rad > Const.SMALL)
			{
				// the arcs.

				ps = dbLineA.EndPt();
				pe = dbLineB.StartPt();
				dbArcA = new DbArc(
					ps, pe, new Point((ps.X()+rad), ps.Y(), zll), Const.CW );
	
				ps = dbLineB.EndPt();
				pe = dbLineC.StartPt();
				dbArcB = new DbArc(
					ps, pe, new Point(ps.X(), (ps.Y()-rad), zll), Const.CW );
	
				ps = dbLineC.EndPt();
				pe = dbLineD.StartPt();
				dbArcC = new DbArc(
					ps, pe, new Point((ps.X()-rad), ps.Y(), zll), Const.CW );
	
				ps = dbLineD.EndPt();
				pe = dbLineA.StartPt();
				dbArcD = new DbArc(
					ps, pe, new Point(ps.X(), (ps.Y()+rad), zll), Const.CW );
				
				// the profile.
				
				dbProfile = new DbProfile();
				dbProfile.Append( dbLineA );
				dbProfile.Append( dbArcA );
				dbProfile.Append( dbLineB );
				dbProfile.Append( dbArcB );
				dbProfile.Append( dbLineC );
				dbProfile.Append( dbArcC );
				dbProfile.Append( dbLineD );
				dbProfile.Append( dbArcD );
			}
			else
			{
				// the profile.
				
				dbProfile = new DbProfile();
				dbProfile.Append( dbLineA );
				dbProfile.Append( dbLineB );
				dbProfile.Append( dbLineC );
				dbProfile.Append( dbLineD );
			}
			
			dbProfile.Reverse();

			Viewer.FullView();
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	
		Msg.Diagnostic( "MacroTest is terminating." );
	}
}
