import Weng.System.*;
import Weng.Access.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.Modeler.*;

//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
// Establishes the cutting sequence of a part.
//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
//
// Proper use of this macro requires the following:
//
// 1. You must first manually sequence the cutting entities using the
//    Sequence/Sequence_Order menu feature.
//
// 2. Run this macro after step 1
//
// The macro the attaches the "_expseq" attribute to all cutting
// entities in the part based upon the sequence order of each entity.
// CModelClfile::OptiCutOrder() then takes special action if it
// encounters a "_expseq" attribute.
//
public class ExplicitSequence implements WengMacro
{
	static private final boolean DEBUG = false; // Set to "true" to test!

	public void main()
	{
		DbEntity	dbSequence;
		int			count, indx;
		
		try
		{
			Selector.Restrictions( true );
			Selector.All( false );
			Selector.Sequence( true );
			Selector.AddAll();
			
			count = Selector.Count();
			for (indx = 0; indx < count; ++indx)
			{
				dbSequence = Selector.Get(indx);
				if ( dbSequence.Name().equalsIgnoreCase("WorkPkg1") )
				{
					SequenceNumbersAssign( dbSequence );
					break;
				}
			}
			
		}
		catch( Exception e )
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}

	private void SequenceNumbersAssign( DbEntity dbSequence )
	{
		DbEntity	dbEntity;
		String		msg;
		int			seqnum;
		
		msg = DbSeqIterator.Init( dbSequence.Id() );
		
		if (msg == null)
		{
			seqnum = 0;
			
			while (true)
			{
				dbEntity = DbSeqIterator.Get();
				if (dbEntity == null)
					break;
				
				dbEntity.IntSet( "_expseq", seqnum );
				++seqnum;
				
				DbSeqIterator.Next();
			}
		}
		else
		{
			Msg.Display( msg );
		}
	}
}
