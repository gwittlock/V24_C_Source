/*
var [ fodder | nop | Outer Circle | 0 ]
var [ CenRad | dbl | Radius | 0]
var [ RefPt | c2d | Center Point | 0 ]
var [ RefPt_x |dbl | Center Point X | 0. ]
var [ RefPt_y |dbl | Center Point Y | 0. ]
var [ fodder | nop | Center Hole | 0 | ]
var [ radius | dbl | Radius | 0]
var [ fodder | nop | Primary Bolt Hole Pattern | 0 ]
var [ DoPBolt | combo | Include Bolt Holes | 0 | #0;False |#1;True ]
var [ CenRad2 | dbl | Bolt Pattern Radius | 0. ]
var [ HoleDia | dbl | Hole Dia. | 0 ]
var [ cnt  | int | Count | 0 ]
var [ angle  | dbl | Start Angle | 0 ]
var [ fodder | nop | Secondary Bolt Hole Pattern | 0 ]
var [ DoSBolt | combo | Include Bolt Holes | 0 | #0;False |#1;True ]
var [ CenRad3 | dbl | Bolt Pattern Radius | 0. ]
var [ HoleDia2 | dbl | Hole Dia. | 0 ]
var [ qty  | int | Count | 0 ]
var [ Orient  | dbl | Start Angle | 0 ]
BEGIN_MACRO
*/



import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;


public class SL_9107 implements WengMacro
{
	// This method is called via the Regenerate button.
	public void main()
	{
		Execute();
	}

	// This method is called via the Regenerate button.
	static public void Execute()
	{
		Msg.DiagnosticsEnable( true );
		try
		{
			// TODO: You really should validate *all* parameters
			// before allowing any entities to be created.
			double xref = VarSys.DblGet( "RefPt_x", 0. );
			double yref = VarSys.DblGet( "RefPt_y", 0. );
			int DoPrimary = VarSys.IntGet("DoPBolt");
			int DoSecondary = VarSys.IntGet("DoSBolt");
			int bhcHoleCount, bhcHoleCountS;

			Point origin = new Point( xref, yref, 0. );

			//We assign the center point to xref just for consistency in other javas
			// If we needed to adjust the BHC using a Reference point  we wouild do it here
			// in this case we do not need to adjust it so we just reassign it.
			double xc = xref;
			double yc = yref;


			DbArc circle = null;
			DbArc circle2 = null;

			double arcRad = VarSys.DblGet("CenRad", 0.);

			if (arcRad > Const.SMALL)
			{
				circle = new DbArc( origin, arcRad, Const.CW );
			}

			double arcRad2 = VarSys.DblGet("radius");

			if (arcRad2 > Const.SMALL)
			{
				circle2 = new DbArc( origin, arcRad2, Const.CCW);
			}


			DbFeature bhcP = null;

			bhcHoleCount = VarSys.IntGet( "cnt", 0 );

			if (bhcHoleCount > 0)
			{
				double bhcRadius = VarSys.DblGet( "CenRad2", 0. );
				double startRadians = VarSys.DblGet( "angle", 0. );
				double deltaRadians = 360. / bhcHoleCount;
				double oneHoleRadius = VarSys.DblGet( "HoleDia", 0. ) / 2;

				Point bhcOrigin = new Point( xc, yc, 0. );

				// REVIEW: weng java doc
				bhcP = Shape.BHC( origin, bhcRadius, startRadians,
					deltaRadians, bhcHoleCount, oneHoleRadius );
			}

			DbFeature bhcS = null;

			bhcHoleCountS = VarSys.IntGet( "qty", 0 );

			if (bhcHoleCountS > 0)
			{
				double bhcRadius = VarSys.DblGet( "CenRad3", 0. );
				double startRadians = VarSys.DblGet( "Orient", 0. );
				double deltaRadians = 360. / bhcHoleCountS;
				double oneHoleRadius = VarSys.DblGet( "HoleDia2", 0. ) / 2;

				Point bhcOrigin = new Point( xc, yc, 0. );

				// REVIEW: weng java doc
				bhcS = Shape.BHC( origin, bhcRadius, startRadians,
					deltaRadians, bhcHoleCountS, oneHoleRadius );
			}

		}


		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}
}




