/*
var [ ps | c3d | Lower Left Corner | 0. ]
var [ ps_x | dbl | X | 0. ]
var [ ps_y | dbl | Y | 0. ]
var [ fodder | nop | Misc. | 0 ]
var [ dx  | dbl | DX | 0. ]
var [ dy  | dbl | DY | 0. ]
var [ rad | dbl | Radius | 0. ]
var [ fodder | nop | Direction | 0 ]
var [ dir | combo | Direction | 0 | #-1;CW|#1;CCW ]
BEGIN_MACRO
*/

import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;

public class v18rectangle implements WengMacro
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
		double		xll, yll;
		double		dx, dy, rad;
		int		dir, winding;
		
		try
		{
			Msg.DiagnosticsEnable( DEBUG );
			
			Msg.Diagnostic( "MacroTest is running." );
		
			xll = VarSys.DblGet("ps_x",0.);
			yll = VarSys.DblGet("ps_y",0.);
			dx  = VarSys.DblGet("dx",0.);
			dy  = VarSys.DblGet("dy",0.);
			rad = VarSys.DblGet("rad",0.);
			dir = VarSys.IntGet( "dir",0 );
			
			// Entities now created on active layer.
			// Model.ActiveLayerSet("FOOBAR");
			
			// the lines.
			
			dbLineA = new DbLine(
				xll, (yll + rad), 0.,
				xll, (yll + dy - rad), 0. );

			dbLineB = new DbLine(
				(xll + rad), (yll + dy), 0.,
				(xll + dx - rad), (yll + dy), 0. );
				
			dbLineC = new DbLine(
				(xll + dx), (yll + dy - rad), 0.,
				(xll + dx), (yll + rad), 0. );
				
			dbLineD = new DbLine(
				(xll + dx - rad), yll, 0.,
				(xll + rad), yll, 0. );
			
			if (rad > Const.SMALL)
			{
				// the arcs.

				ps = dbLineA.EndPt();
				pe = dbLineB.StartPt();
				dbArcA = new DbArc(
					ps, pe, new Point((ps.X()+rad), ps.Y(), 0.), Const.CW );
	
				ps = dbLineB.EndPt();
				pe = dbLineC.StartPt();
				dbArcB = new DbArc(
					ps, pe, new Point(ps.X(), (ps.Y()-rad), 0.), Const.CW );
	
				ps = dbLineC.EndPt();
				pe = dbLineD.StartPt();
				dbArcC = new DbArc(
					ps, pe, new Point((ps.X()-rad), ps.Y(), 0.), Const.CW );
	
				ps = dbLineD.EndPt();
				pe = dbLineA.StartPt();
				dbArcD = new DbArc(
					ps, pe, new Point(ps.X(), (ps.Y()+rad), 0.), Const.CW );
				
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
			
			winding = dbProfile.Dir();
			if ((dir * winding) < 0)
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
