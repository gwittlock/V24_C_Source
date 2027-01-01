
// mac.clamp|str|Clamp|c:\foo.ctg
// mac.hold|str|Hold|c:\foo.ctg

import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;


public class CTG_SET implements WengMacro
{
	// This method is called via the Regenerate button.
	public void main()
	{
		try
		{
			String	clamp = Model.StringGet( "mac.clamp" );
			String	hold = Model.StringGet( "mac.hold" );
			
			if (clamp != null)
				Model.StringSet( "_ctgc", clamp );
				
			if (hold != null)
				Model.StringSet( "_ctgh", hold );
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}
}

