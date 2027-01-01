
import Weng.System.*;
import Weng.Modeler.*;


// In the context of editing a pattern, processes the selected entities in
// their selection order, removes each from its owner and places them all
// in a new (same) container. Said container then replaces (in the pattern)
// all emptied containers and removes the all empty containers from the model.
//
// eg.  Given				Yields
//      ---------------		-------------
//		Pattern				Pattern
//			Feature				Feature
//				*Line				Hole
//			Feature				Hole
//				*Line			Hole
//			Feature				Hole
//				*Line			Feature
//			Feature					Line
//				*Line				Line
//			Feature					Line
//				Hole				Line
//			Hole
//			Hole
//			Hole
public class PunchOrder implements WengMacro
{
	public void main()
	{
		try
		{
			DbFeature	dbFeature;
			DbPattern	dbPattern;
			int			count;
			
			dbFeature = null;
			
			count = Selector.Count();
			if (count > 0)
			{
				// ASSUMPTION: Since this macro is applied in the context of
				// editing a pattern, any entity in the selection set serves
				// as an exemplar for obtaining the pattern.
				dbPattern = PatternGet( Selector.Get(0) );
				if (dbPattern != null)
					dbFeature = EntitiesReparent( dbPattern );
			}
			
			Msg.Display( ((dbFeature == null) ? "Failed" : "Succeeded.") );
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}
	
	private DbPattern PatternGet( DbEntity dbEntity )
	{
		DbPattern	dbPattern;
		DbEntity	owner;
		
		dbPattern = null;
		
		owner = dbEntity.Owner();
		while (true)
		{
			if (owner == null)
				break;  // Something is very wrong.
			
			dbPattern = DbPattern.DbPattern( owner );
			if (dbPattern != null)
				break;  // We found it.
			
			owner = owner.Owner();
		}
		
		
		return dbPattern;
	}
	
	private DbFeature EntitiesReparent( DbPattern dbPattern )
	{
		DbFeature	dbFeature;
		DbEntity	dbEntity;
		int			count, indx;
		
		dbFeature = null;
		
		count = Selector.Count();
		for (indx = 0; indx < count; ++indx)
		{
			dbEntity = Selector.Get( indx );
			if ( IsOkToAdd( dbEntity ) )
			{
				if (dbFeature == null)
					dbFeature = new DbFeature();
				
				// This next call changes the ownership.
				dbFeature.Append( dbEntity );
			}
		}
		
		if (dbFeature != null)
		{
			dbPattern.Append( dbFeature );
			
			// We flush the selector because 1) it provides a visual clue that
			// we've succeedee and 2) it prevents entities from lingering about
			// in the selection set when it is used successively.
			Selector.Flush();
			
			// Prevent empty containers from appearing the entity list.
			Portal.Execute( "Model:Purge:" );
		}
			
		return dbFeature;
	}
	
	private boolean IsOkToAdd( DbEntity dbEntity )
	{
		DbContainer	dbContainer = DbContainer.DbContainer( dbEntity );
		return (dbContainer == null);
		
	}
}


