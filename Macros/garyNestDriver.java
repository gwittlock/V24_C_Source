
import Weng.System.*;
import Weng.Access.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.Modeler.*;

//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
// NestDriver.java
//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
//
public class NestDriver implements WengMacro
{
	static private final boolean DEBUG = false; // Set to "true" to test!

	public void main()
	{
		try
		{

			if (DEBUG) Msg.Display( "NestDriver.java is running" );
			String nExplodePattern;
			String DOUBLE_QUOTE = "\"";
			nExplodePattern = Model.StringGet("Explode_Pattern");
//			Msg.Display("explode " + nExplodePattern);
			FileName fn = new FileName();
			String srcName = Model.StringGet("ProjNum");										
			fn.Execute();			
			String mach = Model.StringGet("MachCfg");
			//admin:errors:errors=3, debug=3
			String	mm2Path;
			mm2Path = Model.StringGet("ProjNum");
			
//			double cl1 = Model.DoubleGet("Clamp1Pos");
//			double cl2 = Model.DoubleGet("Clamp2Pos");			
			double dy = Model.DoubleGet("Width") ;
			double dx = Model.DoubleGet("Length") ;	
			double dz = Model.DoubleGet("Thickness");			
				DbTool layer =	new DbTool( "Cutback" );				
				int indx, jndx;
				int	count, size;				
				Selector.Flush();
				Selector.All( true );
				Selector.Line( true);
				Selector.AddAllRefsTo( layer );																		
				DbEntity dbEntity;	
				count = Selector.Count();
//					Msg.Display("count name " + count);					
				for (indx = 0; indx < count; ++indx)
				{
					dbEntity = Selector.Get( indx );				
					DbCurve dbCurve = DbCurve.DbCurve( dbEntity);
					Point gapstart = dbCurve.StartPt();
					double newx = gapstart.X();	
					if((newx / dx) < .75)
					{
						DbTool mydbTool = Model.ToolByStation( 100 );
						dbEntity.StringSet( "Cutback", "1" );																
						int toolid = mydbTool.Id();
						Portal.Execute("attrib:updatelayer:layer=" + toolid);
//						Portal.Execute("admin:commit:");
						Portal.Execute( "Zone:Get:_zone_num=1");
						int id = 1;
						int name, zone_id;								
						zone_id = Portal.IntGet("id");
						Portal.Execute( "Feature:Modify: id=" + zone_id + ",selected=1");
//						Portal.Execute( "admin:commit:"	);
						Portal.Execute("file:mergemm2: file=\"V:\\SaveScrap.mm2\",ox=" + newx + ",oy=100.0,oz=0");										
//						Portal.Execute("file:mergemm2: file=\"Y:\\SaveScrap.mm2\",ox=" + newx + ",oy=100.0,oz=0");										

					}
				}
				Model.DoubleSet("mac.ycut", (dy/2));
				Model.DoubleSet("mac.xcut", (dx/2));									
						
			
			
			
			
			if (DEBUG) Msg.Display( "NestDriver.java is running" );
		}
		catch( Exception e )
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}
}
