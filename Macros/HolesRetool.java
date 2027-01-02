// mac.station|int|Station#|1

import Weng.System.*;
import Weng.Modeler.*;
import Weng.Geometry.Point;
import Weng.CodeGen.MiscAddr;


//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
// RepoCmdAttach.java
//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=

public class HolesRetool implements WengMacro
{
	private final boolean DEBUG = false; // Set to "true" to test!
	
	MiscAddr m_formatter = new MiscAddr( " ", 5, 0, 5, 1, 0, 4, "0" );
	
	public void main()
	{
		DbFeature dbFeature;
		DbFeature owner;
		DbHole dbHole;
		DbTool dbTool;
		int stationNo;
		int count, indx;
		
		boolean holesWereSelected = false;
		boolean holesWereRetooled = false;
		
		if (DEBUG) Msg.Display( "HolesRetool.java is running" );
		
		try
		{
			stationNo = Model.IntGet( "mac.station" );
			dbTool = Model.ToolByStation( stationNo );
			
			if (dbTool == null)
			{
				Msg.Display( "HolesRetool.java -- Can not locate tool having Station# " + stationNo );
				return;  // early exit
			}
			
			count = Selector.Count();
			for (indx = 0; indx < count; ++indx)
			{
				dbHole = DbHole.DbHole( Selector.Get(indx) );
				if (dbHole != null)
				{
					owner = DbFeature.DbFeature( dbHole.Owner() );
					if (owner != null)
					{
						if (owner.Count() == 1)
						{
							// Simply reassociate the feature with a different tool.
							owner.Tool( dbTool );
						}
						else
						{
							// Remove the hole from the feature, create a new
							// feature in the workzone of its former owner and
							// add the hole to the new feature.
							owner.Disown( dbHole );
							
							owner = DbFeature.DbFeature( owner.Owner() );
							
							dbFeature = new DbFeature( dbTool );
							dbFeature.Append( dbHole );
							
							if (owner != null && dbFeature != null)
							{
								owner.Append( dbFeature );
							}
						}
						
						holesWereRetooled = true;
					}
					
					holesWereSelected = true;
				}
			}
			
			if ( !holesWereSelected )
			{
				Msg.Display( "HolesRetool.java -- no holes were selected." );
			}
			else if ( !holesWereRetooled )
			{
				Msg.Display( "HolesRetool.java -- no holes were retooled." );
			}
		}
		catch( Exception e )
		{
			ExceptionPrinter.StackTracePrint( e );
			Msg.Display( "HolesRetool.java failed." );
		}
	}
}
