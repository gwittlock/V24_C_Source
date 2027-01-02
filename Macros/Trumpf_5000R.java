// cg.xload|dbl|Load X|0.000
// cg.yload|dbl|Load Y add 240.0|140.010
// cg.spin|int|Spin Sheet|1650
// cg.actdie|dcombo|Active Die|On|Off|On
// cg.lower|dbl|Active Die Offset|3.0
// cg.slugs|dbl|Slug Dump Control|122000
// cg.Ydrop|dbl|Y Drop move|50.0
// cg.Xdrop|dbl|X Drop move|0.0
// cg.pins|dcombo|Use repo pins|Off|On|Off
// cg.foot|dcombo|Pressure foot thick Matl|On|Off|On


import Weng.System.*;
import Weng.Modeler.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.CodeGen.*;
import Weng.Access.*;
import java.io.*;
import java.util.*;


public class Trumpf_5000R implements WengMacro
{
	// Trumpf 5000 12/2/2010
	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Frequently modified values.
	// may use later to id programmer//cg.prog|combo|Programmer|JH|GW|Other
	private final boolean DEBUG = false;
	private final boolean TYPE = false;
	private final double ReLoadPart = 30.0 / 60.;
	
	private double RAPID_RATE = 35000;		// ipm (previously a constant)
	private final double DROP_DOOR_TIME = 3.0 / 60;
	private final double TOOL_CHANGE_TIME = 6.0 / 60.;		
	private final double PUNCH_HIT_TIME = 0.41 / 60;
	private final double TAP_HIT_TIME = 1.76/60;	
	String currentWorkingDir = System.getProperty("user.dir");
	String ver = currentWorkingDir.substring(30,34);	
	boolean m_useSeqNum = true;
	int m_seqNum = 1;
	int m_seqNumInc = 2;

	public class ToolData
	{
		public int		toolNo;
		public int		toolType;
		public int		doff;
		public double	stationSize;
		public double	Primary;
		public double	Secondary;				
		public double	pitch;
		public double	Diameter;
		public double	width;
		public double	length;
		public String	toolDesc;
	}

	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Main processing loop.
	//
	public void main()
	{
		int fileStatus;

		try
		{
			if (DEBUG) Msg.Display("Initializing");
			Initialize();
			if (DEBUG) Msg.Display("Finished initializing");

			fileStatus = output.Open();

			output.Open();


			while ( !clfile.AtEnd() )
			{
				clfile.Read();

				if (DEBUG && TYPE) output.Dump( "  >> record type: " + clfile.RecType() );

				switch ( clfile.RecType() )
				{
				case Clfile.eClampInfo:
					ClampInfo();
					break;
				case Clfile.eStartProgEnd:
					StartProgram();
					break;
				case Clfile.eEndProgEnd:
					EndProgram();
					break;
				case Clfile.eRapid:
					Disengage();
					break;
				case Clfile.eLine:
					Line();
					break;
				case Clfile.eCwArc:
				case Clfile.eCcwArc:
					Arc();
					break;
				case Clfile.eDrillHole:
					Hole();
					break;
				case Clfile.eToolChangeEnd:
					ToolChange();
					break;
				case Clfile.eHoldCommand:
					m_xHold = clfile.Xe();
					m_yHold = clfile.Ye();
					break;
				case Clfile.eRepoCommand:
					Repo();
					break;
				case Clfile.eDropCommand:
					Drop();
					break;
				case Clfile.eStopCommand:
					Stop();
					break;

				}
			}

			output.Close();

//			if (fileStatus == OutSys.FILE)
//				RenameFile();
		}
		catch(Exception e)
		{
			ExceptionPrinter.StackTracePrint(e);
		}

		Finalize();
	}

	private void Initialize()
	{
		clfile = new Clfile();
		output = new OutSys();

		ClassVarsInit();
			if (DEBUG) Msg.Display("VarsInit");
		SymbolsInit();
			if (DEBUG) Msg.Display("Symbols");
		ClampsInit();

		G40.Uncond();

		M41.Uncond();

		PUNCH.Uncond(0);
	}
	private void ClampCheck( double xe )
	{
		double clamp =0.0;
		clamp = m_xLoad;

//		myrepoLocation = myrepoLocation * -1;

//Msg.Display( " RepoLocation second"  + clrepo);
//Msg.Display( " Clamp position "  + clamp);
		int myzone = 1;
		double mycl1max = -82 + (clamp1 * 130) + clrepo + clamp;
//Msg.Display( " RepoLocation second "  + myrepoLocation);
		double mycl1min = -282 + (clamp1 * 130) + clrepo + clamp;
		double mycl2max = -82 + (clamp2 * 130) + clrepo + clamp;
		double mycl2min = -282 + (clamp2 * 130) + clrepo + clamp ;
		double mycl3max = -82 + (clamp3 * 130) + clrepo + clamp;
		double mycl3min = -282 + (clamp3 * 130) + clrepo + clamp;
		double mycl4max = -82 + (clamp4 * 130) + clrepo + clamp;
		double mycl4min = -282 + (clamp4 * 130) + clrepo + clamp;
//Msg.Display( " RepoLocation second "  + myrepoLocation);
		if(myrepoLocation != 0)
		{
			myzone = 2;
		}
		if(xe < mycl1max & xe > mycl1min)
		{
			Msg.Display( " Punch under clamp - 1 - or impossible move X location:" + xe);
		}
		if(xe < mycl2max & xe > mycl2min)
		{

			Msg.Display( " Punch under clamp - 2 - or impossible move X location:" + xe);
		}
		if(xe < mycl3max & xe > mycl3min)
		{
			Msg.Display( " Punch under clamp - 3 - or impossible move X location:" + xe);
		}
		if(xe < mycl4max & xe > mycl4min)
		{
			Msg.Display( " Punch under clamp - 4 - or impossible move X location:" + xe);
		}

	}

	private void ClampCheckMu( double xe )
	{
//		myrepoLocation = myrepoLocation * -1;		
//Msg.Display( " MyRepo " + clrepo);
		int myzone = 1;
		double clamp =0.0;
		clamp = m_xLoad;
//		myrepoLocation = 0 - myrepoLocation;		
//		myrepoLocation = + clamp;
		double mycl1max = -57 + (clamp1 * 130) + clrepo + clamp;
		double mycl1min = -303 + (clamp1 * 130) + clrepo + clamp;
		double mycl2max = -57 + (clamp2 * 130) + clrepo + clamp;
		double mycl2min = -303 + (clamp2 * 130) + clrepo + clamp;
		double mycl3max = -57 + (clamp3 * 130) + clrepo + clamp;
		double mycl3min = -303 + (clamp3 * 130) + clrepo + clamp;
		double mycl4max = -57 + (clamp4 * 130) + clrepo + clamp;
		double mycl4min = -303 + (clamp4 * 130) + clrepo + clamp;
//Msg.Display( " RepoLocation "  + myrepoLocation);
		if(myrepoLocation != 0)
		{
			myzone = 2;
		}
		if(xe < mycl1max & xe > mycl1min)
		{
			Msg.Display( " Multi Punch under clamp - 1 - or impossible move X location:" + xe  );
		}
		if(xe < mycl2max & xe > mycl2min)
		{
			Msg.Display( " Multi Punch under clamp - 2 - or impossible move X location:" + xe);
		}
		if(xe < mycl3max & xe > mycl3min)
		{
			Msg.Display( " Multi Punch under clamp - 3 - or impossible move X location:" + xe);
		}
		if(xe < mycl4max & xe > mycl4min)
		{
			Msg.Display( " Multi Punch under clamp - 4 - or impossible move X location:" + xe);
		}

	}
	
	private void ClampSafe( DbEntity dbEntity )
	{
//		myrepoLocation = myrepoLocation * -1;		
//Msg.Display( " MyRepo " + clrepo);
		DbCurve	dbCurve;		
		dbCurve = DbCurve.DbCurve( dbEntity );
		Point LinePS = dbCurve.StartPt();
		Point LinePE = dbCurve.EndPt();		
		int myzone = 1;
		double clamp =0.0;
		clamp = m_xLoad;
		double xr, xl, xm, yt;
		int toolNo = dbEntity.Tool().IntGet( "NC_Code_Number" );
		boolean coll1 = false;
		boolean coll2 = false;
		boolean coll3 = false;
		boolean coll4 = false;		
		m_clamp[1]= new SafeZone();
		if(toolNo > 9999)
		{
			xr = 284 + 27;
			xl = 180 + 27;
			xm = 84;
			yt = 72 + 27;			
		}
		else
		{
			xr = 284;
			xl = 180;
			xm = 84;
			yt = 72;
		}
		
		
		

m_clamp[1].Set(
				-xl + (clamp1 * 130) + clrepo + clamp, -10,
				(-xr + (clamp1 * 130) + clrepo + clamp),
				(-10),  // - width),
				(-xm + (clamp1 * 130) + clrepo + clamp),
				(yt) );  // - width) );
	 coll1 = m_clamp[1].Collision(LinePS, LinePE, 0.0);
	 
m_clamp[1].Set(
				-xl + (clamp2 * 130) + clrepo + clamp, -10,
				(-xr + (clamp2 * 130) + clrepo + clamp),
				(-10),  // - width),
				(-xm + (clamp2 * 130) + clrepo + clamp),
				(yt) );  // - width) );
	 coll2 = m_clamp[1].Collision(LinePS, LinePE, 0.0);
	 
m_clamp[1].Set(
				-xl + (clamp3 * 130) + clrepo + clamp, -10,
				(-xr + (clamp3 * 130) + clrepo + clamp),
				(-10),  // - width),
				(-xm + (clamp3 * 130) + clrepo + clamp),
				(yt) );  // - width) );
	 coll3 = m_clamp[1].Collision(LinePS, LinePE, 0.0);
m_clamp[1].Set(
				-xl + (clamp4 * 130) + clrepo + clamp, -10,
				(-xr + (clamp4 * 130) + clrepo + clamp),
				(-10),  // - width),
				(-xm + (clamp4 * 130) + clrepo + clamp),
				(yt) );  // - width) );
	 coll4 = m_clamp[1].Collision(LinePS, LinePE, 0.0);	 	 	 						
//Msg.Display( " RepoLocation "  + myrepoLocation);
		if(myrepoLocation != 0)
		{
			myzone = 2;
		}
		if(coll1)
		{
			Msg.Display( " Punch under clamp - 1 - or impossible move X location:" );
		}
		if(coll2)
		{
			Msg.Display( " Punch under clamp - 2 - or impossible move X location:" );
		}
		if(coll3)
		{
			Msg.Display( " Punch under clamp - 3 - or impossible move X location:" );
		}
		if(coll4)
		{
			Msg.Display( " Punch under clamp - 4 - or impossible move X location:" );
		}				
	}	
	
	private void Finalize()
	{
		clfile = null;
		output = null;
	}

	private void RenameFile()
	{
		File	srcFile;
		File	dstFile;
		String	srcName;
		String	dstName;
		String	ext;
		File	tmp;
		int		indx, jndx;

		srcName = output.Path();
		indx = srcName.lastIndexOf('\\');
		jndx = srcName.lastIndexOf('.');

		if (jndx < indx)
		{
			// No file extension found?
			dstName = srcName + ".CNC";
		}
		else
		{
			dstName = srcName.substring( 0, indx ) + ".CNC";
		}

		srcFile = new File( srcName );
		dstFile = new File( dstName );

		srcFile.renameTo( dstFile );
	}

