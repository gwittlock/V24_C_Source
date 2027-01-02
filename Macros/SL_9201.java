/*
var [ fodder | nop | Cone | 0 ]
var [ CenRad | dbl | Bottom Diameter | 0]
var [ CenRad2 | dbl | Upper  Diameter | 0]
var [ ProfWid | dbl | Height | 0]
var [ dir | combo | Direction | 0 | #0;CW |#1;CCW ]
var [ fodder | nop | Reference Point | 0. ]
var [ type|combo|Reference Point Type| 0 | #0;Lower Left Corner|#1;Center]
var [ RefPt | c2d | Reference Point Location| 0 ]
var [ RefPt_x |dbl | Reference Point X | 0. ]
var [ RefPt_y |dbl | Reference Point Y | 0. ]
BEGIN_MACRO
*/
import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;
import Weng.Math.*;


public class SL_9201 implements WengMacro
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
			double xc = 0;
			double yc = 0;

			double btmRad = VarSys.DblGet("CenRad");
			double topRad = VarSys.DblGet("CenRad2");
			double coneHeight = VarSys.DblGet("ProfWid");
			int dir = VarSys.IntGet( "dir");
			int type = VarSys.IntGet( "type" );
			double xref = VarSys.DblGet( "RefPt_x" );
			double yref = VarSys.DblGet( "RefPt_y" );


			dir = ((dir == 0) ? Const.CW : Const.CCW);

			double intY = (( topRad - btmRad) / 2);

			double temp1 = ( coneHeight / intY);
			double temp2 = java.lang.Math.pow( temp1 ,2);
			double temp3 = ( temp2 + 1);
			double temp4 = java.lang.Math.pow(temp3,0.5);
			double sineTheta = (1 / temp4);

			double totalAng = (360 * sineTheta);

			double totalBigRad = (btmRad /(2*sineTheta));
			double totalSmallRad = (topRad / (2 * sineTheta));

			double startang = ( (180 - totalAng) / 2 );
			double endang = (startang + totalAng);

			Point center = new Point( 0, 0, 0);
			//Point ll_corn = new Point(totalBigRad, center.Y(), 0);

			DbArc topArc = new DbArc(center, totalBigRad, startang, endang, Const.CCW);
			DbArc btmArc = new DbArc(center, totalSmallRad, startang, endang, Const.CCW);
			DbLine lftLine = new DbLine( btmArc.EndPt(), topArc.EndPt());
			DbLine rghtLine = new DbLine( btmArc.StartPt(), topArc.StartPt());

			Point tempPt = lftLine.EndPt();

			DbProfile Cone = Editor.Chain(lftLine, false, Const.SMALL);

			Point ll_corn = new Point(lftLine.EndPt().X(), center.Y(), 0);


			if(dir == Const.CCW)
			{
				Cone.Reverse();
			}

			Selector.StateSave();
			Selector.All( false );
			Selector.Profile( true );

			Selector.Add(Cone);

			if ( type == 0 )
			{
				xc = xref - ll_corn.X();
				yc = yref + ll_corn.Y();

			}
			else
			{
				xc = xref;
				yc = yref;

			}

			Editor.Move(xc, yc, 0, 0);

			Selector.Flush();
			Selector.StateRestore();



		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}
}

