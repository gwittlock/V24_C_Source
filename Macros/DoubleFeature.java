


import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;


public class DoubleFeature implements WengMacro
{
	// This method is called via the Regenerate button.
	public void main()
	{
		try
		{
			Selector.All( false );
		Selector.Arc( true );
		Selector.AddAll();
		
//			int count = Model.EntityCount(Const.FEATURE);
//			int wzId = Model.FeatureGet("_repo_zone_1").Id();			
///			
//			for (int indx = 0; indx < count; ++indx)
//			{
//				DbFeature dbFeature = Model.FeatureGet( indx);
///				
//				if(dbFeature.Owner() != null && dbFeature.Id() != wzId)
//				{
//					if (dbFeature.Owner().Id() != wzId)
//					{
//						Selector.Add(dbFeature);
//						
//						//Extract the double feature and assign it to workzone 1
//						Portal.Execute("Feature:Modify:id=" + wzId + ",selected=1");
//						
//						Selector.Flush();
//						
//						// Get Rid of Empty Features
//						Portal.Execute("create:empty:");
///						
//					}
//				}
			//}		
	

		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}
}

