// cg.matl|dcombo|Material|CRS|ALUM|SST|CRS
// cg.spin|int|Spin Sheet|1650
// cg.tola|int|Laser head Tool|3742
// cg.dd|dcombo|Laser Drop|ON|OFF|ON
// cg.allpierce|dcombo|Laser Pierce|OFF|ON|OFF
// cg.xload|dbl|Load X|0.0
// cg.yload|dbl|Load Y|150.0
// cg.slugs|dbl|Slug Dump Control|122000
// cg.tooltext|str|PTT table|
// cg.tooltextA|str|PTT tableA|
// cg.tooltextB|str|PTT tableB|

import Weng.System.*;
import Weng.Modeler.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.CodeGen.*;
import Weng.Access.*;
import java.io.*;
import java.util.*;

public class Trumpf_600_G implements WengMacro
{
	private final boolean DEBUG = false;
	private final boolean TYPE = false;
	
	private final double RAPID_RATE = 0.001;//.001;		// ipm (previously a constant)
	private final double DROP_DOOR_TIME = 5.0 / 60;
	private final double TOOL_CHANGE_TIME = 10.0 / 60;
	private final double RELOADPART = 60.0 / 60.;		
	private final double PUNCH_HIT_TIME = 0.6 / 60;
	private final double TAP_HIT_TIME = .66;	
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
		public double	pitch;
		public double	Diameter;
		public double	width;
		public double	length;	
		public double	secondarycode;								
		public String	toolDesc;
	}
	
	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Main processing loop.
	//
	// if forming tools need to be special shapes the tool number will
	// need to be added in "PTTReport", "ToolType" and "ToolPlan"
	public void main()
	{
		int fileStatus;

		try
		{
			if (DEBUG) Msg.Display("Initializing");
			if(Model.IntGet("mac.clamp1") > 999999)
			{	
				Model.IntSet("mac.clamp1",Model.IntGet("clamp1") ); ;
				Model.IntSet("mac.clamp2",Model.IntGet("clamp2") ); ;
				Model.IntSet("mac.clamp3",Model.IntGet("clamp3") ); ;			
			}			
			int testclamp = Model.IntGet("mac.clamp1") ;
			if(testclamp > 9999999)		Msg.Display( " You moron the program has no clamps" + testclamp);					
			
			Initialize();
			if (DEBUG) Msg.Display("Finished initializing");
			
//			fileStatus = output.Open();
	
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
//	 Msg.Display("we are here");		
	}

	private void Initialize()
	{
		clfile = new Clfile();
		output = new OutSys();

		ClassVarsInit();
			if (DEBUG) Msg.Display("we are here");		
		SymbolsInit();
		ClampsInit();

		G40.Uncond();

		M41.Uncond();

		PUNCH.Uncond(0);
		LASER.Uncond(0);
	}

	private void Finalize()
	{
		clfile = null;
		output = null;
	}
	

	private void ToolReport()
	{
		int [] toolNums;
		int count, indx;
		int toolNo;
		String tooldesc;
		String tooldesc2;		
		String [] desc;	
					
		toolNums = new int[40];
		desc = new String[20];
			
		count = 0;
		String run = "";
		clfile.StatePush();
		FileWriter	file;
		String filename = "c:\\Program Files (x86)\\WE-CIM\\" + ver + "\\tools.txt";
		try
		{		    
		file = new FileWriter( filename );		
		while ( !clfile.AtEnd() )
		{
			clfile.Read();
				
			
			if (clfile.RecType() == Clfile.eToolChangeEnd)
			{
				
				
			    toolNo = clfile.Int("NC_Code_Number");
			    tooldesc = ToolDesc();
			    
		  		  run = "Tool = " + toolNo + "   :" + clfile.Str( "Description" );
	  		  
//				Msg.Display( "run " + run);	
				file.write( run);
				file.write( "\r\n" );
				
			    for (indx = 0; indx < count; ++ indx)
			    {
					if ( IsLaserTool( ) )
					{
					 	break;	
					}			    	
			    	
			    	if (toolNums[indx] == toolNo)
			    	{
			    		break;								    		
			    	}

			    }
				if ( IsLaserTool( ) != true )
				{  
			   	 desc[indx] = tooldesc;
				}			    
			    if (indx >= count)
			    {
			    	toolNums[count] = toolNo;
			    	++count;
			    }

			    			    
  
			    			    			    			    
			}
	
		}
					file.close();
				//	}
				}					
				catch (Exception e)
				{
					ExceptionPrinter.StackTracePrint( e );
				}
				
				
						
		boolean gotlaser = false;
		boolean gotpunch = true;
		clfile.StatePop();
		int mycount = 1;
		String firstline = "";	
		String firstlineA = "";
		String firstlineB = "";				
		output.Dump( "ZA,DA," + count );
		for (indx = 0; indx < count; ++indx)
		{
			toolNo = toolNums[indx];
			tooldesc = desc[indx];

			
			output.Dump( "DA, '" + toolNo + "'," + mycount );
			if(toolNo == 500)gotlaser = true;
			if(toolNo == Model.IntGet("cg.tola"))gotpunch = false;
	
			if(mycount < 7 )
			{
				Model.StringSet( "cg.tooltext", firstline+ "\r\n" + "Tool:"  + toolNo + "-:-" + tooldesc  );
				firstline =  firstline + "Tool:" + toolNo  + "-:-" + tooldesc + "\n";
//				Msg.Display( "tooldesc2 " + tooldesc2);				
			}
			else if(mycount >6 & mycount <13)
			{
				Model.StringSet( "cg.tooltextA", firstlineA+ "\r\n" + "Tool:" + toolNo + "-:-" + tooldesc  );
				firstlineA =  firstlineA + "Tool:" + toolNo  + "-:-" + tooldesc + "\n";
			}
			else if(mycount >12 & mycount <19)
			{
				Model.StringSet( "cg.tooltextB", firstlineB+ "\r\n" + "Tool:" + toolNo + "-:-" + tooldesc  );
				firstlineB =  firstlineB + "Tool:" + toolNo  + "-:-" + tooldesc + "\n";
			}			
			
			++mycount;			
		}
		if(noLaser == 1)
		{
			if(gotpunch)
			{
				Msg.Display( " Change laer head tool:"  + Model.IntGet("cg.tola") + " Tool is not in program "  );
			}
		}
	}
	
	private void PTTReport()
	{
		int indx;
		int toolNo;
		int type;
		double myfeed = 0;
		
		m_tool_data = new ToolData[40];
		m_count = 0;
		int  muliti= clfile.Int( "Primary_Code" );

		clfile.StatePush();

		while ( !clfile.AtEnd() )
		{
			clfile.Read();

			if (clfile.RecType() == Clfile.eToolChangeEnd)
			{
			    toolNo = clfile.Int("NC_Code_Number");
//			    if(toolNo == 7004)toolNo = 9704;
				int  mymuliti= clfile.Int( "Primary_Code" );
			    for (indx = 0; indx < m_count; ++ indx)
			    {
			    	if (toolNo == 7004 )
			    		break;	
			    	if (toolNo == 9066 )
			    		break;				    					    	
			    	if (toolNo < 9000 )
			    		break;
		    		
			    	if (toolNo > 9999)
			    		break;
//		    	if (toolNo == 9072)
//			    		break;			    					    		
			    	if (m_tool_data[indx].toolNo == toolNo)
			    		break;			    		
			    }
			    
			    if (indx >= m_count)
			    {
			    	m_tool_data[m_count] = new ToolData();
			    	
			    	m_tool_data[m_count].Diameter = clfile.Dbl("Diameter" );
					m_tool_data[m_count].width = clfile.Dbl("Width");
					m_tool_data[m_count].length = clfile.Dbl("Length");					
					m_tool_data[m_count].secondarycode =  clfile.Dbl( "Secondary_Code" );
					m_tool_data[m_count].toolNo = toolNo;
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
//	Msg.Display( " There are " + m_count );		
		if(m_count > 18)
		{
			Msg.Display( " There are " + m_count + " tools in the program" );
		}		
		
		output.Dump( "ZA,DA," + (m_count-1) );
		
		for (indx = 0; indx < m_count; ++indx)
		{
			type = m_tool_data[indx].toolType;
//		output.Dump( "----------DOFF************** " + m_tool_data[indx].doff + "----TYPE-----" +m_tool_data[indx].toolType );	
			
			
			// forming tool
			if (type == 13) 
			{
				type = 13;
				output.Dump( "DA,'PTT-" + (indx+1) + "',0,0,0,5.000," + m_tool_data[indx].secondarycode +  ",0,1,0.00," + type + ",0.00,0,4350,0.000,0,0,0,1,3,");
				output.Dump( "*     '" + m_tool_data[indx].toolNo + "','" + m_tool_data[indx].toolDesc + "',1,0,0,0.000,0.000 ");						
				
			}
			else if (type == 5)
			{
				type = 5;
//	Msg.Display( " There are " + m_tool_data[indx].pitch );															
			 	output.Dump( "DA,'PTT-" + (indx+1) + "',60,1,1,0,0,0,1," + m_tool_data[indx].pitch + "," + type + ",0.00,0,4350,3.000,0,0,0,1,3,");
				output.Dump( "*     '" + m_tool_data[indx].toolNo + "','" + m_tool_data[indx].toolDesc + "',1,0,0,4.000,5.000 ");						
			 	
			}			
			//special shape forming tool
			else if (type == 9 & m_tool_data[indx].toolNo != 8032 & m_tool_data[indx].toolNo != 8025) 
			{
				type = 9;			
				if(m_tool_data[indx].toolNo == 827) type = 13;
				if(m_tool_data[indx].toolNo == 828) type = 13;
				if(m_tool_data[indx].toolNo == 829) type = 13;
				if(m_tool_data[indx].toolNo == 909) type = 13;
				if(m_tool_data[indx].toolNo == 801) type = 13;
				if(m_tool_data[indx].toolNo == 861) type = 13;
				if(m_tool_data[indx].toolNo > 9000) type = 13;
//				if(m_tool_data[indx].toolNo > 9070) type = 13;																
				if(m_tool_data[indx].toolNo == 9066) type = 1;					
//				if(m_tool_data[indx].toolNo == 9072) type = 9;					
//				output.Dump( "DA,'PTT-" + (indx+1) + "',0,0,0,0.000,0.000,0,1,0.000," + type + "," + m_tool_data[indx].stationSize + ",0,4350,0.000,0,0,0,1,3,");				
//				output.Dump( "*     '" + m_tool_data[indx].toolNo + "','" + m_tool_data[indx].toolDesc + "',1,0,0,0.000,0.000 ");						
				
				
				output.Dump( "DA,'PTT-" + (indx+1) + "',0,0,0,0.000," + m_tool_data[indx].stationSize +  ",0,1,0.00," + type + ",0.00,0,4350,0.000,0,0,0,1,3,");				
				output.Dump( "*     '" + m_tool_data[indx].toolNo + "','" + m_tool_data[indx].toolDesc + "',1,0,0,0.000,0.000 ");						
				
			}
			
			//tap
				
// added "1" in front of all types so it will not code out.												
//			else if (type == 15)
//			{
//				type = 5;
//														
//			 	output.Dump( "DA,'PTT-" + (indx+1) + "',0,0,0,0.000,0.000,0,1," + m_tool_data[indx].pitch + ",0,1,0.00," + type + ",0.00,0,4350,0.000,0,0,0,1,3,");
//				output.Dump( "*     '" + m_tool_data[indx].toolNo + "','" + m_tool_data[indx].toolDesc + "',1,0,0,0.000,0.000 ");						
//			 	
//			}
			//marking
//			else if (type == 120)
//			{
//				output.Dump( "DA,'PTT-" + (indx+1) + "',0,0,0,0.000,0.000,0,1,0.000," + type + "," + m_tool_data[indx].stationSize + ",0,4350,0.000,0,0,0,1,3,");				
//				output.Dump( "*     '" + m_tool_data[indx].toolNo + "','" + m_tool_data[indx].toolDesc + "',1,0,0,0.000,0.000 ");									 	
//			}
//			else if (type == 17)
//			{
//				output.Dump( "DA,'PTT-" + (indx+1) + "',0,0,0,0.000,0.000,0,1,0.000," + type + "," + m_tool_data[indx].stationSize + ",0,4350,0.000,0,0,0,1,3,");				
//				output.Dump( "*     '" + m_tool_data[indx].toolNo + "','" + m_tool_data[indx].toolDesc + "',1,0,0,0.000,0.000 ");									 	
//			}						
//			else
//			{
//				output.Dump( "DA,'PTT-" + (indx+1) + "',0,0,0,0.000,0.000,0,1,0.000," + type + "," + m_tool_data[indx].stationSize + ",0,4350,0.000,0,0,0,1,3,");				
//				output.Dump( "*     '" + m_tool_data[indx].toolNo + "','" + m_tool_data[indx].toolDesc + "',1,0,0,0.000,0.000 ");						
//			}
		}
	}
	private void ClampCheck( double xe )
	{
		int myzone = 1;
		double mycl1max = -308 + (clamp1 * 130) + myrepoLocation;
		double mycl1min = -502 + (clamp1 * 130) + myrepoLocation;
		double mycl2max = -308 + (clamp2 * 130) + myrepoLocation;
		double mycl2min = -502 + (clamp2 * 130) + myrepoLocation;
		double mycl3max = -308 + (clamp3 * 130) + myrepoLocation;
		double mycl3min = -502 + (clamp3 * 130) + myrepoLocation;		
		if(myrepoLocation != 0)
		{
			myzone = 2;
		}
		if(xe < mycl1max & xe > mycl1min)		
		{
			Msg.Display( " Punch under clamp - 1 - or impossible move Work Zone:" + xe + " max " + mycl1max + " min " + mycl1min);
		}
		if(xe < mycl2max & xe > mycl2min)		
		{
			Msg.Display( " Punch under clamp - 2 - or impossible move Work Zone:" + myzone);
		}
		if(xe < mycl3max & xe > mycl3min)		
		{
			Msg.Display( " Punch under clamp - 3 - or impossible move Work Zone:" + myzone);
		}
		if(clamp3 == 0)		
		{
			Msg.Display( " No clamp listed for #3:" );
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
		double mycl1max = -289 + (clamp1 * 130) + myrepoLocation;
		double mycl1min = -521 + (clamp1 * 130) + myrepoLocation;
		double mycl2max = -389 + (clamp2 * 130) + myrepoLocation;
		double mycl2min = -521 + (clamp2 * 130) + myrepoLocation;
		double mycl3max = -289 + (clamp3 * 130) + myrepoLocation;
		double mycl3min = -521 + (clamp3 * 130) + myrepoLocation;
//Msg.Display( " RepoLocation "  + myrepoLocation);
		if(myrepoLocation != 0)
		{
			myzone = 2;
		}
		if(xe < mycl1max & xe > mycl1min)
		{
			Msg.Display( " Multi Punch under clamp - 1 - or impossible move X location:" + xe);
		}
		if(xe < mycl2max & xe > mycl2min)
		{
			Msg.Display( " Multi Punch under clamp - 2 - or impossible move X location:" + xe);
		}
		if(xe < mycl3max & xe > mycl3min)
		{
			Msg.Display( " Multi Punch under clamp - 3 - or impossible move X location:" + xe);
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
		String material, filename;
		double dx, dy, dz;
		double density, weight;
		int prognum;
		String mach = Model.StringGet("MachCfg");		
		Calendar calendar = Calendar.getInstance();
		int day = calendar.get(java.util.Calendar.DATE);
		int month = (calendar.get(java.util.Calendar.MONTH)+1);
		int year = calendar.get(java.util.Calendar.YEAR);
		int spin = Model.IntGet("cg.spin");	
		if(spin == 1250)		Msg.Display( "Spin Sheet needs to be 1650.0" );	
		ProgNum.LimitsSet( 1, 9999 );
		prognum = ProgNum.NextGet();

		filename = CNCFile();

		material = Model.StringGet("MatCfg");
		dx = Model.DoubleGet("Length");
		dy = Model.DoubleGet("Width") ;
		dz = Model.DoubleGet("Thickness");
		weight = Model.DoubleGet("Materialweight");
		prog = "RITTAL";
		
		
		String	fname;	
		fname = Model.StringGet("ProjNum");
		int indx = fname.lastIndexOf(".");
		fname = Model.StringGet("ProjNum");
		int supindx = fname.lastIndexOf("\\") + 1;		
		String	myname = fname.substring( supindx, indx );			
		
		String pos = fname.substring(3,6);	
			
		if(pos.equalsIgnoreCase("009") )	
		{
			Msg.Display( " We are coding the program with the wrong code generator " + pos);
		}				
//	Msg.Display( "---name---  " + myname  );				
		
//		density = 0.283 / 2.204622; 4/29/02
//		weight = (dx * dy * dz) * density;


		if (DEBUG) output.Dump( "====>StartProgram()" );

		output.Dump( "BD" );
		output.Dump( "SET_METRIC" );
		output.Dump( "BEGIN_EINRICHTEPLAN_INFO" );
		output.Dump( "ZA,MM,18");
		output.Dump( "MM,AT,1,  10,1,1,,'Maschine'                         ,,'',T" );
		output.Dump( "MM,AT,1,  20,1,1,,'Typ'                              ,,'',Z" );
		output.Dump( "MM,AT,1,  30,1,1,,'Steuerung'                        ,,'',T" );
		output.Dump( "MM,AT,1,  40,1,1,,'Variante'                         ,,'',Z" );
		output.Dump( "MM,AT,1,  50,1,1,,'Firma'                            ,,'',T" );
		output.Dump( "MM,AT,1,  60,1,1,,'Programmnummer (ohne P!)'         ,,'',T" );
		output.Dump( "MM,AT,1,  70,1,1,,'Bearbeiter'                       ,,'',T" );
		output.Dump( "MM,AT,1,  80,1,1,,'Datum'                            ,,'',T" );
		output.Dump( "MM,AT,1,  90,1,1,,'Auftragsname'                     ,,'',T" );
		output.Dump( "MM,AT,1, 100,1,1,,'Anzahl der Programmdurchlaeufe'   ,,'',Z" );
		output.Dump( "MM,AT,1, 110,1,1,,'Tafelname'                        ,,'',T" );
		output.Dump( "MM,AT,1, 120,1,1,,'Speicherbedarf'                   ,,'',Z" );
		output.Dump( "MM,AT,1, 130,1,1,,'Material-ID'                      ,,'',T" );
		output.Dump( "MM,AT,1, 140,1,1,,'Tafelgewicht'                     ,,'lbs',Z" );
		output.Dump( "MM,AT,1, 150,1,1,,'Maschinenzeit'                    ,,'min',Z" );
		output.Dump( "MM,AT,1, 160,1,1,,'Bemerkung'                        ,,'',T" );
		output.Dump( "MM,AT,1, 170,1,1,,'Flag Automatisiert'               ,,'Bool',Z" );
		output.Dump( "MM,AT,1, 180,1,1,,'Flag ToPsxxx-Programm'            ,,'Bool',Z" );
		output.Dump( "ZA,DA,1" );
//		output.Dump( "DA,'TC600L',2,'Sin 840D',1,'Rittal','" + CNCFile() + "','GKK'," );		
		output.Dump( "DA,'TC600L',2,'Sin 840D',1,'Rittal','" + myname + "','GKK'," );
		output.Dump( "*  '" + month + "/" + day + "/" + year + "','',1," );
		output.Dump( "*  ''," + prognum + "," );
		output.Dump( "*  '" + material +" ', " + weight + ",5.55,'',1,1" );//********need time here********
		output.Dump( "ENDE_EINRICHTEPLAN_INFO" );
		output.Dump( "BEGIN_PTT" );
		output.Dump( "ZA,MM,26" );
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
		output.Dump( "C" );			
				
		PTTReport();
		
		output.Dump( "C" );
		output.Dump( "ENDE_PTT" );			
		
		output.Dump( "C" );
		output.Dump( "BEGIN_SHEET_TECH" );
		output.Dump( "C" );
		output.Dump( "ZA,MM,24" );
		output.Dump( "MM,AT,1,  10,1,1,,'Tabellenidentifikator'            ,,'',T" );
		output.Dump( "MM,AT,1,  20,1,1,,'Blechmass X'                      ,,'mm',Z" );
		output.Dump( "MM,AT,1,  30,1,1,,'Blechmass Y'                      ,,'mm',Z" );
		output.Dump( "MM,AT,1,  40,1,1,,'Blechmass Z'                      ,,'mm',Z" );
		output.Dump( "MM,AT,1,  50,1,1,,'Blechtyp'                         ,,'',Z" );
		output.Dump( "MM,AT,1,  60,1,1,,'Blechdickenoffset'                ,,'mm',Z" );
		output.Dump( "MM,AT,1,  70,1,1,,'kratzerarm'                       ,,'Bool',Z" );
		output.Dump( "MM,AT,1,  80,1,1,,'Material-ID'                      ,,'',T" );
		output.Dump( "MM,AT,1,  90,1,1,,'Anzahl Pratzen'                   ,,'',Z" );
		output.Dump( "MM,AT,1, 100,1,1,,'Magazinplatz Pratze 1'            ,,'',Z" );
		output.Dump( "MM,AT,1, 110,1,1,,'Magazinplatz Pratze 2'            ,,'',Z" );
		output.Dump( "MM,AT,1, 120,1,1,,'Magazinplatz Pratze 3'            ,,'',Z" );
		output.Dump( "MM,AT,1, 130,1,1,,'Magazinplatz Pratze 4'            ,,'',Z" );
		output.Dump( "MM,AT,1, 140,1,1,,'Beschleunigung X'                 ,,,Z" );
		output.Dump( "MM,AT,1, 150,1,1,,'Beschleunigung Y'                 ,,,Z" );
		output.Dump( "MM,AT,1, 160,1,1,,'Magazinplatz Pratze 5'            ,,'',Z" );
		output.Dump( "MM,AT,1, 170,1,1,,'Magazinplatz Pratze 6'            ,,'',Z" );
		output.Dump( "MM,AT,1, 180,1,1,,'1.vom Blech ueberd.Steckplatz'    ,,'',Z" );
		output.Dump( "MM,AT,1, 190,1,1,,'letzter ueberdeckt.Steckplatz'    ,,'',Z" );
		output.Dump( "MM,AT,1, 200,1,1,,'TRUMPF-Kennung'                   ,,'',Z" );
		output.Dump( "MM,AT,1, 210,1,1,,'Bearbeitung zwischen Pratzen'     ,,'',Z" );
		output.Dump( "MM,AT,1, 220,1,1,,'Blechmass X real'                 ,,'mm',Z" );
		output.Dump( "MM,AT,1, 230,1,1,,'Blechmass Y real'                 ,,'mm',Z" );
		output.Dump( "MM,AT,1, 240,1,1,,'Materialkennung'                  ,,'',T" );
		output.Dump( "C" );
		output.Dump( "ZA,DA,1" );

		//test for new clamp locations
		int testclamp = Model.IntGet("mac.clamp1") ;
//		output.Dump( "test clamp value************** " + clamp2);
		if(testclamp < 30)		clamp1 = Model.IntGet("mac.clamp1");
		if(testclamp < 30)		clamp2 = Model.IntGet("mac.clamp2");
		if(testclamp < 30)		clamp3 = Model.IntGet("mac.clamp3");
		// remove if not working				
		
		
		output.Dump( "DA,'SHT-1',"
					+ CT.Uncond(dx) + "," + CT.Uncond(dy) + "," + CT.Uncond(dz)
					+ ",1,0.00,0,0,3," + clamp1 + "," + clamp2 + "," + clamp3 + ",0,100,100,0,0,4,21," );
		output.Dump( "*  1,-1,96,48,'ST-12'" );
		output.Dump( "C" );
		output.Dump( "ENDE_SHEET_TECH" );
		output.Dump( "C" );
		output.Dump( "BEGIN_SHEET_LOAD" );
		output.Dump( "C" );
		output.Dump( "ZA,MM,7" );
		output.Dump( "MM,AT,1,  10,1,1,,'Tabellenidentifikator'            ,,'',T" );
		output.Dump( "MM,AT,1,  20,1,1,,'Beladeposition X'                 ,,'mm',Z" );
		output.Dump( "MM,AT,1,  30,1,1,,'Beladeposition Y'                 ,,'mm',Z" );
		output.Dump( "MM,AT,1,  40,1,1,,'Vorschub zur Beladeposition'      ,,'m/min',Z" );
		output.Dump( "MM,AT,1,  50,1,1,,'Verrechnung Multitoolversatz'     ,,'Bool',Z" );
		output.Dump( "MM,AT,1,  60,1,1,,'Trigger Material beladen UB'      ,,'',Z" );
		output.Dump( "MM,AT,1,  70,1,1,,'TRUMPF-Kennung'                   ,,'',Z" );
		output.Dump( "C" );
		if(m_xLoad> 1) Msg.Display( "Load X needs to be 0.0:");		
		// The digit here indicated how many lines follow
		output.Dump( "ZA,DA,1" );
		// Sheet load information.
		output.Dump( "DA,'SHL-1',"
					+ CT.Uncond(m_xLoad) + "," + CT.Uncond(m_yLoad) + ",108000.0,0,0,1" );

		output.Dump( "C" );
		output.Dump( "ENDE_SHEET_LOAD" );
		output.Dump( "C" );
		output.Dump( "BEGIN_SHEET_UNLOAD" );
		output.Dump( "C" );
		output.Dump( "ZA,MM,7" );
		output.Dump( "MM,AT,1,  10,1,1,,'Tabellenidentifikator'            ,,'',T" );
		output.Dump( "MM,AT,1,  20,1,1,,'Entladeposition X'                ,,'mm',Z" );
		output.Dump( "MM,AT,1,  30,1,1,,'Entladeposition Y'                ,,'mm',Z" );
		output.Dump( "MM,AT,1,  40,1,1,,'Vorschub zur Entladeposition'     ,,'m/min',Z" );
		output.Dump( "MM,AT,1,  50,1,1,,'Verrechnung Multitoolversatz'     ,,'Bool',Z" );
		output.Dump( "MM,AT,1,  60,1,1,,'Trigger Material entladen UB'     ,,'',Z" );
		output.Dump( "MM,AT,1,  70,1,1,,'TRUMPF-Kennung'                   ,,'',Z" );
		output.Dump( "C" );

		// The digit here indicated how many lines follow
		output.Dump( "ZA,DA,1" );
		// Sheet unload information.
		output.Dump( "DA,'SHU-1',2500.0,150.0,108000.0,0,0,1" );

		output.Dump( "C" );
		output.Dump( "ENDE_SHEET_UNLOAD" );
		output.Dump( "C" );
		output.Dump( " BEGIN_PART_UNLOAD" );
		output.Dump( "ZA,MM,20" );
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
		output.Dump( "C" );






			myDrop = true;
			DATable();
//			doDrop = false;
	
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
		output.Dump( "BEGIN_SHEET_REPOSIT" );
		output.Dump( "C" );
		output.Dump( "ZA,MM,7" );
		output.Dump( "MM,AT,1,  10,1,1,,'Tabellenidentifikator'            ,,'',T" );
		output.Dump( "MM,AT,1,  20,1,1,,'Nachsetzweg X'                    ,,'mm',Z" );
		output.Dump( "MM,AT,1,  30,1,1,,'Nachsetzweg Y'                    ,,'mm',Z" );
		output.Dump( "MM,AT,1,  40,1,1,,'Nachsetzvorschub'                 ,,'m/min',Z" );
		output.Dump( "MM,AT,1,  50,1,1,,'Verrechnung Multitoolversatz'     ,,'Bool',Z" );
		output.Dump( "MM,AT,1,  60,1,1,,'Nachsetzart'                      ,,'',Z" );
		output.Dump( "MM,AT,1,  70,1,1,,'TRUMPF-Kennung'                   ,,'',Z" );
		output.Dump( "C" );
		
		RPOTable();
		
		output.Dump( "C" );
		output.Dump( "ENDE_SHEET_REPOSIT" );
		
			
		output.Dump( "C" );		
		output.Dump( "BEGIN_WZG_STAMM" );
		output.Dump( "C" );
		output.Dump( "ZA,MM,39" );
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
		output.Dump( "MM,AT,1,       180, 1,1,,'TOOL DIMENSION 1'               ,,,Z" );
		output.Dump( "MM,AT,1,       190, 1,1,,'TOOL DIMENSION 2'               ,,,Z" );
		output.Dump( "MM,AT,1,       200, 1,1,,'TOOL DIMENSION 3'               ,,,Z" );
		output.Dump( "MM,AT,1,       210, 1,1,,'TOOL DIMENSION 4'               ,,,Z" );
		output.Dump( "MM,AT,1,       220, 1,1,,'TOOL DIMENSION 5'               ,,,Z" );
		output.Dump( "MM,AT,1,       230, 1,1,,'TOOL DIMENSION 6'               ,,,Z" );
		output.Dump( "MM,AT,1,       240, 1,1,,'FEED RATE MIN'               ,,'mm/MIN',Z" );
		output.Dump( "MM,AT,1,       250, 1,1,,'FEED RATE MAX'               ,,'mm/MIN',Z" );
		output.Dump( "MM,AT,1,       260, 1,1,,'FEED RATE RES'               ,,'mm/MIN',Z" );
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
		output.Dump( "MM,AT,1,       390, 1,1,,'MT ZERO POINT OFFSET Y'        ,,'mm',Z" );
		output.Dump( "C	" );	
		if(mach.equalsIgnoreCase("Laser-Only"))
		{		
		}
		else
		{
			ToolPlan();
		}
		output.Dump( "C" );					
		output.Dump( "ENDE_WZG_STAMM");
		output.Dump( "C" );		
		
		
		
		
		
		output.Dump( "C" );
		output.Dump( "BEGIN_LTT_CALLS" );
		output.Dump( "C" );
		output.Dump( "ZA,MM,1" );
		output.Dump( "MM,AT,1,   10,1,1,,'Tabellenidentifikator'          ,,,T" );
		output.Dump( "C" );
		output.Dump( "ZA,DA,1" );
		output.Dump( "DA,'" + CodeLaser() + "'" );
		output.Dump( "C" );
		output.Dump( "ENDE_LTT_CALLS" );
		output.Dump( "C" );
		output.Dump( "BEGIN_WZG_CALLS" );
		output.Dump( "C" );
		output.Dump( "ZA,MM,2" );
		output.Dump( "MM,AT,1,  10,1,1,,'Werkzeugidentnummer'              ,,'',T" );
		output.Dump( "MM,AT,1,  20,1,1,,'Werkzeugaufrufnummer'             ,,'',Z" );
		output.Dump( "C" );
		if(mach.equalsIgnoreCase("Laser-Only"))
		{		
		}
		else
		{
			ToolReport();
		}		


		output.Dump( "C" );
		output.Dump( "ENDE_WZG_CALLS" );
		output.Dump( "C" );
		output.Dump( "BEGIN_PROGRAMM" );
		output.Dump( "C" );
		output.Dump( "ZA,MM,4" );
		output.Dump( "MM,AT,1,  10,1,1,,'Programmnummer'                   ,,'',T" );
		output.Dump( "MM,AT,1,  20,1,1,,'Programmtyp'                      ,,'',T" );
		output.Dump( "MM,AT,1,  30,1,1,,'Bemerkung'                        ,,'',T" );
		output.Dump( "MM,AT,1,  40,1,1,,'Bearbeitungszeit'                 ,,'min',Z" );
		output.Dump( "C" );
		output.Dump( "ZA,DA,1" );
//		output.Dump( "DA,'" + filename + "','HP','OTTENWELLER 1188668'," );
		output.Dump( "DA,'" + myname + "','HP','OTTENWELLER 1188668'," );		
		output.Dump( "START_TEXT" );
		
		CondOutput( " MSG( \"MAIN PROGRAMME NUMBER," + myname + "\" )" );
//		CondOutput( " MSG( \"MAIN PROGRAMME NUMBER," + filename + "\" )" );		
		if(noLaser == 1)CondOutput( " MSG( \"We are using the laser in this program\" )" );			
		CondOutput( " MSG( \"DIMENSION OF SHEET: "
					+ CT.Uncond(dz) + " X " + CT.Uncond(dx) + " X " + CT.Uncond(dy)
					+ " MATERIAL ID: -0.0000\" )" );
					
		CondOutput( " TRAILON(C2,C1)" );
		CondOutput( " G71 F108000.0" );
		CondOutput( " G01" );
		CondOutput( " PRESSERFOOT_OFF" );
		CondOutput( " TC_SUCTION_OFF" );
	
		
		if (weight <= 40)							CondOutput(" TC_POS_ACCEL(12.00,6.00)" );	
		else if (weight <= 50 && weight > 40)		CondOutput(" TC_POS_ACCEL(11.63,5.82)" );
		else if (weight <= 60 && weight > 50)		CondOutput(" TC_POS_ACCEL(11.26,5.63)" );
		else if (weight <= 70 && weight > 60)		CondOutput(" TC_POS_ACCEL(10.89,5.45)" );
		else if (weight <= 80 && weight > 70)		CondOutput(" TC_POS_ACCEL(10.52,5.26)" );
		else if (weight <= 90 && weight > 80)		CondOutput(" TC_POS_ACCEL(10.16,5.08)" );
		else if (weight <= 100 && weight > 90)		CondOutput(" TC_POS_ACCEL(9.79,4.90)" );		
		else if (weight <= 110 && weight > 100)		CondOutput(" TC_POS_ACCEL(9.42,4.71)" );
		else if (weight <= 120 && weight > 110)		CondOutput(" TC_POS_ACCEL(9.05,4.53)" );
		else if (weight <= 130 && weight > 120)		CondOutput(" TC_POS_ACCEL(8.68,4.34)" );		
		else if (weight <= 140 && weight > 130)		CondOutput(" TC_POS_ACCEL(8.31,4.16)" );
		else if (weight <= 150 && weight > 140)		CondOutput(" TC_POS_ACCEL(7.94,3.98)" );
		else if (weight <= 160 && weight > 150)		CondOutput(" TC_POS_ACCEL(7.57,3.79)" );
		else if (weight <= 170 && weight > 160)		CondOutput(" TC_POS_ACCEL(7.20,3.61)" );
		else if (weight <= 180 && weight > 170)		CondOutput(" TC_POS_ACCEL(6.83,3.42)" );
		else if (weight <= 190 && weight > 180)		CondOutput(" TC_POS_ACCEL(6.47,3.24)" );												
		if	(weight > 190) 							CondOutput(" TC_POS_ACCEL(6.10,3.06)" );			
		

		CondOutput( " TC_CLAMP_CYC" );
 //		CondOutput( " TC_TECHNO_MODE(1)");
		CondOutput( " MSG( \"ZERO POINT 2.5 0\" )" );
		CondOutput( " MSG( \"LOAD SHEET\" )" );
		CondOutput( " TC_SHEET_TECH(\"SHT-1\")" );
		CondOutput( ";TC_TECHNO_MODE(2)" );
		CondOutput( ";GOTOF ENTRY_LASER" );
		CondOutput( ";TC_TECHNO_MODE(1)" );
		CondOutput( ";GOTOF ENTRY_PUNCH" );
 		CondOutput( " STARTUP:" );
		CondOutput( " TC_SHEET_LOAD(\"SHL-1\")" );
		CondOutput( " TC_TOOL_LUBE_ON(2)");			
	}

	private int ToolType()
	{
		int type = clfile.Int( "Type_ID" );
		int doff = clfile.Int("Doff");
		DbTool dbTool = clfile.Entity().Tool();
		int TNo = dbTool.IntGet("NC_Code_Number");		
//	Msg.Display( "---ERROR---  " + TNo  );			
		if (type == Const.CENTER_PUNCH)			type =  10;
		else if (type == Const.ROUND)			type =  1;
		else if (type == Const.SQUARE)			type =  3;
		else if (type == Const.RECTANGLE)		type =  4;
		else if (type == Const.OBROUND)			type =  8;
		else if (type == Const.DIAMOND)			type =  9;
		else if (type == Const.CORNER_RADIUS)	type =  9;
		else if (type == Const.SINGLE_D)		type =  9;
		else if (type == Const.DOUBLE_D)		type =  7;
		else if (type == Const.TRAPEZOID)		type =  9;
		else if (type == Const.KEYHOLE)			type =  9;
		else if (type == Const.FORMING)			type =  13;
		else if (type == Const.MARKING)			type =  20;
		else if (type == Const.HEXAGON)			type =  9;
		else if (type == Const.CUSTOM)			type =  9;
		else if (type == Const.TAP)				type =  5;			
//		else if (type == 29)			type =  9;		
		else if (TNo == 827)			type =  13;
		else if (TNo == 828)			type =  13;
		else if (TNo == 829)			type =  13;
		else if (TNo == 801)			type =  13;
		else if (TNo == 909)			type =  13;
		else if (TNo == 861)			type =  13;	
		else if (TNo > 9000)			type =  13;												
		else if (TNo == 9066)			type =  1;	

		else type = 0;;
		if( TNo==8025) type = 9;
		return type;
	}

	private void ToolPlan()
	{
		int [] toolNums;
		int count, indx;
		int toolNo;
		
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
					if ( IsLaserTool( ) )
					{
					 break;	
					}			    	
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
		if(count > 18)
		{
			Msg.Display( " There are " + count + " tools in the program" );
		}		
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
					if ( IsLaserTool( ) )
					{
					 break;	
					}			    	
			    	if (toolNums[indx] == toolNo)
			    		break;
			    }
			    
			    if (indx >= count)
			    {
			    	toolNums[count] = toolNo;
			    	++count;
					String toolDesc = clfile.Str( "Description" ).toUpperCase();
					double Dia = clfile.Dbl("Diameter" );
					int type =	ToolType();//clfile.Int( "Type_ID" );				
					int mstation = clfile.Int( "Secondary_Code" );
					int  muliti= clfile.Int( "Primary_Code" );										
					double Wid = clfile.Dbl("Width");
					if(toolNo < 10000)
					{
						muliti = 1;
						mstation = 1;
					}					
//						if(mstation == 0)
//						{
//							mstation = 1;
//						}
						
					if(toolNo == 827) type = 13;
					if(toolNo == 828) type = 13;
					if(toolNo == 829) type = 13;
					if(toolNo == 909) type = 13;
					if(toolNo == 801) type = 13;
					if(toolNo == 861) type = 13;
					if(toolNo > 9000)type =  13;
					if(toolNo == 9704) type = 5;
					if(toolNo == 9705) type = 5;
					if(toolNo > 19000)type = ToolType();
					if(toolNo == 9066)type =  1;						
//					if(toolNo == 9031)type =  13;																				
		
//		Msg.Display( "tool type-------------: " +type  );									
					double Len = clfile.Dbl("Length");
					if(clfile.Int( "Type_ID" )== Const.HEXAGON)	
					{
						Len = Dia;
						Wid = Dia;
					}						
					output.Dump( "DA,\",'" + toolNo + "',0," + mstation + ",1,0,0," + type + ",0," + muliti + ",0,0,'" + toolDesc  + "',0.00,0,0,");			    				    	
					if(type == 1)
					{
						output.Dump( " *  0.0000," + Dia + ",0,0.0000,0.0000,0.0000,0.0000,0.0000,");
						output.Dump( " *  0.0000,0.0000,0.0,0.0,0.0,'rund.wzg',0,0.0000,1,0,0,0,0,0.0,0.0 ");								    				    	
					}
					else if (type == 5)
					{
						output.Dump( " *  0.0000," + Dia + ",0,0.0000,0.0000,0.0000,0.0000,0.0000,");
						output.Dump( " *  0.0000,0.0000,0.0,0.0,0.0,'tap.wzg',0,0.0000,1,0,0,0,0,0.0,0.0 ");
					}
					else if (type == 6)
					{
						output.Dump( " *  0.0000," + Dia + ",0,0.0000,0.0000,0.0000,0.0000,0.0000,");
						output.Dump( " *  0.0000,0.0000,0.0,0.0,0.0,'tap.wzg',0,0.0000,1,0,0,0,0,0.0,0.0 ");
					}										
					else if (type == 3)
					{
						output.Dump( " *  0.0000," + Wid + "," + Wid + ",0.0000,0.0000,0.0000,0.0000,0.0000,");
						output.Dump( " *  0.0000,0.0000,0.0,0.0,0.0,'sqr.wzg',0,0.0000,1,0,0,0,0,0.0,0.0 ");
					}
					else if (type == 7)
					{
						output.Dump( " *  0.0000," + Dia + "," + Wid + ",0.0000,0.0000,0.0000,0.0000,0.0000,");
						output.Dump( " *  0.0000,0.0000,0.0,0.0,0.0,'sqr.wzg',0,0.0000,1,0,0,0,0,0.0,0.0 ");
					}					
					else if (type == 13)
					{
						output.Dump( " *  0.0000," + Wid + ",0,0.0000,0.0000,0.0000,0.0000,0.0000,");
						output.Dump( " *  0.0000,0.0000,0.0,0.0,0.0,'form.wzg',0,0.0000,1,0,0,0,0,0.0,0.0 ");
					}
					else if (type == 9)
					{
						output.Dump( " *  0.0000," + Len  + "," + Wid + ",0.0000,0.0000,0.0000,0.0000,0.0000,");
						output.Dump( " *  0.0000,0.0000,0.0,0.0,0.0,'form.wzg',0,0.0000,1,0,0,0,0,0.0,0.0 ");
					}															
					else
					{	
						output.Dump( " *  0.0000," + Len  + "," + Wid + ",0.0000,0.0000,0.0000,0.0000,0.0000,");
						output.Dump( " *  0.0000,0.0000,0.0,0.0,0.0,'rec.wzg',0,0.0000,1,0,0,0,0,0.0,0.0 ");
					}
			    }
			}
		}

		clfile.StatePop();		
		

	}

	private void EndProgram()
	{
//		Msg.Display( "Cycle time-------------: " +m_time  );	
		String unloadPosition = ((m_metric)
								 ? X.AbsUncond(3048.0) + Y.AbsUncond(-1612.9)
								 : X.AbsUncond(120.0) + Y.AbsUncond(-63.5));
								 
		int type = clfile.Int( "Type_ID" );									 

		int toolType = m_currTool.IntGet("Type_ID");

		if (DEBUG) output.Dump( "====>EndProgram()" );
		CondOutput(NIBBLE.Cond(0));
		CondOutput(TAP.Cond(0));
		CondOutput(PUNCH.Cond(0));
		CondOutput(PUNCH.Cond(0));
//		CondOutput(BEAD.Cond(0));
//		CondOutput(MARK.Cond(0));
		if ( IsLaserTool() )		
			CondOutput( LASER.Uncond(0) + "(2)");
						


		// CondOutput( " TC_TOOL_POSITION(CHANGE)" );
		
//		CondOutput( " TC_PART_UNLOAD(\"PAU-2\")" );
//		CondOutput( " TC_LASER_OFF(2)" );
		CondOutput( " PRESSERFOOT_OFF" );
		CondOutput( " TC_TECHNO_MODE(1)" );
		CondOutput( " TC_SUCTION_OFF" );
		if (rpo > 0)
		{
			CondOutput( " TRANS X0.0 Y0.0");		
		}
		m_time += l_time;		
//		CondOutput( " GOTOB STARTUP" );
		CondOutput( " TC_SHEET_UNLOAD(\"SHU-1\")" );
		CondOutput( " GOTOB STARTUP" );		
		CondOutput( " M30" );
		CondOutput( " MSG(\"CYCLE TIME " + CT.Uncond(m_time) + "\")" );
		output.Dump( "STOP_TEXT" );
		output.Dump( "ENDE_PROGRAMM" );
		output.Dump( "ED" );
//		Msg.Diagnostic( "End Punch: " + m_time );
		if(Model.DoubleGet("Thickness") > 2.5)m_time = m_time + 1.0;
		
		clamp1 = Model.IntGet("mac.clamp1");
		clamp2 = Model.IntGet("mac.clamp2");
		clamp3 = Model.IntGet("mac.clamp3");		
		
		

		m_time = m_time + 0.6;
		Msg.Display( "Cycle time: " + m_time );
		Model.DoubleSet("CycleTime", m_time);
		Model.StringSet("114", Model.StringGet("ncfile"));
		Model.StringSet("Customer", "Clamps:" + clamp1 + ", " + clamp2 + ", " + clamp3 );
		Model.StringSet("Clamp_Locations", "Clamps:" + clamp1 + ", " + clamp2 + ", " + clamp3 );				
	}

	private void ToolChange()
	{
	
		DbTool dbTool;
		int indx;		
		int nextToolType;
		int nextToolNo, toolNo;
		int	doff= clfile.Int("Doff");
		m_engaged = false;//3/31/2008				
		dbTool = clfile.Entity().Tool();		
		nextToolNo = dbTool.IntGet("NC_Code_Number");
		DbEntity dbEntity = clfile.Entity( );
//		if(nextToolNo < 10000);
		if(nextToolNo < 10000)	m_time +=TOOL_CHANGE_TIME;

//		Msg.Display( "Cycle time-------------: " +m_time  );		
//		++TOOL_CHANGE_TIME; 	
//		if(ltool == true)CondOutput( LASER.Uncond(0) + "(1)" );
//		CondOutput( LASER.Uncond(0) + "(1)" );		
		CondOutput(NIBBLE.Cond(0));
		CondOutput(TAP.Cond(0));
		CondOutput(PUNCH.Cond(0));
		LUBE.Cond(0);
//		CondOutput(PUNCH.Cond(0));
//		CondOutput(BEAD.Cond(0));
//		CondOutput(MARK.Cond(0));		

		boolean isPressureFoot = (dbEntity.IntGet("PressureFoot") == 1);
		X.Set(1000);
		Y.Set(0);			
		C.Set(500);
		if(nextToolNo == 9053)
		{
			//CondOutput( " MSG(\"" + nextToolNo + "\")");
			CondOutput( " MSG(\"Verify correct Part Number or Drawing Number is in stamp tool \")");
			CondOutput( " M00");	
		}
		
		if(nextToolNo == 9053)
		{		
			int count;		
			count = Model.EntityCount( Const.PATTERN );		

			if(count >2)Msg.Display(" 10 Station Letter tool used on more than 1 part  " );				
		}		
		
		if (DEBUG) output.Dump( "====>ToolChange()");
		CondOutput( " MSG(\"" + nextToolNo + " " + clfile.Str( "Description" ) + "\")");
		if ( IsLaserTool( ) )
		{
			if(ttool == true)
				 CondOutput(TAP.Cond(0));
			else if(ftool == true)
				 CondOutput(PUNCH.Cond(0));
			else if(ptool == true) 
				CondOutput(PUNCH.Cond(0));											
			CondOutput( ";ENTRY_LASER:" );
	
			
			if ( isPressureFoot == true)
			{
				CondOutput( " PRESSERFOOT_ON" );
			}
			else
			{
				CondOutput( " PRESSERFOOT_OFF" );			
			}
			
	
			isPressureFoot = false;
			
			CondOutput( " TC_SOFTPUNCH_OFF" );
			CondOutput( " TC_SUCTION_OFF" );			
			if (ptool == false)
			{
				CondOutput( "TC_TECHNO_MODE(1)" );	
				CondOutput( " TC_TOOL_POSITION(CHANGE)" );	
//				LastTool = Model.IntGet("cg.tola"); //added 4-12-2010 for laser parts only
				CondOutput( " TC_TOOL_NO (\"" + LastTool + "\")" );
				CondOutput( " TC_TOOL_CHANGE" );
			}
			CondOutput( " TC_TECHNO_MODE(2)" );
			CondOutput( " TC_POS_LEVEL(50.8)" );
			ltool = true;
			ptool = false;
			ttool = false;
			ftool = false;			
		}		
		else if ( IsPunchTool( ))
		{
			if(ltool == true)CondOutput( LASER.Uncond(0) + "(2)" );
			
			CondOutput( " TC_TECHNO_MODE(1)" );			 			 					 		
			CondOutput( ";ENTRY_PUNCH: ;" + nextToolNo + " " + clfile.Str( "Description" ));
			CondOutput( " TC_TOOL_POSITION(CHANGE)" );								
			CondOutput( " TC_TOOL_NO (\"" + nextToolNo + "\")" );
			CondOutput( " TC_TOOL_CHANGE" );

		
			if ( isPressureFoot == true)
			{
				CondOutput( " PRESSERFOOT_ON" );
				CondOutput(LUBE.Cond(1));
			}
			else
			{
				CondOutput( " PRESSERFOOT_OFF" );
				CondOutput(LUBE.Cond(0));			
			}
			isPressureFoot = false;	

			CondOutput( " TC_SUCTION_ON" );
			for (indx = 0; indx < m_count; ++indx)
			{
				if (nextToolNo == m_tool_data[indx].toolNo)
				{
				//	CondOutput( " TC_TOOL_TECH(\"PTT-" + (indx+1) + "\")" );
				//	break;
				}
			}
			ltool = false;
			LastTool = nextToolNo;
//	Msg.Display("we are here");				
		}
		else if ( IsFormingTool( ) )
		{
			if(ltool == true)CondOutput( LASER.Uncond(0) + "(2)" );							
			CondOutput( " TC_TECHNO_MODE(1)" );												
			CondOutput( ";ENTRY_PUNCH: ;" + nextToolNo + " " + clfile.Str( "Description" ) );
			CondOutput( " TC_TOOL_NO (\"" + nextToolNo + "\")" );
			CondOutput( " TC_TOOL_CHANGE" );
//			CondOutput( " TC_TANGTOOL_OFF" );			
			CondOutput( " PRESSERFOOT_OFF" );
			if(nextToolNo == 9007)
			{
				CondOutput( " TC_SUCTION_ON" );				
			}
			else
			{
				CondOutput( " TC_SUCTION_OFF" );				
			}				
			
			for (indx = 0; indx < m_count; ++indx)
			{
				if (nextToolNo == m_tool_data[indx].toolNo)
				{
					CondOutput( " TC_TOOL_TECH(\"PTT-" + (indx+1) + "\")" );
					break;
				}
			}			
	
			if(doff == 19)
			{				
//				CondOutput( BEAD.Cond(1) );												
			}
			else
			{
				CondOutput( PUNCH.Cond(1) );
			}
			ltool = false;	
//				Msg.Display("we are here");							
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
					CondOutput( " TC_TOOL_TECH(\"PTT-" + (indx+1) + "\")" );
					break;
				}
			}			
			ltool = false;										
						
		}		
		
		else if ( IsTapTool( ) )
		{
			CondOutput( " TC_TECHNO_MODE(1)" );											
			CondOutput( ";ENTRY_PUNCH: ;" + nextToolNo );
			CondOutput( " TC_TANGTOOL_OFF" );
			CondOutput( " TC_TOOL_NO (\"" + nextToolNo + "\")" );
			CondOutput( " TC_TOOL_CHANGE" );
//			CondOutput( " TC_SOFTPUNCH_OFF" );
			CondOutput( " PRESSERFOOT_OFF" );
			CondOutput( " TC_SUCTION_OFF" );
			for (indx = 0; indx < m_count; ++indx)
			{
				if (nextToolNo == m_tool_data[indx].toolNo)
				{
					CondOutput( " TC_TOOL_TECH(\"PTT-" + (indx+1) + "\")" );
					break;
				}
			}
			 CondOutput(TAP.Cond(1));			
			ltool = false;		
		}				
		CondOutput( " F108000.0" );
		m_currTool = dbTool;
		NewAngle = 360.0;	// cause "C1=DC()" to output when needed	

		GRESET.Uncond();			// cause the next G-code to output when needed
//		Msg.Display( "Tool change Punch: " + m_time );

	}

	private String Rapid( double xe, double ye, boolean force )
	{
		String block = "";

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
				block = G00.Uncond() + X.IncrUncond( xe ) + Y.IncrUncond( ye );
			else
				block = G00.Uncond() + X.AbsUncond( xe ) + Y.AbsUncond( ye );

//			Msg.Diagnostic( "Current time: " + m_time );

//			m_time += (Math.sqrt( dx*dx + dy*dy ) / RAPID_RATE);			
		}
		
// 	CondOutput( " Rapid-------------------------------:" );
		return block;
	}

	private void Line()
	{
		double xe = clfile.Xe() * m_cf;
		double ye = clfile.Ye() * m_cf;
		int spin = Model.IntGet("cg.spin");
		Line line = clfile.Line( ); 
		
		if ( IsLaserTool( ) )
		{		
			l_time += (line.ArcLen( ) / 5800);//was2000 
//			Msg.Diagnostic( "Line Punch: " + l_time );				
		}

		if ( !m_engaged )
		Engage();

		if ( X.Delta( xe ) || Y.Delta( ye ) )
		{
			String block;
				if ( ye > spin)	
				{			

					if (DEBUG) output.Dump( "====>Line()" );
		
					if ( m_incr )
						block = G01.Cond() + X.IncrCond(Model.DoubleGet("Length") - xe ) + Y.IncrCond(Model.DoubleGet("Width") - ye );
					else
						block = G01.Cond() + X.AbsCond( Model.DoubleGet("Length") - xe ) + Y.AbsCond(Model.DoubleGet("Width") - ye );
		
					if (COMP.Symbol() != G40 && clfile.Entity().IsLeadOut())
						block += (G40.Uncond() + D.Uncond(0));
						
				}
				else
				{
					if (DEBUG) output.Dump( "====>Line()" );
		
					if ( m_incr )
						block = G01.Cond() + X.IncrCond( xe ) + Y.IncrCond( ye );
					else
						block = G01.Cond() + X.AbsCond( xe ) + Y.AbsCond( ye );
		
					if (COMP.Symbol() != G40 && clfile.Entity().IsLeadOut())
						block += (G40.Uncond() + D.Uncond(0));
									
							
				}			

			CondOutput( block );
		}
		String mydd = Model.StringGet("cg.dd");
		if ( mydd.equalsIgnoreCase("ON"))	
		{
				Drop();	
		}	
		
		if ( IsPunchTool( ) )
		{
			m_hits = (line.ArcLen() / Feedrate());
			if(m_hits < 2) m_hits = 2;
			m_time += (m_hits * PUNCH_HIT_TIME);
//			Msg.Diagnostic( "Current time Punch: " + m_time );					
		}
		
			
	}

	private void Arc()
	{
		double xs = clfile.Xs() * m_cf;
		double ys = clfile.Ys() * m_cf;
		double xe = clfile.Xe() * m_cf;
		double ye = clfile.Ye() * m_cf;
		double xc = clfile.Xc() * m_cf;
		double yc = clfile.Yc() * m_cf;
		int spin = Model.IntGet("cg.spin");	
		isHole = false;	
		Arc arc = clfile.Arc();


		if ( !m_engaged )
			Engage();

		if (DEBUG) output.Dump( "====>Arc()" );

		if ( ye > spin )
		{
			CondOutput( ARC.Cond( clfile.RecType() ) +
						X.IncrUncond( Model.DoubleGet("Length") - xe ) + Y.IncrUncond(Model.DoubleGet("Width") - ye ) +
						I.Uncond((Model.DoubleGet("Length") - xc) - (Model.DoubleGet("Length") - xs) ) + J.Uncond( (Model.DoubleGet("Width") - yc) - (Model.DoubleGet("Width") -ys) ) );
		}
		else
		{
			CondOutput( ARC.Cond( clfile.RecType() ) +
						X.AbsUncond( xe ) + Y.AbsUncond(ye ) +
						I.Uncond( xc - xs ) + J.Uncond( yc - ys ) );
		}
		String mydd = Model.StringGet("cg.dd");
		if ( mydd.equalsIgnoreCase("ON"))	
		{
				Drop();	
		}
		
		if ( IsPunchTool( ) )
		{
	
			m_hits = (arc.ArcLen() / Feedrate());
			m_time += (m_hits * PUNCH_HIT_TIME);
			Msg.Diagnostic( "Current time Punch: " + m_time );						
		}
		if ( IsLaserTool( ) )
		{		
			l_time += (arc.ArcLen( ) / 1500); 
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
		DbEntity dbEntity;
		DbFeature owner;
		double xe = clfile.Xe() * m_cf;
		double ye = clfile.Ye() * m_cf;
		int toolNo = clfile.Int("NC_Code_Number");		
		int spin = Model.IntGet("cg.spin");	
			
		dbEntity = clfile.Entity();	
		owner = DbFeature.DbFeature( dbEntity.Owner() );
		double myxe = xe;		
		if(isHole != true)
		{
			m_engaged = false;
		}
		if(ye < 72.00)
		{
			ClampCheck(xe);
		}
		if(ye < 98.00 & toolNo > 9999)
		{
			ClampCheckMu(xe);
		}		
		 if(ye > spin)
		 {
		 	 myxe = Model.DoubleGet("Length") - xe; 
		 	 if(ye > (Model.DoubleGet("Width") - 72))
		 	 {
//		 	 	CondOutput( "====>Hole()" + owner);
		 	 	 String myowner = owner.Name();
		 	  	 ClampCheck(myxe);
		 	  	 if(myowner.equalsIgnoreCase("_repo_zone_1"))
		 	  	 {
		 	  	 	Msg.Display( " Punch out of reach need to spin:" );
		 	  	 }
		 	 }

		 }
// added 8-1-2013		 
		if(myxe > 2500 & myRepo == 0)
		{
			Msg.Display( " Program needs a Reposition move: " + xe  );				
			myRepo = 1;				
		}
		if(myxe < myrepoLocation & myRepo == 1)
		{
			Msg.Display( " Can not reach after Reposition move: " + xe  );
			myRepo = 1;				
		}		 
// added 8-1-2013		 				
		isHole = true;	
//		if ( !m_engaged )
//			m_engaged = false;/// changed 3/28/2008	
		Engage();	
		if ( X.Delta( xe ) || Y.Delta( ye ) )
		{
			String block;
			String ToolRot;
			int type = clfile.Int( "Type_ID" );
			double myangle = 0;
					
			if(IndexAngle() == NewAngle || type == 7)
			{
				ToolRot ="";	
			}
			else
			{	
//			    int toolNo = clfile.Int("NC_Code_Number");			
		
				ToolRot = " C1=DC(" + CT.Uncond(IndexAngle()) + ")";
				NewAngle = IndexAngle();
			}
			
//			CondOutput( "====>Hole()" + NewAngle + " tool " + IndexAngle() );
			
			Point ps = new Point( X.Curr(), Y.Curr(), 0. );
			Point pe = new Point( xe, ye, 0. );

			if (DEBUG) output.Dump( "====>Hole()" );

			double degrees = clfile.Dbl("orient");
//			CondOutput( "====>Hole()" + rpo + " spin " + spin);			
			
			if (rpo >0)
			{			
			block = ( G01.Cond()
						+ X.AbsCond( clfile.Xe() - repoLocation )
						+ Y.AbsCond( clfile.Ye() + repoY )
						+ ToolRot);							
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
/// this was used to move the tool without a punch hit			
			if(toolNo == 9074000)
			{
				CondOutput(PUNCH.Cond(0));				
				if(degrees ==0.0)
				{
					block = ( G01.Cond()
							+ X.AbsCond( clfile.Xe() )
							+ Y.AbsCond( clfile.Ye() + 100.0)
							+ ToolRot);	
									
				}
				if(degrees == 90.0)
				{
					block = ( G01.Cond()
							+ X.AbsCond( clfile.Xe() + 100.0 )
							+ Y.AbsCond( clfile.Ye() )
							+ ToolRot);		
				}
				CondOutput( block );				
				CondOutput(PUNCH.Cond(1));										
				
			}	
//					CondOutput(PUNCH.Cond(0));							
				

		}
		
		double dx = xe - X.Curr();
		double dy = ye - Y.Curr();
		Drop();		
		ConditionalSlugsDump();	
	 if(ye < spin)
	 {
//			m_time += (Math.sqrt( dx*dx + dy*dy ) / RAPID_RATE);
	}
//		m_time += (( dx*dx + dy*dy ) / RAPID_RATE);						
		
		m_time += PUNCH_HIT_TIME;	

//		Msg.Display( "Cycle time: " + m_time );					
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
			radius = (0.5 * dbTool.DoubleGet("Diameter")) * Const.PI;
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
			radius = dbTool.DoubleGet("Length") * dbTool.DoubleGet("Width");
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
//		double  SOME_LIMIT = 90000;// think it should be 220000
					
		area = EffectiveArea();  // or perhaps EffectiveArea()
//		area =  Const.PI * radius;
		volume = (area * Model.DoubleGet("Thickness")) * m_hits;

		m_volume = m_volume + volume;	
		
		if (m_volume > SOME_LIMIT)
		{
//			CondOutput(	PUNCH.Cond(0));
//			CondOutput(	NIBBLE.Cond(0));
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
						
		DbEntity dbEntity = clfile.Entity();		
		DbEntity owner;
		DbTool dbTool;
		owner = dbEntity.Owner();
		int spin = Model.IntGet("cg.spin");	
		String mach = Model.StringGet("MachCfg");
		
		int nextToolNo, toolNo;				
		dbTool = clfile.Entity().Tool();		
		nextToolNo = dbTool.IntGet("NC_Code_Number");		
		int type = clfile.Int( "Type_ID" );			
		
		
		
						
					
		if ( !m_engaged )		
		{
			int normal;	
			int pierce;					
//			if(line != null)
//output.Dump( "====>owner(********" + dbEntity.Type() + "type   " + type);
			if (dbEntity.Type() != 5 )			
			{
				pierce = 5;
				normal = 0;								
			}
			else
			{
				pierce = 1;
				normal = 10;								
			}
		String seton = dbEntity.StringGet("Pierce");			
			if (seton != null )						
			{
				pierce = 1;
				normal = 10;								
			}
		String mylp = Model.StringGet("cg.allpierce");
			if ( mylp.equalsIgnoreCase("ON"))						
			{
				pierce = 1;
				normal = 10;								
			}			
		int doff = clfile.Int("Doff");			
		int LaserCode = CodeLaser();			
//		Drop();	
		if ( IsLaserTool( ) )
		{					

			double xel = clfile.Xs() * m_cf;
			double yel = clfile.Ys() * m_cf;		
				if ( yel > spin)	
				{
					yel = yel - Model.DoubleGet("Width");	
					xel = xel - Model.DoubleGet("Length");									
				}	
			clfile.StatePush();
			clfile.Rewind();
		
			while ( !clfile.AtEnd() )
			{
				clfile.Read();
					
				
				if (clfile.RecType() == Clfile.eDrillHole)
				{
					
	
					if ( type == Const.ROUND)
					{
						double	tol = 2;
						double xeh = clfile.Xe() * m_cf;
						double yeh = clfile.Ye() * m_cf;
	//						if (DEBUG) output.Dump( "====>hole(*************)" + xeh + yeh + xel + yel);
							if (Math.abs( xeh - xel ) <= tol && Math.abs( yeh - yel) <= tol)			
							{
							if (DEBUG) output.Dump( "====>hole(*************)" + xeh + yeh);	
//							pierce = 5;
//							normal = 0;
							}
					}
				}
				
	
			}
	
			clfile.StatePop();
																							
			
		}	
			String block;
	
			double xs = clfile.Xs() * m_cf;
			double ys = clfile.Ys() * m_cf;
	
			Point ps = new Point( X.Curr(), Y.Curr(), 0. );
			Point pe = new Point( xs, ys, 0. );
	
			boolean avoided = ConditionalClampsAvoid( ps, pe );

			if (DEBUG) output.Dump( "====>Engage()" );
	
			if ( IsMarkingTool() )		
			{
				block = Rapid( xs, ys, true );
				block += "C1=DC(" + C.Cond(IndexAngle()) + ")";					
				CondOutput( block );					
				CondOutput( MARK.Cond(1) );						

			}	
			else if ( IsPunchTool() )		
			{
				block = Rapid( xs, ys, true );
//				if(ys < 100)
//				{
//					CondOutput( "G01 X"  + xs + "Y100.00" );					
//				}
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
	
//				output.Dump( "====>hole(*************)");
			}
			

			else if ( IsLaserTool( ) )
			{
				double xe = clfile.Xe() * m_cf;
				double ye = clfile.Ye() * m_cf;	

				CondOutput( ";ENTRY_LASER:" );
				CondOutput( Rapid( xs, ys, false ) );

	
				// Assume some type of burner.
				int cutside = clfile.Int( "cutside" );
				if ( mach.equalsIgnoreCase("Laser-Only"))
				{
					if(nextToolNo == 101) nextToolNo = 100;
					if(nextToolNo == 500 || nextToolNo == 600 )
					{	
						pierce = 5;
						normal = 0;
						CondOutput( LASER.Uncond(1) + "(" + pierce + ",\"" + LaserCode + "\"," + normal + "," + nextToolNo + ")" );
					}
					else
					{
							CondOutput( LASER.Uncond(1) + "(" + pierce + ",\"" + LaserCode + "\"," + normal + "," + nextToolNo + ")" );
					}
				}
				else
				{
					if(nextToolNo == 500)
					{
						CondOutput( LASER.Uncond(1) + "(" + pierce + ",\"" + LaserCode + "\"," + normal + ",100)" );
					}
					if(nextToolNo == 501)
					{
						CondOutput( LASER.Uncond(1) + "(0,\"" + LaserCode + "\",0,500)" );
					}					
				}
//2/4/03		}		CondOutput( G01.Cond() + X.AbsUncond( xe ) + Y.AbsUncond( ye ) );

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
				output.Dump( "====>hole(*************)");																										
			}			
	
			m_engaged = true;
		}
	}
	
	private void Disengage()
	{
		if ( m_engaged )
		{
			
			double ye = clfile.Ye() * m_cf;	
			int spin = Model.IntGet("cg.spin");	
			if(ye > spin) ye = Model.DoubleGet("Width") - ye;		
			CondOutput(NIBBLE.Cond(0));
			CondOutput(TAP.Cond(0));
			CondOutput(PUNCH.Cond(0));
	//		CondOutput(PUNCH.Cond(0));
	//		CondOutput(BEAD.Cond(0));
	//		CondOutput(MARK.Cond(0));			
			if (LASER.Value() == 1)
			{
				if (DEBUG) output.Dump( "====>Disengage()" );
			
				CondOutput( LASER.Uncond(0) + "(1)" );
				if(ye < 120)		CondOutput( " G01 Y120.0" );
				GRESET.Uncond();	// cause the next G-code to output when needed
			}
			X.Set(49);
			Y.Set(-.001);			
			C.Set(400);				
			m_engaged = false;
		}


	} 

	private boolean IsLaserTool()
	{
		int type = clfile.Int( "Type_ID" );
		return IsLaserTool( type );		
	}
		
	private boolean IsLaserTool( int type )
	{
		return (type == Const.LASER);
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
		if (doff == 56)
		{
			doff = 0;
		}
		if (doff == 57)
		{
			doff = 0;
		}
		if (doff == 37)
		{
			doff = 0;
		}
		if (doff == 22)
		{
			doff = 0;
		}
		if (doff == 92)
		{
			doff = 0;
		}
		if (doff == 136)
		{
			doff = 0;
		}
		if (doff == 150)
		{
			doff = 0;
		}		
		if (doff == 60)
		{
			doff = 0;
		}
		if (doff == 511)
		{
			doff = 0;
		}
//		if (doff == 2)
//		{
//			doff = 0;
//		}
		if (doff == 1000000)
		{
			doff = 0;
		}		
//		output.Dump( "====>Disengage()" + doff );																						
		return ((type >= Const.ROUND && type <= Const.KEYHOLE) || type == Const.HEXAGON || (type == Const.CUSTOM && doff == 0)|| (type == Const.CUSTOM && doff == 2 ));		
//		return (type == Const.ROUND );
	}
	private boolean IsMarkingTool()
	{
		int type = clfile.Int( "Type_ID" );
		return IsMarkingTool( type );
	}
	
	private boolean IsMarkingTool( int type )
	{
		return (type == Const.MARKING);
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
		DbTool dbTool = clfile.Entity().Tool();
		int TNo = dbTool.IntGet("NC_Code_Number");			
			if(TNo == 8025)
			{
				doff = 0;
			}			
		if(doff == 126)
		{
			Msg.Display( "---ERROR--- Change Cluster RTT Tool: " + doff  );	
		}	
		return (type == Const.FORMING || (type == Const.CUSTOM && doff > 0));
//		return (type == Const.FORMING);		
	}	
	
		

	
	
	private boolean AutoIndex()
	{
		boolean autoIndex = ((clfile.Int( "auto_index" ) == 1) ? true : false);

		if ( autoIndex )
		{
			int type = clfile.Int( "Type_ID" );
			autoIndex = (type != Const.ROUND);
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
		
		double nextAng ;
		double delta;

		currAng = C.Curr();	// default to something
		nextAng = currAng;
		int spin = Model.IntGet("cg.spin");		
		dbEntity = clfile.Entity();
		dbTool = dbEntity.Tool();
		autoIndex = (dbTool.IntGet("Auto_Index") == 1);
		double ye = clfile.Ye() * m_cf;			
		type = dbTool.IntGet("Type_ID");
		int theTool = dbTool.IntGet("NC_Code_Number");	
		nextAng = dbEntity.DoubleGet("orient");			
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
//				case Const.SINGLE_D:
//					nextAng = nextAng %90.;
//					break;			
				case Const.ROUND:
					nextAng = 0.0;
					break;						
				case Const.OBROUND:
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
					
				default:
					break;
			}
		}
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
				int gofigure = PeriodPos - SlashPos;
				if(gofigure >= 9)
				{
						Msg.Display( " File name too long:" + gofigure );
					
				}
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
		int repo = clfile.Int( "repo" );
		double repoLocation = (clfile.Xe() - reposet1) * -1;		
//		double repoLocation = clfile.Xe();		
		rpo++;

//		output.Dump( "Find-" + find);
		if ( Trpo)
		{
			if (rpo == 1)
			{
				reposet1 = clfile.Xe();				
				output.Dump( "DA,'RPO-" + rpo + "'," + repoLocation + ",1.0,10.000,0,1,1" );				
			}
			else
			{
				reposet2 = clfile.Xe();
				output.Dump( "DA,'RPO-" + rpo + "'," + repoLocation + ",0.0,10.000,0,1,1" );			
			}
		}
	}

	private void Repo()
	{
		// NOTE: In this case, clfile.Xe() is an incremental distance
		// as extracted from the @REPO attribute 'x' parameter.
		myRepo = 1;		
		int repo = clfile.Int( "repo" );
		rpo++;
		myrepoLocation =  clfile.Xe();
		double repoLocation = (clfile.Xe() -reposet1) * -1;
		double delta = repoLocation - G53X.Curr();
		
		int type = clfile.Int( "Type_ID" );			
		if (type == 25 || type == 7 || type == 29)// FORM TOOLS ADDED TAPS
		{
			Msg.Display( " Needs to sequence because of forming tool" );			
		}
		
		if (DEBUG) output.Dump( "====>Repo()" + X.Curr() +" " + clfile.Xe());
		
		CondOutput( PUNCH.Cond(0) );
		CondOutput( " G53" + X.AbsUncond( m_xHold ) + Y.AbsUncond( m_yHold ) ); // #XPOS Y#YPOS
		CondOutput( " TC_SHEET_REPOSIT(\"RPO-" + rpo + "\")" );		
		if (rpo == 1)
		{
				reposet1 = clfile.Xe();	
			CondOutput( " TRANS X" + (clfile.Xe())* -1 + " Y1.0");		
		}
		else
		{
				reposet1 = clfile.Xe();	
			CondOutput( " ATRANS X" + repoLocation + " Y0.0");		
		}			
		CondOutput( " PRESSERFOOT_OFF" );
		CondOutput( PUNCH.Cond(1) );

		NewAngle = 500;

	}
	
	private void Drop()
	{
		Box3d box = null;
		Box3d loc = null;		
		DbEntity	dbEntity;		
		DbProfile  dbProfile;
		DbCurve   dbCurve;// = dbEntity.Owner();
		dbEntity = clfile.Entity( );
		double dx,dy,cutmin,cutmax,mxmin,mxmax,mymin,dropctx,dropcty;	
		Point pt = null;
		double Tol = .1;
		boolean NoDrop = false;

//		dbCurve = DbCurve.DbCurve( dbProfile.Count() );			
		int indx ;
		int mybogus = 0;	
//		dbProfile = DbProfile.DbProfile( dbEntity );
		dbProfile = DbProfile.DbProfile( dbEntity.Owner() );
		NoDrop = (dbEntity.IntGet("NoDrop") == 1);
//		if(NoDrop == true) break;
			DbEntity owner;
			owner = dbEntity.Owner();
			
				if (owner.Type() == Const.PROFILE)
				{
					boolean bogus = dbProfile.IsClosed();
//						output.Dump( "1***********closed, "+ bogus );					

												
						int bogus2 = dbProfile.Count();
						int count = bogus2;
						for (indx = 0; indx < count; ++indx)										
						if (globalCount == bogus2)// end of profile
						{
							loc = dbProfile.Box();	
							dx = loc.Dx();
							dy = loc.Dy();
							mxmin = loc.Xmin();
							mxmax = loc.Xmax();
							mymin = loc.Ymin();	

							dbCurve = DbCurve.DbCurve( dbProfile.Get(indx) );
														
							pt = dbCurve.StartPt();	
							double ptX = pt.X();
							double ptY = pt.Y();
							dropctx = (((mxmax - mxmin) / 2) + mxmin) - ptX;
																																		
							dropcty = ptY - (mymin - 10);
					if (bogus != true)// is closed
					{
//						output.Dump( "1***********closed, "+ dx + "dy " +dy );
						if(dx > 300 && dy > 300)
						{												
							dx = 1000;
							dy = 1000;
						}
//						output.Dump( "1***********closed, "+ bogus );							
					}							
							
							if (dx < 500 && dy < 500)// will fit drop table
							{

//										output.Dump( "1***********last, "+equalx );				
								if (dx < 15 && dy < 15)// no drop table needed
								{

								}
								else
								{
									
									if (doDrop)
									{

										if (dropctx - equalx <= Tol & dropcty - equaly <= Tol)
										{									
										Disengage();
										equalx = dropctx;
										equaly = dropcty;							
		if(NoDrop == false)				CondOutput(" TC_PART_UNLOAD(\"PAU-" + Nowedrop + "\")");
									
										}
										else
										{
								
										Disengage();							
		if(NoDrop == false)				CondOutput(" TC_PART_UNLOAD(\"PAU-" + wedrop + "\")");
										equalx = dropctx;
										Nowedrop = wedrop;
										equaly = dropcty;

										++wedrop ;									
										}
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
											
//										output.Dump( "1last, "+equalx );
										if (dropctx - equalx <= Tol & dropcty - equaly <= Tol )
										{
										equalx = dropctx;
										equaly = dropcty;
										mydrop = wedrop ;
//										output.Dump( "2******last, "+dropctx );																					
										}
										else
										{										
											
//										output.Dump( "3last, "+datable );
										output.Dump( "DA,'PAU-" + wedrop + "',0.0,0.0,0.0," + CT.Uncond(dropctx) + "," + CT.Uncond(dropcty) + ",500.0,1,1,0,0,1,0,0," );
										output.Dump( "*  0,0,0,0,1,1" );

										equalx = dropctx;
										equaly = dropcty;
										mybogus = 1;
//										output.Dump( "====> Drop()"+ equalx + equaly);									
										
										++wedrop;
										mydrop = wedrop ;

										}
									}
									if (DEBUG) output.Dump( "====> Drop()" + "****" + me2 + me4);									
									
							
								}		

							}
							else
							{
								if (datable != false  & doDrop != false){
								Disengage();	
								CondOutput(" TC_PART_UNLOAD(\"PAU-1\")");
								
								}
							}
		
						globalCount = 0;							
						}
//					}
					++globalCount;					

				}

//				output.Dump( "last," + bogus );	

	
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
				case Clfile.eDropCommand:
					Drop();				
									
										
				}
						

		}

		clfile.StatePop();
			mydrop = wedrop - 1;
		String mydd = Model.StringGet("cg.dd");
		if ( mydd.equalsIgnoreCase("OFF")) mydrop = 1;
		output.Dump( "ZA, DA, " + mydrop );
		output.Dump( "DA,'PAU-1',0.0,0.0,0.0,0.0,20.0,1000.0,0,0,0,0,1,1,1," );//*******Manual unload*******
		output.Dump( "*  0,0,0,0,1,1" );
						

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
				case Clfile.eDropCommand:
				String mydd = Model.StringGet("cg.dd");					
				if ( mydd.equalsIgnoreCase("ON")) Drop();;		
				
				}
							

		}

		clfile.StatePop();
			mydrop = wedrop - 1;
			wedrop = 2;	
			doDrop = true;

		
	}
	
	

	private int CodeLaser() 
	{
		int LaserCode = 4096;	
		double th = Model.DoubleGet("Thickness");	
		String matl = Model.StringGet( "cg.Matl" );
		if ( matl.equalsIgnoreCase("CRS"))
		{
			m_matl = 1;
		}
		else if	( matl.equalsIgnoreCase("ALUM"))	
		{
			m_matl = 2;
		}
		else if	( matl.equalsIgnoreCase("SST"))	
		{
			m_matl = 3;
		}
// use material thickness and type to determan laser code				
		if (m_matl == 1 && th == .9)
			{
				LaserCode = 4071;
			}
		else if(m_matl == 1 && th == 1.5)
			{
				LaserCode = 4072;
			}
		else if(m_matl == 1 && th == 2.0)
			{
				LaserCode = 4073;
			}
		else if(m_matl == 1 && th == 2.5)
			{
				LaserCode = 4074;
			}
		else if(m_matl == 1 && th == 3.0)
			{
				LaserCode = 4075;
			}
		else if(m_matl == 1 && th == 3.5)
			{
				LaserCode = 4076;
			}
		else if(m_matl == 1 && th > 3.0)
			{
				LaserCode = 4096;
			}			
		else if(m_matl == 3 && th == 1.0)
			{
				LaserCode = 4104;
			}
		else if(m_matl == 3 && th == .9)
			{
				LaserCode = 4104;
			}																				
		else if(m_matl == 3 && th == 1.5)
			{
				LaserCode = 4104;
			}
		else if(m_matl == 3 && th == 2.0)
			{
				LaserCode = 4105;
			}
		else if(m_matl == 3 && th == 2.5)
			{
				LaserCode = 4106;
			}
		else if(m_matl == 3 && th == 3.0)
			{
				LaserCode = 4107;
			}
		else if(m_matl == 2 && th == 1.0)
			{
				LaserCode = 4112;
			}
		else if(m_matl == 2 && th == 1.5)
			{
				LaserCode = 4113;
			}
		else if(m_matl == 2 && th == 2.0)
			{
				LaserCode = 4114;
			}
		else if(m_matl == 2 && th == 2.5)
			{
				LaserCode = 4115;
			}
		else if(m_matl == 2 && th == 3.0)
			{
				LaserCode = 4116;
			}									
		else if(m_matl == 2 && th == 3.5)
			{
				LaserCode = 4117;
			}
		else if(m_matl == 2 && th == 4.7)
			{
				LaserCode = 4117;
			}			
	return LaserCode;		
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
			m_time += RELOADPART;	
		}
		X.Set(1000);
		Y.Set(0);			
		C.Set(500);		
		oneRepo = false;					