	private void ToolReport()
	{
		int [] toolNums;
		int count, indx;
		int toolNo, NewToolNo;

		toolNums = new int[40];
		count = 0;
//Msg.Display("we are here:1 ");
		clfile.StatePush();
		FileWriter	file;
		String filename = "c:\\Program Files (x86)\\WE-CIM\\" + ver + "\\tools.txt";
//		String filename = Paths.get("").toAbsolutePath() & "\\tools.txt";
//		Msg.Display("filename " + filename);
				try
				{		    
					file = new FileWriter( filename );	
					while ( !clfile.AtEnd() )
					{
						clfile.Read();
			
			
						if (clfile.RecType() == Clfile.eToolChangeEnd)
						{
						    toolNo = clfile.Int("NC_Code_Number");
						    String run = "Tool = " + toolNo + "   :" + clfile.Str( "Description" );
							file.write( run);
							file.write( "\r\n" );
						    for (indx = 0; indx < count; ++ indx)
						    {
						    	if (toolNums[indx] == toolNo)
						    		break;
						    }
			
						    if (indx >= count)
						    {
						    	toolNums[count] = toolNo;
						    	++count;
						    }
						}
					}
				file.close();
				}					
				catch (Exception e)
				{
					ExceptionPrinter.StackTracePrint( e );
				}
		clfile.StatePop();
//Msg.Display("we are here:2 ");		
		output.Dump( "ZA,DA," + count );
		int mycount = 1;
		for (indx = 0; indx < count; ++indx)
		{
			toolNo = toolNums[indx];
			NewToolNo=GetRealToolNo(toolNo);
			//			m_tool_data[m_count].toolNo = NewToolNo;
			toolNo = NewToolNo;
			
			
			output.Dump( "DA, '" + toolNo + "'," + mycount );
			++mycount;
		}
		seqtlno = count;
	}
	private int GetRealToolNo(int toolNo)
	{
		int NewToolNo;
		switch(toolNo )
		{
		
			case 19004:
				NewToolNo = 199004;
				break;
			case 29004:
				NewToolNo = 299004;
				break;
			case 39004:
				NewToolNo = 399004;
				break;
			case 49004:
				NewToolNo = 499004;
				break;
			case 59004:
				NewToolNo = 599004;
				break;
			case 69004:
				NewToolNo = 699004;
				break;
			case 79004:
				NewToolNo = 799004;
				break;
			case 89004:
				NewToolNo = 899004;
				break;
			case 99004:
				NewToolNo = 999004;	
				break;	
			case 109004:
				NewToolNo = 1099004;
				break;
			default:
				NewToolNo = toolNo;					
												
		}

		return NewToolNo;
	}
	private void PTTReport()
	{
		int indx;
		int toolNo;
		int type;
		int NewToolNo;
		double myfeed = 0;

		m_tool_data = new ToolData[40];
		m_count = 0;


		clfile.StatePush();

		while ( !clfile.AtEnd() )
		{
			clfile.Read();
			double dz = Model.DoubleGet("Thickness");

			if (clfile.RecType() == Clfile.eToolChangeEnd)
			{
			    toolNo = clfile.Int("NC_Code_Number");

			    for (indx = 0; indx < m_count; ++ indx)
			    {
			    	if (m_tool_data[indx].toolNo == toolNo)
			    		break;
			    }

			    if (indx >= m_count)
			    {
			    	m_tool_data[m_count] = new ToolData();

			    	m_tool_data[m_count].Diameter = clfile.Dbl("Diameter" );
					m_tool_data[m_count].width = clfile.Dbl("Width");
					m_tool_data[m_count].length = clfile.Dbl("Length");
					m_tool_data[m_count].Primary =  clfile.Dbl( "Primary_Code" );
// LDP Primary code is the working position code for TC5000
					m_tool_data[m_count].Secondary =  clfile.Dbl( "Secondary_Code" );
// UDP Secondary code is the working position code for TC5000
					NewToolNo=GetRealToolNo(toolNo);
					m_tool_data[m_count].toolNo = NewToolNo;
					//toolNo = NewToolNo;
					//Msg.Display("NewToolNo: " + NewToolNo);
					//m_tool_data[m_count].toolNo = toolNo;
					m_tool_data[m_count].toolType =  ToolType();
					m_tool_data[m_count].doff = clfile.Int("Doff");
					m_tool_data[m_count].pitch = clfile.Dbl("Pitch");
					m_tool_data[m_count].stationSize =  clfile.Dbl( "Reqd_Station_Size" );
					m_tool_data[m_count].toolDesc = clfile.Str( "Description" ).toUpperCase();

			    	++m_count;
			    }

			}
		}

		clfile.StatePop();
		
double UDP = 0.0;
double LDP = 0.0;		

		output.Dump( "ZA,DA," + m_count );
 
		for (indx = 0; indx < m_count; ++indx)
		{
			type = m_tool_data[indx].toolType;
  //  	Msg.Display("Primary**************):" + m_tool_data[indx].toolNo); 
    		if(m_tool_data[indx].toolNo == 28635000 )
    		{
    			LDP = 0.0;
    			UDP = 0.0;
    		}
      		if(m_tool_data[indx].toolNo == 9076 )
    		{
    			LDP = -2.5;
    			UDP = 0.0;
    		}	
      		if(m_tool_data[indx].toolNo ==  9077)
    		{
    			LDP = 0.0;
    			UDP = 4.0;
    		}	  			  			
    			
  // 	Msg.Display("Secondary**************):" + m_tool_data[indx].Secondary ); 
			if (type == 13 || type == 24  )
			{
//				type = 13;
				if(type == 24)type=1;
				output.Dump( "DA,'PTT-" + (indx+1) + "',0,0,0," +  LDP +"," + UDP + ",0,1,0.00," + type + ",0.00,0,4350,0.000,0,0,0,0,2,");
//				output.Dump( "DA,'PTT-" + (indx+1) + "',0,0,0," +  m_tool_data[indx].Secondary +"," + m_tool_data[indx].Primary + ",0,1,0.00," + type + ",0.00,0,4350,0.000,0,0,0,0,2,");
				output.Dump( "*     '" + m_tool_data[indx].toolNo + "','" + m_tool_data[indx].toolDesc + "',1,0,0,0.000,0.000,100,100, ");
				output.Dump( "*     -1,0.0000,0.0000,0,0.0000,0.0000,0.000,0.000,0.000,0.000,0 ");				

			}
			else if (type == 28 )
			{
				output.Dump( "DA,'PTT-" + (indx+1) + "',0,0,0," +  LDP +"," + UDP + ",0,1,0.00," + type + ",0.00,0,0,10.00,0,0,0,0,2,");
//				output.Dump( "DA,'PTT-" + (indx+1) + "',0,0,0," +  m_tool_data[indx].Secondary +"," + m_tool_data[indx].Primary + ",0,1,0.00," + type + ",0.00,0,4350,0.000,0,0,0,0,2,");
				output.Dump( "*     '" + m_tool_data[indx].toolNo + "','" + m_tool_data[indx].toolDesc + "',1,0,0,0.000,0.000,100,100, ");
				output.Dump( "*     -1,0.0000,0.0000,0,0.0000,0.0000,0.000,0.000,0.000,0.000,0 ");				

			}			
			else if (type == 9 && (m_tool_data[indx].doff > 0) && (m_tool_data[indx].doff < 40) && (m_tool_data[indx].doff != 22))
			{
				type = 13;
				output.Dump( "DA,'PTT-" + (indx+1) + "',0,0,0," +  m_tool_data[indx].Secondary +"," + m_tool_data[indx].Primary + ",0,1,0.00," + type + ",0.00,0,4350,0.000,0,0,0,1,2,");
				output.Dump( "*     '" + m_tool_data[indx].toolNo + "','" + m_tool_data[indx].toolDesc + "',1,0,0,0.000,0.000,100,100, ");
				output.Dump( "*     -1,0.0000,0.0000,0,0.0000,0.0000,0.000,0.000,0.000,0.000,0 ");								
//				output.Dump( "DA,'PTT-" + (indx+1) + "',0,0,0,0,5.000," + m_tool_data[indx].Primary + ",1,0.00," + type + ",0.00,0,4350,0.000,0,0,0,1,2,");
//				output.Dump( "*     '" + m_tool_data[indx].toolNo + "','" + m_tool_data[indx].toolDesc + "',1,0,0,0.000,0.000,100,100 ");

			}
			else if (type == 27)
			{
				output.Dump( "DA,'PTT-" + (indx+1) + "',0,0,0,0,0.000," + m_tool_data[indx].Primary + ",1,0.00," + type + ",0.00,0,4350,0.000,0,0,0,1,2,");
				output.Dump( "*     '" + m_tool_data[indx].toolNo + "','" + m_tool_data[indx].toolDesc + "',1,0,0,72.00,0.000,100,100, ");
				output.Dump( "*     -1,0.0000,0.0000,0,0.0000,0.0000,0.000,0.000,0.000,0.000,0 ");			

			}
			else if (type == 32)
			{
				output.Dump( "DA,'PTT-" + (indx+1) + "',0,0,0,0,0.000," + m_tool_data[indx].Primary + ",1,0.00," + type + ",0.00,0,4350,0.000,0,0,0,1,2,");
				output.Dump( "*     '" + m_tool_data[indx].toolNo + "','" + m_tool_data[indx].toolDesc + "',1,0,0,72.00,0.000,100,100, ");
				output.Dump( "*     -1,0.0000,0.0000,0,0.0000,0.0000,0.000,0.000,0.000,0.000,0 ");				

			}
			else if (type == 33)
			{
				output.Dump( "DA,'PTT-" + (indx+1) + "',0,0,2,0.000,0.000,0,1,0.000," + type + "," + m_tool_data[indx].stationSize + ",0,4350,0.000,1,0,0,1,2,");
				output.Dump( "*     '" + m_tool_data[indx].toolNo + "','" + m_tool_data[indx].toolDesc + "',1,0,0,0.000,10.000,100,100, ");
				output.Dump( "*     -1,0.0000,0.0000,0,0.0000,0.0000,0.000,0.000,0.000,0.000,0 ");					
			}									
			else if (type == 5)
			{
				type = 5;
				NoP = 1;
				double dz = Model.DoubleGet("Thickness");				
				double mypitch = 1;
				if(dz <= 1.0)
				{
					if(m_tool_data[indx].toolNo == 7003) mypitch = 1;
					if(m_tool_data[indx].toolNo == 7004) mypitch = 0.9;
					if(m_tool_data[indx].toolNo == 7005) mypitch = 0.8;
					if(m_tool_data[indx].toolNo == 7006) mypitch = 2.0;
					if(m_tool_data[indx].toolNo == 7008) mypitch = 0.8;
					if(m_tool_data[indx].toolNo == 7010) mypitch = 0.8;
					if(m_tool_data[indx].toolNo == 7124) Msg.Display( "Material is too thin---- " );					
					if(m_tool_data[indx].toolNo == 7250) mypitch = 2.3;
					if(m_tool_data[indx].toolNo == 7007) mypitch = 0.8;
					if(m_tool_data[indx].toolNo == 7088) mypitch = 1.5;
																				
				}
				else if(dz <= 1.5)
				{
					if(m_tool_data[indx].toolNo == 7003) mypitch = 1.2;
					if(m_tool_data[indx].toolNo == 7004) mypitch = 1.1;
					if(m_tool_data[indx].toolNo == 7005) mypitch = 0.9;
					if(m_tool_data[indx].toolNo == 7006) mypitch = 2.2;
					if(m_tool_data[indx].toolNo == 7008) mypitch = 0.9;
					if(m_tool_data[indx].toolNo == 7010) mypitch = 0.9;
					if(m_tool_data[indx].toolNo == 7124) Msg.Display( "Material is too thin---- " );								
					if(m_tool_data[indx].toolNo == 7250) mypitch = 2.6;
					if(m_tool_data[indx].toolNo == 7007) mypitch = 0.9;
					if(m_tool_data[indx].toolNo == 7088) mypitch = 1.7;
																				
				}
				else if(dz <= 2.0)
				{
					if(m_tool_data[indx].toolNo == 7003) mypitch = 1.2;
					if(m_tool_data[indx].toolNo == 7004) mypitch = 1.0;
					if(m_tool_data[indx].toolNo == 7005) mypitch = 1.1;
					if(m_tool_data[indx].toolNo == 7006) mypitch = 2.9;
					if(m_tool_data[indx].toolNo == 7008) mypitch = 1.0;
					if(m_tool_data[indx].toolNo == 7010) mypitch = 1.1;
					if(m_tool_data[indx].toolNo == 7124) Msg.Display( "Material is too thin---- " );									
					if(m_tool_data[indx].toolNo == 7250) mypitch = 3.0;
					if(m_tool_data[indx].toolNo == 7007) mypitch = 1.0;
					if(m_tool_data[indx].toolNo == 7088) mypitch = 1.8;
																				
				}
				else if(dz <= 2.5)
				{
					if(m_tool_data[indx].toolNo == 7003) mypitch = 1.5;
					if(m_tool_data[indx].toolNo == 7004) mypitch = 1.3;
					if(m_tool_data[indx].toolNo == 7005) mypitch = 1.3;
					if(m_tool_data[indx].toolNo == 7006) mypitch = 2.5;
					if(m_tool_data[indx].toolNo == 7008) mypitch = 1.1;
					if(m_tool_data[indx].toolNo == 7010) mypitch = 1.1;
					if(m_tool_data[indx].toolNo == 7124) Msg.Display( "Material is too thin---- " );					
					if(m_tool_data[indx].toolNo == 7250) mypitch = 3.1;
					if(m_tool_data[indx].toolNo == 7007) mypitch = 1.3;
					if(m_tool_data[indx].toolNo == 7088) mypitch = 2.0;
																				
				}
				else if(dz <= 3.0)
				{
					if(m_tool_data[indx].toolNo == 7003) mypitch = 1.5;
					if(m_tool_data[indx].toolNo == 7004) mypitch = 1.3;
					if(m_tool_data[indx].toolNo == 7005) mypitch = 1.2;
					if(m_tool_data[indx].toolNo == 7006) mypitch = 2.7;
					if(m_tool_data[indx].toolNo == 7008) mypitch = 1.5;
					if(m_tool_data[indx].toolNo == 7010) mypitch = 1.4;
					if(m_tool_data[indx].toolNo == 7124) mypitch = 3.1;					
					if(m_tool_data[indx].toolNo == 7250) mypitch = 3.4;
					if(m_tool_data[indx].toolNo == 7007) mypitch = 1.3;
					if(m_tool_data[indx].toolNo == 7088) mypitch = 2.1;
																				
				}																


			if(m_tool_data[indx].toolNo == 7088) ++type2;
			if(m_tool_data[indx].toolNo == 7006) ++type2;
			if(m_tool_data[indx].toolNo == 7250) ++type2;
			if(m_tool_data[indx].toolNo == 7125) ++type2;			
			
			if(m_tool_data[indx].toolNo == 7003) ++type1;
			if(m_tool_data[indx].toolNo == 7004) ++type1;
			if(m_tool_data[indx].toolNo == 7005) ++type1;
			if(m_tool_data[indx].toolNo == 7007) ++type1;
			if(m_tool_data[indx].toolNo == 7008) ++type1;
			if(m_tool_data[indx].toolNo == 7010) ++type1;
												
			if(type1 > 6)Msg.Display( "We only have six Type #1 holders:= " + type1 );
									
			if(type2 > 1)Msg.Display( "We only have one Type #2 holder:= " + type2 );

			 	output.Dump( "DA,'PTT-" + (indx+1) + "',290,1,1,0.000,0.000,0,1," + mypitch + "," + type + ",0.00,0,4350,0.000,0,0,0,1,2,");
				output.Dump( "*     '" + m_tool_data[indx].toolNo + "','" + m_tool_data[indx].toolDesc + "',1,0,0,0.000,0.000,100,100, ");
					output.Dump( "*     -1,0.0000,0.0000,0,0.0000,0.0000,0.000,0.000,0.000,0.000,0 ");			

			}
			else if (type == 20)
			{
				output.Dump( "DA,'PTT-" + (indx+1) + "',0,0,0,0.000,0.000,0,1,0.000," + type + "," + m_tool_data[indx].stationSize + ",0,4350,0.000,0,0,0,1,2,");
				output.Dump( "*     '" + m_tool_data[indx].toolNo + "','" + m_tool_data[indx].toolDesc + "',1,0,0,0.000,0.000,100,100, ");
				output.Dump( "*     -1,0.0000,0.0000,0,0.0000,0.0000,0.000,0.000,0.000,0.000,0 ");				
			}
			else if (type == 10)
			{
				output.Dump( "DA,'PTT-" + (indx+1) + "',0,0,0," +  m_tool_data[indx].Secondary +"," + m_tool_data[indx].Primary + ",0,1,0.00," + type + ",0.00,0,4350,0.000,0,0,0,1,2,");
				output.Dump( "*     '" + m_tool_data[indx].toolNo + "','" + m_tool_data[indx].toolDesc + "',1,0,0,0.000,0.000,100,100, ");
				output.Dump( "*     -1,0.0000,0.0000,0,0.0000,0.0000,0.000,0.000,0.000,0.000,0 ");				
				
//				output.Dump( "DA,'PTT-" + (indx+1) + "',0,0,0," +  m_tool_data[indx].Secondary +"," + m_tool_data[indx].Primary + "0,1,0.00," + type + "," + m_tool_data[indx].stationSize + ",0.00,0,4350,0.000,0,0,0,1,2,");
//				output.Dump( "*     '" + m_tool_data[indx].toolNo + "','" + m_tool_data[indx].toolDesc + "',1,0,0,0.000,0.000,100,100 ");

			}			
			else
			{
//				if(m_tool_data[indx].toolNo == 8006 | m_tool_data[indx].toolNo == 8013 | m_tool_data[indx].toolNo == 8014 | m_tool_data[indx].toolNo == 8015 | m_tool_data[indx].toolNo == 8016 | m_tool_data[indx].toolNo == 8017 | m_tool_data[indx].toolNo == 8020 | m_tool_data[indx].toolNo == 8027 | m_tool_data[indx].toolNo == 8028)
//				{
//					Pfoot = 1;
//				}
//				m_tool_data[indx].toolNo == 8006;
//				output.Dump( "DA,'PTT-" + (indx+1) + "',0,0,2,0.000,0.000,0,1,0.000," + type + "," + m_tool_data[indx].stationSize + ",0,4350,0.000,1,0,0,1,2,");
//				output.Dump( "*     '" + m_tool_data[indx].toolNo + "','" + m_tool_data[indx].toolDesc + "',1,0,0,0.000,0.000,100,100 ");
				double dz = Model.DoubleGet("Thickness");
				
				String foot = clfile.Str( "cg.foot" );
				int myfoot = 0;
				myfoot = ((foot.compareToIgnoreCase("Off") == 0) ? 0 : 1);				
				
				
								
				if(dz > 2.4 && NoP == 0 && myfoot == 1)
				{
					output.Dump( "DA,'PTT-" + (indx+1) + "',0,0,2,0.000,0.000,0,1,0.000," + type + "," + m_tool_data[indx].stationSize + ",0,4350,0.000,1,0,0,1,2,");
					output.Dump( "*     '" + m_tool_data[indx].toolNo + "','" + m_tool_data[indx].toolDesc + "',1,0,0,0.000,10.000,100,100, ");
					output.Dump( "*     -1,0.0000,0.0000,0,0.0000,0.0000,0.000,0.000,0.000,0.000,0 ");							
//					output.Dump( "we are here**** 0" + type);
				}
				else
				{
					output.Dump( "DA,'PTT-" + (indx+1) + "',0,0,2,0.000,0.000,0,1,0.000," + type + "," + m_tool_data[indx].stationSize + ",0,4350,0.000,0,0,0,1,2,");
					output.Dump( "*     '" + m_tool_data[indx].toolNo + "','" + m_tool_data[indx].toolDesc + "',1,0,0,0.000,0.000,100,100, ");
					output.Dump( "*     -1,0.0000,0.0000,0,0.0000,0.0000,0.000,0.000,0.000,0.000,0 ");					
				}					
//					Pfoot = 0;
			}
		}
	}


	private String ToolDesc()
	{
		String toolDesc = "";
		String sval = clfile.Str( "Description" ).toUpperCase();
		if (sval.length() > 0)
			toolDesc = sval;
		return toolDesc;
	}

