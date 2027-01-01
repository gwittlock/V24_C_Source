/*
var [ fodder | nop | Combo Test | 0 ]
var [ door_soln | combo | Solution | 0 | #0;Top Only|#1;Top & Bottom ]
BEGIN_MACRO
*/

import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;

public class v17_combo_test implements WengMacro
{
	static final boolean DEBUG = true;
	
	public void main()
	{
		String	sval;
		int		ival;
		
		try
		{
			Msg.DiagnosticsEnable( DEBUG );
			
			Msg.Diagnostic( "v17_combo_test is running." );
			
			sval = VarSys.StrGet("door_soln","");

			Msg.Diagnostic( "door_soln <" + sval + ">" );
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	
		Msg.Diagnostic( "v17_combo_test is terminating." );
	}
}
