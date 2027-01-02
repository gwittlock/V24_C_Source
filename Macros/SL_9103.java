/*
var [ fodder | nop | Outer Circle | 0 ]
var [ CenRad | dbl | Radius | 0]
var [ RefPt | c2d | Center Point | 0 ]
var [ RefPt_x |dbl | Center Point X | 0. ]
var [ RefPt_y |dbl | Center Point Y | 0. ]
var [ fodder | nop | Inside Rectangle | 0 ]
var [ ProfLen | dbl | Length | 0 ]
var [ ProfWid | dbl | Width | 0 ]
var [ CornerRad | dbl | Corner radius|0.]
var [ fodder | nop | Bolt Hole Pattern | 0 ]
var [ DoBolt | combo | Include Bolt Holes | 0 | #0;False |#1;True ]
var [ CenRad2 | dbl | Bolt Pattern Radius | 0. ]
var [ HoleDia | dbl | Hole Dia. | 0 ]
var [ cnt  | int | Count | 0 ]
var [ angle  | dbl | Start Angle | 0 ]


BEGIN_MACRO
*/
import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;


public class SL_9103 implements WengMacro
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
			double radius = VarSys.DblGet( "CenRad");
			double xc = VarSys.DblGet( "RefPt_x");
			double yc = VarSys.DblGet( "RefPt_y");
			double irlength = VarSys.DblGet("ProfLen",0);
			double irwidth = VarSys.DblGet("ProfWid",0);
			double IrRad = VarSys.DblGet("CornerRad", 0);
			int DoBolt = VarSys.IntGet("DoBolt",0);
			double dx, dy;

			dx = irlength / 2;
			dy = irwidth / 2;

			Point pc = new Point( xc, yc, 0. );

			DbArc dbArcA = new DbArc( pc, radius, Const.CW );

			Point ptA = new Point( (xc - dx), (yc - dy), 0. );

			DbProfile rect = null;
			if(irlength > 0)
			{

				rect = Shape.Rectangle( ptA, irlength, irwidth, IrRad, Const.CCW );

				Point ptE = new Point( xc -( irlength / 2), yc - (irwidth / 2), 0);

			}
			DbFeature bhc = null;

			int bhcHoleCount = VarSys.IntGet( "cnt", 0 );

			if (DoBolt > 0)
			{
				double bhcRadius = VarSys.DblGet( "CenRad2", 0. );
				double startRadians = VarSys.DblGet( "angle", 0. );
				double deltaRadians = 360. / bhcHoleCount;
				double oneHoleRadius = VarSys.DblGet( "HoleDia", 0. ) / 2;


				// REVIEW: weng java doc
				bhc = Shape.BHC( pc, bhcRadius, startRadians,
					deltaRadians, bhcHoleCount, oneHoleRadius );
			}
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}
}

