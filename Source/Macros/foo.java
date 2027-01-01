
import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;


public class foo implements WengMacro
{
	public void main()
	{
		try
		{
			DbTool dbTool = Model.ToolByStation(7);
			if (dbTool != null)
			{
				dbTool.IntSet("Auto_Index",1);
				dbTool.DoubleSet("Index_Angle",0.);
			}
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}
}

