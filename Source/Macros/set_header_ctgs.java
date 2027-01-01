
import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;


public class set_header_ctgs implements WengMacro
{
	// This method is called via the Regenerate button.
	public void main()
	{
		Model.StringSet( "_ctgc", "C:\\_fab\\Debug\\ctg\\clamp.ctg" );
		Model.StringSet( "_ctgh", "C:\\_fab\\Debug\\ctg\\holddown.ctg" );
	}
}