//		return yover;	
		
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


		// cg.coordinate_mode|combo|Movement|Absolute|Incremental
		//    sval = clfile.Str( "cg.coordinate_mode" );
		//    m_incr = ((sval.compareToIgnoreCase("Incremental") == 0) ? 1 : 0);
		m_incr = false;


		// cg.xload|double|Load X|0.0
		// cg.yload|double|Load Y|0.0
		SOME_LIMIT = Model.DoubleGet( "cg.slugs" );			
		m_xLoad = Model.DoubleGet( "cg.xload" );
		m_yLoad = Model.DoubleGet( "cg.yload" );
		die = clfile.Str( "cg.die" );		
/*
        int testclamp = Model.IntGet("clamp1") ;
	
		if (testclamp > 30)
		{		
		
			String clmp = Model.StringGet("cg.clamp1");
			if ( clmp.equalsIgnoreCase("1(-275)"))
			{
				clamp1 = 1;
			}
			if ( clmp.equalsIgnoreCase("2(-145)"))
			{
				clamp1 = 2;
			}
			if ( clmp.equalsIgnoreCase("3(-15)"))
			{
				clamp1 = 3;
			}
			if ( clmp.equalsIgnoreCase("4(115)"))
			{
				clamp1 = 4;
			}
			if ( clmp.equalsIgnoreCase("5(245)"))
			{
				clamp1 = 5;
			}			
			if ( clmp.equalsIgnoreCase("6(375)"))
			{
				clamp1 = 6;
			}			
			if ( clmp.equalsIgnoreCase("7(505)"))
			{
				clamp1 = 7;
			}			
			if ( clmp.equalsIgnoreCase("8(635)"))
			{
				clamp1 = 8;
			}			
			if ( clmp.equalsIgnoreCase("9(765)"))
			{
				clamp1 = 9;
			}					
			if ( clmp.equalsIgnoreCase("10(895)"))
			{
				clamp1 = 10;
			}			
			if ( clmp.equalsIgnoreCase("11(1025)"))
			{
				clamp1 = 11;
			}					
			
			if ( clmp.equalsIgnoreCase("12(1155)"))
			{
				clamp1 = 12;
			}					
			if ( clmp.equalsIgnoreCase("13(1285)"))
			{
				clamp1 = 13;
			}			
			if ( clmp.equalsIgnoreCase("14(1415)"))
			{
				clamp1 = 14;
			}							
			if ( clmp.equalsIgnoreCase("15(1545)"))
			{
				clamp1 = 15;
			}					
			if ( clmp.equalsIgnoreCase("16(1675)"))
			{
				clamp1 = 16;
			}					
			if ( clmp.equalsIgnoreCase("17(1805)"))
			{
				clamp1 = 17;
			}
			if ( clmp.equalsIgnoreCase("18(1935)"))
			{
				clamp1 = 18;
			}
			if ( clmp.equalsIgnoreCase("19(2065)"))
			{
				clamp1 = 19;
			}
			if ( clmp.equalsIgnoreCase("20(2195)"))
			{
				clamp1 = 20;
			}
			if ( clmp.equalsIgnoreCase("21(2325)"))
			{
				clamp1 = 21;
			}															
			clmp = Model.StringGet("cg.clamp2");	
			if ( clmp.equalsIgnoreCase("1(-275)"))
			{
				clamp2 = 1;
			}
			if ( clmp.equalsIgnoreCase("2(-145)"))
			{
				clamp2 = 2;
			}
			if ( clmp.equalsIgnoreCase("3(-15)"))
			{
				clamp2 = 3;
			}
			if ( clmp.equalsIgnoreCase("4(115)"))
			{
				clamp2 = 4;
			}
			if ( clmp.equalsIgnoreCase("5(245)"))
			{
				clamp2 = 5;
			}			
			if ( clmp.equalsIgnoreCase("6(375)"))
			{
				clamp2 = 6;
			}			
			if ( clmp.equalsIgnoreCase("7(505)"))
			{
				clamp2 = 7;
			}			
			if ( clmp.equalsIgnoreCase("8(635)"))
			{
				clamp2 = 8;
			}			
			if ( clmp.equalsIgnoreCase("9(765)"))
			{
				clamp2 = 9;
			}					
			if ( clmp.equalsIgnoreCase("10(895)"))
			{
				clamp2 = 10;
			}			
			if ( clmp.equalsIgnoreCase("11(1025)"))
			{
				clamp2 = 11;
			}					
			
			if ( clmp.equalsIgnoreCase("12(1155)"))
			{
				clamp2 = 12;
			}					
			if ( clmp.equalsIgnoreCase("13(1285)"))
			{
				clamp2 = 13;
			}			
			if ( clmp.equalsIgnoreCase("14(1415)"))
			{
				clamp2 = 14;
			}							
			if ( clmp.equalsIgnoreCase("15(1545)"))
			{
				clamp2 = 15;
			}					
			if ( clmp.equalsIgnoreCase("16(1675)"))
			{
				clamp2 = 16;
			}					
			if ( clmp.equalsIgnoreCase("17(1805)"))
			{
				clamp2 = 17;
			}
			if ( clmp.equalsIgnoreCase("18(1935)"))
			{
				clamp2 = 18;
			}
			if ( clmp.equalsIgnoreCase("19(2065)"))
			{
				clamp2 = 19;
			}
			if ( clmp.equalsIgnoreCase("20(2195)"))
			{
				clamp2 = 20;
			}
			if ( clmp.equalsIgnoreCase("21(2325)"))
			{
				clamp2 = 21;
			}												
			clmp = Model.StringGet("cg.clamp3");			
			if ( clmp.equalsIgnoreCase("1(-275)"))
			{
				clamp3 = 1;
			}
			if ( clmp.equalsIgnoreCase("2(-145)"))
			{
				clamp3 = 2;
			}
			if ( clmp.equalsIgnoreCase("3(-15)"))
			{
				clamp3 = 3;
			}
			if ( clmp.equalsIgnoreCase("4(115)"))
			{
				clamp3 = 4;
			}
			if ( clmp.equalsIgnoreCase("5(245)"))
			{
				clamp3 = 5;
			}			
			if ( clmp.equalsIgnoreCase("6(375)"))
			{
				clamp3 = 6;
			}			
			if ( clmp.equalsIgnoreCase("7(505)"))
			{
				clamp3 = 7;
			}			
			if ( clmp.equalsIgnoreCase("8(635)"))
			{
				clamp3 = 8;
			}			
			if ( clmp.equalsIgnoreCase("9(765)"))
			{
				clamp3 = 9;
			}					
			if ( clmp.equalsIgnoreCase("10(895)"))
			{
				clamp3 = 10;
			}			
			if ( clmp.equalsIgnoreCase("11(1025)"))
			{
				clamp3 = 11;
			}					
			
			if ( clmp.equalsIgnoreCase("12(1155)"))
			{
				clamp3 = 12;
			}					
			if ( clmp.equalsIgnoreCase("13(1285)"))
			{
				clamp3 = 13;
			}			
			if ( clmp.equalsIgnoreCase("14(1415)"))
			{
				clamp3 = 14;
			}							
			if ( clmp.equalsIgnoreCase("15(1545)"))
			{
				clamp3 = 15;
			}					
			if ( clmp.equalsIgnoreCase("16(1675)"))
			{
				clamp3 = 16;
			}					
			if ( clmp.equalsIgnoreCase("17(1805)"))
			{
				clamp3 = 17;
			}
			if ( clmp.equalsIgnoreCase("18(1935)"))
			{
				clamp3 = 18;
			}
			if ( clmp.equalsIgnoreCase("19(2065)"))
			{
				clamp3 = 19;
			}
			if ( clmp.equalsIgnoreCase("20(2195)"))
			{
				clamp3 = 20;
			}
			if ( clmp.equalsIgnoreCase("21(2325)"))
			{
				clamp3 = 21;
			}

//		clamp1 = (Model.IntGet("Clamp1Pos")+405)/130;
//		clamp2 = (Model.IntGet("Clamp2Pos")+405)/130;
//		clamp3 = (Model.IntGet("Clamp3Pos")+405)/130;
									
		}
*/

		m_engaged = false;
	}
	
	private void TableVelocity()
	{
		// 0.454 pounds / kilogram
		double factor = ((m_metric) ? 0.454 : 1.0);
		
		double materialWeight = clfile.Dbl( "MaterialWeight" ) * factor;

		if (materialWeight > 0 && materialWeight < (1000 * factor))
			m_tableVelocity = 1;
		else if (materialWeight >= (1001 * factor) && materialWeight < (1700 * factor))
			m_tableVelocity = 2;
		else if (materialWeight >= (1701 * factor) && materialWeight < (3300 * factor))
			m_tableVelocity = 3;
//		else if (materialWeight >= (1000 * factor))
//			m_tableVelocity = 4;
		else
			m_tableVelocity = 0;

		if (m_tableVelocity >=1 && m_tableVelocity <= 3)
			CondOutput( "G150M6" + m_tableVelocity );
		else if (m_tableVelocity == 0)
			CondOutput( "M00(RAMP RATES CANNOT BE DETERMINED !)" );
		else
			CondOutput( "M00(MACHINE WEIGHT LIMITATION EXCEEDED !)" );
	}

	private int Feedrate()
	{
		return clfile.Int( "feed" );
	}
