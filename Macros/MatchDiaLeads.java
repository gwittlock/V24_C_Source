import Weng.System.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.Modeler.*;
import Weng.CodeGen.MiscAddr;
import java.util.Vector;
/**
 * @(#)MatchDiaLeads.java
 *
 *
 * @author Gary Wittlock
 * @version 1.00 2017/9/29
 */


public class MatchDiaLeads implements WengMacro
{
	private final boolean DEBUG = true;
	
	private final double TOL = 1.e-3;
	
	public void main()
	{
		DbArc	dbArc;
		Arc		geoArc;
		double	diam, radius, iang, fullang;
		int		fullArcCount, count, indx, type;
		DbTool	dbTool;
		
		try
		{
			Msg.DiagnosticsEnable( DEBUG );
			
			fullArcCount=0;
				
			
			// Create a bogus arc as workspace.
			geoArc = new Arc( new Point( 0., 0., 0. ), 1., -1 );
			
			//diam = Model.DoubleGet("mac.diam");
			//if (DEBUG) Msg.Diagnostic( "diam:" + diam );
			
			Selector.Flush();
			
			Selector.All( false );
			Selector.Arc( true );
			Selector.AddAll();
			
			count = Selector.Count();
			if (DEBUG) Msg.Diagnostic( "count:" + count );
			
			for (indx = 0; indx < count; ++indx)
			{
				dbArc = DbArc.DbArc( Selector.Get(indx) );
				
				if (dbArc == null)
					break;  // shouldn't happen but ...
				
				radius = dbArc.Radius();
				dbTool = dbArc.Tool();
				type = dbTool.IntGet("Type_ID");
				
				if (DEBUG) Msg.Diagnostic( "radius:" + radius );
				
				//if (Math.abs( diam - (radius * 2) ) <= TOL)
				//{
					geoArc.Assign(
						dbArc.StartPt(), dbArc.EndPt(), dbArc.CenterPt(), dbArc.Dir() );
					
					iang = geoArc.IncludedAngle();
					fullang = iang * Const.RAD2DEG;
					if (DEBUG) Msg.Diagnostic( "iang:" + iang );
					
					if (Math.abs( iang - 6.283185307179586 ) < 0.01)
						
						if (DEBUG) Msg.Diagnostic( "the value of the angle we are checking is < " + fullang + " >");
						
						if (type >= (int) Const.UNDEFINED)
							continue;  // avoid further processing
							
						if(fullang != 360.0)
							continue; //avoid further processing
							
						fullArcCount=fullArcCount + 1;
						//lead:point:id=432,type=2,direction=2,junction=0,radius=0.605000019073486,included=45,usepierce=0,p_offset=0,p_id=0
						if (DEBUG) Msg.Diagnostic( "We Found a Full Arc Whos ID Is < " + dbArc.Id() + " >");
						
						if (DEBUG) Msg.Diagnostic( "The Tool for the Arc Is < " + dbArc.Tool() + " >");
						Portal.Execute("lead:point:id=" + dbArc.Id() 
							+ ",type=2,direction=2,junction=0,radius=" 
							+ dbArc.Radius() 
							+ ",included=45,usepierce=0,p_offset=0,p_id=0");
						
						//dbArc.Delete();
				//}
			}
			
			if (DEBUG) Msg.Diagnostic( "The number of full arcs is < " + fullArcCount + " >" );

			Msg.DiagnosticsEnable( false );
			
			//Selector.Flush();

			Viewer.RefreshView();
			
			Selector.Flush();

			Msg.Display("Applied Leads to < " + fullArcCount + " > Ars. Process Complete!");
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}

}