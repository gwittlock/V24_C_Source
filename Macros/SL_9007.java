/*
var [ fodder | nop | Rectangle | 0 ]
var [ ProfLen | dbl | Length | 3]
var [ ProfWid | dbl | Width | 1.0]
var [ Orient | dbl | Orientation | 0.0]
var [ CornerRad | dbl | Corner Radius | 0]
var [ dir | combo | Direction | 0 | #0;CW | #1;CCW]
var [ fodder | nop | Reference Location | 0 ]
var [ type | combo | Reference Point Type | 0 | #0;Lower Left Corner | #1;Center]
var [ RefPt | c2d | Reference Point | 0 ]
var [ RefPt_x | dbl | Reference Point X | 0.0]
var [ RefPt_y | dbl | Reference Point Y | 0.0]
var [ fodder | nop | Bolt Holes | 0 ]
var [ MajorDia | dbl | Bolt Circle Diameter | 0 ]
var [ HoleDia | dbl | Hole Dia. | 0 ]
var [ cnt | int | Number Of Holes | 0 ]
var [ angle | dbl | Start Angle | 0 ]
var [ fodder | nop | Corner Holes | 0 ]
var [ DoBottom | combo | Include Corner Holes | 0 | #0;False |#1;True ]
var [ CenRad | dbl | Radius | 0 ]
var [ CenPt | c2d | First Hole Center Point | 0 ]
var [ CenPt_x  | dbl | Center X | 0 ]
var [ CenPt_y  | dbl | Center Y |0 ]
BEGIN_MACRO
*/


import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;

//This macro creates a Rectangle with or without Radius corners. A negative value for the
//corner radius will produce a concave corner. It also creates a hole in each of the corners
//It also creates a Bolt Hole Pattern in the center
public class SL_9007 implements WengMacro
{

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

			double xdim = VarSys.DblGet( "ProfLen", 0. );
			double ydim = VarSys.DblGet( "ProfWid", 0. );
			double orient = VarSys.DblGet( "Orient", 0. );
			double xref = VarSys.DblGet( "RefPt_x", 0. );
			double yref = VarSys.DblGet( "RefPt_y", 0. );
			double cornerRad =  VarSys.DblGet("CornerRad");  // can be signed
			boolean doCornerHoles = (VarSys.IntGet("DoBottom", 0) != 0);
			int type = VarSys.IntGet( "type", 0 );

			int dir = VarSys.IntGet("dir", 0);
			dir = ((dir == 0) ? Const.CW : Const.CCW);

			cenX = xdim / 2;
			cenY = ydim / 2;

			if ( type == 0 )
			{
				xc = xref;
				yc = yref;

				arcX = cenX + xref;
				arcY = cenY + yref;

			}
			else
			{
				xc = xref - (xdim / 2);
				yc = yref - (ydim / 2);

				arcX = xc + cenX;
				arcY = yc + cenY;
			}

			Point origin = new Point( xc, yc, 0. );

			// REVIEW: weng java doc
			DbProfile rect = Shape.Rectangle( origin, xdim, ydim, cornerRad, dir );


			DbFeature bhc = null;
			int bhcHoleCount = VarSys.IntGet( "cnt", 0 );
			if (bhcHoleCount > 0)
			{
				double bhcRadius = VarSys.DblGet( "MajorDia", 0. ) / 2;
				double startRadians = VarSys.DblGet( "angle", 0. );
				double deltaRadians = 360. / bhcHoleCount;
				double oneHoleRadius = VarSys.DblGet( "HoleDia", 0. ) / 2;
				Point bhcOrigin = new Point( arcX, arcY, 0. );

				// REVIEW: weng java doc
				bhc = Shape.BHC( bhcOrigin, bhcRadius, startRadians,
					deltaRadians, bhcHoleCount, oneHoleRadius );
			}

			DbFeature cornerHoles = null;
			if ( doCornerHoles )
			{
				double rad = VarSys.DblGet("CenRad", 0);
				double dx = VarSys.DblGet("CenPt_x", 0);
				double dy = VarSys.DblGet("CenPt_y", 0);

				cornerHoles = CornerHolesCreate( origin, xdim, ydim, dx, dy, rad );
			}

			if (Math.abs(orient) > Const.SMALL)
			{
				Selector.StateSave();
				Selector.All( false );
				Selector.Line(true);
				Selector.Arc(true);
				Selector.Profile( true );
				Selector.Feature( true );

				if (rect != null)
					Selector.Add( rect );

				if (bhc != null)
					Selector.Add( bhc );

				if (cornerHoles != null)
					Selector.Add( cornerHoles );

				Editor.Rotate( xref, yref, orient, 0 );

				Selector.Flush();
				Selector.StateRestore();
			}
		}


		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}

	// Where 'origin' is lower-left corner of rectangle
	//       'xdim' is x-dimension of rectangle
	//       'ydim' is y-dimension of rectangle
	//       'dx' is offset from rectangle corner
	//       'dy' is offset from rectangle corner
	//       'rad' is hole radius
	static private DbFeature CornerHolesCreate(
		Point origin, double xdim, double ydim, double dx, double dy, double rad )
	{
		DbFeature cornerHoles = new DbFeature();
		if (cornerHoles != null)
		{
			double xo = origin.X();
			double yo = origin.Y();
			double zo = origin.Z();

			Point pc = new Point( (xo+dx), (yo+dy), zo );
			DbArc hole = new DbArc( pc, rad, Const.CCW );
			cornerHoles.Append( hole );

			pc = new Point( (xo+dx), (yo+ydim-dy), zo );
			hole = new DbArc( pc, rad, Const.CCW );
			cornerHoles.Append( hole );

			pc = new Point( (xo+xdim-dx), (yo+ydim-dy), zo );
			hole = new DbArc( pc, rad, Const.CCW );
			cornerHoles.Append( hole );

			pc = new Point( (xo+xdim-dx), (yo+dy), zo );
			hole = new DbArc( pc, rad, Const.CCW );
			cornerHoles.Append( hole );
		}

		return cornerHoles;
	}

	static private double xc;
	static private double yc;
	static private double arcX;
	static private double arcY;
	static private double cenX;
	static private double cenY;
}




