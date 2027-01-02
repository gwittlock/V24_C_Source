/*
var [ fodder | nop | Right Triangle With Offset | 0 ]
var [ ProfLen | dbl | Width | 0 ]
var [ ProfWid | dbl | Height | 0 ]
var [ CornerRad | dbl | Corner Radius | 0]
var [ dir | combo | Direction | 0 | #0;CW | #1;CCW]
var [ fodder | nop | Reference Point | 0. ]
var [ type | combo | Reference Point Type | 0 | #0;Lower Left Corner|#1;Center]
var [ RefPt | c2d | Reference Location | 0 ]
var [ RefPt_x | dbl | Reference Point X | 0]
var [ RefPt_y | dbl | Reference Point Y | 0]
var [ fodder | nop | Inside Profile | 0 ]
var [ offset | dbl| Wall Offset | 0 ]
BEGIN_MACRO
*/


import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;


public class SL_9302 implements WengMacro
{
	// This method is called via the Regenerate button.
	public void main()
	{
		try
		{
			double xc = 0;
			double yc = 0;
			double xref =  VarSys.DblGet( "RefPt_x" );
			double yref =  VarSys.DblGet( "RefPt_y" );
			double length  =  VarSys.DblGet( "ProfLen");
			double width   =  VarSys.DblGet("ProfWid");
			double m_rad     =  VarSys.DblGet("CornerRad");
			double wall_offset = VarSys.DblGet("offset");
			int type = VarSys.IntGet( "type" );

			int dir = VarSys.IntGet("dir", 0);
			dir = ((dir == 0) ? Const.CW : Const.CCW);

			Point ptA = new Point( 0, 0, 0. );
			Point ptB = new Point( 0, width, 0. );
			Point ptC = new Point( length, 0, 0. );

			DbProfile dbProfileA = new DbProfile();
			dbProfileA.Append( new DbLine( ptA, ptB ) );
			dbProfileA.Append( new DbLine( ptB, ptC ) );
			dbProfileA.Append( new DbLine( ptC, ptA ) );

			if(m_rad > 0)
			{
				int indxA = 0;

				while (indxA < dbProfileA.Count())
				{
					int indxB = indxA + 1;
					if (indxB == dbProfileA.Count())
						indxB = 0;

					DbCurve curveA = DbCurve.DbCurve( dbProfileA.Get(indxA) );
					DbCurve curveB = DbCurve.DbCurve( dbProfileA.Get(indxB) );

					if( m_rad > 0)
					{
						Editor.Blend( curveA, curveB, m_rad, Const.CW, Const.SMALL );
					}

						++indxA;

					++indxA;
				}
			}

			DbFeature results = dbProfileA.Offset( Const.RIGHT, wall_offset, 60, 0);
			DbProfile offset = DbProfile.DbProfile( results.Get(0) );
			results.BenignFlush();
			results.Delete();

			offset.Reverse();

			if(m_rad > 0)
			{
				int indxA = 0;

				while (indxA < offset.Count())
				{
					int indxB = indxA + 1;
					if (indxB == offset.Count())
						indxB = 0;

					DbCurve curveA = DbCurve.DbCurve( offset.Get(indxA) );
					DbCurve curveB = DbCurve.DbCurve( offset.Get(indxB) );

					if( m_rad > 0)
					{
						Editor.Blend( curveA, curveB, m_rad, Const.CCW, Const.SMALL );
					}

						++indxA;

					++indxA;
				}
			}

			if ( type == 0 )
			{
				xc = xref;
				yc = yref;

			}
			else
			{
				xc = xref - (length / 2);
				yc = yref - (width / 2);
			}

			if(dir == 1)
			{
				dbProfileA.Reverse();
				offset.Reverse();
			}
			Selector.StateSave();
			Selector.All( false );
			Selector.Profile( true );
			Selector.Feature(true);
			Selector.Add(dbProfileA);
			Selector.Add(offset);

			Editor.Move( xc, yc, 0, 0);

			Selector.Flush();
			Selector.StateRestore();

		}


		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}
}
