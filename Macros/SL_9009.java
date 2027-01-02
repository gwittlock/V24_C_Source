/*
var [ fodder | nop | Rectangle | 0 ]
var [ ProfLen | dbl | Length | 3]
var [ ProfWid | dbl | Width | 1.0]
var [ Orient | dbl | Orientation | 0. ]
var [ CornerRad | dbl | Corner radius|0.]
var [ fodder | nop | Reference Location | 0. ]
var [ type|combo|Reference Point Type| 0 | #0;Lower Left Corner|#1;Center]
var [ RefPt | c2d | Reference Point | 0 ]
var [ RefPt_x | dbl | Reference Point X | 0.0]
var [ RefPt_y | dbl | Reference Point Y | 0.0]
var [ fodder | nop | Bottom Slot | 0 ]
var [ DoBottom | combo | Include Bottom Slot | 0 | #0;False |#1;True ]
var [ ProfLen2| dbl | Length | 0]
var [ ProfWid2|dbl|Width|0]
var [ Orient2|dbl|Orientation|0.0]
var [ RefPt2 | c2d | Slot Center Point | 0 ]
var [ RefPt2_x|dbl| Center X|0.0]
var [ RefPt2_y|dbl| Center Y|0.0]
BEGIN_MACRO
*/


import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;


public class SL_9009 implements WengMacro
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

			double arcX, arcY;
			double dx =  VarSys.DblGet( "ProfLen" );
			double dy  =  VarSys.DblGet( "ProfWid" );
			double orient =  VarSys.DblGet( "Orient" );
			double xref =  VarSys.DblGet( "RefPt_x" );
			double yref =  VarSys.DblGet( "RefPt_y" );
			double m_rad =  VarSys.DblGet("CornerRad");
			int type = VarSys.IntGet( "type" );
			int dohole = VarSys.IntGet("DoBottom", 0);

			int			idA, idB, idC, idD;

			int dir =  Const.CW ;

			if ( type == 0 )
			{
				xc = xref;
				yc = yref;

			}
			else
			{
				xc = xref - (dx / 2);
				yc = yref - (dy / 2);

			}

			Point origin = new Point( xc, yc, 0);

			DbProfile rect = Shape.Rectangle( origin, dx, dy, m_rad, dir );

			DbProfile Slot = null;

			Point ptA = new Point( (xc - dx), (yc + dy), 0. );
			Point ptB = new Point( (xc + dx), (yc + dy), 0. );
			Point ptC = new Point( (xc + dx), (yc - dy), 0. );
			Point ptD = new Point( (xc ), (yc), 0. );

			if( dohole == 1)
			{
				Slot = SlotCreate(origin);
			}

			if (Math.abs(orient) > Const.SMALL)
			{
				Selector.StateSave();
				Selector.All( false );
				Selector.Profile( true );

				if (rect != null)
					Selector.Add( rect );

				if (Slot != null)
					Selector.Add( Slot );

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
	static private DbProfile SlotCreate(Point offsetpt)
	{
			DbProfile Slot = new DbProfile();
			if (Slot != null)
			{
				double Slotlength = VarSys.DblGet( "ProfLen2" ) / 2;
				double Slotwidth  = VarSys.DblGet( "ProfWid2" ) / 2;
				double orient = VarSys.DblGet( "Orient2" );
				double Slotxcenter = VarSys.DblGet( "RefPt2_x" ) + offsetpt.X();
				double Slotycenter= VarSys.DblGet( "RefPt2_y" ) + offsetpt.Y();


				Point ptA = new Point( (Slotxcenter - Slotlength + Slotwidth), (Slotycenter + Slotwidth), 0. );
				Point ptB = new Point( (Slotxcenter + Slotlength - Slotwidth), (Slotycenter + Slotwidth), 0. );
				Point ptC = new Point( (Slotxcenter + Slotlength - Slotwidth), (Slotycenter - Slotwidth), 0. );
				Point ptD = new Point( (Slotxcenter - Slotlength + Slotwidth), (Slotycenter - Slotwidth), 0. );
				Point pcA = new Point( (Slotxcenter + Slotlength - Slotwidth), Slotycenter , 0. );
				Point pcB = new Point( (Slotxcenter - Slotlength + Slotwidth), Slotycenter, 0. );


				//DbProfile dbProfile = new DbProfile();

				Slot.Append( new DbLine( ptA, ptB ) );
				Slot.Append( new DbArc( ptB, ptC, pcA, Const.CW ) );
				Slot.Append( new DbLine( ptC, ptD ) );
				Slot.Append( new DbArc( ptD, ptA, pcB, Const.CW ) );
				Slot.Reverse();

				Selector.StateSave();
				Selector.Profile( true );
				Selector.Add( Slot );
				Editor.Rotate( Slotxcenter, Slotycenter, orient, 0 );
				Selector.StateRestore();

			}

			return Slot;
	}
	public static double xc = 0;
	public static double yc = 0;
}