	private void StartProgram()
	{
		
		String currentWorkingDir = System.getProperty("user.dir");
//		output.Dump(" The current workng folder is < " + currentWorkingDir + " >" );
		
		String material, filename;
		double dx, dy, dz, tm;
		double density, weight;
		int prognum;

		Calendar calendar = Calendar.getInstance();
		int day = calendar.get(java.util.Calendar.DATE);
		int month = (calendar.get(java.util.Calendar.MONTH)+1);
		int year = calendar.get(java.util.Calendar.YEAR);

		ProgNum.LimitsSet( 1, 9999 );
		prognum = ProgNum.NextGet();

		filename = CNCFile();

		material = Model.StringGet("MatCfg");
		dx = Model.DoubleGet("Length");
		dy = Model.DoubleGet("Width") ;
		dz = Model.DoubleGet("Thickness");
		weight = Model.DoubleGet("Materialweight");
		tm = Model.DoubleGet("CycleTime");
		prog =  "Rittal";

//		density = 0.283 / 2.204622; 4/29/02
//		weight = (dx * dy * dz) * density;
		if (dy < 361)Msg.Display( " Load Y will need to be reduced for load position:" );
		if(dy > 1650)Msg.Display( " You are createing a program that MUST have two work zones");

		if (DEBUG) output.Dump( "====>StartProgram()" );

		output.Dump( "BD" );
		output.Dump( "SET_METRIC" );
		output.Dump( "C" );
		output.Dump( "BEGIN_EINRICHTEPLAN_INFO" );
		output.Dump( "C" );
		output.Dump( "ZA,MM,24" );
		output.Dump( "MM,AT,1,  10,1,1,,'Maschine'                              ,,'',T" );
		output.Dump( "MM,AT,1,  20,1,1,,'Typ'                                   ,,'',Z" );
		output.Dump( "MM,AT,1,  30,1,1,,'Steuerung'                             ,,'',T" );
		output.Dump( "MM,AT,1,  40,1,1,,'Variante'                              ,,'',Z" );
		output.Dump( "MM,AT,1,  50,1,1,,'Firma'                                 ,,'',T" );
		output.Dump( "MM,AT,1,  60,1,1,,'Programmnummer'                        ,,'',T" );
		output.Dump( "MM,AT,1,  70,1,1,,'Bearbeiter'                            ,,'',T" );
		output.Dump( "MM,AT,1,  80,1,1,,'Datum'                                 ,,'',T" );
		output.Dump( "MM,AT,1,  90,1,1,,'Auftragsname'                          ,,'',T" );
		output.Dump( "MM,AT,1, 100,1,1,,'Anzahl der Programmdurchlaeufe'        ,,'',Z" );
		output.Dump( "MM,AT,1, 110,1,1,,'Tafelname'                             ,,'',T" );
		output.Dump( "MM,AT,1, 120,1,1,,'Speicherbedarf'                        ,,'',Z" );
		output.Dump( "MM,AT,1, 130,1,1,,'Material-ID'                           ,,'',T" );
		output.Dump( "MM,AT,1, 140,1,1,,'Tafelgewicht'                          ,,'kg',Z" );
		output.Dump( "MM,AT,1, 150,1,1,,'Maschinenzeit'                         ,,'min',Z" );
		output.Dump( "MM,AT,1, 160,1,1,,'Bemerkung'                             ,,'',T" );
		output.Dump( "MM,AT,1, 170,1,1,,'Flag Automatisiert'                    ,,'Bool',Z" );
		output.Dump( "MM,AT,1, 180,1,1,,'Flag ToPsxxx-Programm'                 ,,'Bool',Z" );
		output.Dump( "MM,AT,1, 190,1,1,,'Einrichteplanfilename'                 ,,'',T" );
		output.Dump( "MM,AT,1, 200,1,1,,'Lagergutbezeichnung'                   ,,'',T" );
		output.Dump( "MM,AT,1, 210,1,1,,'Palettierungsflag'                     ,,'Bool',Z" );
		output.Dump( "MM,AT,1, 220,1,1,,'Palettierungmodus'                     ,,'',Z" );
		output.Dump( "MM,AT,1, 250,1,1,,'SystemPalletType'                      ,,'',T" );
		output.Dump( "MM,AT,1, 280,1,1,,'viewer name machine'                   ,,'',T" );
		output.Dump( "C" );
		output.Dump( "ZA,DA,1" );
		output.Dump( "DA,'TC5000R',2,'Sin 840D',1,'Rittal','" + CNCFile() + "','"+ prog +"','" + month + "/" + day + "/" + year + "','',1," );
		output.Dump( "*  'LST'," + prognum + ",'" + material +" ', " + C.Uncond(weight) + "," + C.Uncond(tm) + ",'',0,1," );
		output.Dump( "*  '','',0,1,'','TruPunch 5000 (S01)' " );
		output.Dump( "ENDE_EINRICHTEPLAN_INFO" );
		output.Dump( "BEGIN_PTT" );
		output.Dump( "ZA,MM,39" );
		output.Dump( "MM,AT,1,  10,1,1,,'Tabellenidentifikator'            ,,'',T" );
		output.Dump( "MM,AT,1,  20,1,1,,'GEWIRO Drehzahl'                  ,,'1/min',Z" );
		output.Dump( "MM,AT,1,  30,1,1,,'GEWIRO Schmierbehaelter Nr.'      ,,'',Z" );
		output.Dump( "MM,AT,1,  40,1,1,,'GEWIRO Anzahl Schmierimpulse'     ,,'',Z" );
		output.Dump( "MM,AT,1,  60,1,1,,'OT-Offset'                        ,,'mm',Z" );
		output.Dump( "MM,AT,1,  70,1,1,,'UT-Offset'                        ,,'mm',Z" );
		output.Dump( "MM,AT,1,  80,1,1,,'Arbeitslage'                      ,,'',Z" );
		output.Dump( "MM,AT,1,  90,1,1,,'TRUMPF-Kennung'                   ,,'',Z" );
		output.Dump( "MM,AT,1, 100,1,1,,'Anz.C-Achsen Drehung'             ,,'',Z" );
		output.Dump( "MM,AT,1, 110,1,1,,'Tabellenart (Werkzeugtyp)'        ,,'',Z" );
		output.Dump( "MM,AT,1, 120,1,1,,'Vorschub'                         ,,'m/min',Z" );
		output.Dump( "MM,AT,1, 130,1,1,,'Stangendruck Abstreifer'          ,,'Bool',Z" );
		output.Dump( "MM,AT,1, 140,1,1,,'Niederhalterkraft'                ,,'N',Z" );
		output.Dump( "MM,AT,1, 150,1,1,,'Freifahrweg'                      ,,'mm',Z" );
		output.Dump( "MM,AT,1, 160,1,1,,'Niederhalter'                     ,,'',Z" );
		output.Dump( "MM,AT,1, 170,1,1,,'Softpunch'                        ,,'',Z" );
		output.Dump( "MM,AT,1, 180,1,1,,'Stanzen mit Verzoegerung'         ,,'',Z" );
		output.Dump( "MM,AT,1, 190,1,1,,'Absaugung'                        ,,'',Z" );
		output.Dump( "MM,AT,1, 200,1,1,,'Werkzeugschmierung'               ,,'',Z" );
		output.Dump( "MM,AT,1, 210,1,1,,'Werkzeugidentnummer'              ,,'',T" );
		output.Dump( "MM,AT,1, 220,1,1,,'Werkzeugbemerkung'                ,,'',T" );
		output.Dump( "MM,AT,1, 230,1,1,,'Wzg-ID. Gueltigkeit'              ,,'',Z" );
		output.Dump( "MM,AT,1, 240,1,1,,'UT2_Offset'                       ,,'mm',Z" );
		output.Dump( "MM,AT,1, 250,1,1,,'OT2_Offset'                       ,,'mm',Z" );
		output.Dump( "MM,AT,1, 260,1,1,,'Vorschub je Hub'                  ,,'mm',Z" );
		output.Dump( "MM,AT,1, 270,1,1,,'Geschwindigkeit'                  ,,'m/min',Z" );
		output.Dump( "MM,AT,1, 280,1,1,,'Geschw.Reduzierung Stanzhub ab'   ,,'%',Z ");
		output.Dump( "MM,AT,1, 290,1,1,,'Geschw.Reduzierung Stanzhub auf'  ,,'%',Z ");
		output.Dump( "MM,AT,1, 310,1,1,,'Punching Chip Counter'            ,,'',Z");
		output.Dump( "MM,AT,1, 320,1,1,,'Safe Distance Offset'             ,,'mm',Z");
		output.Dump( "MM,AT,1, 330,1,1,,'Prepare Safe Distance Offset'     ,,'mm',Z");
		output.Dump( "MM,AT,1, 340,1,1,,'StrokeType'                       ,,'',Z");
		output.Dump( "MM,AT,1, 350,1,1,,'OT-Offset Matrize (OTM)'          ,,'mm',Z");
		output.Dump( "MM,AT,1, 360,1,1,,'Prepare Safe Distance Nibbling Offset',,'mm',Z");
		output.Dump( "MM,AT,1, 390,1,1,,'TrackPenetrationEntryDistance'    ,,'mm',Z");
		output.Dump( "MM,AT,1, 400,1,1,,'TrackPenetrationExitDistance'     ,,'mm',Z");
		output.Dump( "MM,AT,1, 410,1,1,,'TrackPenetrationStartDepth'       ,,'mm',Z");
		output.Dump( "MM,AT,1, 420,1,1,,'TrackPenetrationDepth2'           ,,'mm',Z");
		output.Dump( "MM,AT,1, 430,1,1,,'UsedForFlattening'                ,,'Bool',Z");		
		output.Dump( "C" );

		PTTReport();

//		output.Dump( "DA,'PTT-1',0,0,0,0,0.0000,0.0000,0,1,0.00,1,0.00,0" );
		output.Dump( "C" );
		output.Dump( "ENDE_PTT" );

		output.Dump( "C" );
		output.Dump( "BEGIN_SHEET_TECH" );
		output.Dump( "C" );
		output.Dump( "ZA,MM,30" );
		output.Dump( "MM,AT,1,  10,1,1,,'Tabel Identifier'                  ,,'',T" );
		output.Dump( "MM,AT,1,  20,1,1,,'Sheet Dimension X'                      ,,'mm',Z" );
		output.Dump( "MM,AT,1,  30,1,1,,'Sheet Dimension Y'                      ,,'mm',Z" );
		output.Dump( "MM,AT,1,  40,1,1,,'Sheet Dimension Z'                      ,,'mm',Z" );
		output.Dump( "MM,AT,1,  50,1,1,,'Sheet Type'                         ,,'',Z" );
		output.Dump( "MM,AT,1,  60,1,1,,'Sheet Thickness Offset'                ,,'mm',Z" );
		output.Dump( "MM,AT,1,  70,1,1,,'Scraper Arm'                       ,,'Bool',Z" );
		output.Dump( "MM,AT,1,  80,1,1,,'Material-ID'                      ,,'',T" );
		output.Dump( "MM,AT,1,  90,1,1,,'Number Of Clamps'                   ,,'',Z" );
		output.Dump( "MM,AT,1, 100,1,1,,'Magazine Station Clamp 1'            ,,'',Z" );
		output.Dump( "MM,AT,1, 110,1,1,,'Magazine Station Clamp 2'            ,,'',Z" );
		output.Dump( "MM,AT,1, 120,1,1,,'Magazine Station Clamp 3'            ,,'',Z" );
		output.Dump( "MM,AT,1, 130,1,1,,'Magazine Station Clamp 4'            ,,'',Z" );
		output.Dump( "MM,AT,1, 160,1,1,,'Magazine Station Clamp 5'            ,,'',Z" );
		output.Dump( "MM,AT,1, 170,1,1,,'Magazine Station Clamp 6'            ,,'',Z" );
		output.Dump( "MM,AT,1, 180,1,1,,'1.Slot Covered By Sheet'             ,,'',Z" );
		output.Dump( "MM,AT,1, 190,1,1,,'Last Covered Sheet'               ,,'',Z" );
		output.Dump( "MM,AT,1, 200,1,1,,'TRUMPF-ID'                       ,,'',Z" );
		output.Dump( "MM,AT,1, 210,1,1,,'Machining Between Clamps'     ,,'',Z" );
		output.Dump( "MM,AT,1, 220,1,1,,'Sheet Dimension X real'                 ,,'mm',Z" );
		output.Dump( "MM,AT,1, 230,1,1,,'Sheet Dimension Y real'                 ,,'mm',Z" );
		output.Dump( "MM,AT,1, 240,1,1,,'Material ID'                  ,,'',T" );
		output.Dump( "MM,AT,1, 250,1,1,,'Beschleunigungsanpassung'         ,,'Bool',Z" );
		output.Dump( "MM,AT,1, 260,1,1,,'Werkstoffdichte'                  ,,'lb/in3',Z" );
		output.Dump( "MM,AT,1, 270,1,1,,'Formatbeschreibung für GRIP'      ,,'',Z	" );
		output.Dump( "MM,AT,1, 290,1,1,,'Werkstoffkennung'                      ,,'',T");
		output.Dump( "MM,AT,1, 300,1,1,,'Scratch Free Die On Active'            ,,'Bool',Z");
		output.Dump( "MM,AT,1, 310,1,1,,'Safe Distance'                         ,,'mm',Z");
		output.Dump( "MM,AT,1, 320,1,1,,'Prepare Safe Distance'                 ,,'mm',Z");
		output.Dump( "MM,AT,1, 360,1,1,,'Prepare Safe Distance Nibbling'        ,,'mm',Z");		
		output.Dump( "C" );
		output.Dump( "ZA,DA,2" );
		// length, width, thickness, clamps ....
		clamp1 = Model.IntGet("mac.clamp1");
		clamp2 = Model.IntGet("mac.clamp2");
		clamp3 = Model.IntGet("mac.clamp3");
		clamp4 = Model.IntGet("mac.clamp4");		
		if(clamp1 > 30)
		{	
			clamp1 = Model.IntGet("clamp1");
			clamp2 = Model.IntGet("clamp2");
			clamp3 = Model.IntGet("clamp3");
			clamp4 = Model.IntGet("clamp4");
		}
//		clamp1 = Model.IntGet("mac.clamp1");
//		clamp2 = Model.IntGet("mac.clamp2");
//		clamp3 = Model.IntGet("mac.clamp3");
//		clamp4 = Model.IntGet("mac.clamp4");		
		

		output.Dump( "DA,'SHT-1',"
					+ CT.Uncond(dx) + "," + CT.Uncond(dy) + "," + CT.Uncond(dz)
					+ ",1,0.00,0,0,4," + clamp1 + "," + clamp2 + "," + clamp3 + "," + clamp4 + ",0,0,3,12," );
		if(actdieA == 0)	
		{		
			output.Dump( "*  1,-1," + CT.Uncond(dx) + "," + CT.Uncond(dy) + ",'" + material + "',0,0.28,1,'" + material + "',0,1.0,1.0,1.0" );
		}
		else
		{			
			output.Dump( "*  1,-1," + CT.Uncond(dx) + "," + CT.Uncond(dy) + ",'" + material + "',0,0.28,1,'" + material + "',1," + lowerD +"," + lowerD + "," + lowerD );
		}
		output.Dump( "DA,'SHT-2',"
					+ CT.Uncond(dx) + "," + CT.Uncond(dy) + "," + CT.Uncond(dz)
					+ ",1,0.00,0,0,4," + clamp1 + "," + clamp2 + "," + clamp3 + "," + clamp4 + ",0,0,3,12," );
			output.Dump( "*  1,-1," + CT.Uncond(dx) + "," + CT.Uncond(dy) + ",'" + material + "',0,0.28,1,'" + material + "',0,1.0,1.0,1.0" );
		output.Dump( "C" );
		output.Dump( "ENDE_SHEET_TECH" );
		output.Dump( "C" );
		output.Dump( "BEGIN_SHEET_LOAD" );
		output.Dump( "C" );
		output.Dump( "ZA,MM,27" );
		output.Dump( "MM,AT,1,         10,  1,1,,'TABLE IDENTIFIER'         ,,'',T" );
		output.Dump( "MM,AT,1,         20,  1,1,,'LOADING POSITION X'       ,,'mm',Z" );
		output.Dump( "MM,AT,1,         30,  1,1,,'LOADING POSITION Y'       ,,'mm',Z" );
		output.Dump( "MM,AT,1,         40,  1,1,,'FEED TO LOADING POSITION' ,,'m/min',Z" );
		output.Dump( "MM,AT,1,         50,  1,1,,'CALCULATION OF MULTITOOL OFFSET'  ,,'Bool',Z" );
		output.Dump( "MM,AT,1,         60,  1,1,,'TRIGGER FOR MATERIAL LOADING UB'  ,,'',Z" );
		output.Dump( "MM,AT,1,         70,  1,1,,'TRUMPF ID'                      ,,'',Z" );
		output.Dump( "MM,AT,1,        500,  1,1,,'LOADING UNIT'                   ,,'',Z" );
		output.Dump( "MM,AT,1,        510,  1,1,,'LIFT OFFSET X LOADING STACK'    ,,'mm',Z" );
		output.Dump( "MM,AT,1,        520,  1,1,,'LIFT SUCTION CUP GROUP 1'       ,,'',Z" );
		output.Dump( "MM,AT,1,        530,  1,1,,'LIFT SUCTION CUP GROUP 2'       ,,'',Z" );
		output.Dump( "MM,AT,1,        540,  1,1,,'LIFT SUCTION CUP GROUP 3'       ,,'',Z" );
		output.Dump( "MM,AT,1,        550,  1,1,,'LIFT SUCTION CUP GROUP 4'       ,,'',Z" );
		output.Dump( "MM,AT,1,        560,  1,1,,'LIFT SUCTION CUP GROUP 5'       ,,'',Z" );
		output.Dump( "MM,AT,1,        570,  1,1,,'LIFT SWIVEL CUP'                ,,'',Z" );
		output.Dump( "MM,AT,1,        580,  1,1,,'DOUBLE SHEET DETECTOR ACTIVE'   ,,'Bool',Z" );
		output.Dump( "MM,AT,1,        590,  1,1,,'LEFT PEEL OFF'                  ,,'Bool',Z" );
		output.Dump( "MM,AT,1,        600,  1,1,,'LIFT SPEED'                    ,,'%',Z" );
		output.Dump( "MM,AT,1,        610,  1,1,,'LIFT ACCELERATION'             ,,'%',Z" );
		output.Dump( "MM,AT,1,        710,  1,1,,'INDEX PIN'                     ,,'',Z" );
		output.Dump( "MM,AT,1,        750,1,1,,'LIFT_SAUGERGRUPPE_6'              ,,'',Z" );
		output.Dump( "MM,AT,1,        770,1,1,,'Belad. vorbereit. Ausrichttisch'  ,,'Bool',Z" );
		output.Dump( "MM,AT,1,        780,1,1,,'Einlegehilfe'                     ,,'Bool',Z" );
		output.Dump( "MM,AT,1,        790,1,1,,'Vorschub gegen Pratzen'           ,,'m/min',Z" );
		output.Dump( "MM,AT,1,        800,1,1,,'Vorschub gegen Anschlagstift'     ,,'m/min',Z" );
		output.Dump( "MM,AT,1,        860,1,1,,'Liftabschaelart'                  ,,'',Z" );
		output.Dump( "MM,AT,1,		  870,1,1,,'LIFT_SAUGERGRUPPE_7'                   ,,'',Z");
		// The digit here indicated how many lines follow
		output.Dump( "ZA,DA,1" );
		// Sheet load information.
		output.Dump( "DA,'SHL-1',"	+ CT.Uncond(0 - m_xLoad) + "," + CT.Uncond(m_yLoad) + ",116.619,0,1,1,1,0.000,0,0,0,0,0,0,0,0,0.00,0.00,2," );
		output.Dump( "* 0,0,1,40.00,40.00,0,0" );
		output.Dump( "C" );
		output.Dump( "ENDE_SHEET_LOAD" );
		output.Dump( "C" );
		output.Dump( "BEGIN_SHEET_UNLOAD" );
		output.Dump( "C" );
		output.Dump( "ZA,MM,78" );
		output.Dump( "MM,AT,1,           10,  1,1,,'TABLE IDENTIFIER'               ,,'',T" );
		output.Dump( "MM,AT,1,           20,  1,1,,'UNLOADING POSITION X'           ,,'mm',Z" );
		output.Dump( "MM,AT,1,           30,  1,1,,'UNLOADING POSITION Y'           ,,'mm',Z" );
		output.Dump( "MM,AT,1,           40,  1,1,,'FEED TO UNLOADING POSITION'     ,,'m/min',Z" );
		output.Dump( "MM,AT,1,           50,  1,1,,'MULTITOOL OFFSET'               ,,'Bool',Z" );
		output.Dump( "MM,AT,1,           60,  1,1,,'TRIGGER FOR MATERIAL UNLOADING UB'    ,,'',Z" );
		output.Dump( "MM,AT,1,           70,  1,1,,'TRUMPF ID'                            ,,'',Z" );
		output.Dump( "MM,AT,1,          200,  1,1,,'OUTSIDE GEOMETRY X'                   ,,'mm',Z" );
		output.Dump( "MM,AT,1,          210,  1,1,,'OUTSIDE GEOMETRY Y'                   ,,'mm',Z" );
		output.Dump( "MM,AT,1,          220,  1,1,,'OFFSET X'                             ,,'mm',Z" );
		output.Dump( "MM,AT,1,          230,  1,1,,'RETRACT PUSH-OUT MOTION'              ,,'Bool',Z" );
		output.Dump( "MM,AT,1,          240,  1,1,,'PUSH-OUT MOTION X'        ,,'mm',Z" );
		output.Dump( "MM,AT,1,          250,  1,1,,'PUSH-OUT MOTION Y'        ,,'mm',Z" );
		output.Dump( "MM,AT,1,          260,  1,1,,'PUSH-OUT FEED RATE'       ,,'m/min',Z" );
		output.Dump( "MM,AT,1,          270,  1,1,,'WITH LIGHT BARRIER MONITORING'       ,,'Bool',Z" );
		output.Dump( "MM,AT,1,          280,  1,1,,'WITH LIGHT BARRIER SUPPORT'          ,,'Bool',Z" );
		output.Dump( "MM,AT,1,          290,  1,1,,'WITH DEFINED FLAP'                   ,,'',Z" );
		output.Dump( "MM,AT,1,          300,  1,1,,'FLAP OPEN(O)/CLOSED(1)'              ,,'',Z" );
		output.Dump( "MM,AT,1,          310,  1,1,,'MOVE TO HI POS AFTER CUTTING'          ,,'Bool',Z" );
		output.Dump( "MM,AT,1,          500,  1,1,,'ALL CLAMPS'                            ,,'Bool',Z" );
		output.Dump( "MM,AT,1,          510,  1,1,,'CLAMP 1'                               ,,'Bool',Z" );
		output.Dump( "MM,AT,1,          520,  1,1,,'CLAMP 2'                               ,,'Bool',Z" );
		output.Dump( "MM,AT,1,          530,  1,1,,'CLAMP 3'                               ,,'Bool',Z" );
		output.Dump( "MM,AT,1,          540,  1,1,,'CLAMP 4'                               ,,'Bool',Z" );
		output.Dump( "MM,AT,1,          550,  1,1,,'CLAMP 5'                               ,,'Bool',Z" );
		output.Dump( "MM,AT,1,          560,  1,1,,'CLAMP 6'                               ,,'Bool',Z" );
		output.Dump( "MM,AT,1,          570,  1,1,,'Bucket depositing site'                  ,,'',Z" );
		output.Dump( "MM,AT,1,          580,  1,1,,'Unloading device'                        ,,'',Z" );
		output.Dump( "MM,AT,1,          590,  1,1,,'LIFT_removal position'                   ,,'mm',Z" );
		output.Dump( "MM,AT,1,          600,  1,1,,'LIFT_depositing site'                    ,,'',Z" );
		output.Dump( "MM,AT,1,          610,  1,1,,'LIFT_OFFSET_IN_X'                        ,,'mm',Z" );
		output.Dump( "MM,AT,1,          620,  1,1,,'SORT_OFFSET_IN_Y'                        ,,'',Z" );
		output.Dump( "MM,AT,1,          630,  1,1,,'LIFT_store material thickness'           ,,'mm',Z" );
		output.Dump( "MM,AT,1,          640,  1,1,,'LIFT_suction cup group 1'                ,,'',Z" );
		output.Dump( "MM,AT,1,          650,  1,1,,'LIFT_suction cup group 2'                ,,'',Z" );
		output.Dump( "MM,AT,1,          660,  1,1,,'LIFT_suction cup group 3'                ,,'',Z" );
		output.Dump( "MM,AT,1,          670,  1,1,,'LIFT_suction cup group 4'                ,,'',Z" );
		output.Dump( "MM,AT,1,          680,  1,1,,'LIFT_suction cup group 5'                ,,'',Z" );
		output.Dump( "MM,AT,1,          690,  1,1,,'LIFT_lift speed'                         ,,'%',Z" );
		output.Dump( "MM,AT,1,          700,  1,1,,'LIFT_lift acceleration'                  ,,'%',Z" );
		output.Dump( "MM,AT,1,          710,  1,1,,'LIFT_sort speed'                         ,,'%',Z" );
		output.Dump( "MM,AT,1,          720,  1,1,,'LIFT_sort acceleration'                  ,,'%',Z" );
		output.Dump( "MM,AT,1,          730,  1,1,,'Deposit part'                            ,,'Bool',Z" );
		output.Dump( "MM,AT,1,          740,  1,1,,'Remove part from clamp'                  ,,'Bool',Z" );
		output.Dump( "MM,AT,1,          750,  1,1,,'Drop part from top'                      ,,'Bool',Z" );
		output.Dump( "MM,AT,1,          760,  1,1,,'Drop part from defined height'           ,,'Bool',Z" );
		output.Dump( "MM,AT,1,          770,  1,1,,'Part under machine table'                ,,'Bool',Z" );
		output.Dump( "MM,AT,1,          820,  1,1,,'Go back after Ausschieben'               ,,'Bool',T" );
		output.Dump( "MM,AT,1,          830,  1,1,,'LIFT_SAUGERGRUPPE_6'            		  ,,'',Z" );
		output.Dump( "MM,AT,1,          850,  1,1,,'Pratzensensoren ausblenden'     		  ,,'',Z" );
		output.Dump( "MM,AT,1,          860,  1,1,,'minimale Flaeche'               		  ,,'mm2',Z" );
		output.Dump( "MM,AT,1,          870,  1,1,,'maximale Flaeche'              		   ,,'mm2',Z" );
		output.Dump( "MM,AT,1,          880,  1,1,,'Saugerrahmenverschiebung Y'    		   ,,'mm',Z" );
		output.Dump( "MM,AT,1,          890,  1,1,,'Einlegehilfe'                  		   ,,'Bool',Z" );
		output.Dump( "MM,AT,1,         1000,  1,1,,'Root table'                              ,,'',T" );
		output.Dump( "MM,AT,1,         1010,  1,1,,'Outer contour file'                      ,,'',T" );
		output.Dump( "MM,AT,1,         1020,  1,1,,'Stack item'                              ,,'',Z" );
		output.Dump( "MM,AT,1,         1030,  1,1,,'Drawing number'                          ,,'',T" );
		output.Dump( "MM,AT,1,         1040,  1,1,,'Preset deposition height'                ,,'mm',Z" );
		output.Dump( "MM,AT,1,         1050,  1,1,,'Preset deposition type'                  ,,'',Z" );
		output.Dump( "MM,AT,1,         1060,  1,1,,'Preset disposal device'                  ,,'',Z" );
		output.Dump( "MM,AT,1,         1070,  1,1,,'Circumscribing rectangle X'              ,,'mm',Z" );
		output.Dump( "MM,AT,1,         1080,  1,1,,'Circumscribing rectangle Y'              ,,'mm',Z" );
		output.Dump( "MM,AT,1,         1090,  1,1,,'Preset stack thickness'                  ,,'mm',Z" );
		output.Dump( "MM,AT,1,         1100,  1,1,,'Preset stack height'                     ,,'mm',Z" );
		output.Dump( "MM,AT,1,         1110,  1,1,,'Preset measuring part fequency'          ,,'',Z" );
		output.Dump( "MM,AT,1,         1120,  1,1,,'Preset piece number per stack'           ,,'',Z" );
		output.Dump( "MM,AT,1,         1130,  1,1,,'Preset pallet offset X'                  ,,'mm',Z" );
		output.Dump( "MM,AT,1,         1140,  1,1,,'Preset pallet offset Y'                  ,,'mm',Z" );
		output.Dump( "MM,AT,1,         1150,  1,1,,'Preset disposal unit no.'                ,,'',Z" );
		output.Dump( "MM,AT,1,         1160,  1,1,,'Offset X suction frame part'             ,,'mm',Z" );
		output.Dump( "MM,AT,1,         1170,  1,1,,'Offset Y suction frame part'             ,,'mm',Z" );
		output.Dump( "MM,AT,1,         1180,  1,1,,'Drawing number'                          ,,'',T" );
		output.Dump( "MM,AT,1,         1190,  1,1,,'Drawing file name'                       ,,'',T" );
		output.Dump( "MM,AT,1,		   1200, 1,1,,'Stapelgruppennummer'              ,,'',Z" );
		output.Dump( "MM,AT,1,		   1210, 1,1,,'Offset x pro 2.Teil im Stapel'    ,,'mm',Z" );
		output.Dump( "MM,AT,1,		   1220, 1,1,,'Offset y pro 2.Teil im Stapel'    ,,'mm',Z" );
		output.Dump( "MM,AT,1,		   1350, 1,1,,'LIFT_SAUGERGRUPPE_7'              ,,'',Z" );
		output.Dump( "ZA,DA,1" );

//		output.Dump( "DA,'SHU-1',"+ CT.Uncond(m_xLoad) + "," + CT.Uncond(m_yLoad) +",4591.291,0,0,1,0.0,0.0,0.0,1,0.000,0.000,0.000,0,0,0,0," );
		output.Dump( "DA,'SHU-1',2500.0," + CT.Uncond(m_yLoad) +",4591.291,0,1,1,0.0,0.0,0.0,1,0.000,0.000,0.000,0,0,0,0," );

		output.Dump( "*  0,1,0,0,0,0,0,0,0,1,0.000,0,0.000,0.000,0.000,0,0,0,0,0,0.00,0.00,0.00," );
		output.Dump( "*  0.00,0,0,0,0,0,1,0,0,0.0,0.0,0.000,1,' ',' ',2,'',0,0,0,0,0,0,0,0,0,0," );
		output.Dump( "*  0,0,0.000,0.000,'','',0,0.00,0.00,0" );

		output.Dump( "C" );
		output.Dump( "ENDE_SHEET_UNLOAD" );
		output.Dump( "C" );
		output.Dump( " BEGIN_PART_UNLOAD" );
		output.Dump( "ZA,MM,70" );
		output.Dump( "MM,AT,1,  10,1,1,,'Tabellenidentifikator'            ,,'',T" );
		output.Dump( "MM,AT,1,  20,1,1,,'Huellgemetrie X'                  ,,'mm',Z" );
		output.Dump( "MM,AT,1,  30,1,1,,'Huellgemetrie Y'                  ,,'mm',Z" );
		output.Dump( "MM,AT,1,  40,1,1,,'Offset X'                         ,,'mm',Z" );
		output.Dump( "MM,AT,1,  50,1,1,,'Ausschiebeweg X'                  ,,'mm',Z" );
		output.Dump( "MM,AT,1,  60,1,1,,'Ausschiebeweg Y'                  ,,'mm',Z" );
		output.Dump( "MM,AT,1,  70,1,1,,'Ausschiebevorschub'               ,,'m/min',Z" );
		output.Dump( "MM,AT,1,  80,1,1,,'mit Lichtschrankenueberwachung'   ,,'Bool',Z" );
		output.Dump( "MM,AT,1,  90,1,1,,'mit Blasluftunterstuetzung'       ,,'Bool',Z" );
		output.Dump( "MM,AT,1, 100,1,1,,'mit Ausdrueckzylinder'            ,,'Bool',Z" );
		output.Dump( "MM,AT,1, 110,1,1,,'mit definierter Klappe'           ,,'',Z" );
		output.Dump( "MM,AT,1, 120,1,1,,'Klappe auf (0)/ zu (1)'           ,,'',Z" );
		output.Dump( "MM,AT,1, 130,1,1,,'Handentsorgung'                   ,,'Bool',Z" );
		output.Dump( "MM,AT,1, 140,1,1,,'WST im Restgitter'                ,,'Bool',Z" );
		output.Dump( "MM,AT,1, 150,1,1,,'Trennen vor Oeffenen'             ,,'Bool',Z" );
		output.Dump( "MM,AT,1, 160,1,1,,'Senken vor Schwenken'             ,,'Bool',Z" );
		output.Dump( "MM,AT,1, 170,1,1,,'Ausschieben vor Oeffnen'          ,,'Bool',Z" );
		output.Dump( "MM,AT,1, 180,1,1,,'HOELA fahren nach Trennen'        ,,'Bool',Z" );
		output.Dump( "MM,AT,1, 200,1,1,,'Multitoolv. Zurueck nach Auss.'   ,,'Bool',Z" );
		output.Dump( "MM,AT,1, 210,1,1,,'TRUMPF-Kennung'                   ,,'',Z" );
		output.Dump( "MM,AT,1, 570,1,1,,'Kuebel Ablageort'                 ,,'',Z" );
		output.Dump( "MM,AT,1, 580,1,1,,'Entladegeraet'                    ,,'',Z" );
		output.Dump( "MM,AT,1, 590,1,1,,'LIFT_ENTNAHMEPOS'                 ,,'mm',Z" );
		output.Dump( "MM,AT,1, 600,1,1,,'LIFT_ABLEGEORT'                   ,,'',Z" );
		output.Dump( "MM,AT,1, 610,1,1,,'LIFT_OFFSET_IN_X'                 ,,'mm',Z" );
		output.Dump( "MM,AT,1, 620,1,1,,'SORT_OFFSET_IN_Y'                 ,,'mm',Z" );
		output.Dump( "MM,AT,1, 630,1,1,,'LIFT_MATERIALDICKE_ABLEGEN'       ,,'mm',Z" );
		output.Dump( "MM,AT,1, 640,1,1,,'LIFT_SAUGERGRUPPE_1'              ,,'',Z" );
		output.Dump( "MM,AT,1, 650,1,1,,'LIFT_SAUGERGRUPPE_2'              ,,'',Z" );
		output.Dump( "MM,AT,1, 660,1,1,,'LIFT_SAUGERGRUPPE_3'              ,,'',Z" );
		output.Dump( "MM,AT,1, 670,1,1,,'LIFT_SAUGERGRUPPE_4'              ,,'',Z" );
		output.Dump( "MM,AT,1, 680,1,1,,'LIFT_SAUGERGRUPPE_5'              ,,'',Z" );
		output.Dump( "MM,AT,1, 690,1,1,,'LIFT_GESCHW_LIFT'                 ,,'%',Z" );
		output.Dump( "MM,AT,1, 700,1,1,,'LIFT_BESCHL_LIFT'                 ,,'%',Z" );
		output.Dump( "MM,AT,1, 710,1,1,,'LIFT_GESCHW_SORT'                 ,,'%',Z" );
		output.Dump( "MM,AT,1, 720,1,1,,'LIFT_BESCHL_SORT'                 ,,'%',Z" );
		output.Dump( "MM,AT,1, 740,1,1,,'LZYKL_T_UNTER_WZGAUFN_ENTN'       ,,'Bool',Z" );
		output.Dump( "MM,AT,1, 750,1,1,,'LZYKL_T_VON_OBEN_ABWERFEN'        ,,'Bool',Z" );
		output.Dump( "MM,AT,1, 760,1,1,,'LZYKL_T_AUS_H_BL_ST_VOLL_ABWRF'   ,,'Bool',Z" );
		output.Dump( "MM,AT,1, 770,1,1,,'LZYKL_T_AUSGESCHOBEN_ENTN'        ,,'Bool',Z" );
		output.Dump( "MM,AT,1, 780,1,1,,'LZYKL_T_ABLEGEN'                  ,,'Bool',Z" );
		output.Dump( "MM,AT,1, 790,1,1,,'LZYKL_T_UNTER_MASCHINENTISCH'     ,,'Bool',Z" );
		output.Dump( "MM,AT,1, 800,1,1,,'LZYKL_TRENNHUB_EIN_MIT_VAKUUM'    ,,'Bool',Z" );
		output.Dump( "MM,AT,1, 810,1,1,,'Spaeneklappe geschlossen'         ,,'Bool',Z" );
		output.Dump( "MM,AT,1, 820,1,1,,'Zurueckfahren nach Ausschieben'   ,,'Bool',Z" );
		output.Dump( "MM,AT,1, 830,1,1,,'Auswahl Handentnahmeart'          ,,'',Z" );
		output.Dump( "MM,AT,1, 840,1,1,,'LIFT_SAUGERGRUPPE_6'              ,,'',Z" );
		output.Dump( "MM,AT,1, 860,1,1,,'minimale Flaeche'                 ,,'mm2',Z" );
		output.Dump( "MM,AT,1, 870,1,1,,'maximale Flaeche'                 ,,'mm2',Z" );
		output.Dump( "MM,AT,1, 880,1,1,,'Saugerrahmenverschiebung Y'       ,,'mm',Z" );
		output.Dump( "MM,AT,1,1000,1,1,,'Wurzeltabelle'                    ,,'',Z" );
		output.Dump( "MM,AT,1,1010,1,1,,'Aussenkonturdatei'                ,,'',Z" );
		output.Dump( "MM,AT,1,1020,1,1,,'Stapelgut'                        ,,'',Z" );
		output.Dump( "MM,AT,1,1030,1,1,,'Zeichnungsnummer'                 ,,'',T" );
		output.Dump( "MM,AT,1,1040,1,1,,'Vorg Ablegehoehe'                 ,,'mm',Z" );
		output.Dump( "MM,AT,1,1050,1,1,,'Vorg Ablegeart'                   ,,'',Z" );
		output.Dump( "MM,AT,1,1060,1,1,,'Vorg Ensorgegeraet'               ,,'',Z" );
		output.Dump( "MM,AT,1,1070,1,1,,'umschreibendes Rechteck x'        ,,'mm',Z" );
		output.Dump( "MM,AT,1,1080,1,1,,'umschreibendes Rechteck y'        ,,'mm',Z" );
		output.Dump( "MM,AT,1,1090,1,1,,'Vorg Stapeldicke'                 ,,'mm',Z" );
		output.Dump( "MM,AT,1,1100,1,1,,'Vorg Stapelhoehe max'             ,,'mm',Z" );
		output.Dump( "MM,AT,1,1110,1,1,,'Vorg Messteilfrequenz'            ,,'',Z" );
		output.Dump( "MM,AT,1,1120,1,1,,'Vorg Stueckzahl pro Stapel'       ,,'',Z" );
		output.Dump( "MM,AT,1,1130,1,1,,'Vorg Palettenoffset x'            ,,'mm',Z" );
		output.Dump( "MM,AT,1,1140,1,1,,'Vorg Palettenoffset y'            ,,'mm',Z" );
		output.Dump( "MM,AT,1,1150,1,1,,'Vorg Entsorgeeinheit Nr'          ,,'',Z" );
		output.Dump( "MM,AT,1,1160,1,1,,'Offset x Saugerrahmen Teil'       ,,'mm',Z" );
		output.Dump( "MM,AT,1,1170,1,1,,'Offset y Saugerrahmen Teil'       ,,'mm',Z" );
		output.Dump( "MM,AT,1,1180,1,1,,'Zeichnungsname'                   ,,'',T" );
		output.Dump( "MM,AT,1,1190,1,1,,'ZeichnungsFileName'               ,,'',T" );


		output.Dump( "C" );


			myDrop = true;
			DATable();

			datable = true;
			doDrop = false;
			wedrop = 2;
			if (DEBUG) output.Dump( "====>parts drop()" + wedrop  + doDrop);
			equalx = -1;
			equaly = -1;
			myDrop = false;

				//****************************************************************************
			PAUTable();
			doDrop = true;
			equalx = -1;
			equaly = -1;
			wedrop = 2;



		output.Dump( "ENDE_PART_UNLOAD" );
		output.Dump( "C" );
		output.Dump( "BEGIN_WZG_STAMM" );
		output.Dump( "C" );
		output.Dump( "ZA,MM,42" );
		output.Dump( "MM,AT,1,        10, 1,1,,'MACHINE'                 ,,'',T" );
		output.Dump( "MM,AT,1,        20, 1,1,,'ID NUMBER'               ,,'',T" );
		output.Dump( "MM,AT,1,        30, 1,1,,'DUPLO NUMBER'            ,,'',Z" );
		output.Dump( "MM,AT,1,        40, 1,1,,'PUNCH NUMBER'            ,,'',Z" );
		output.Dump( "MM,AT,1,        50, 1,1,,'MAGAZINE STATION'        ,,'',Z" );
		output.Dump( "MM,AT,1,        60, 1,1,,'TOOL LOCATION'           ,,'',Z" );
		output.Dump( "MM,AT,1,        70, 1,1,,'INDEX'                   ,,'',Z" );
		output.Dump( "MM,AT,1,        80, 1,1,,'TOOL TYPE'               ,,'',Z" );
		output.Dump( "MM,AT,1,        90, 1,1,,'WHISPERTOOL'             ,,'',Z" );
		output.Dump( "MM,AT,1,       100, 1,1,,'MULTITOOL'               ,,'',Z" );
		output.Dump( "MM,AT,1,       110, 1,1,,'BLOCKING ID'             ,,'',Z" );
		output.Dump( "MM,AT,1,       120, 1,1,,'PRIORITY'                ,,'',Z" );
		output.Dump( "MM,AT,1,       130, 1,1,,'COMMENT'                 ,,'',Z" );
		output.Dump( "MM,AT,1,       140, 1,1,,'GEWIRO ROTATION'    ,,'1/MIN',Z" );
		output.Dump( "MM,AT,1,       150, 1,1,,'GEWIRO RIGHT-LEFT'       ,,'',Z" );
		output.Dump( "MM,AT,1,       160, 1,1,,'ROTATION'                ,,'',Z" );
		output.Dump( "MM,AT,1,       170, 1,1,,'ASSEMBLY RELATIVE POSITION'     ,,'',Z" );
		output.Dump( "MM,AT,1,       180, 1,1,,'TOOL DIMENSION 1'               ,,'mm',Z" );
		output.Dump( "MM,AT,1,       190, 1,1,,'TOOL DIMENSION 2'               ,,'mm',Z" );
		output.Dump( "MM,AT,1,       200, 1,1,,'TOOL DIMENSION 3'               ,,'mm',Z" );
		output.Dump( "MM,AT,1,       210, 1,1,,'TOOL DIMENSION 4'               ,,'mm',Z" );
		output.Dump( "MM,AT,1,       220, 1,1,,'TOOL DIMENSION 5'               ,,'mm',Z" );
		output.Dump( "MM,AT,1,       230, 1,1,,'TOOL DIMENSION 6'               ,,'mm',Z" );
		output.Dump( "MM,AT,1,       240, 1,1,,'FEED RATE MIN'               ,,'m/MIN',Z" );
		output.Dump( "MM,AT,1,       250, 1,1,,'FEED RATE MAX'               ,,'m/MIN',Z" );
		output.Dump( "MM,AT,1,       260, 1,1,,'FEED RATE RES'               ,,'m/MIN',Z" );
		output.Dump( "MM,AT,1,       270, 1,1,,'STROKE RATE MIN'                  ,,'',Z" );
		output.Dump( "MM,AT,1,       280, 1,1,,'STROKE RATE MAX'                  ,,'',Z" );
		output.Dump( "MM,AT,1,       290, 1,1,,'STROKE RATE ACT'                  ,,'',Z" );
		output.Dump( "MM,AT,1,       300, 1,1,,'DRAWING NAME'                     ,,'',T" );
		output.Dump( "MM,AT,1,       310, 1,1,,'PRESSER FOOT TYPE'                ,,'',Z" );
		output.Dump( "MM,AT,1,       320, 1,1,,'UDP POSITION, SHEET THICKNESS 0.0'  ,,'mm',Z" );
		output.Dump( "MM,AT,1,       330, 1,1,,'TRUMPF ID'                     ,,'',Z" );
		output.Dump( "MM,AT,1,       340, 1,1,,'SHEET THICKNESS'               ,,'mm',Z" );
		output.Dump( "MM,AT,1,       350, 1,1,,'SHEET THICKNESS TOLERANCE'     ,,'mm',Z" );
		output.Dump( "MM,AT,1,       360, 1,1,,'REGRIND LENGTH'                ,,'mm',Z" );
		output.Dump( "MM,AT,1,       370, 1,1,,'LONG TOOL'                     ,,'mm',Z" );
		output.Dump( "MM,AT,1,       380, 1,1,,'MT ZERO POINT OFFSET X'        ,,'mm',Z" );
		output.Dump( "MM,AT,1,       390, 1,1,,'MT ZERO POINT OFFSET Y'        ,,'m',Z" );
		output.Dump( "MM,AT,1, 		490,1,1,,'Hardware Qualification'                ,,'',Z" );
		output.Dump( "MM,AT,1, 		510,1,1,,'Data Source'                           ,,'',Z" );
		output.Dump( "MM,AT,1, 		520,1,1,,'Customer Remark1'                      ,,'',T" );
		output.Dump( "C	" );

		ToolPlan();
		output.Dump( "ENDE_WZG_STAMM");
		output.Dump( "C" );

		output.Dump( "BEGIN_SHEET_REPOSIT" );
		output.Dump( "C" );
		output.Dump( "ZA,MM,8" );
		output.Dump( "MM,AT,1,  10,1,1,,'Tabellenidentifikator'            ,,'',T" );
		output.Dump( "MM,AT,1,  20,1,1,,'Nachsetzweg X'                    ,,'mm',Z" );
		output.Dump( "MM,AT,1,  30,1,1,,'Nachsetzweg Y'                    ,,'mm',Z" );
		output.Dump( "MM,AT,1,  40,1,1,,'Nachsetzvorschub'                 ,,'m/min',Z" );
		output.Dump( "MM,AT,1,  50,1,1,,'Verrechnung Multitoolversatz'     ,,'Bool',Z" );
		output.Dump( "MM,AT,1,  60,1,1,,'Nachsetzart'                      ,,'',Z" );
		output.Dump( "MM,AT,1,  70,1,1,,'TRUMPF-Kennung'                   ,,'',Z" );
		output.Dump( "MM,AT,1, 850,1,1,,'Disable clamp sensors'                      ,,'',Z" );
		
		output.Dump( "C" );

		RPOTable();

		output.Dump( "C" );
		output.Dump( "ENDE_SHEET_REPOSIT" );
		output.Dump( "C" );
		output.Dump( "BEGIN_WZG_CALLS" );
		output.Dump( "C" );
		output.Dump( "ZA,MM,2" );
		output.Dump( "MM,AT,1,  10,1,1,,'Tool ID Number'              ,,'',T" );
		output.Dump( "MM,AT,1,  20,1,1,,'Tool ID Number'             ,,'',Z" );
		output.Dump( "C" );

		ToolReport();

		output.Dump( "C" );
		output.Dump( "ENDE_WZG_CALLS" );
		output.Dump( "C" );
		output.Dump( "BEGIN_PROGRAMM" );
		output.Dump( "C" );
		output.Dump( "ZA,MM,7" );
		output.Dump( "MM,AT,1,  10,1,1,,'Program Nummer'                   ,,'',T" );
		output.Dump( "MM,AT,1,  20,1,1,,'Program Type'                      ,,'',T" );
		output.Dump( "MM,AT,1,  30,1,1,,'Comments'                        ,,'',T" );
		output.Dump( "MM,AT,1,  40,1,1,,'Machine Time'                 ,,'min',Z" );
		output.Dump( "MM,AT,1,  50,1,1,,'Dateityp'                              ,,'',T");
		output.Dump( "MM,AT,1,  60,1,1,,'IncreasingRecordNumberFlag'            ,,'Bool',Z");
		output.Dump( "MM,AT,1,  70,1,1,,'PartTypeIndex'                         ,,'',Z");
		output.Dump( "C" );
		output.Dump( "ZA,DA,1" );
		output.Dump( "DA,'" + filename + "','HP','OTTENWELLER 1188668',1.10,'LST',1,0" );
		output.Dump( "START_TEXT" );

		CondOutput( " MSG( \"MAIN PROGRAMME NUMBER," + filename + "\" )" );

		CondOutput( " MSG( \"DIMENSION OF SHEET: "
					+ CT.Uncond(dz) + " X " + CT.Uncond(dx) + " X " + CT.Uncond(dy)
					+ " MATERIAL ID: -0.0000\" )" );

		CondOutput( " TRAILON(C2,C1)" );
		CondOutput( " G71" );
		CondOutput( " G01 F116619" );
		CondOutput( " TC_SUCTION_OFF" );
		CondOutput( " TC_CLAMP_CYC" );
		CondOutput( " MSG( \"LOAD SHEET\" )" );
		CondOutput( " TC_SHEET_TECH(\"SHT-1\")" );
		CondOutput( " TC_SHEET_LOAD(\"SHL-1\")" );
 		CondOutput( ";GOTOF ENTRY_PUNCH" );
 		CondOutput( ";ENTRY_PUNCH:" );
 		CondOutput( " TC_TOOL_POSITION(CHANGE_ALL)");
		CondOutput( " TC_TANGTOOL_OFF" );
		if(m_xLoad != 0.0)
		{
			CondOutput( " TRANS X" + CT.Uncond(0 - m_xLoad) + " Y0.0");
		}


	}



