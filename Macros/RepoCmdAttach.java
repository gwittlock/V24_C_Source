//mac.RepoLoc|dbl|Repo Location|0

import Weng.System.*;
import Weng.Modeler.*;
import Weng.Geometry.Point;
import Weng.CodeGen.MiscAddr;


//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
// RepoCmdAttach.java
//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=

public class RepoCmdAttach implements WengMacro
{
	private final boolean DEBUG = false; // Set to "true" to test!
	
	MiscAddr m_formatter = new MiscAddr( " ", 5, 0, 5, 1, 0, 4, "0" );
	
	public void main()
	{
		boolean okay = false;
		DbEntity dbEntity;
		DbCurve dbCurve;
		DbHole dbHole;
		Point pt;
		String repoAttrib;
		double repoLoc;
		int count, indx, type;
		
		if (DEBUG) Msg.Display( "RepoCmdAttach.java is running" );
		
		try
		{
			count = Selector.Count();
			if (count == 1)
			{
				dbEntity = Selector.Get(0);
				type = dbEntity.Type();

				if (type == Const.LINE || type == Const.ARC || type == Const.HOLE)
				{
					repoLoc = Model.DoubleGet("mac.RepoLoc");
					repoAttrib = "@REPO: x=" + m_formatter.Uncond( repoLoc );
					dbEntity.StringSet( "@REPO", repoAttrib );
					
					if (type == Const.LINE || type == Const.ARC)
					{
						dbCurve = DbCurve.DbCurve( dbEntity );
						pt = dbCurve.MidPt();
					}
					else
					{
						dbHole = DbHole.DbHole( dbEntity );
						pt = dbHole.CenterPt();
					}

					new DbCommand( pt, "MyRepo" );
					
					okay = true;
				}
			}
			
			if ( !okay )
			{
				Msg.Display( "RepoCmdAttach.java -- requires a line, arc or hole to be selected." );
			}
		}
		catch( Exception e )
		{
			ExceptionPrinter.StackTracePrint( e );
			Msg.Display( "RepoCmdAttach.java failed." );
		}
	}
}
