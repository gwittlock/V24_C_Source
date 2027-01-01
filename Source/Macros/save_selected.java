
// mac.file|str|Filename|---

import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;
import java.util.Arrays;

public class save_selected implements WengMacro
{
	private boolean DEBUG = false;
	
	int []	m_entity_ids;
	
	public void main()
	{
		DbEntity	dbEntity;
		int			count, indx;
		
		try
		{
			Msg.DiagnosticsEnable( DEBUG );
			
			Initialize();
			if (m_entity_ids != null)
			{
				Selector.Flush();

				Selector.All(true);
				Selector.Restrictions(false);
				Selector.AddAll();
				
				count = Selector.Count();
				for (indx = 0; indx < count; ++indx)
				{
					dbEntity = Selector.Get(indx);
					if ( AcceptedType( dbEntity ) )
					{
						if (Find( dbEntity ) == false)
							dbEntity.Delete();
					}
				}
				
				// Be nice and delete any empty containers that were created
				// during the process of deleting the atomic-level entities.
				Portal.Execute("Create:Empty:");
				Model.ExportMM2( FilePath() );
				
				// Ugh. This does not work because the
				// undo buffer is still open.
				//    Portal.Execute("Admin:Undo:");
			}

			Msg.DiagnosticsEnable( false );
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}
	
	private void Initialize()
	{
		m_entity_ids = Allocate();
		if (m_entity_ids != null)
		{
			Collect();
			Arrays.sort( m_entity_ids );
			
			if ( DEBUG )
			{
				for (int indx = 0; indx < m_entity_ids.length; ++indx)
				{
					Msg.Diagnostic( "id[" + indx + "] = " + m_entity_ids[indx] );
				}
			}
		}
	}
	
	private int [] Allocate()
	{
		DbEntity	dbEntity;
		int			count, indx;
		int			total;
		
		total = 0;
		
		count = Selector.Count();
		for (indx = 0; indx < count; ++indx)
		{
			dbEntity = Selector.Get(indx);
			if ( AcceptedType( dbEntity ) )
				++total;
		}
		
		return ((total > 0) ? new int[total] : null);
	}
	
	private void Collect()
	{
		DbEntity	dbEntity;
		int			count, indx;
		int			total;
		
		total = 0;
		
		count = Selector.Count();
		for (indx = 0; indx < count; ++indx)
		{
			dbEntity = Selector.Get(indx);
			if ( AcceptedType ( dbEntity ) )
			{
				m_entity_ids[total] = dbEntity.Id();
				++total;
			}
		}
	}
	
	private boolean Find( DbEntity dbEntity )
	{
		return (Arrays.binarySearch( m_entity_ids, dbEntity.Id() ) >= 0);
	}
	
	private boolean AcceptedType( DbEntity dbEntity )
	{
		switch ( dbEntity.Type() )
		{
		case Const.LINE:
		case Const.ARC:
		case Const.HOLE:
		case Const.COMMAND:
			return true;
			
		default:
			return false;
		}
	}
	
	private String FilePath()
	{
		String	src;
		String	dst;
		int		indx, jndx;
				
		src = Model.StringGet("ProjNum");
		if ( DEBUG )
			Msg.Diagnostic( "src <" + src + ">" );
		
		indx = src.lastIndexOf("\\");
		jndx = src.lastIndexOf(".");
		
		dst = src.substring( 0, (indx+1) )
			+ Model.StringGet("mac.file")
			+ src.substring( jndx, src.length() );
		
		if ( DEBUG )
			Msg.Diagnostic( "path <" + dst + ">" );
			
		return dst;
	}
}