	private void ToolPlan()
	{
		int [] toolNums;
		int count, indx;
		int toolNo;
		int NewToolNo;
		double dz = Model.DoubleGet("Thickness");
		toolNums = new int[200];
		count = 0;

		clfile.StatePush();

		while ( !clfile.AtEnd() )
		{
			clfile.Read();


			if (clfile.RecType() == Clfile.eToolChangeEnd)
			{
			    toolNo = clfile.Int("NC_Code_Number");


			    for (indx = 0; indx < count; ++ indx)
			    {
			    	if (toolNums[indx] == toolNo)
			    		break;
			    }

			    if (indx >= count)
			    {
			    	toolNums[count] = toolNo;
			    	++count;

			    }
			}
		}

		clfile.StatePop();
		output.Dump( "ZA,DA," + count );

		count = 0;

		clfile.StatePush();

		while ( !clfile.AtEnd() )
		{
			clfile.Read();


			if (clfile.RecType() == Clfile.eToolChangeEnd)
			{
			    toolNo = clfile.Int("NC_Code_Number");
					NewToolNo=GetRealToolNo(toolNo);
					toolNo = NewToolNo;

			    for (indx = 0; indx < count; ++ indx)
			    {
			    	if (toolNums[indx] == toolNo)
			    		break;
			    }

			    if (indx >= count)
			    {
			    	toolNums[count] = toolNo;
			    	++count;
					String toolDesc = clfile.Str( "Description" ).toUpperCase();
					double Dia = clfile.Dbl("Diameter" );
					int type = clfile.Int( "Type_ID" );
					int mstation = clfile.Int( "Secondary_Code" );
					int  muliti= clfile.Int( "Primary_Code" );
					if(toolNo < 10000)
					{
						muliti = 1;
						mstation = 1;
					}
					if(toolNo == 7620500)
					{
						muliti = 1;
						mstation = 1;						
					}
					if(toolNo == 3742 & dz >2.9)
					{
							Msg.Display( " WE need to change to 74.0 x 5.0 punch tool!!!!");						
					}					
					double Wid = clfile.Dbl("Width");
					int doff = clfile.Int("Doff");


					double Len = clfile.Dbl("Length");
					output.Dump( "DA,\",'" + toolNo + "',0," + mstation + ",1,0,0," + ToolType() + ",0," + muliti + ",0,0,'" + toolDesc  + "',0.00,0,0,");
					if(type == Const.ROUND)
					{
						output.Dump( " *  0.0000," + Dia + ",0,0.0000,0.0000,0.0000,0.0000,0.0000,");
						output.Dump( " *  0.0000,0.0000,0.0,0.0,0.0,'rund.wzg',0,0.0000,1,0,0,0,0,0.0,0.0,0,0,'' ");
					}
					else if (type == Const.TAP)
					{
						output.Dump( " *  0.0000," + Dia + ",0,0.0000,0.0000,0.0000,0.0000,0.0000,");
						output.Dump( " *  0.0000,0.0000,0.0,0.0,0.0,'tap.wzg',0,0.0000,1,0,0,0,0,0.0,0.0,0,0,'' ");
					}
					else if (type == Const.SQUARE)
					{
						output.Dump( " *  0.0000," + Wid + "," + Wid + ",0.0000,0.0000,0.0000,0.0000,0.0000,");
						output.Dump( " *  0.0000,0.0000,0.0,0.0,0.0,'sqr.wzg',0,0.0000,1,0,0,0,0,0.0,0.0,0,0,'' ");
					}
					else if (type == Const.FORMING && doff != 27 && doff != 32)
					{
						output.Dump( " *  0.0000," + Wid + ",0,0.0000,0.0000,0.0000,0.0000,0.0000,");
						output.Dump( " *  0.0000,0.0000,0.0,0.0,0.0,'form.wzg',0,0.0000,1,0,0,0,0,0.0,0.0,0,0,'' ");
					}
					
					else if (type == Const.FORMING && doff == 27)
					{
						output.Dump( " *  20.0," + Len  + "," + Wid + ",0.0000,0.0000,0.0000,0.0000,0.0000,");
						output.Dump( " *  0.0000,0.0000,0.0,0.0,0.0,'rec.wzg',0,0.0000,1,0,0,0,0,0.0,0.0,0,0,'' ");
					}
					else if (type == Const.FORMING && doff == 32)
					{
						output.Dump( " *  20.0," + Len  + "," + Wid + ",0.0000,0.0000,0.0000,0.0000,0.0000,");
						output.Dump( " *  0.0000,0.0000,0.0,0.0,0.0,'rec.wzg',0,0.0000,1,0,0,0,0,0.0,0.0,0,0,'' ");
					}										
					else
					{
						output.Dump( " *  0.0000," + Len  + "," + Wid + ",0.0000,0.0000,0.0000,0.0000,0.0000,");
						output.Dump( " *  0.0000,0.0000,0.0,0.0,0.0,'rec.wzg',0,0.0000,1,0,0,0,0,0.0,0.0,0,0,'' ");
					}
			    }
			}
		}

		clfile.StatePop();


	}

