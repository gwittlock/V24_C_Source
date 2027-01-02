// mac.length|dbl|Length|1.0
// mac.width|dbl|Width|1.0
// mac.space|dbl|Minimum Hole Space|11
// mac.left|combo|Left Tabs - Trim|Trim|Tabs
// mac.right|combo|Right Tabs - Trim|Trim|Tabs
// mac.top|combo|Top Tabs - Trim|Trim|Tabs
// mac.bottom|combo|Bottom Tabs - Trim|Nothing|Tabs|No Tabs
// mac.rad|combo|Rad on-off|Off|On
// mac.holes|combo|Holes on-off|Off|On



import Weng.System.*;
import Weng.Geometry.*;
import Weng.Modeler.*;
//import java.util.Vector;

public class Diamond_HMB_MS implements WengMacro
{
	private final boolean DEBUG = false;

	private final int INT = 2;
	private final int DBL = 3;
	private final int STR = 4;

	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Inner-class definition
	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=

		protected class Param
		{

			Param( String name, int ival )
			{
				m_name = name;
				m_type = INT;
				m_ival = ival;
			}

			Param( String name, double dval )
			{
				m_name = name;
				m_type = DBL;
				m_dval = dval;
			}

			Param( String name, String sval )
			{
				m_name = name;
				m_type = STR;
				m_sval = sval;
			}

			public String Name()	{ return m_name; }
			public int Type()		{ return m_type; }
			public int Ival()		{ return m_ival; }
			public double Dval()	{ return m_dval; }
			public String Sval()	{ return m_sval; }

			private String	m_name;
			private int		m_type;
			private String	m_sval;
			private int 	m_ival;
			private double	m_dval;
		}

	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// End inner-class defintion
	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=

	public Diamond_HMB_MS()
	{

	}


