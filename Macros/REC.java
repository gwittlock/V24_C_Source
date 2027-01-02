
import Weng.System.*;
import Weng.Math.*;
import Weng.Modeler.*;
import java.util.Vector;

public class REC implements WengMacro
{
	// At first delivery, the station was obtained from the user.
	// Now ToolFind() decides which tool to use based upon the
	// radius of the feature.
	//
	//    mac.station|int|Station#|1
	//
	private final boolean DEBUG = false;

	public REC()
	{
	}

	// This method is used by the Macro/Execute menu,
	// and applies REC toolpath the users selection set.
	public void main()
	{
		try
		{
			REC rec = new REC();

			rec.Execute();
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}

	// This method is used by CadDriver.java
	public void Execute()
	{
		if (DEBUG) Model.IntSet( "mac.station", 1 );

//		Selector.All( false );
//		Selector.Profile( true );
//		Selector.Restrictions( true );
//		Selector.AddAll();

		Apply();

		Selector.Flush();
	}

	private void Apply()
	{
		Vector<DbProfile>		rectangles;
		DbProfile	dbProfile;
		int			count, indx;

		// Find all untooled interior rectangular profiles.
		rectangles = RectanglesGet();
		if (DEBUG) Msg.Display( "rectangles: " + rectangles );

		count = ((rectangles == null) ? 0 : rectangles.size());
		for (indx = 0; indx < count; ++indx)
		{
			dbProfile = (DbProfile) rectangles.elementAt( indx );

			Generate( dbProfile );
		}
	}

	private void Generate( DbProfile dbProfile )
	{
		DbFeature	dbFeature = null;
		DbEntity	dbEntity = null;
		DbTool		dbTool = null;
		int			count, indx;

		dbTool = ToolFind( dbProfile );
		if (DEBUG) Msg.Display( "dbTool:" + dbTool );

		if (dbTool != null)
		{
			count = dbProfile.Count();
			for (indx = 0; indx < count; ++indx)
			{
				dbEntity = dbProfile.Get(indx);
				dbEntity.Tool( dbTool );
			}

			// Get the first entity in the profile.
			dbEntity = dbProfile.Get(0);
			dbEntity.IntSet( "recbegin", 1 );
			// Get the terminal entity in the profile.
			dbEntity = dbProfile.Get( dbProfile.Count() - 1 );
			dbEntity.IntSet( "recend", 1 );
		}
	}

	private Vector<DbProfile> RectanglesGet()
	{
		Vector<DbProfile>		results = null;
		DbProfile	dbProfile;
		int			count, indx;

		count = Selector.Count();
		if (DEBUG) Msg.Display( "RectanglesGet(): count: " + count );
		for (indx = 0; indx < count; ++indx)
		{
			dbProfile = DbProfile.DbProfile( Selector.Get(indx) );
			if (dbProfile != null) //  && dbProfile.RefCount() == 0)
			{
				if ( IsUntooledRectangle( dbProfile ) )
				{
					if (results == null)
						results = new Vector<DbProfile>();

					results.add( dbProfile );
				}
			}
		}

		return results;
	}

	// TODO: Make smarter ...
	private boolean IsUntooledRectangle( DbProfile dbProfile )
	{
		DbLine	dbLine;
		int		count, indx;
		// Msg.Diagnostic( "is layer:" + dbProfile.Tool().IntGet("Type_ID") + " bool:" + dbProfile.Tool().IsLayer() );
		return ( dbProfile.Tool().IsLayer() );
//		return ( dbProfile.Tool().IntGet("Type_ID") >= (int) Const.UNDEFINED );
		/*
Msg.Display("refCount:" + dbProfile.RefCount());
		if (dbProfile.RefCount() > 0)
			return false;  // assume tooled because of the reference
Msg.Display("count:" + dbProfile.Count());

		count = dbProfile.Count();
		if (count != 4)
			return false;

		if (DEBUG) Msg.Display( "rectangles: " + count );

		for (indx = 0; indx < count; ++indx)
		{
			dbLine = DbLine.DbLine( dbProfile.Get(indx) );
			if (dbLine == null)
				return false;
		}

		return true;
		*/
	}

	private DbTool ToolFind( DbProfile dbProfile )
	{
		DbTool	dbTool;
		DbLine	dbLine;
		double	len, minlen;
		int		stationNo;

		dbTool = null;

		minlen = Const.UNDEFINED;

		dbLine = DbLine.DbLine( dbProfile.Get(0) );
		len = dbLine.Length();
		if (len < minlen)
			minlen = len;

		dbLine = DbLine.DbLine( dbProfile.Get(1) );
		len = dbLine.Length();
		if (len < minlen)
			minlen = len;


			String mach = Model.StringGet("MachCfg");
//					Msg.Display( "machine   # " + mach + " line " + minlen );
			if ( mach.equalsIgnoreCase("CEEMCO") )
				{
						if (minlen > 2.960)
						stationNo = 84;
						else if (minlen < 2.960 && minlen > 1.0)
						stationNo = 23;
						else if (minlen < 1.0 && minlen > .75)
						stationNo = 62;
						else if (minlen < .75 && minlen > .5)
						stationNo = 69;
						else if (minlen < .5 && minlen > .25)
						stationNo = 75;
						else
						stationNo = 0;
//					Msg.Display( "Can not locate tool having Station# " + stationNo );
				}
			else if ( mach.equalsIgnoreCase("A3MFG") )
				{
						if (minlen > 2.960)
						stationNo = 84;
						else if (minlen < 2.960 && minlen > 1.3)
						stationNo = 23;
						else if (minlen < 1.3 && minlen > .75)
						stationNo = 17;
						else if (minlen < .75 && minlen > .5)
						stationNo = 56;
						else if (minlen < .5 && minlen > .25)
						stationNo = 9;
						else
						stationNo = 0;
//					Msg.Display( "Can not locate tool having Station# " + stationNo );
				}
			else if ( mach.equalsIgnoreCase("US Chutes") )
				{
						if (minlen > 2.0)
						stationNo = 24;
						else if (minlen < 2.0 && minlen > 1.3)
						stationNo = 32;
						else if (minlen < 1.3 && minlen > .75)
						stationNo = 1;
						else if (minlen < .75 && minlen > .5)
						stationNo = 61;
						else if (minlen < .5 && minlen > .25)
						stationNo = 19;
						else
						stationNo = 0;
//					Msg.Display( "Can not locate tool having Station# " + stationNo );
				}
			else if ( mach.equalsIgnoreCase("delta") )
				{
						if (minlen > 2.960)
						stationNo = 23;
						else if (minlen < 2.960 && minlen > 1.0)
						stationNo = 4;
						else if (minlen < 1.0 && minlen > .75)
						stationNo = 3;
						else if (minlen < .75 && minlen > .5)
						stationNo = 2;
						else if (minlen < .5 && minlen > .25)
						stationNo = 2;
						else
						stationNo = 0;
//					Msg.Display( "Can not locate tool having Station# " + stationNo );
				}
				else
				{
//					if (minlen > 50.0)
//						stationNo = 81;
//					else if (minlen < 50.0 && minlen > 22.2)
//						stationNo = 72;
//					else if (minlen < 22.2 && minlen > 10.3)
//						stationNo = 76;
//					else if (minlen < 10.3 && minlen >  7.3)
//						stationNo = 75;
//					else if (minlen <  7.3 && minlen >  6.35)
//						stationNo = 74;
//					else
						stationNo = 0;
				}

//		Msg.Display( "tool having Station# " + stationNo );



		if (stationNo > 0)
		{
			dbTool = Model.ToolByStation( stationNo );
			if (dbTool == null)
			{
				Msg.Display( "Can not locate tool having Station# " + stationNo );
			}
		}
		return dbTool;
	}
}