	private int ToolType()
	{
		int type = clfile.Int( "Type_ID" );
		int doff = clfile.Int("Doff");


		if (type == Const.CENTER_PUNCH)			type =  10;
		else if (type == Const.ROUND)			type =  1;
		else if (type == Const.SQUARE)			type =  3;
		else if (type == Const.RECTANGLE)		type =  4;
		else if (type == Const.OBROUND)			type =  8;
		else if (type == Const.DIAMOND)			type =  9;
		else if (type == Const.CORNER_RADIUS)	type =  9;
		else if (type == Const.SINGLE_D)		type =  9;
		else if (type == Const.DOUBLE_D)		type =  9;
		else if (type == Const.TRAPEZOID)		type =  9;
		else if (type == Const.KEYHOLE)			type =  9;
		else if (type == Const.FORMING)			type =  13;
		else if (type == Const.MARKING)			type =  20;
		else if (type == Const.HEXAGON)			type =  9;
		else if (type == Const.CUSTOM)			type =  9;
		else if (type == Const.TAP)				type =  5;
		else type = 0;;
		if(clfile.Int("NC_Code_Number") == 1010)
		{
			type = 10;
		}
		if(clfile.Int("NC_Code_Number") == 7620500)
		{
			type = 27;
		}
		if(clfile.Int("NC_Code_Number") == 9077)
		{
			type = 24;
		}		
		if(clfile.Int("NC_Code_Number") == 28635000)
		{
			type = 28;
		}		
		if(clfile.Int("NC_Code_Number") == 9047)
		{
			type = 13;
		}
		if(clfile.Int("NC_Code_Number") == 9012)
		{
			type = 13;
		}		
		if(clfile.Int("NC_Code_Number") == 5000)
		{
			type = 33;
		}
		if(clfile.Int("NC_Code_Number") == 5001)
		{
			type = 33;
		}								
		return type;
	}



	private void EndProgram()
	{
		String unloadPosition = ((m_metric)
								 ? X.AbsUncond(3048.0) + Y.AbsUncond(-1612.9)
								 : X.AbsUncond(120.0) + Y.AbsUncond(-63.5));

		int type = clfile.Int( "Type_ID" );
		int doff = clfile.Int("Doff");
		int toolType = m_currTool.IntGet("Type_ID");

		if (DEBUG) output.Dump( "====>EndProgram()" );

		CondOutput(NIBBLE.Cond(0));
		CondOutput(TAP.Cond(0));
		CondOutput(PUNCH.Cond(0));
		CondOutput(PUNCH.Cond(0));
		CondOutput(BEAD.Cond(0));
		CondOutput(MARK.Cond(0));
		CondOutput( WHEEL.Cond(0) );		
//output.Dump( "====>EndProgram()" + MULTISHEAR.Cond(1) );		
		if(doff == 27)
		{
			CondOutput(MULTISHEAR.Cond(0));	
		}			
		CondOutput( " TC_TOOL_POSITION(TOP)" );
		//CondOutput( " PRESSERFOOT_OFF" );
		//CondOutput( " TC_TECHNO_MODE(1)" );
		CondOutput( " TC_SUCTION_OFF" );
		if (rpo > 0)
		{
			CondOutput( " TRANS X0.0 Y0.0");
		}
		m_time += l_time;
		//CondOutput( " GOTOB STARTUP" );
		CondOutput( " TC_SHEET_UNLOAD(\"SHU-1\")" );
		CondOutput( " M30" );
		output.Dump( "STOP_TEXT" );
		output.Dump( "ENDE_PROGRAMM" );
		output.Dump( "ED" );
		Msg.Display( "Cycle time: " + CT.Uncond(m_time + 1.0)  );
		Model.DoubleSet("CycleTime", m_time + 1.0);
		Model.StringSet("Customer", "Clamps:" + clamp1 + ", " + clamp2 + ", " + clamp3 + ", " + clamp4 );

		Model.StringSet("Clamp_Locations", "Clamps:" + clamp1 + ", " + clamp2 + ", " + clamp3 + ", " + clamp4 );
		Model.StringSet("cg.clamplocations", "Clamps:" + clamp1 + ", " + clamp2 + ", " + clamp3 + ", " + clamp4 );							
//		Msg.Diagnostic( "End Punch: " + m_time );
		if(seqtool != seqtlno)Msg.Display( "--------------Sequence------------------");
		if(seqtool != seqtlno)Msg.Display( "-----------Is-----------");
		if(seqtool != seqtlno)Msg.Display( "------------Broken------------Tool Changes:" + seqtool + " Tools used:" + seqtlno );				
	}

	private void ToolChange()
	{
		DbTool dbTool;
		++seqtool;
		int indx;
		int nextToolType;
		int nextToolNo, toolNo, NewToolNo;
		int	doff= clfile.Int("Doff");
		double dz = Model.DoubleGet("Thickness");		
		m_engaged = false;//3/31/2008
		dbTool = clfile.Entity().Tool();
		toolNo = clfile.Int("NC_Code_Number");
		m_time += TOOL_CHANGE_TIME;	
		nextToolNo = dbTool.IntGet("NC_Code_Number");
		
					NewToolNo=GetRealToolNo(nextToolNo);
					nextToolNo = NewToolNo;	
		

		DbEntity dbEntity = clfile.Entity( );
		CondOutput(NIBBLE.Cond(0));
		CondOutput(TAP.Cond(0));
		CondOutput(PUNCH.Cond(0));
		CondOutput(PUNCH.Cond(0));
		CondOutput(BEAD.Cond(0));
		CondOutput(WHEEL.Cond(0));		
		CondOutput(MARK.Cond(0));
		
//		Msg.Display("doff " + doff);
		
		if(nextToolNo == 9053)
		{		
			int count;		
			count = Model.EntityCount( Const.PATTERN );		

					if(count >2)Msg.Display(" 10 Station Letter tool used on more than 1 part  " );				
		}		
		
		if(sett == 1)
		{
			CondOutput(MULTISHEAR.Cond(0));	
			sett = 0;
		}


		boolean isPressureFoot = (dbEntity.IntGet("PressureFoot") == 1);
		X.Set(48);
		Y.Set(0);
		C.Set(500);


		if (DEBUG) output.Dump( "====>ToolChange()");


		if ( IsPunchTool( ))
		{

			CondOutput( ";ENTRY_PUNCH:");
			CondOutput( " MSG(\"" + nextToolNo + "\")");
			if(nextToolNo == 9053)
			{
				//CondOutput( " MSG(\"" + nextToolNo + "\")");
				CondOutput( " MSG(\"Verify correct Part Number or Drawing Number is in stamp tool \")");
				CondOutput( " M00");	
			}
			CondOutput( " TC_TOOL_POSITION(CHANGE)" );			
			CondOutput( " TC_TOOL_NO (\"" + nextToolNo + "\")" );
			CondOutput( " TC_TOOL_CHANGE" );



			CondOutput( " TC_SUCTION_ON" );
			if(multiS == 1) CondOutput( " TC_SHEET_TECH(\"SHT-1\")" );			
			for (indx = 0; indx < m_count; ++indx)
			{
				
				if (nextToolNo == m_tool_data[indx].toolNo)
				{
					CondOutput( " TC_TOOL_TECH(\"PTT-" + (indx+1) + "\")" );

					break;
				}
			}
			if ( isPressureFoot == true)
			{
				CondOutput( " PRESSERFOOT_ON" );

			}
//			else
//			{
//				CondOutput( " PRESSERFOOT_OFF" );
//				Pfoot = 0;
//			}
			isPressureFoot = false;
			LastTool = nextToolNo;

		}
		else if ( IsFormingTool( ) )
		{

			CondOutput( ";ENTRY_PUNCH: ;" + nextToolNo );
			CondOutput( " TC_TANGTOOL_OFF" );
			CondOutput( " TC_TOOL_POSITION(CHANGE)" );			
			CondOutput( " TC_TOOL_NO (\"" + nextToolNo + "\")" );
			CondOutput( " TC_TOOL_CHANGE" );
			CondOutput( " PRESSERFOOT_OFF" );
			if(nextToolNo == 9007)
			{
				CondOutput( " TC_SUCTION_ON" );				
			}
			else
			{
				CondOutput( " TC_SUCTION_OFF" );				
			}			
//			CondOutput( " TC_SUCTION_OFF" );
//			if(multiS == 1) CondOutput( " TC_SHEET_TECH(\"SHT-1\")" );			
			for (indx = 0; indx < m_count; ++indx)
			{
				if (nextToolNo == m_tool_data[indx].toolNo)
				{
					if(nextToolNo == 7620500)
					{
//						CondOutput( " TC_SHEET_TECH(\"SHT-2\")" );
						multiS = 1;					
					}					
					CondOutput( " TC_TOOL_TECH(\"PTT-" + (indx+1) + "\")" );
					msptt = indx + 1;					
					break;
				}
			}

			if(doff == 19)
			{
//				CondOutput( BEAD.Cond(1) );
			}
			else
			{
				if(nextToolNo != 7620500)
				{
										
					CondOutput( PUNCH.Cond(1) );

				}
			}	
		}
		else if ( IsMarkingTool( ) )
		{

			CondOutput( ";ENTRY_PUNCH: ;" + nextToolNo );
			CondOutput( " TC_TANGTOOL_OFF" );
			CondOutput( " TC_TOOL_NO (\"" + nextToolNo + "\")" );
			CondOutput( " TC_TOOL_CHANGE" );
			CondOutput( " PRESSERFOOT_OFF" );
			CondOutput( " TC_SUCTION_OFF" );
			for (indx = 0; indx < m_count; ++indx)
			{
				if (nextToolNo == m_tool_data[indx].toolNo)
				{
					myblock += ( " TC_WHEEL_ON(\"PTT-" + (indx+1) + "\"," + C.Cond(IndexAngle())+")" );
					break;
				}
			}
//		Msg.Display("doff " +myblock);

		}
// REMOVED TO FIX FOR SWAGGING TOOL		
//		else if ( IsWheelTool( ) )
//		{
//
//			CondOutput( ";ENTRY_PUNCH: ;" + nextToolNo );
//			CondOutput( " TC_TANGTOOL_OFF" );
//			CondOutput( " TC_TOOL_NO (\"" + nextToolNo + "\")" );
//			CondOutput( " TC_TOOL_CHANGE" );
//			CondOutput( " PRESSERFOOT_OFF" );
//			CondOutput( " TC_SUCTION_OFF" );
//			for (indx = 0; indx < m_count; ++indx)
//			{
//				if (nextToolNo == m_tool_data[indx].toolNo)
//				{
//					CondOutput( " TC_TOOL_TECH(\"PTT-" + (indx+1) + "\")" );
//					break;
//				}
//			}


//		}
		else if ( IsWheelTool( ) )
		{

			CondOutput( ";ENTRY_PUNCH: ;" + nextToolNo );
			CondOutput( " TC_TANGTOOL_OFF" );
			CondOutput( " TC_TOOL_NO (\"" + nextToolNo + "\")" );
			CondOutput( " TC_TOOL_CHANGE" );
			CondOutput( " PRESSERFOOT_OFF" );
			CondOutput( " TC_SUCTION_OFF" );
//				block = Rapid( xs, ys, true );
//				block += "C1=DC(" + C.Uncond(IndexAngle()) + ")";	
//			CondOutput( block );						
			for (indx = 0; indx < m_count; ++indx)
			{
				if (nextToolNo == m_tool_data[indx].toolNo)
				{
					myblock += (" TC_WHEEL_ON(\"PTT-" + (indx+1) + "\"," + C.Uncond(IndexAngle())+")" );
//					CondOutput( " TC_WHEEL_ON(\"PTT-" + (indx+1) + "\"," + C.Uncond(IndexAngle())+")" );
					break;
				}
			}


		}		
		
		else if ( IsTapTool( ) )
		{

			CondOutput( ";ENTRY_PUNCH: ;" + nextToolNo );
			CondOutput( " TC_TOOL_POSITION(CHANGE)" );			
			CondOutput( " TC_TANGTOOL_OFF" );
			CondOutput( " TC_TOOL_NO (\"" + nextToolNo + "\")" );
			CondOutput( " TC_TOOL_CHANGE" );
//			CondOutput( " TC_SOFTPUNCH_OFF" );
			CondOutput( " PRESSERFOOT_OFF" );
			CondOutput( " TC_SUCTION_OFF" );
			if(multiS == 1) CondOutput( " TC_SHEET_TECH(\"SHT-1\")" );			
			for (indx = 0; indx < m_count; ++indx)
			{
				if (nextToolNo == m_tool_data[indx].toolNo)
				{
					CondOutput( " TC_TOOL_TECH(\"PTT-" + (indx+1) + "\")" );
					break;
				}
			}
			 CondOutput(TAP.Cond(1));

		}

		m_currTool = dbTool;
		NewAngle = 360.0;	// cause "C1=DC()" to output when needed

		GRESET.Uncond();			// cause the next G-code to output when needed
//		Msg.Diagnostic( "Tool change Punch: " + m_time );

	}
	private String Rapid( double xe, double ye, boolean force )
	{
		String block = "";
		double dx = xe - X.Curr();
		double dy = ye - Y.Curr();
		m_engaged = false;
		int spin = Model.IntGet("cg.spin");	
// 		CondOutput( " Spin-------------------------------:" + ye );			
		if ( ye > spin)	
		{
			YoverTravel();			
			ye = Model.DoubleGet("Width") - ye;	
			xe = Model.DoubleGet("Length") - xe;									
		}
		if ( X.Delta( xe ) || Y.Delta( ye ) )
		{
			if ( m_incr )
				block = G01.Uncond() + X.IncrUncond( xe ) + Y.IncrUncond( ye );
			else
				block = G01.Uncond() + X.AbsUncond( xe ) + Y.AbsUncond( ye );

//			Msg.Diagnostic( "Current time: " + m_time );

			m_time += (Math.sqrt( dx*dx + dy*dy ) / RAPID_RATE);
		}

		return block;
	}

