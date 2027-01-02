/*
var [ fodder | nop | 3 Point Triangle | 0 ]
var [ ProfLen | dbl | Base Length | 0]
var [ RefPt | c2d | Upper Point Location | 0 ]
var [ RefPt_x | dbl | Reference Point X | 0]
var [ RefPt_y | dbl | Reference Point Y | 0]
var [ CornerRad | dbl | Corner Radius | 0]
var [ dir | combo | Direction | 0 | #0;CW | #1;CCW]
var [ fodder | nop | Reference Point | 0. ]
var [ type | combo | Reference Point Type | 0 | #0;Lower Left Corner|#1;Center]
var [ ps | c2d | Reference Location | 0 ]
var [ ps_x | dbl | Reference Point X | 0]
var [ ps_y | dbl | Reference Point Y | 0]
BEGIN_MACRO
*/


import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;


public class SL_9303 implements WengMacro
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
			double baseLen =  VarSys.DblGet( "ProfLen" );
			double upperPtX =  VarSys.DblGet( "RefPt_x" );
			double upperPtY =  VarSys.DblGet( "RefPt_y" );
			double m_rad     =  VarSys.DblGet("Cornerrad");
			double start_X =  VarSys.DblGet( "ps_x" );
			double start_Y =  VarSys.DblGet( "ps_y" );
			double width = upperPtY;

			int type = VarSys.IntGet( "type" );

			double xref = start_X;
			double yref = start_Y;
			double xc = 0;
			double yc = 0;



			int dir = VarSys.IntGet("dir", 0);
			dir = ((dir == 0) ? Const.CW : Const.CCW);

			Point ptA = new Point( baseLen, 0, 0. );
			Point ptB = new Point( 0, 0, 0. );
			Point ptC = new Point( upperPtX, upperPtY,0 );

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

			if ( type == 0 )
			{
				xc = xref;
				yc = yref;

			}
			else
			{
				xc = xref - (baseLen / 2);
				yc = yref - (width / 2);
			}

			Selector.StateSave();
			Selector.All( false );
			Selector.Profile( true );
			Selector.Add(dbProfileA);

			Editor.Move( xc, yc, 0, 0);

			Selector.Flush();
			Selector.StateRestore();

			if(dir == 1)
			{
				dbProfileA.Reverse();
			}


		}


		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}
}
