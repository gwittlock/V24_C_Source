
// mac.toolno|int|Pierce Tool #|107
// mac.dist|dbl|Distance from edge|0.05

import Weng.System.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.Modeler.*;


public class PierceHolesAdd implements WengMacro
{
	static final boolean DEBUG = false;
	
	public void main()
	{
		try
		{
			DbFeature	lead;
			DbFeature	pierce;
			DbFeature	parent;
			DbCurve		dbCurve;
			DbHole		dbHole;
			DbTool		dbTool;
			DbTool		dbToolMemo;
			UnitVec2d	tan;
			Point		ps;
			String		name;
			double		xc, yc;
			double		trad, dist;
			int			count, indx;
			
			dbTool = Model.ToolByStation( Model.IntGet("mac.toolno") );
			if (dbTool == null)
			{
				Msg.Display( "No tool found having station #" + Model.IntGet("mac.toolno") );
			}
			else
			{
				Selector.StateSave();
				
				Selector.All( false );
				Selector.Feature( true );
				Selector.Restrictions( true );
				Selector.AddAll();
				
				trad = 0.5 * dbTool.DoubleGet("Diameter");
				dist = Model.DoubleGet("mac.dist");
				
				// dbToolMemo = Model.ActiveToolSet( dbTool );
				
				count = Selector.Count();
				for (indx = 0; indx < count; ++indx)
				{
					lead = DbFeature.DbFeature( Selector.Get(indx) );
					
					name = lead.Name();
					if (name.indexOf("_lead_in") == 0)
					{
						if (DEBUG ) Msg.Display( "feature <" + name + ">" );
						
						dbCurve = DbCurve.DbCurve( lead.Get(0) );
						if (DEBUG) Msg.Display( "dbCurve <" + ((dbCurve == null) ? null : dbCurve.Name()) + ">" );
						
						ps = dbCurve.StartPt();
						tan = dbCurve.StartTan();
						
						xc = ps.X() - ((trad - dist) * tan.X());
						yc = ps.Y() - ((trad - dist) * tan.Y());
						
						pierce = new DbFeature();
						pierce.Color( dbTool.Color() );
						
						parent = DbFeature.DbFeature( lead.Owner() );
						if (DEBUG) Msg.Display( "parent <" + ((parent == null) ? null : parent.Name()) + ">" );
						parent.InsertBefore( lead, pierce );

						dbHole = new DbHole( xc, yc, 0, 1.e-4, 0 );
						dbHole.Tool( dbTool );
						
						pierce.Append( dbHole );
					}
				}

				// Model.ActiveToolSet( dbToolMemo );
				
				Selector.Flush();
				Selector.StateRestore();
			}
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}
}

