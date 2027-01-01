
// mac.cg|str|CG Path|c:\foo.ctg

import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;


public class CG_PATH implements WengMacro
{
	public void main()
	{
		try
		{
			String	cg_path = Model.StringGet( "mac.cg" );
			
			if (cg != null)
				Model.StringSet( "cgfile", cg_path );
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}
}

