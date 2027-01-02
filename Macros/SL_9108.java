/*
var [ fodder | nop | Outer Circle | 0 ]
var [ CenRad | dbl | Radius | 0]
var [ ProfLen2 | dbl | Chord Length | 0]
var [ ProfLen | dbl | Base Length | 0]
var [ ProfWid | dbl | Height| 0 ]
var [ RefPt | c2d | Lower Left Corner | 0 ]
var [ RefPt_x |dbl | Corner X | 0. ]
var [ RefPt_y |dbl | Corner Y | 0. ]
BEGIN_MACRO
*/
import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;
import Weng.Math.*;


public class SL_9108 implements WengMacro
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
			double radius = VarSys.DblGet( "CenRad");
			double chordlen = VarSys.DblGet("ProfLen2");
			double length = VarSys.DblGet("ProfLen");
			double height = VarSys.DblGet("ProfWid");
			double xp = VarSys.DblGet("RefPt_x");
			double yp = VarSys.DblGet("RefPt_y");

			double halflength = ( length / 2);

			double r_squared = radius * radius;
			double half_a = chordlen / 2;
			double half_a_squared = half_a * half_a;

			double midX = xp + half_a; // + halflength;
			double midY = yp + height;

			double CH;

			if(radius <= (chordlen/2))
			{
				Msg.Display(" Radius must be greater then half the Chord Length!");

				return;

			}

			CH = radius- Math.sqrt( r_squared - half_a_squared );

			Point ptArcTopCen = new Point((midX), midY, 0) ;

			Point arcCen = new Point( ptArcTopCen.X(), (ptArcTopCen.Y() - radius), 0);

			Point lr_btm = new Point( (midX + halflength), yp, 0);
			Point ll_btm = new Point( (midX - halflength) , yp, 0);

			DbLine constr1 = new DbLine((midX - (radius -.1)), (ptArcTopCen.Y() - CH), 0, (midX + radius), (ptArcTopCen.Y()-CH), 0);

			DbArc dbArcA = new DbArc( arcCen, radius,180,0, Const.CW );

			Point ptB = Solver.Intersect(dbArcA, true, constr1,true,true);

			Point ptC = Solver.Intersect(dbArcA, false, constr1,false,true);


			DbLine intersect = new DbLine(ptB, 90, 2);
			DbLine intersect1 = new DbLine(ptC, 90, 2);

			DbArc dbArcb = new DbArc(ptC.X(), ptC.Y(), 0, ptB.X(), ptB.Y(), 0, arcCen.X(), arcCen.Y(), 0, Const.CW);

			dbArcA.StartPt(ptC);
			dbArcA.EndPt(ptB);

			DbLine btmline = new DbLine( lr_btm, ll_btm);

			DbLine leftside = new DbLine(ll_btm,ptC);
			DbLine rightside = new DbLine(lr_btm, ptB);

			dbArcA.Delete();
			intersect.Delete();
			intersect1.Delete();
			constr1.Delete();

			Editor.Chain(btmline, false, 0.010);

		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}
}

