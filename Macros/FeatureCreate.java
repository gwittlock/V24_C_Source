
// mac.name|str|Feature Name|---
// mac.type|combo|Filter|Add Selected Features|Add Orphan Entities

import Weng.System.*;
import Weng.Modeler.*;


public class FeatureCreate implements WengMacro
{
	public void main()
	{
		try
		{
			DbFeature	theFeature;
			DbFeature	dbFeature;
			DbEntity	dbEntity;
			DbEntity	owner;
			int			count, indx;

			theFeature = null;

			count = Selector.Count();
			for (indx = 0; indx < count; ++indx)
			{
				dbEntity = Selector.Get(indx);

				if ( IsOkayToAdd( dbEntity ) )
				{
					if (theFeature == null)
					{
						// NOTE: Created on active layer.
						theFeature = new DbFeature();
						theFeature.StringSet( "id", Model.StringGet("mac.name") );
					}

					theFeature.Append( dbEntity );
					Msg.Display("WE should of added the entity");
				}
			}
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}

	private boolean IsOkayToAdd( DbEntity dbEntity )
	{
		String filter = Model.StringGet("mac.type").trim();

		if ( filter.equalsIgnoreCase("Add Selected Features") )
			return (dbEntity.Type() == Const.FEATURE);
		else if ( filter.equalsIgnoreCase("Add Orphan Entities") )
			return (dbEntity.Owner() == null);
		else
			return false;
	}
}

