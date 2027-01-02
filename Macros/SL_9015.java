/*
var [ fodder | nop | Notched Rectangle | 0. ]
var [ ProfLen | dbl | Length | 0. ]
var [ ProfWid | dbl | Width | 0. ]
var [ Orient | dbl | Orientation | 0. ]
var [ CornerRad | dbl | Corner radius|0.]
var [ dir | combo | Direction | 0 | #0;CW |#1;CCW ]
var [ fodder | nop | Reference Point | 0. ]
var [ type|combo|Reference Point Type| 0 | #0;Lower Left Corner|#1;Center]
var [ RefPt | c2d | Reference Point | 0 ]
var [ RefPt_x |dbl | Reference Point X | 0. ]
var [ RefPt_y |dbl | Reference Point Y | 0. ]
var [ fodder | nop | Notch| 0 ]
var [ ProfLen2 | dbl | Notch Length | 0]
var [ ProfWid2 | dbl | Notch Width | 0 ]
BEGIN_MACRO
*/

import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;

//This macro creates a Rectangle with or without Radius corners. A negative value for the
//corner radius will produce a concave corner
public class SL_9015 implements WengMacro
{
	public void main()
	{
		Execute();
	}

	// This creates a notch rectangle where the length
	//and the width of the notch can be of different values.
	static public void Execute()
	{
		try
		{
			dx = VarSys.DblGet( "ProfLen" ) /2 ;
			dy  = VarSys.DblGet( "ProfWid" ) / 2;
			orient = VarSys.DblGet( "Orient" );
			xref = VarSys.DblGet( "RefPt_x" );
			yref = VarSys.DblGet( "RefPt_y" );
			notchlength = VarSys.DblGet( "ProfLen2" );
			notchwidth = VarSys.DblGet( "ProfWid2" );
			m_rad = VarSys.DblGet( "CornerRad");
			dir = VarSys.IntGet( "dir");
			type = VarSys.IntGet( "type" );


			dir = ((dir == 0) ? Const.CW : Const.CCW);

			if ( type == 0 )
			{
				xc = xref + dx;
				yc = yref + dy;
			}
			else
			{
				xc = xref;
				yc = yref;
			}

			Point ptA = new Point( (xc - dx) + notchlength, (yc + dy), 0. );
			Point ptB = new Point( (xc + dx) - notchlength, (yc + dy), 0. );
			Point ptC = new Point( ptB.X(), (ptB.Y() - notchwidth), 0. );
			Point ptD = new Point( ptB.X() + notchlength, ptC.Y(), 0. );
			Point ptE = new Point( ptD.X(), (yc- dy )+ notchwidth, 0. );
			Point ptF = new Point( ptE.X() - notchlength, ptE.Y(), 0. );
			Point ptG = new Point( ptF.X(), ptF.Y() - notchwidth, 0. );
			Point ptH = new Point( ptA.X(), ptG.Y(), 0. );
			Point ptI = new Point( ptA.X(), ptF.Y(), 0. );
			Point ptJ = new Point( ptA.X() - notchlength, ptF.Y(), 0. );
			Point ptK = new Point( ptJ.X(), ptC.Y(), 0. );
			Point ptL = new Point( ptI.X(), ptC.Y(), 0. );
			Point ptM = new Point( ptL.X(), ptA.Y(), 0. );

			DbProfile rect = new DbProfile();
			rect.Append( new DbLine( ptA, ptB ) );
			rect.Append( new DbLine( ptB, ptC ) );
			rect.Append( new DbLine( ptC, ptD ) );
			rect.Append( new DbLine( ptD, ptE ) );
			rect.Append( new DbLine( ptE, ptF ) );
			rect.Append( new DbLine( ptF, ptG ) );
			rect.Append( new DbLine( ptG, ptH ) );
			rect.Append( new DbLine( ptH, ptI ) );
			rect.Append( new DbLine( ptI, ptJ ) );
			rect.Append( new DbLine( ptJ, ptK ) );
			rect.Append( new DbLine( ptK, ptL ) );
			rect.Append( new DbLine( ptL, ptM ) );


			Selector.StateSave();
			Selector.All( false );
			Selector.Profile( true );

			if (rect != null)
				Selector.Add( rect );

			if(dir == 1)
			{
				rect.Reverse();
			}

			if (Math.abs(orient) > Const.SMALL)
			{

				Editor.Rotate( xref, yref, orient, 0 );
			}


			Selector.Flush();
			Selector.StateRestore();

		}


		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}

	}

	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Data declarations.
	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=


	static 	private double xc;
	static 	private double yc;
	static 	private double dx;
	static 	private double dy;
	static 	private double orient;
	static 	private double xref;
	static 	private double yref;
	static 	private double m_rad;
	static 	private double notchlength;
	static 	private double notchwidth;
	static 	private int dir;
	static 	private int type;


}