	private void Line()
	{
		DbTool dbTool;
		DbEntity dbEntity;
		DbCurve	dbCurve;		
		dbEntity = clfile.Entity();
		dbCurve = DbCurve.DbCurve( dbEntity );		
		
		dbTool = clfile.Entity().Tool();
		double xs = clfile.Xs() * m_cf;
		double ys = clfile.Ys() * m_cf;				
		double xe = clfile.Xe() * m_cf;
		double ye = clfile.Ye() * m_cf;
		Point LinePT = dbCurve.MidPt();
		double xm = LinePT.X();
		double ym = LinePT.Y();		
		int nextToolNo = dbTool.IntGet("NC_Code_Number");
		Line line = clfile.Line( );
		isHole = false;
//		if ( !m_engaged )
		ClampSafe(dbEntity);

		if(ye < 72.00 & nextToolNo < 9999)
		{
//			ClampCheck(xe);
		}
		if(ys < 72.00 & nextToolNo < 9999)
		{
//			ClampCheck(xs);
		}
		if(ym < 72.00 & nextToolNo < 9999)
		{
//			ClampCheck(xm);

		}

		Engage();

		if ( X.Delta( xe ) || Y.Delta( ye ) )
		{
			String block;

			if (DEBUG) output.Dump( "====>Line()" );

			if ( m_incr )
				block = G01.Cond() + X.IncrCond( xe ) + Y.IncrCond( ye );
			else
				block = G01.Cond() + X.AbsCond( xe ) + Y.AbsCond( ye );

			if (COMP.Symbol() != G40 && clfile.Entity().IsLeadOut())
				block += (G40.Uncond() + D.Uncond(0));
					if ( AutoIndex() )
					block += "C1=DC(" + C.Uncond(IndexAngle()) + ")";

			CondOutput( block );
		}
		Drop();

		if ( IsPunchTool( ) | nextToolNo == 7620500| nextToolNo == 5000)
		{
			if(nextToolNo == 5000)
			m_hits = (line.ArcLen() / Feedrate());
			if(m_hits < 2) m_hits = 2;
			m_time += (m_hits * PUNCH_HIT_TIME);
//			Msg.Display( "Current time Punch: " + m_time + "Feed " + Feedrate() );
		}


	}

	private void Arc()
	{
		DbTool dbTool;
		DbEntity dbEntity;
		DbCurve	dbCurve;		
		dbEntity = clfile.Entity();
		dbCurve = DbCurve.DbCurve( dbEntity );		
		
		dbTool = clfile.Entity().Tool();		
				
		double xs = clfile.Xs() * m_cf;
		double ys = clfile.Ys() * m_cf;
		double xe = clfile.Xe() * m_cf;
		double ye = clfile.Ye() * m_cf;
		double xc = clfile.Xc() * m_cf;
		double yc = clfile.Yc() * m_cf;
		int nextToolNo = dbTool.IntGet("NC_Code_Number");
		isHole = false;
		Arc arc = clfile.Arc();


		if ( !m_engaged )
			Engage();

		if (DEBUG) output.Dump( "====>Arc()" );

		if ( m_incr )
		{
			CondOutput( ARC.Cond( clfile.RecType() ) +
						X.IncrUncond( xe ) + Y.IncrUncond(ye ) +
						I.Uncond( xc - xs ) + J.Uncond( yc - ys ) );
		}
		else
		{
			CondOutput( ARC.Cond( clfile.RecType() ) +
						X.AbsUncond( xe ) + Y.AbsUncond(ye ) +
						I.Uncond( xc - xs ) + J.Uncond( yc - ys ) );
		}
		Drop();

		if ( IsPunchTool( )| nextToolNo == 5000 )
		{

			m_hits = (arc.ArcLen() / Feedrate());
			m_time += (m_hits * PUNCH_HIT_TIME);
			Msg.Diagnostic( "Current time Punch: " + m_time );
		}


	}

	private void Feature()
	{
	}

	private void FeatureEnd()
	{
	}

	private void Hole()
	{

		double xe = clfile.Xe() * m_cf;
		double ye = clfile.Ye() * m_cf;
		int toolNo = clfile.Int("NC_Code_Number");
		int type = clfile.Int( "Type_ID" );		
		if(toolNo == 7620500)
		{
			Msg.Display( " WE can not punch holes with the Multi Shear Tool");
			output.Dump( "STOP------------" );
		}		
		int spin = Model.IntGet("cg.spin");	
//		myrepoLocation = myrepoLocation * -1;				
		if(isHole != true)
		{
			m_engaged = false;
		}
		if(ye < 72.00 & toolNo < 9999)
		{
			ClampCheck(xe);
		}
		if(ye < 98.00 & toolNo > 9999)
		{
			ClampCheckMu(xe);
		}
		isHole = true;
//		if ( !m_engaged )
//			m_engaged = false;/// changed 3/28/2008
		Engage();
		if ( X.Delta( xe ) || Y.Delta( ye ) )
		{
			String block;
			String ToolRot;

			double myangle = 0;

			if(IndexAngle() == NewAngle || type == 7)
			{
				ToolRot ="";
			}
			else
			{
			    toolNo = clfile.Int("NC_Code_Number");
//				if ( ye < spin)	
//				{
					ToolRot = " C1=DC(" + CT.Uncond(IndexAngle()) + ")";
//				}
//				else
//				{
//					ToolRot = " C1=DC(" + CT.Uncond(IndexAngle() + 180.0) + ")";						
//				}
				NewAngle = IndexAngle();
			}

//			CondOutput( "====>Hole()" + NewAngle + " tool " + IndexAngle() );

			Point ps = new Point( X.Curr(), Y.Curr(), 0. );
			Point pe = new Point( xe, ye, 0. );

			if (DEBUG) output.Dump( "====>Hole()" );

			double degrees = clfile.Dbl("orient");

			if (rpo >0)
			{
			//	this was after Xe()- repoLocation )
				if ( ye > spin)	
				{

//				CondOutput( ToolRot + "------------" );						
				block = ( G01.Cond()
							+ X.AbsCond( Model.DoubleGet("Length") - xe )
							+ Y.AbsCond( Model.DoubleGet("Width") - ye )
							+ ToolRot);	
				}
				else
				{
							
				block = ( G01.Cond()
							+ X.AbsCond( clfile.Xe() )
							+ Y.AbsCond( clfile.Ye() + repoY )
							+ ToolRot);
				}
			}	
			else
			{
				if ( ye > spin)	
				{
							
				block = ( G01.Cond()
							+ X.AbsCond( Model.DoubleGet("Length") - xe )
							+ Y.AbsCond( Model.DoubleGet("Width") - ye )
							+ ToolRot);	
				}
				else
				{
				block = ( G01.Cond()
							+ X.AbsCond( clfile.Xe() )
							+ Y.AbsCond( clfile.Ye())
							+ ToolRot);						
				}									

			}
			CondOutput( block );
//			OutputDump( block );



		}

		double dx = xe - X.Curr();
		double dy = ye - Y.Curr();
		Drop();
//		ConditionalSlugsDump();
		m_time += (Math.sqrt( dx*dx + dy*dy ) / RAPID_RATE);
//		Msg.Display( "--------------type:" + type);						
		if(type != 7)
		{
			m_time += PUNCH_HIT_TIME;	
		}
		else
		{
//		Msg.Display( "--------------type:" + type);				
			m_time += TAP_HIT_TIME;	
		}		
		

	}
	private void YoverTravel()
	{
		
		DbEntity dbEntity;


//		dbEntity = clfile.Entity( );
//		Rot = (dbEntity.IntGet("Rot") == 1);
		if (Rot == true)
		{
//			CondOutput("			(***Spin part***)" + Rot);

			CondOutput(	PUNCH.Cond(0));
			CondOutput(	NIBBLE.Cond(0));
//			CondOutput(	" G00 X0.0 Y500.0");			
//			CondOutput( " TC_SHEET_UNLOAD(\"SHU-1\")" );
			CondOutput( " TC_SHEET_TECH(\"SHT-1\")" );
//			CondOutput( ";TC_TECHNO_MODE(2)" );
//			CondOutput( ";GOTOF ENTRY_LASER" );
			CondOutput( ";TC_TECHNO_MODE(1)" );
			CondOutput( ";GOTOF ENTRY_PUNCH" );
// 		CondOutput( " Spin-------------------------------:" );
			CondOutput( " TC_SHEET_LOAD(\"SHL-1\")" );					
			Rot = false;
			m_time += ReLoadPart;
//			seqtool = 0;				
		}
		X.Set(1000);
		Y.Set(0);			
		C.Set(500);	
		--seqtool;
		oneRepo = false;
		repo2 = 1;					
//		return yover;	
		
	}	
	private double EffectiveArea()
	{
		DbTool	dbTool;
		double	radius;

		dbTool = clfile.Entity().Tool();
		int type = clfile.Int( "Type_ID" );

		switch (type)
		{
		case  Const.CENTER_PUNCH:
		case  Const.ROUND:
			radius = ( dbTool.DoubleGet("Diameter")) * Const.PI;
//Msg.Display( "--------------area:" + radius);			
			break;
		case  Const.SQUARE:
			radius = dbTool.DoubleGet("Width") * Const.PI; // was  dbTool.DoubleGet("Width");
			break;
		case  Const.RECTANGLE:
			radius = dbTool.DoubleGet("Length") * dbTool.DoubleGet("Width");
			break;
		case  Const.OBROUND:
			radius = dbTool.DoubleGet("Length") * dbTool.DoubleGet("Width");
			break;
		case  Const.DIAMOND:
			radius = dbTool.DoubleGet("Length") * dbTool.DoubleGet("Width");
			break;
		case  Const.CORNER_RADIUS:
			radius = (dbTool.DoubleGet("Width")) * Const.PI;
			break;
		case  Const.SINGLE_D:
			radius = (0.5 * dbTool.DoubleGet("Diameter")) * Const.PI;
			break;
		case  Const.DOUBLE_D:
			radius = (0.5 * dbTool.DoubleGet("Diameter")) * Const.PI;
			break;
		case  Const.TRAPEZOID:
			radius = dbTool.DoubleGet("Length") * dbTool.DoubleGet("Width");
			break;
		case  Const.KEYHOLE:
			radius = dbTool.DoubleGet("Length") * dbTool.DoubleGet("Width");
			break;
		case  Const.CUSTOM:
			radius = dbTool.DoubleGet("Length") * dbTool.DoubleGet("Width");
			break;			
		case  Const.TAP:
			radius = 0;
			break;
		case  Const.FORMING:
			radius = 0;
			break;
		case  Const.MARKING:
			radius = 0;
			break;
		case  Const.HEXAGON:
		default:					radius =  0; break;
		}

		return radius;
	}


	private String Angle( double degrees )
	{
		String angle = "";

		if ( C.Delta( degrees ) )
		{
			angle = " C1=DC(" + C.Uncond( degrees ) + ")";
		}

		return angle;
	}

	private void ConditionalSlugsDump()
	{
		double	radius, area, volume;
		

		area = EffectiveArea();  // or perhaps EffectiveArea()
//		area =  Const.PI * radius;
		volume = (area * Model.DoubleGet("Thickness")) * m_hits;

		m_volume = m_volume + volume;

		if (m_volume > SOME_LIMIT)
		{
			CondOutput(" PUNCH_OFF" );
			CondOutput(" TC_SUCTION_OFF" );
			CondOutput(" G04 F3" );
			CondOutput(" TC_SUCTION_ON" );
			CondOutput(" PUNCH_ON" );
			m_volume = 0;
			m_time += DROP_DOOR_TIME;
		}


	}


	private void Engage()
	{
		if ( !m_engaged )
		{
			C.Set(500);///5-1-2008 added to force DC()
			String block;

			double xs = clfile.Xs() * m_cf;
			double ys = clfile.Ys() * m_cf;
			DbTool dbTool = clfile.Entity().Tool();
			Point ps = new Point( X.Curr(), Y.Curr(), 0. );
			Point pe = new Point( xs, ys, 0. );
			int doff = clfile.Int("Doff");
			boolean avoided = ConditionalClampsAvoid( ps, pe );
			int TrumpfType = dbTool.IntGet("Station_Size");

			if (DEBUG) output.Dump( "====>Engage()" );
			if ( IsMarkingTool() )
			{
				block = Rapid( xs, ys, true );
				block += "C1=DC(" + C.Cond(IndexAngle()) + ")";
				CondOutput( block );
				CondOutput( MARK.Cond(1) );

			}
			if ( IsWheelTool() )
			{
				block = Rapid( xs, ys, true );
				block += "C1=DC(" + C.Uncond(IndexAngle()) + ")";
				CondOutput( block);
				CondOutput( myblock );				
//				CondOutput( WHEEL.Cond(1) );
//				 WHEEL.Cond(0);
				 WHEEL.Cond(1);
				GRESET.Uncond();

			}			
			if ( IsPunchTool() )
			{
				block = Rapid( xs, ys, true );
				if(isHole)
				{
					CondOutput( NIBBLE.Cond(0) );
					CondOutput( PUNCH.Cond(1) );
					block += "C1=DC(" + C.Cond(IndexAngle()) + ")";
					CondOutput( block );
					NewAngle = IndexAngle();
				}
				else
				{
					block += "C1=DC(" + C.Cond(IndexAngle()) + ")";
					CondOutput( PUNCH.Cond(0) );
					CondOutput( block );
					CondOutput( NIBBLE.Cond(1) );
					CondOutput( " SPP=" + Feedrate() );
				}
//				if ( AutoIndex() )
//					block += "C1=DC(" + C.Cond(IndexAngle()) + ")";


			}
			if(doff == 19)
			{
				CondOutput( BEAD.Cond(0) );
				block = Rapid( xs, ys, false );

				if ( AutoIndex() )
					block += "C1=DC(" + C.Uncond(IndexAngle()) + ")";
				CondOutput( block );
				if(m_engaged == false )
				CondOutput( BEAD.Cond(1) );
			}
			if(TrumpfType == 28)
			{
//						Msg.Display( "Tool change Punch: " + TrumpfType );
//				CondOutput( BEND.Cond(0) );
				block = Rapid( xs, ys, false );

				if ( AutoIndex() )
					block += "C1=DC(" + C.Uncond(IndexAngle()) + ")";
				CondOutput( block );
//				if(m_engaged == false )
//				CondOutput( BEND.Cond(1) );
				BEND.Cond(1);
			}			
			if(doff == 32)
			{
				CondOutput( WHEEL.Cond(0) );
				block = Rapid( xs, ys, false );

				if ( AutoIndex() )
					block += "C1=DC(" + C.Uncond(IndexAngle()) + ")";
				CondOutput( block );
				CondOutput( myblock );
//				if(m_engaged == false )
//				CondOutput( WHEEL.Cond(1) );
				 WHEEL.Cond(1);
				GRESET.Uncond();
			}			
			if(doff == 27)
			{
//				CondOutput( MULTISHEAR.Cond(0) );
				block = Rapid( xs, ys, false );

				if ( AutoIndex() )
					block += "C1=DC(" + C.Uncond(IndexAngle()) + ")";
				CondOutput( block );
				if(m_engaged == false )
				CondOutput( MULTISHEAR.Cond(1) + "(\"PTT-" + msptt + "\")" );
				sett = 1;
				
			}

			m_engaged = true;
		}
	}
	private void Disengage()
	{

		if (DEBUG) output.Dump( "====>DisEngage()" );
		int doff = clfile.Int("Doff");
		Line line = clfile.Line( );		
		if ( m_engaged )
		{
			X.Set(49);
			Y.Set(-.001);
			C.Set(400);
			CondOutput(NIBBLE.Cond(0));
			CondOutput(TAP.Cond(0));
			CondOutput(PUNCH.Cond(0));
			CondOutput(BEAD.Cond(0));
			CondOutput(MARK.Cond(0));
			CondOutput(WHEEL.Cond(0));			
			if(doff == 27)
			{			
				CondOutput( MULTISHEAR.Cond(0) );
				m_hits = (line.ArcLen() / Feedrate());
				if(m_hits < 2) m_hits = 24;
				m_time += (m_hits * PUNCH_HIT_TIME);				
//				CondOutput( " TC_SHEET_TECH(\"SHT-1\")" );				
			}
						
			m_engaged = false;
		}


	}


