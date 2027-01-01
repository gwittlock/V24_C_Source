
import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;
import java.util.Vector;


public class DupHitsSelect implements WengMacro
{
	private boolean DEBUG = false;
	
	public void main()
	{
		Msg.DiagnosticsEnable( DEBUG );
		
		try
		{
			Vector holes = HolesGet();
			DuplicatesSelect( holes );
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}

		Msg.DiagnosticsEnable( false );
	}
	
	// Get all of the tooled holes.
	private Vector HolesGet()
	{
		Vector	holes;
		DbHole	dbHole;
		DbTool	dbTool;
		int		count, indx;
		
		holes = new Vector();
		
		Selector.All( false );
		Selector.Hole( true );
		Selector.AddAll();
		
		count = Selector.Count();
		for (indx = 0; indx < count; ++indx )
		{
			dbHole = DbHole.DbHole( Selector.Get( indx ) );
			if (dbHole.Tool().IsLayer() == false)
				holes.add( dbHole );
		}
		
		Selector.Flush();
		
		return holes;
	}
	
	private void DuplicatesSelect( Vector holes )
	{
		DbHole	dbHoleA;
		DbHole	dbHoleB;
		int		count, indxA, indxB;
		
		count = holes.size();
		for (indxA = 0; indxA < count; ++indxA)
		{
			dbHoleA = (DbHole) holes.elementAt( indxA );
			if ( IsDuplicate( dbHoleA ) )
				continue;  // already marked by nested loop
				
			for (indxB = (indxA+1); indxB < count; ++indxB)
			{
				dbHoleB = (DbHole) holes.elementAt( indxB );
				if (dbHoleB == dbHoleA)
					continue;  // fencepost condition

				if ( IsDuplicate( dbHoleB ) )
					continue;  // already marked
					
				ConditionalHoleSelect( dbHoleA, dbHoleB );
			}
		}
		
		DupAttribsClear();
	}
	
	private void ConditionalHoleSelect( DbHole dbHoleA, DbHole dbHoleB )
	{
		Point ptA = dbHoleA.CenterPt();
		Point ptB = dbHoleB.CenterPt();
		
		if ( ptB.WithinTol( ptA, 1.e-3 ) )  // arbitrary tolerance
		{
			if (dbHoleA.Tool().Id() == dbHoleB.Tool().Id())
			{
				dbHoleB.IntSet( "dup", 1 );
				Selector.Add( dbHoleB );
			}
		}
	}
	
	private boolean IsDuplicate( DbHole dbHole )
	{
		return (dbHole.IntGet("dup") == 1);
	}

	private void DupAttribsClear()
	{
		DbEntity	dbEntity;
		int			count, indx;	
		
		count = Selector.Count();
		for (indx = 0; indx < count; ++indx)
		{
			dbEntity = Selector.Get( indx );
			dbEntity.AttribDelete("dup");
		}
	}
}

