
import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;


public class ProfileArea implements WengMacro
{
	public void main()
	{
		Msg.DiagnosticsEnable( true );
			
		try
		{
			DbProfile	dbProfile;
			int			count, indx, pcnt;
			
			pcnt = 0;
			
			count = Selector.Count();
			for (indx = 0; indx < count; ++indx)
			{
				dbProfile = DbProfile.DbProfile( Selector.Get(indx) );
				if (dbProfile != null)
				{
					if (pcnt == 0)
						Msg.Diagnostic( "-------------------------------------\n" );
						
					Msg.Diagnostic( "area: " + dbProfile.Area() + "\n" );
					++pcnt;
				}
			}
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}

		Msg.DiagnosticsEnable( false );
	}
}