	private boolean IsPunchTool()
	{
		int type = clfile.Int( "Type_ID" );
		return IsPunchTool( type );
	}

	private boolean IsPunchTool( int type )
	{
		int	doff= clfile.Int("Doff");
		if (doff == 88)
		{
			doff = 0;
		}
		return ((type >= Const.ROUND && type <= Const.KEYHOLE) || type == Const.HEXAGON || (type == Const.CUSTOM && ToolType() == 9));
//		return (type == Const.ROUND );
	}
	private boolean IsMarkingTool()
	{
		int type = clfile.Int( "Type_ID" );
		return IsMarkingTool( type );
	}
	private boolean IsMarkingTool( int type )
	{
		int	doff= clfile.Int("Doff");
		return (type == Const.MARKING && doff == 32);
	}

	private boolean IsBendTool()
	{
		int type = clfile.Int( "Type_ID" );
		return IsBendTool( type );
	}
	private boolean IsBendTool( int type )
	{
		int	doff= clfile.Int("Doff");
		return (type == Const.CUSTOM && doff == 28);
	}
	
	private boolean IsWheelTool( int type )
	{
		int	doff= clfile.Int("Doff");
		return (type == Const.MARKING && doff != 32);
	}
	private boolean IsWheelTool()
	{
		int type = clfile.Int( "Type_ID" );
		return IsWheelTool( type );
	}



	private boolean IsTapTool()
	{
		int type = clfile.Int( "Type_ID" );
		return IsTapTool( type );
	}

	private boolean IsTapTool( int type )
	{
		return (type == Const.TAP);
	}

	private boolean IsFormingTool()
	{
		int type = clfile.Int( "Type_ID" );
		return IsFormingTool( type );
	}

	private boolean IsFormingTool( int type )
	{
		int	doff= clfile.Int("Doff");
		return (type == Const.FORMING || (type == Const.CUSTOM && doff > 0));
	}




	private boolean AutoIndex()
	{
		boolean autoIndex = ((clfile.Int( "auto_index" ) == 1) ? true : false);

		if ( autoIndex )
		{
			int type = clfile.Int( "Type_ID" );
			autoIndex = (type != Const.ROUND );
		}

		return autoIndex;
	}

//	private double IndexAngle()
//	{
//		return clfile.Dbl( "orient" );
	private double IndexAngle()
	{
		final double TOL = 1.e-2;
		DbEntity dbEntity;
		DbCurve dbCurve;
		DbTool dbTool;
		boolean autoIndex;
		int type;
		double currAng  = 0.0;
		int spin = Model.IntGet("cg.spin");			

		double nextAng;
		double delta;
		double MynextAng = 0.0;		
		currAng = C.Curr();	// default to something
		nextAng = currAng;

		dbEntity = clfile.Entity();
		dbTool = dbEntity.Tool();
		autoIndex = (dbTool.IntGet("Auto_Index") == 1);
		type = dbTool.IntGet("Type_ID");
		int doff = clfile.Int("Doff");
		double ye = clfile.Ye() * m_cf;	
		int theTool = dbTool.IntGet("NC_Code_Number");	
			
//		Msg.Display("exception end file " + nextAng);		
//		if ( autoIndex )
//		{
				if ( ye < spin)	
				{
					nextAng = dbEntity.DoubleGet("orient");
				}
				else
				{
					nextAng = dbEntity.DoubleGet("orient") - 180;						
				}	
				if ( theTool == 6132 )	
				{
					nextAng = dbEntity.DoubleGet("orient") - 180;
				}			
				
			if (nextAng < -.01)
			{
				nextAng = nextAng + 360;
			}
			if (nextAng > 360.09)
			{
				nextAng = nextAng - 360;// added 9/20/04
			}

			if (nextAng < 360.09 & nextAng > 359.9 )  // ie. less-than Const.UNKNOWN
			{
				nextAng = 0.0;// simply use the orientation attached to the entity.
			}
			if (nextAng < 360 & nextAng >=0 )  // ie. less-than Const.UNKNOWN
			{
				// simply use the orientation attached to the entity.
			}
			else
			{
				// calculate the orientation at the start of the entity
				dbCurve = DbCurve.DbCurve( dbEntity );
				if (dbCurve == null)
				{
					nextAng = 0.0;
				}
				else
				{
					nextAng = dbCurve.StartTan().Radians() * Const.RAD2DEG;
//					output.Dump( "====> Index()" + "****" + nextAng);
				}
			}

//		output.Dump( "====> Index()" + "****" + nextAng);


//		}

		delta = Math.abs( nextAng - currAng );
		if (delta > TOL)
		{
			// Limit head rotations by considering tool symmetry.
			switch (type)
			{
				case Const.RECTANGLE:
					nextAng = nextAng % 180.;
					break;
	//			case Const.TRAPEZOID:
	//				nextAng = nextAng + 180.;
	//				break;
				case Const.ROUND:
					nextAng = 0.0;
					break;
				case Const.OBROUND:
//				case Const.CUSTOM:
//					nextAng = nextAng % 180.;
//					break;				
				case Const.DIAMOND:
				case Const.DOUBLE_D:
				case Const.KEYHOLE:
					nextAng = nextAng % 180.;
					break;

				case Const.SQUARE:
					nextAng = nextAng % 180.;
					break;

				case Const.HEXAGON:
					nextAng = nextAng % 60.;
					break;
//				case Const.FORMING:
//					nextAng = nextAng % 360.;
//					break;
				default:
					break;
//		Msg.Display("exception end file " + nextAng);					
			}
		}

			if(doff == 27)
			{

					dbCurve = DbCurve.DbCurve( dbEntity );
					nextAng = dbCurve.StartTan().Radians() * Const.RAD2DEG;
//					output.Dump( "====> Index()" + "****" + nextAng);

				
				if(nextAng >= 20.0)
				{
					nextAng = nextAng - 20;
				}
				else
				{
					nextAng = nextAng + 340;
				}
				if(nextAng == 340|| nextAng == 70|| nextAng == 160||nextAng == 250)
				{
//					Msg.Display("Can to have tool at this angle:-" + nextAng);					
				}
				else
				{
					output.Dump( "STOP-------------------------" );					
					Msg.Display("Can to have tool at this angle:-" + nextAng);										
				}
			}
		DbTool dbToolA = clfile.Entity().Tool();

		int TrumpfType = dbTool.IntGet("Station_Size");				
			
			
			
			if(TrumpfType == 28)
			{			
					if(dbEntity.DoubleGet("orient") >= 179.0 )
					{
						nextAng = dbEntity.DoubleGet("orient") - 180;
					}
					else
					{
						nextAng = dbEntity.DoubleGet("orient") + 180;
					}							
					
			}
//			if(TrumpfType == 9 || theTool != 8055)
//			{			
//					if(dbEntity.DoubleGet("orient") >= 179.0 )
//					{
//						nextAng = dbEntity.DoubleGet("orient") - 180;
//					}
//					else
//					{
//						nextAng = dbEntity.DoubleGet("orient") + 180;
//					}							
//					
//			}					
			if(doff == 32)
			{
				nextAng = 0.0;
			}
			if(theTool == 9077 )
			{
				nextAng = 0.0;
			}			
										
//		Msg.Display("exception end file " + nextAng);		
/*
% is the modulo operator
eg . 25 % 10 = 5    23 % 3 = 2
*/
		return nextAng;
	}


	private void Stripper()
	{
		if (m_stripper == 0)
			CondOutput( "G177M55(NORMAL STRIPPER HEIGHT)" );
		else if (m_stripper == 1)
			CondOutput( "M56(EXTENDED STRIPPER HEIGHT)" );
		else
			CondOutput( "M56(TOOL CHANGE STRIPPER HEIGHT)" );
	}

	private String CNCFile()
	{
		String CNCFileName = "VIEWER";
		String CNCFile = output.Path();
		if (CNCFile != null)
		{
			int PeriodPos = CNCFile.indexOf('.');
			int SlashPos = CNCFile.lastIndexOf('\\') + 1;
			if (SlashPos >= 0 && PeriodPos > SlashPos)
				CNCFileName = CNCFile.substring(SlashPos,PeriodPos);
		}
		return CNCFileName;
	}

	private String SeqNum()
	{
		String buf = "";

		if ( m_useSeqNum )
		{
			buf = N.Uncond( m_seqNum ) + "";
			m_seqNum += m_seqNumInc;
		}

		return buf;
	}

	private void CondOutput( String block )
	{
		if (block.length() > 0)
			output.Dump( SeqNum() + block );
	}

	private void Hold()
	{
		String pins = clfile.Str( "cg.pins" );
		int typins = ((pins.compareToIgnoreCase("On") == 0) ? 2 : 1);		
		int repo = clfile.Int( "repo" );
		repoLocation = clfile.Xe() - myrepoLocation;
		rpo++;
		if ( Trpo)
		{
			if (rpo == 1)
			{
				output.Dump( "DA,'RPO-" + rpo + "'," + repoLocation + ",0.0,400.10,0," + typins + ",1,1" );
			}
			else if (rpo == 2)
			{
				output.Dump( "DA,'RPO-" + rpo + "'," + repoLocation + ",0.0,400.10,0," + typins + ",1,1" );
			}
			else if (rpo == 3)
			{
				output.Dump( "DA,'RPO-" + rpo + "'," + (repoLocation/2) + ",0.0,400.10,0," + typins + ",1,1" );
			}			
		}
		myrepoLocation  = repoLocation;

	}

	private void Repo()
	{
		// NOTE: In this case, clfile.Xe() is an incremental distance
		// as extracted from the @REPO attribute 'x' parameter.
		int repo = clfile.Int( "repo" );
		rpo++;
		seqtool = 0;		
		myrepoLocation =  clfile.Xe();
		double repoLocation = (clfile.Xe() -reposet1);
		double delta = repoLocation - G53X.Curr();
		double yzone = clfile.Int( "_zone_right" );
			int type = clfile.Int( "Type_ID" );	
		String pins = clfile.Str( "cg.pins" );
		int typins = ((pins.compareToIgnoreCase("On") == 0) ? 1 : 0);
		if(typins == 0)
		{						
			if(type == 7)Msg.Display( " No tap before REPO manual sequence required");		
		}	
			if (type == 25 || type == 7 || type == 29)// FORM TOOLS ADDED TAPS	
			
				{
				CondOutput(	PUNCH.Cond(0));
				CondOutput(	NIBBLE.Cond(0));
				CondOutput( TAP.Cond(0));
//				CondOutput( FORM.Cond(0));					
				clfile.StatePush();

					while (true)
					{
					if ( clfile.AtEnd() )
					break;

					clfile.Read();

						if (clfile.RecType() == Clfile.eToolChangeEnd)
						{
						break;
						}
					}			
					ToolChange();
//					tform = true;			
		
				}
	
				CondOutput(	PUNCH.Cond(0));
				CondOutput(	NIBBLE.Cond(0));						
		
		
		
		
		
		
		if(yzone == 0)
		{
			yzone = 1;
		}


		if (DEBUG) output.Dump( "====>Repo()" + X.Curr() +" " + clfile.Xe());

		CondOutput( PUNCH.Cond(0) );
		CondOutput( " G53" + X.AbsUncond( m_xHold ) + Y.AbsUncond( m_yHold ) ); // #XPOS Y#YPOS
		CondOutput( " TC_SHEET_REPOSIT(\"RPO-" + rpo + "\")" );
		if (rpo == 1 | repo2 == 1)
		{
//				reposet1 = clfile.Xe();
			CondOutput( " TRANS " + X.AbsUncond(repoLocation) + " Y0.0");			
		}
		else
		{
//				reposet1 = clfile.Xe();
			repoLocation = repoLocation + (0 + clrepo);
			CondOutput( " ATRANS " + X.AbsUncond(repoLocation) + " Y0.0");
		}
		CondOutput( " PRESSERFOOT_OFF" );
		CondOutput( PUNCH.Cond(1) );
		clrepo = myrepoLocation * -1; 
		NewAngle = 500;
		NoP = 0;
	m_time += 0.133;	
	}

	private void Drop()
	{
		Box3d box = null;
		Box3d loc = null;
		DbEntity	dbEntity;
		DbFeature  dbFeature;
		DbProfile  dbProfile;
		DbCurve   dbCurve;// = dbEntity.Owner();
		dbEntity = clfile.Entity( );

		double dx,dy,cutmin,cutmax,mxmin,mxmax,mymin,dropctx,dropcty;
		Point pt = null;
		double Tol = .1;
		int indx, indxa;
		int mybogus = 0;
		dbFeature = DbFeature.DbFeature( dbEntity.Owner() );
		DbEntity owner;
		owner = dbEntity.Owner();
		dbEntity = clfile.Entity( );
		DbEntity myowner = dbEntity.Owner();

		boolean drop = (owner.IntGet("DROP") == 1);
		if(drop)
		{
		boolean frop = false;
		int count = dbFeature.Count();

		if (dbFeature != null & myDrop == true)
		{
		    globalCount = dbFeature.IntGet( "my_count" ) + 1;
		    dbFeature.IntSet( "my_count", globalCount );
    		frop = (globalCount == dbFeature.Count( ));

		}

		if (dbFeature != null & datable == true & doDrop == false)
		{
		    globalCount = dbFeature.IntGet( "my_count" ) - 1;
		    dbFeature.IntSet( "my_count", globalCount );
    		frop = (globalCount == 0);

//		output.Dump( "drop**********" + frop + "***********global, "+ globalCount + " ******dbFcount***" + dbFeature.Count()  );

//		    drop = (count == parent.Count( ));
		}

		if (dbFeature != null & doDrop == true)
		{
		    globalCount = dbFeature.IntGet( "my_count" ) + 1;
		    dbFeature.IntSet( "my_count", globalCount );
    		frop = (globalCount == dbFeature.Count( ));
//		output.Dump( "drop**********" + frop + "***********global, "+ globalCount + " ******dbFcount***" + dbFeature.Count()  );

		}


			if (frop)
			{
				DbHole dbHole = null;
				loc = dbFeature.Box();
				dx = loc.Dx();
				dy = loc.Dy();
				mxmin = loc.Xmin();
				mxmax = loc.Xmax();
				mymin = loc.Ymin();
				dropctx = (((mxmax - mxmin) / 2) + mxmin) - clfile.Xe();
				dropcty = clfile.Ye() - (mymin -2.5);

				if (dx < 19.0 && dy < 19.0)// will fit drop table
				{
					if (doDrop)
					{
						if (dropctx - equalx <= Tol & dropcty - equaly <= Tol)
						{
							Disengage();
							equalx = dropctx;
							equaly = dropcty;
							CondOutput(" TC_PART_UNLOAD(\"PAU-" + Nowedrop + "\")");
							CondOutput( "PUNCH_ON");
						}
						else
						{
							Disengage();
							CondOutput(" TC_PART_UNLOAD(\"PAU-" + wedrop + "\")");
							CondOutput( "PUNCH_ON");
							equalx = dropctx;
							Nowedrop = wedrop;
							equaly = dropcty;
							++wedrop ;
						}
//				output.Dump( "The Drop x Current*********, " + clfile.Xe() );
					}
					if (myDrop)
					{
						if (dropctx - equalx <= Tol & dropcty - equaly <= Tol)
						{
							Disengage();
							equalx = dropctx;
							equaly = dropcty;
						}
						else
						{
							Disengage();
							equalx = dropctx;
							Nowedrop = wedrop;
							equaly = dropcty;
							++wedrop ;
						}
					}
					if (datable)
					{
						if (dropctx - equalx <= Tol & dropcty - equaly <= Tol )
						{
							equalx = dropctx;
							equaly = dropcty;
							mydrop = wedrop ;
						}
						else
						{

							dropcty = Model.DoubleGet( "cg.Ydrop" );
							dropctx = Model.DoubleGet( "cg.Xdrop" );
							output.Dump( "DA,'PAU-" + wedrop + "',0.0,0.0,0.0," + CT.Uncond(dropctx) + "," + CT.Uncond(dropcty) + ",5080.000,1,0,0,1,1,1,1,0,1,1,1,1,1,1,2," );
							output.Dump( "*  0.000,0,0.000,0.000,0.000,0,0,0,0,0,0.00,0.00,0.00,0.00,0,0,0,0,0,0,0," );
							output.Dump( "*  0,1,0,0,0.0,0.0,0.000,' ',' ',3,'',0,0,0,0,0,0,0,0,0,0,0,0,0.000,0.000," );
							output.Dump( "*  '',''	" );


//							output.Dump( "DA,'PAU-" + wedrop + "',0.0,0.0,0.0," + CT.Uncond(dropctx) + "," + CT.Uncond(dropcty) + ",500.0,1,1,0,0,1,0,0," );
//							output.Dump( "*  0,0,0,0,1,1" );
							equalx = dropctx;
							equaly = dropcty;
							mybogus = 1;
							++wedrop;
							mydrop = wedrop ;
						}
					}
					if (DEBUG) output.Dump( "====> Drop()" + "****" + me2 + me4);

				}
				else
				{
					if (datable != false  & doDrop != false)
					{
						Disengage();
						CondOutput(" TC_PART_UNLOAD(\"PAU-1\")");
						CondOutput( "PUNCH_ON");
					}
				}

//			globalCount = 0;
			X.Set(0);							;
			Y.Set(0);
		}


//	++globalCount;
//	 output.Dump( "All x dbEntity*********, " + myowner + " ********owner**** " + owner );

}

	}


	private void RPOTable()
	{

		clfile.StatePush();
		while ( !clfile.AtEnd() )
		{
			clfile.Read();
				switch ( clfile.RecType() )
				{
				case Clfile.eRepoCommand:
				Hold();
				}

			myrepoLocation  = 0.0;
		}

		clfile.StatePop();
		output.Dump( "ZA,DA, " + rpo );

		rpo = 0;
		Trpo = true;
		clfile.StatePush();
		while ( !clfile.AtEnd() )
		{
			clfile.Read();
				switch ( clfile.RecType() )
				{
				case Clfile.eRepoCommand:
				Hold();
				}


		}

		clfile.StatePop();
		myrepoLocation  = 0.0;
		rpo = 0;

	}