	public void main()
	{
		try
		{
			Diamond_HMB_MS hmbms = new Diamond_HMB_MS();
			hmbms.Execute();
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}





	public void Execute()
	{
		DbFeature dbFeature;
		DbFeature dbFeatureA;
		DbFeature dbFeatureB;
		DbFeature dbFeatureC;
		DbFeature dbFeatureD;
		DbFeature dbFeatureE;
		DbFeature dbFeatureF;
		DbFeature dbFeatureG;
		DbFeature dbFeatureH;

		String top = Model.StringGet( "mac.top" );
		String bottom = Model.StringGet( "mac.bottom" );
		String left = Model.StringGet( "mac.left" );
		String right = Model.StringGet( "mac.right" );
		String rad = Model.IntGet( "mac.rad" );
		
	//	Msg.Display("Hole Rad is " + rad);
		
		String holes = Model.StringGet( "mac.holes" );
		DbHole	dbHole;
		double feed = 2.8;
		double feed2 = 0.9;
//		DbTool dbToolB = Model.ToolByStation(10265);//( 10265 )(1016);
		DbTool	dbToola;// = Model.ToolByStation(10141);//0.141 rnd
		DbTool	dbToold;//22.2 sq
		DbTool	dbToolf;//2.9 x 0.125 rec
		DbTool	dbTool;//0.250 RAD
		dbTool = new DbTool("Layer_1");
		dbTool.Color( DbEntity.RGB(455,455,0) );
		double length = Model.DoubleGet( "mac.length" );
		double width = Model.DoubleGet( "mac.width" );
		double space = Model.DoubleGet( "mac.space" );
		String	params;
		String mach = Model.StringGet("MachCfg");
		Msg.Display( "string rad: " + rad );
//			DbTool		prev_tool;
//			prev_tool = Model.ActiveToolGet();

			dbTool = Model.ToolGet("Layer_1");
				Point ptA = null;
				Point ptB = null;
				Point ptC = null;
				Point ptD = null;
				Point ptE = null;
				Point ptF = null;
				Point ptG = null;
				Point ptH = null;
			if ( rad.equalsIgnoreCase( "1" ) )
			{
				ptA = new Point( .3, 0 , 0. );
				ptB = new Point( length-.3, 0, 0. );
				ptC = new Point( length,.3, 0. );
				ptD = new Point( length, width-.3, 0. );
				ptE = new Point( length -.3, width , 0. );
				ptF = new Point( .3, width, 0. );
				ptG = new Point( 0,width-.3, 0. );
				ptH = new Point( 0, .3, 0. );
			}
			else
			{
				ptA = new Point( .02, 0 , 0. );
				ptB = new Point( length-.02, 0, 0. );
				ptC = new Point( length,.02, 0. );
				ptD = new Point( length, width-.02, 0. );
				ptE = new Point( length -.02, width , 0. );
				ptF = new Point( .02, width, 0. );
				ptG = new Point( 0,width-.02, 0. );
				ptH = new Point( 0, .02, 0. );
			}

			DbProfile dbProfile = new DbProfile();
			DbProfile dbProfileA = new DbProfile();
			DbProfile dbProfileB = new DbProfile();
			DbProfile dbProfileC = new DbProfile();
			DbProfile dbProfileD = new DbProfile();
			DbProfile dbProfileE = new DbProfile();
			DbProfile dbProfileF = new DbProfile();
			DbProfile dbProfileG = new DbProfile();
			DbProfile dbProfileH = new DbProfile();
//			Portal.Execute( "admin:prepare:");
			Portal.Execute( "create:command: x=" + length/2 +",y=" + width/2 +",z=0,pos=2,angle=0,cmd=\"" + length + " x " + width + "\"");
//			Portal.Execute( "admin:commit:");
			String myrad = "Off";
			String myhole = "Off";
			if( rad.equalsIgnoreCase( "On" )) myrad = "On";
			if( holes.equalsIgnoreCase( "On" )) myhole = "On";

//		Portal.Execute( "admin:prepare:");
		Portal.Execute( "create:command: x=" + length/2 +",y=" + (width -1.25) + ",z=0,pos=2,angle=0,cmd=\" Corner Radius is: " + myrad + "\"");
//		Portal.Execute( "admin:commit:");
//		Portal.Execute( "admin:prepare:");
		Portal.Execute( "create:command: x=" + length/2 +",y=" + 1.25 + ",z=0,pos=2,angle=0,cmd=\" Mounting Holes are: " + myhole + "\"");
//		Portal.Execute( "admin:commit:");
/*
			if ( top.equalsIgnoreCase( "1" ) )
			{
				dbToola = Model.ToolByStation( 7620500);
				dbProfile.Append( new DbLine( ptE, ptF ) );
				dbFeature = Toolpath.Profile( dbProfile, dbToola, -1, 0, 90, 0);
				FeedrateApply( dbFeature, feed );
			}

			if ( bottom.equalsIgnoreCase( "1" ) )
			{
				dbToola = Model.ToolByStation( 7620500);
				dbProfileA.Append( new DbLine( ptA, ptB ) );
				dbFeatureA = Toolpath.Profile( dbProfileA, dbToola, -1, 0, 90, 0);
				FeedrateApply( dbFeatureA, feed );
			}

			if ( left.equalsIgnoreCase( "1" ) )
			{

				dbToola = Model.ToolByStation( 7620500);
				dbProfileB.Append( new DbLine( ptG, ptH ) );
				dbFeatureB = Toolpath.Profile( dbProfileB, dbToola, -1, 0, 90, 0);
				FeedrateApply( dbFeatureB, feed );
			}
			if ( right.equalsIgnoreCase( "1" ) )
			{

				dbToola = Model.ToolByStation( 7620500);
				dbProfileC.Append( new DbLine( ptC, ptD ) );
				dbFeatureC = Toolpath.Profile( dbProfileC, dbToola, -1, 0, 90, 0);
				FeedrateApply( dbFeatureC, feed );
			}
			dbTool = new DbTool("Layer_2");
			dbTool.Color( DbEntity.RGB(455,455,0) );
			dbTool = Model.ToolGet("Layer_2");
			ptA = new Point( .0, 0 , 0. );
			ptB = new Point( length, 0, 0. );
			ptC = new Point( length,0, 0. );
			ptD = new Point( length, width, 0. );
			ptE = new Point( length, width , 0. );
			ptF = new Point( 0, width, 0. );
			ptG = new Point( 0,width, 0. );
			ptH = new Point( 0, 0, 0. );

			dbProfile = new DbProfile();

			if ( top.equalsIgnoreCase( "0" ) )
			{
				dbToola = Model.ToolByStation( 7620500);
				dbProfileD.Append( new DbLine( ptE, ptF ) );
				dbFeatureD = Toolpath.Profile( dbProfileD, dbToola, -1, 0, 90, 0);
				FeedrateApply( dbFeatureD, feed2 );
			}
			if ( top.equalsIgnoreCase( "2" ) )
			{
				dbToola = Model.ToolByStation( 7620500);
				dbProfileE.Append( new DbLine( ptE, ptF ) );
				dbFeatureE = Toolpath.Profile( dbProfileE, dbToola, -1, 0, 90, 0);
				FeedrateApply( dbFeatureE, feed );
			}
			if ( bottom.equalsIgnoreCase( "2" ) )
			{
				dbToola = Model.ToolByStation( 7620500);
				dbProfileF.Append( new DbLine( ptA, ptB ) );
				dbFeatureF = Toolpath.Profile( dbProfileF, dbToola, -1, 0, 90, 0);
				FeedrateApply( dbFeatureF, feed );
			}
			if ( bottom.equalsIgnoreCase( "1" ) )
			{
//				dbToola = Model.ToolByStation( 7620500);
//				dbProfile.Append( new DbLine( ptE, ptF ) );
//				dbFeature = Toolpath.Profile( dbProfile, dbToola, -1, 0, 90, 0);
//				FeedrateApply( dbFeature, feed );
			}
			if ( left.equalsIgnoreCase( "0" ) )
			{

				dbToola = Model.ToolByStation( 7620500);
				dbProfileG.Append( new DbLine( ptG, ptH ) );
				dbFeatureG = Toolpath.Profile( dbProfileG, dbToola, -1, 0, 90, 0);
				FeedrateApply( dbFeatureG, feed2 );
			}
			if ( right.equalsIgnoreCase( "0" ) )
			{

				dbToola = Model.ToolByStation( 7620500);
				dbProfileH.Append( new DbLine( ptC, ptD ) );
				dbFeatureH = Toolpath.Profile( dbProfileH, dbToola, -1, 0, 90, 0);
				FeedrateApply( dbFeatureH, feed2 );
			}

/*
			if ( type.equalsIgnoreCase( "Top & Bottom" ) )
			{
				dbProfile.Append( new DbLine( ptC, ptD ) );
				dbProfile.Append( new DbLine( ptG, ptH ) );
			}
			else
			{
				dbProfile.Append( new DbLine( ptA, ptB ) );
				dbProfile.Append( new DbLine( ptE, ptF ) );
			}

*/








			dbTool  = Model.ToolByStation(375250);



				if ( rad.equalsIgnoreCase( "On" ) )
				{
					// not done yet
					dbHole = new DbHole( 0.0, 0.0, 0., 1.e-1, 0. );
					dbHole.Tool( dbTool );
					dbHole.DoubleSet( "orient", 90.000000  );

					dbHole = new DbHole( 0.0, width, 0., 1.e-1, 0. );
					dbHole.Tool( dbTool );
					dbHole.DoubleSet( "orient", 0.000000  );

					dbHole = new DbHole( length, width, 0., 1.e-1, 0. );
					dbHole.Tool( dbTool );
					dbHole.DoubleSet( "orient", 270.000000  );

					dbHole = new DbHole( length, 0.0, 0., 1.e-1, 0. );
					dbHole.Tool( dbTool );
					dbHole.DoubleSet( "orient", 180.000000  );
				}






			dbToola  = Model.ToolByStation(10141);

			if ( holes.equalsIgnoreCase( "On" ) )
			{

					double spreadA;


					dbHole = new DbHole( 0.4375, 0.4375, 0., 1.e-1, 0. );
					dbHole.Tool( dbToola );

					dbHole = new DbHole( length -0.4375, 0.4375, 0., 1.e-1, 0. );
					dbHole.Tool( dbToola );

					dbHole = new DbHole( length - 0.4375, width - 0.4375, 0., 1.e-1, 0. );
					dbHole.Tool( dbToola );

					dbHole = new DbHole( 0.4375, width -0.4375, 0., 1.e-1, 0. );
					dbHole.Tool( dbToola );

				double myLength = (length - 0.875);
				double myWidth = (width - 0.875);


				double countL = Math.floor(myLength / space);
				double countW = Math.floor(myWidth / space);
				if(Math.floor(myLength /space) == 1)
				{
					countL =2;
				}
				double stepL = myLength / countL;
				double mystepL = stepL;
				if(Math.floor(myWidth /space) == 1)
				{
					countW =2;
				}
				double stepW = myWidth / countW;
				double mystepW = stepW;
				int indx2, indx;

	//			Msg.Display("length  newlength  "  + countL);
					for (indx2 = 1; indx2 < countL; ++indx2)
					{
						dbHole = new DbHole( stepL + 0.4375, width -0.4375, 0., 1.e-1, 0. );
						dbHole.Tool(dbToola);
						dbHole = new DbHole( stepL + 0.4375, 0.4375, 0., 1.e-1, 0. );
						dbHole.Tool(dbToola);
						stepL = stepL + mystepL;
					}
					for (indx = 1; indx < countW; ++indx)
					{
						dbHole = new DbHole( 0.4375, stepW + 0.4375, 0., 1.e-1, 0. );
						dbHole.Tool(dbToola);
						dbHole = new DbHole( length - 0.4375, stepW + 0.4375, 0., 1.e-1, 0. );
						dbHole.Tool(dbToola);
						stepW = stepW + mystepW;
					}
			}

//			ClampZone_S Clzone = new ClampZone_S();

//			Clzone.Execute();

//		}
//		catch (Exception e)
//		{
//			Msg.Display("exception");
//			ExceptionPrinter.StackTracePrint( e );
//		}

	}


	private void FeedrateApply( DbContainer dbContainer, double feed )
	{
		DbEntity	dbEntity;
		int	count, indx;

		if (dbContainer != null)
		{
			count = dbContainer.Count();
			for (indx = 0; indx < count; ++indx)
			{
				dbEntity = dbContainer.Get(indx);


				if (dbEntity.Type() == Const.FEATURE || dbEntity.Type() == Const.PROFILE )
				{
					FeedrateApply( DbContainer.DbContainer( dbEntity ), feed );
				}
				else
				{
					dbEntity.DoubleSet( "feed", feed );
				}
			}
		}
	}
}