/*
	private double FeedRate2()
	{
		String DbPath = Registry.StringGet( "SOFTWARE\\CIMblock\\Machining\\Configuration Manager", "Database" );

		Msg.Display( DbPath );

		AccessDb db = AccessDb.Create();

		double feed = 0;

		if (db != null)
		{
			AccessTable MatAttrib = db.TableAdd( "Material Attributes" );
			//AccessTable ToolSetup = db.TableAdd( "Tool Setups" );

			if ( db.Open( DbPath ) )
			{
				String matCfg = Model.StringGet( "MatCfg" );

				int toolType = clfile.Int( "Type_ID" );

				double toolDia = clfile.Dbl( "Kerf" );

				AccessQuery query = AccessQuery.Create( db );

				query.Execute( "SELECT * FROM [Material Attributes] WHERE " 
					+ "(([Description]=\"" + matCfg + "\") AND" 
					+ " ([Tool Type_ID]=" + Const.BURNER + ") AND" 
					+ " ([Diameter Limit]>=" + toolDia + "))" );

				if (query.Count() > 0)
				{
					feed = query.DblGet( "Gas" );
				}

				AccessQuery.Destroy( query );

				db.Close();
			}

			AccessDb.Destroy( db );
		}

		return feed;
	}
*/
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
			X = new DimAddr(  " X", 5, 1, 4, 1, 1, 2, "0.0" );
			Y = new DimAddr(  " Y", 5, 1, 4, 1, 1, 2, "0.0" );
			G53X = new DimAddr(  "G53 X", 6, 1, 3, 1, 1, 4, "0" );
			I = new MiscAddr( " I", 5, 1, 2, 1, 0, 2, "0.0" );
			J = new MiscAddr( " J", 5, 1, 2, 1, 0, 2, "0.0" );
			L = new MiscAddr(  " Y", 6, 1, 2, 1, 1, 2, "0" ); 
		}

		N = new MiscAddr( "N", 0, 0, 4, 0, 0, 0, "0" );
		C = new MiscAddr( "",  0, 0, 3, 1, 0, 2, "0.0" );
		T = new MiscAddr( "T", 0, 0, 3, 0, 0, 0, "0" );
		D = new MiscAddr( "D", 0, 0, 2, 0, 0, 0, "00" );
		F = new MiscAddr( "", 0, 0, 5, 1, 0, 0, "0" );
		F2 = new MiscAddr( "#512=", 0, 0, 5, 1, 0, 0, "0" );
		CT = new MiscAddr( " ", 5, 0, 5, 1, 0, 2, "0" );
		MY = new MiscAddr(  "", 5, 1, 4, 1, 1, 3, "0.0" );
		

		UNITS  = new Group( null );
		ABSINC = new Group( null );
		COMP   = new Group( null );

		PRESS  = new Group( null );
		STOP   = new Group( null );
		PUNCH  = new Group( null );
		NIBBLE  = new Group( null );		
		LASER  = new Group( null );
		MARK  = new Group( null );		
		BEAD  = new Group( null );		
		TAP    = new Group( null );		
		LOAD   = new Group( null );
		LUBE    = new Group( null );		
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
		
		TC_TAP_OFF = new Symbol( TAP, " TC_TAP_OFF", 0 );
		TC_TAP_ON  = new Symbol( TAP, " TC_TAP_ON",  1 );		

		TC_TOOL_LUBE_OFF = new Symbol( LUBE, " TC_TOOL_LUBE_OFF", 0 );
		TC_TOOL_LUBE_ON  = new Symbol( LUBE, " TC_TOOL_LUBE_ON(3)",  1 );

		NIBBLE_OFF = new Symbol( NIBBLE, " NIBBLE_OFF", 0 );
		NIBBLE_ON  = new Symbol( NIBBLE, " NIBBLE_ON",  1 );				
		
		
		TC_BEAD_OFF = new Symbol( BEAD, " TC_BEAD_OFF", 0 );
		TC_BEAD_ON  = new Symbol( BEAD, " TC_BEAD_ON",  1 );				

		TC_MARK_OFF = new Symbol( MARK, " TC_MARK_OFF", 0 );
		TC_MARK_ON  = new Symbol( MARK, " TC_MARK_ON",  1 );	


		TC_LASER_OFF = new Symbol( LASER, " TC_LASER_OFF", 0 );
		TC_LASER_ON  = new Symbol( LASER, " TC_LASER_ON",  1 );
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
	String	prog		= "GKK";	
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
	boolean	doDrop		=false;	
	boolean	Eqdrop		=false;						
	boolean	m_engaged		= false;
	boolean datable 	= false;
	boolean myDrop		= false;
	boolean Trpo		= false;
	boolean set			= true;
	boolean isHole		= false;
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
	double repoLocation     = 0;
	double repoY = 0.0;
	double reposet1 = 0.0;
	double reposet2 = 0.0;	
	double myrepoLocation		= 0.0;	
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
	int		rpo				= 0;
	int		dropcount		= 0;
	int 	noLaser 		= 0;	
	int		myRepo			= 0;
		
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
	Group MARK  = null;		
	Group LASER  = null;
	Group TAP    = null;	
	Group LOAD   = null;
	Group LUBE   = null;	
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
	
	Symbol TC_TOOL_LUBE_OFF = null;
	Symbol TC_TOOL_LUBE_ON  = null;	
	
	Symbol NIBBLE_OFF = null;
	Symbol NIBBLE_ON  = null;	
	
	Symbol TC_BEAD_OFF = null;
	Symbol TC_BEAD_ON  = null;
	
	Symbol TC_MARK_OFF = null;
	Symbol TC_MARK_ON  = null;			

	Symbol TC_LASER_OFF = null;
	Symbol TC_LASER_ON  = null;
	
	DbEntity m_entity = null;	

	SafeZone [] m_clamp = null;
	
	ToolData [] m_tool_data = null;
	int m_count = 0;		
}