	private void DATable()
	{

		clfile.StatePush();
		datable = false;
		while ( !clfile.AtEnd() )
		{
			clfile.Read();
				switch ( clfile.RecType() )
				{
				case Clfile.eLine:
				case Clfile.eCwArc:
				case Clfile.eCcwArc:
				case Clfile.eDrillHole:
				case Clfile.eDropCommand:
					Drop();

				}


		}

		clfile.StatePop();
			mydrop = wedrop - 1;
		double dropcty = Model.DoubleGet( "cg.Ydrop" );
		double dropctx = Model.DoubleGet( "cg.Xdrop" );		
		output.Dump( "ZA, DA, " + mydrop );
		output.Dump( "DA,'PAU-1',0.0,0.0,0.0,"+ dropctx +","+ dropcty +",200.000,1,0,0,1,1,0,1,0,0,0,1,1,1,1,2," );
		output.Dump( "*  0.000,0,0.000,0.000,0.000,0,0,0,0,0,0.00,0.00,0.00,0.00,0,0,0,0,0,0,0," );
		output.Dump( "*  0,1,0,0,0.0,0.0,0.000,' ',' ',3,'',0,0,0,0,0,0,0,0,0,0,0,0,0.000,0.000," );
		output.Dump( "*  '',''	" );

										//	200.000,1,0,0,1,1,0,1,1,0,1 was 0
//		output.Dump( "DA,'PAU-1',0.0,0.0,0.0,0.0,20.0,1000.0,0,0,0,0,1,1,1," );//*******Manual unload*******
//		output.Dump( "*  0,0,0,0,1,1" );


	}


	private void PAUTable()
	{

		clfile.StatePush();

		while ( !clfile.AtEnd() )
		{
			clfile.Read();
				switch ( clfile.RecType() )
				{
				case Clfile.eLine:
				case Clfile.eCwArc:
				case Clfile.eCcwArc:
				case Clfile.eDrillHole:
				case Clfile.eDropCommand:
//										output.Dump( "1last, "+equalx );
					Drop();

				}


		}

		clfile.StatePop();
			mydrop = wedrop - 1;
			wedrop = 2;
			doDrop = true;


	}





	private void Stop()
	{
		if (DEBUG) output.Dump( "====> Stop()" );

		CondOutput( M18.Cond() );  //  4/6/01

		if ( clfile.Dbl( "dx" ) > 15.0 && m_slidemovelarge == 1)
		{
			CondOutput("(SLIDE MOVE TO FOLLOW)");
			output.Dump( SeqNum() + G01.Uncond() + X.AbsCond( X.Curr() + 7.00 ) + "F400." );
		}

		CondOutput( "M00" );
	}

	private boolean HaveClamps()
	{
		return (m_clamp[0] != null && m_clamp[1] != null);
	}

	private void ClampsInit()
	{
		m_clamp = new SafeZone[2];
		m_clamp[0] = null;
		m_clamp[1] = null;
	}

	private void ClampInfo()
	{
		int repo = clfile.Int( "repo" );
		if (repo != 1)
			return;

		int indx = clfile.Int( "num" ) - 1;
		if (indx < 0 || indx > 1)
			return;

		if (m_clamp[indx] != null)
			return;

       	double xmin = clfile.Dbl( "xmin" );
		double ymin = clfile.Dbl( "ymin" );
		double xmax = clfile.Dbl( "xmax" );
		double ymax = clfile.Dbl( "ymax" );

		double x = clfile.Xe();
		double y = clfile.Ye();

		if (DEBUG)
		{
			output.Dump( "====> ClampInfo()" );
			output.Dump( "indx:" + indx
						+ " xmin:" + xmin + " ymin:" + ymin
						+ " xmax:" + xmax + " ymax:" + ymax );
		}

		m_clamp[indx] = new SafeZone();

		m_clamp[indx].Set( x, y, xmin, (ymin - ymax), xmax, 0. );
	}

	private boolean ConditionalClampsAvoid( Point ps, Point pe )
	{
		boolean avoided = false;

		if ( !HaveClamps() )
			return avoided;  // early exit (not a nested sheet)

		if ( m_clamp[0].Collision( ps, pe, 0. ) ||
			 m_clamp[1].Collision( ps, pe, 0. ) )
		{
			String comment = " (AVOIDING CLAMP)";

			if (DEBUG) output.Dump( "====> ConditionalClampsAvoid()" );

			if (ps.Y() > m_clamp[0].Ymin())
			{
				CondOutput( G70.Uncond() + Rapid( ps.X(), m_clamp[0].Ymin(), false ) + comment );
				comment = "";
				avoided = true;
			}

			if (pe.Y() > m_clamp[0].Ymin())
			{
				CondOutput( G70.Uncond() + Rapid( pe.X(), m_clamp[0].Ymin(), false ) + comment );
				avoided = true;
			}
		}

		return avoided;
	}

	private void ClampUpdate( SafeZone clamp, double repoAmount )
	{
		double xmin = clamp.Xmin() + repoAmount;
		double ymin = clamp.Ymin();
		double xmax = clamp.Xmax() + repoAmount;
		double ymax = clamp.Ymax();

		// NOTE: SafeZone.m_x & SafeZone.m_y are not really used.
		clamp.Set( 0., 0., xmin, ymin, xmax, ymax );
	}

	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Initialization methods
	//

	private void ClassVarsInit()
	{
		// cg.units|combo|Units|Metric to Inch|Inch to Metric|Metric|Inch


//		die = clfile.Str( "cg.die" );

		// cg.xload|double|Load X|0.0
		// cg.yload|double|Load Y|0.0
		m_xLoad = Model.DoubleGet( "cg.xload" );
		m_yLoad = Model.DoubleGet( "cg.yload" );
		SOME_LIMIT = Model.DoubleGet( "cg.slugs" );		
		String actdie = clfile.Str( "cg.actdie" );
		actdieA = ((actdie.compareToIgnoreCase("On") == 0) ? 1 : 0);
		lowerD =  Model.DoubleGet( "cg.lower" );
// cg.lower|dbl|Active Die Offset|1.0

		m_engaged = false;
	}


	private double Feedrate()
	{
		int type = clfile.Int( "Type_ID" );
		double diameter;
		diameter = clfile.Dbl("Diameter");
		double width;
		width= clfile.Dbl("Width");
		double length;
		length= clfile.Dbl("Length");
		double myFeed = 1;

		if (type == Const.ROUND)			myFeed =  diameter * .1;
		if (type == Const.SQUARE)			myFeed =  width - 1.0;
		if (type == Const.RECTANGLE)		myFeed =  length - 1.0;
		if (type == Const.FORMING)		myFeed =  length - 20.0;		
		if (type == Const.OBROUND)		myFeed =  length - width - 1.0;
		if (type == Const.MARKING)			myFeed =  90.0;		
		return myFeed;

	}
	private void SymbolsInit()
	{
		// For reference:
		//     AddrFmt( addr, nzSign, nzLeadZeros, nzAbscissa, nzDecimal,
		//                nzTrailZeros, nzMantissa, zFormat)

        if (m_metric)
		{
			X = new DimAddr(  " X", 5, 1, 4, 1, 1, 2, "0.0" );
			Y = new DimAddr(  " Y", 5, 1, 4, 1, 1, 2, "0.0" );
			G53X = new DimAddr(  "G53 X", 6, 1, 4, 1, 1, 3, "0" );
			I = new MiscAddr( " I", 5, 1, 4, 1, 0, 3, "0.0" );
			J = new MiscAddr( " J", 5, 1, 4, 1, 0, 3, "0.0" );
 			L = new MiscAddr(  " Y", 6, 1, 4, 1, 1, 3, "0" );
		}
		else
		{
			X = new DimAddr(  " X", 5, 1, 4, 1, 1, 3, "0.0" );
			Y = new DimAddr(  " Y", 5, 1, 4, 1, 1, 3, "0.0" );
			G53X = new DimAddr(  "G53 X", 6, 1, 3, 1, 1, 4, "0" );
			I = new MiscAddr( " I", 5, 1, 2, 1, 0, 3, "0.0" );
			J = new MiscAddr( " J", 5, 1, 2, 1, 0, 3, "0.0" );
			L = new MiscAddr(  " Y", 6, 1, 2, 1, 1, 2, "0" );
		}

		N = new MiscAddr( "N", 0, 0, 4, 0, 0, 0, "0" );
		C = new MiscAddr( "",  0, 0, 3, 1, 0, 2, "0.0" );
		T = new MiscAddr( "T", 0, 0, 3, 0, 0, 0, "0" );
		D = new MiscAddr( "D", 0, 0, 2, 0, 0, 0, "00" );
		F = new MiscAddr( "", 0, 0, 5, 1, 0, 0, "0" );
		F2 = new MiscAddr( "#512=", 0, 0, 5, 1, 0, 0, "0" );
		CT = new MiscAddr( "", 5, 0, 5, 1, 0, 3, "0.0" );
		MY = new MiscAddr(  "", 5, 1, 4, 1, 1, 3, "0.0" );

		UNITS  = new Group( null );
		ABSINC = new Group( null );
		COMP   = new Group( null );

		PRESS  = new Group( null );
		STOP   = new Group( null );
		PUNCH  = new Group( null );
		NIBBLE  = new Group( null );
		MULTISHEAR  = new Group( null );
		LASER  = new Group( null );
		MARK  = new Group( null );
		BEAD  = new Group( null );
		BEND  = new Group( null );		
		WHEEL  = new Group( null );		
		TAP    = new Group( null );
		LOAD   = new Group( null );
		PIERCE = new Group( null );
		MOTION = new Group( null );
		LINEAR = new Group( MOTION );
		ARC    = new Group( MOTION );

		G00 = new Symbol( LINEAR, " G00", Clfile.eRapid );
		G01 = new Symbol( LINEAR, " G01", Clfile.eLine );
		G02 = new Symbol( ARC,    " G02", Clfile.eCwArc );
		G03 = new Symbol( ARC,    " G03", Clfile.eCcwArc );
		GRESET = new Symbol( MOTION, "", -1 );

		G20 = new Symbol( UNITS,  " G20",  0 );	// inch
		G21 = new Symbol( UNITS,  " G21",  1 );	// metric

		G40 = new Symbol( COMP,   " G40",  0 );	// off
		G41 = new Symbol( COMP,   " G41",  1 );	// left
		G42 = new Symbol( COMP,   " G42", -1 );	// right

		G90 = new Symbol( ABSINC, " G90",  0 );	// absolute
		G91 = new Symbol( ABSINC, " G91",  1 );	// incremental

		M00 = new Symbol( STOP,   " M00",  0 );	// hard stop
		M01 = new Symbol( STOP,   " M01",  1 );	// optional stop

		M40 = new Symbol( PRESS,  " M40",  0 );	// marking

		M41 = new Symbol( PRESS,  "M41 (PRESSURE MODE ON)",  1 );	// forming pressure
		M42 = new Symbol( PRESS,  "M42 (PRESSURE MODE OFF)",  2 );	// cancel

		M85 = new Symbol( PRESS,  "M85",  0 );	// disable punching ram (disengage clutch)
		M75 = new Symbol( PRESS,  "M75",  1 );	// enable punching ram
		G70 = new Symbol( PRESS,  "G70",  2 );  // inhibit punch

		M87 = new Symbol( LOAD,   "M87(MANUAL LOAD)", 0 );
		M88 = new Symbol( LOAD,   "M88(AUTO LOAD)",   1 );
		M170 = new Symbol( LOAD,   "M170(AUTO LOAD)",  2 );

		M15 = new Symbol( PIERCE, "M15(PIERCE DELAY OFF)", 0 );
		M65 = new Symbol( PIERCE, "M65(PIERCE DELAY ON)",  1 );

		PUNCH_OFF = new Symbol( PUNCH, " PUNCH_OFF", 0 );
		PUNCH_ON  = new Symbol( PUNCH, " PUNCH_ON",  1 );

		NIBBLE_OFF = new Symbol( NIBBLE, " NIBBLE_OFF", 0 );
		NIBBLE_ON  = new Symbol( NIBBLE, " NIBBLE_ON",  1 );

		TC_MULTISHEAR_OFF = new Symbol( MULTISHEAR, " TC_MULTISHEAR_OFF", 0 );
		TC_MULTISHEAR_ON  = new Symbol( MULTISHEAR, " TC_MULTISHEAR_ON",  1 );

		TC_TAP_OFF = new Symbol( TAP, " TC_TAP_OFF", 0 );
		TC_TAP_ON  = new Symbol( TAP, " TC_TAP_ON",  1 );

		TC_BEAD_OFF = new Symbol( BEAD, " TC_BEAD_OFF", 0 );
		TC_BEAD_ON  = new Symbol( BEAD, " TC_BEAD_ON",  1 );

		TC_BEND_OFF = new Symbol( BEND, " TC_BEND_OFF", 0 );
		TC_BEND_ON  = new Symbol( BEND, " TC_BEND_ON",  1 );

		TC_MARK_OFF = new Symbol( MARK, " TC_MARK_OFF", 0 );
		TC_MARK_ON  = new Symbol( MARK, " TC_MARK_ON",  1 );

		TC_WHEEL_OFF = new Symbol( WHEEL, " TC_WHEEL_OFF", 0 );
		TC_WHEEL_ON  = new Symbol( WHEEL, " TC_WHEEL_ON",  1 );		
	}

	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Declarations
	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=

	Clfile clfile = null;
	OutSys output = null;

	boolean m_metric	= false;
	boolean m_incr		= false;

	int m_currToolNo = 0;
	int m_drillToolNo = 0;

	DbTool m_currTool = null;

	double m_time = 0;
	double l_time = 0;

	private double m_xHold = 0.0;
	private double m_yHold = 0.0;

	String	die				= null;
	String	m_torchCode		= null;
	String	prog		= null;
	double	me3			= 20.0;
	double	me2			= 10.0;
	double	me4			= 30.0;
	double	me5			= 40.0;
	double	me6			= 50.0;
	boolean	ttool		=false;
	boolean	ftool		=false;
	boolean	ptool		=false;
	boolean	ltool		=false;
	boolean	btool		=false;
	boolean	mtool		=false;
	boolean	doDrop		=false;
	boolean	Eqdrop		=false;
	boolean	m_engaged		= false;
	boolean datable 	= false;
	boolean myDrop		= false;
	boolean Trpo		= false;
	boolean set			= true;
	boolean isHole		= false;
	boolean isPressureFoot	= false;
	boolean Rot         = true;	
	boolean	oneRepo		= false;		

	double	m_cf			= 1.0;			// Units conversion factor
	double	m_xLoad			= 0.0;
	double	m_yLoad			= 0.0;
	double	m_Amps			= 0.0;
	double	NewAngle		= 360.0;
	double cutmin			= 0.0;
	double equalx			= 1.0;
	double equaly			= 1.0;
	double	m_volume	    = 0.0;
	double myrepoLocation		= 0.0;
	double reposet1 = 0.0;
	double  SOME_LIMIT = 42000;// think it should be 220000	

	int		m_tableVelocity	= 0;
	int		m_pierce		= 0;
	int		m_slidemovesmall	= 0;
	int		m_slidemovelarge	= 0;
	int		m_stripper		= 0;
	int		m_matl			= 0;
	int		LastTool        = 0;
	int		globalCount		= 1;
	int		wedrop			= 2;
	int 	mydrop			= 0;
	int		Nowedrop		= 0;
	int		clamp1			= 0;
	int		clamp2			= 0;
	int		clamp3			= 0;
	int		clamp4			= 0;
	int		rpo				= 0;
	int		repo2			= 0;	
	int		dropcount		= 0;
	int		actdieA		= 0;
	int		Pfoot		=0;
	int		multiS = 0;
	int		msptt = 0;
	int		sett = 0;
	int		type2 = 0;
	int		type1 = 0;
	int 	NoP = 0;
	int		seqtlno = 0;
	int		seqtool = 0;
	
		
	double lowerD = 1.0;
	double repoLocation     = 0;
	double repoY = 0.0;
	double clrepo = 0.0;
	
	String myblock = "";

	Vector
	Count;

	static int	m_maxHits	= 100;
	double			m_hits		= 1;
	int 		NoTools		= 0;

	DimAddr  X = null;
	DimAddr  Y = null;
	DimAddr  G53X = null;

	MiscAddr I = null;
	MiscAddr J = null;
	MiscAddr C = null;
	MiscAddr N = null;
	MiscAddr T = null;
	MiscAddr D = null;
	MiscAddr F = null;
	MiscAddr F2 = null;
	MiscAddr CT = null;
	MiscAddr L = null;
	MiscAddr MY = null;

	Group UNITS  = null;
	Group TOR  = null;  //   4/6/01
	Group ABSINC = null;
	Group COMP   = null;
	Group PRESS  = null;
	Group OFFSET = null;
	Group STOP   = null;
	Group PUNCH  = null;
	Group NIBBLE  = null;
	Group BEAD  = null;
	Group BEND  = null;	
	Group WHEEL  = null;	
	Group MARK  = null;
	Group MULTISHEAR  = null;	
	Group LASER  = null;
	Group TAP    = null;
	Group LOAD   = null;
	Group PIERCE = null;
	Group MOTION = null;
	Group LINEAR = null;
	Group ARC    = null;

	Symbol G00 = null;
	Symbol G01 = null;
	Symbol G02 = null;
	Symbol G03 = null;
	Symbol GRESET = null;

	Symbol G20 = null;
	Symbol G21 = null;

	Symbol G40 = null;
	Symbol G41 = null;
	Symbol G42 = null;

	Symbol G90 = null;
	Symbol G91 = null;

	Symbol M00 = null;
	Symbol M01 = null;

	Symbol M40 = null;
	Symbol M41 = null;
	Symbol M42 = null;

	Symbol M17 = null;  //  4/6/01
	Symbol M18 = null;  //  4/6/01
	Symbol M19 = null;  //  4/6/01


	Symbol M75 = null;
	Symbol M85 = null;
	Symbol G70 = null;

	Symbol M87 = null;
	Symbol M88 = null;
	Symbol M170 = null;

	Symbol M15 = null;
	Symbol M65 = null;

	Symbol PUNCH_OFF = null;
	Symbol PUNCH_ON  = null;

	Symbol TC_TAP_OFF = null;
	Symbol TC_TAP_ON  = null;

	Symbol NIBBLE_OFF = null;
	Symbol NIBBLE_ON  = null;
	
	Symbol TC_MULTISHEAR_OFF = null;
	Symbol TC_MULTISHEAR_ON  = null;	

	Symbol TC_BEAD_OFF = null;
	Symbol TC_BEAD_ON  = null;

	Symbol TC_BEND_OFF = null;
	Symbol TC_BEND_ON  = null;
	
	Symbol TC_WHEEL_OFF = null;
	Symbol TC_WHEEL_ON  = null;	

	Symbol TC_MARK_OFF = null;
	Symbol TC_MARK_ON  = null;

	Symbol TC_LASER_OFF = null;
	Symbol TC_LASER_ON  = null;

	DbEntity m_entity = null;

	SafeZone [] m_clamp = null;

	ToolData [] m_tool_data = null;
	int m_count = 0;

}

