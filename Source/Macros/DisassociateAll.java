
import Weng.System.*;
import Weng.Modeler.*;

//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=

public class DisassociateAll implements WengMacro
{
    public void main()
    {
		try
		{
			Selector.StateSave();

			Selector.Flush();
			Selector.All( false );
			Selector.Feature( true );
			Selector.Restrictions( true );
			Selector.AddAll();

			int count = Selector.Count();
			for (int indx = 0; indx < count; ++indx)
			{
				DbFeature dbFeature = DbFeature.DbFeature( Selector.Get(indx) );
				dbFeature.Disassociate();
			}

			Selector.StateRestore();
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
    }
}

