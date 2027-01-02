/*
var [ fodder | nop | Staggered Hole Pattern | 0. ]
var [ HoleDia | dbl | Hole Diameter | 0. ]
var [ Xnum | int | Number of Holes in X | 0]
var [ Ynum | int | Number of Holes in Y | 0]
var [ fodder | nop | Hole Spacing | 0 ]
var [ Xspace | dbl | Hole Spacing In X | 0 ]
var [ Yspace | dbl | Hole Spacing In Y | 0 ]
var [ FirstX  |dbl | First Hole Center X | 0]
var [ FirstY  |dbl | First Hole Center Y | 0]
var [ Stagger  |dbl | Stagger Distance | 0]

BEGIN_MACRO
*/

import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;


public class StaggerHolePat implements WengMacro
{
	// This method is called via the Regenerate button.
	public void main()
	{
		try
		{
			double radius =VarSys.DblGet( "HoleDia" ) / 2;
			double xc = VarSys.DblGet( "FirstX" );
			double yc = VarSys.DblGet( "FirstY" );
			double x_spacing =VarSys.DblGet( "Xspace");
			double y_spacing = VarSys.DblGet( "yspace");
			int xnum = VarSys.IntGet( "Xnum");
			int ynum = VarSys.IntGet( "Ynum");
			int Xindx, Yindx;
			double Xcen, Ycen, deltaX, deltaY;
			DbTool activetool;
			DbHole		dbHole;
			int		toolType;
			int DoHoles = 0;
			int DoLayers = 0;
			int DoOffset = 0;

			DbFeature dbTemp = null;
			DbCurve  dbCurve = null;

			deltaY = yc;
			deltaX = xc;

			DbTool curr_layer = Model.ToolGet("Layer_1");


			activetool = Model.ActiveToolGet();
			toolType = activetool.IntGet("Type_ID");

			if ( IsPunchTool(toolType) )
			{
				DoHoles = 1;
				//Msg.Display("We should punch holes");
			}
			if(activetool.IsLayer())
			{
				DoLayers = 1;
				//Msg.Display("a layer is selected");
			}

			if(IsProfileTool(toolType))
			{
				DoOffset = 1;
				//Msg.Display("We should offset for profiling tool");
			}



			Point pc = new Point( deltaX, deltaY, 0. );

			for (Yindx = 0; Yindx < ((ynum / 2) + 1); ++Yindx)
				{
					for(Xindx = 0; Xindx < xnum; ++Xindx)
						{
							Model.ActiveToolSet( curr_layer );
							DbArc dbArc = new DbArc( pc, radius, Const.CCW ) ;

							if(DoHoles == 1)
							{
								Model.ActiveToolSet( activetool );
								dbHole = new DbHole( pc.X(), pc.Y(), 0, 1.e-4, 0 );
								dbHole.Tool( activetool );
								dbHole.Color(activetool.Color());

							}
							if(DoOffset ==1)
							{
								dbCurve = DbCurve.DbCurve( dbArc);

								Model.ActiveToolSet( activetool );
								dbTemp = Toolpath.Profile( dbCurve, activetool, Const.LEFT, 0, 60, 0);
							}

							Xcen = pc.X() + x_spacing;

							pc = new Point(Xcen, deltaY , 0.);


						}

						deltaY = deltaY + y_spacing * 2;
						pc = new Point(deltaX, deltaY, 0.);
				}

			xc = VarSys.DblGet( "FirstX")  + (x_spacing / 2);
			yc = VarSys.DblGet( "FirstY" ) + y_spacing;

			deltaY = yc;
			deltaX = xc;

			pc = new Point( deltaX , deltaY, 0. );

			for (Yindx = 0; Yindx < (ynum / 2); ++Yindx)
				{
					for(Xindx = 1; Xindx < xnum; ++Xindx)
						{
							Model.ActiveToolSet( curr_layer );
							DbArc dbArc = new DbArc( pc, radius, Const.CCW ) ;

							if(DoHoles == 1)
							{
								Model.ActiveToolSet( activetool );
								dbHole = new DbHole( pc.X(), pc.Y(), 0, 1.e-4, 0 );
								dbHole.Tool( activetool );
								dbHole.Color(activetool.Color());

							}

							if(DoOffset ==1)
							{
								dbCurve = DbCurve.DbCurve( dbArc);

								Model.ActiveToolSet( activetool );
								dbTemp = Toolpath.Profile( dbCurve, activetool, Const.LEFT, 0, 60, 0);
							}

							Xcen = pc.X() + x_spacing;

							pc = new Point(Xcen, deltaY , 0.);


						}

						deltaY = deltaY + y_spacing * 2;
						pc = new Point(deltaX, deltaY, 0.);
				}
					Model.ActiveToolSet( activetool );
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}

	}
	private boolean IsPunchTool( int type )
	{

		return ((type >= Const.ROUND && type <= Const.KEYHOLE) || type == Const.HEXAGON || (type == Const.CUSTOM));

	}

	private boolean IsProfileTool(int type)
	{
		return (type == Const.BURNER  || type == Const.LASER || type == Const.SCRIBE);
	}

}

