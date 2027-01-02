// cg.xload|dbl|Load X|0.0
// cg.yload|dbl|Load Y add 240.0|62.010
// cg.gas|dcombo|Cutting Gas|Nitrogen|Compressed Air|Nitrogen|Oxygen
// cg.matltype|dcombo|Material|Mild Steel|Stainless Steel|Aluminum|Stainless Coated|Galvanize|Mild Steel
// cg.slugs|dbl|Slug Dump Control|122000
// cg.Ydrop|dbl|Y Drop move|50.0
// cg.Xdrop|dbl|X Drop move|0.0
// cg.pins|dcombo|Use Sheet Master|Off|On|Off
// cg.uload|dcombo|Manual Unload|Off|On|Off
// cg.foot|dcombo|Pressure foot thick Matl|On|Off|On



import Weng.System.*;
import Weng.Modeler.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.CodeGen.*;
import Weng.Access.*;
import java.io.*;
import java.util.*;
import java.sql.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;



public class TruMatic_6000_L_New implements WengMacro
{
	// TruMatic 6000 2/18/2019 Large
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
	boolean m_useSeqNum = true;
	int m_seqNum = 180;
	int m_seqNumInc = 10;
	String currentWorkingDir = System.getProperty("user.dir");
	String ver = currentWorkingDir.substring(30,34);

	Connection con = null;

	String colValue;
	int IDnum;
	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Main processing loop.
	//
	public void main()
	{


		try
		{
			String MDB_Filename = ("C:\\1wittlockeng\\Customers\\Greg King\\BS\\Newer_BS\\TruMatic6000.mdb");

			ConnectDB(MDB_Filename);

			if (DEBUG) Msg.Display("Initializing");
			Initialize();

			int fileStatus = output.Open();
//			PartInfo();
			ToolInfo();
			HeaderInfo();
//			clfile.Read();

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

		DisconnectDB();
		Finalize();
	}

	private void Initialize()
	{
		clfile = new Clfile();
		output = new OutSys();
//		Vector<Integer> t = new Vector<Integer>();

		ClassVarsInit();
			if (DEBUG) Msg.Display("VarsInit");
		SymbolsInit();
			if (DEBUG) Msg.Display("Symbols");
		ClampsInit();

		G40.Uncond();

		M41.Uncond();

		PUNCH.Uncond(0);
	try
	{
		//SetDBFile="V:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Database\\TruMatic6000.mdb";
		SetDBFile="C:\\1wittlockeng\\Customers\\Greg King\\BS\\BS_DB\\TruMatic6000.mdb";
		CMDBSetDBFile="C:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Database\\CMDB.mdb";


		Portal.Execute("*admin:ewm:echo=" + DOUBLE_QUOTE + "Database Credentials" + DOUBLE_QUOTE);
		String MDB_Filename = SetDBFile;
		 Portal.Execute("*admin:ewm:echo=" + DOUBLE_QUOTE + "MDB_Filename < " + SetDBFile + " >" + DOUBLE_QUOTE);
		double dx = Model.DoubleGet("Length");
		double dy = Model.DoubleGet("Width") ;

		//String URL = "jdbc:oracle:thin:@localhost:1521:XE";

		//String URL = "jdbc:odbc:DRIVER={Microsoft Access Driver (*.mdb, *.accdb)};DBQ="+MDB_Filename;
		String URL = "jdbc:odbc:Driver={Microsoft Access Driver (*.mdb)}; DBQ=" + SetDBFile + ";DriverID=22;READONLY=true";

		Msg.Display("msg------ A the db is < " + SetDBFile + " >");

		Portal.Execute("*admin:ewm:echo=" + DOUBLE_QUOTE + "Creating The Connection Object" + DOUBLE_QUOTE);

		conn2 = DriverManager.getConnection(URL);

	    	int valanceNum;

			//String sql =  "SELECT * FROM [ToolType] WHERE ([ToolType]=" + mysize + ")";

			String sql = "SELECT * FROM [SheetCups] WHERE ([GroupNo]=1 AND [Yloc]<" + dy +  " AND [Xloc]<" + dx + ")";

			//ResultSet rs2= null;

			Portal.Execute("*admin:ewm:echo=" + DOUBLE_QUOTE + "Creating The Statement Object" + DOUBLE_QUOTE);

			Statement stmt = conn2.createStatement();

			Portal.Execute("*admin:ewm:echo=" + DOUBLE_QUOTE + "executing The query" + DOUBLE_QUOTE);

			rs2 = stmt.executeQuery(sql);

			Portal.Execute("*admin:ewm:echo=" + DOUBLE_QUOTE + "going in while rs.next statement" + DOUBLE_QUOTE);

			while(rs2.next())
			{
        		String val = rs2.getString("ValenceNo");
        		Portal.Execute("*admin:ewm:echo="  + DOUBLE_QUOTE+ "Valance Number is  " + val + " rows" + DOUBLE_QUOTE);
    		}

	}
	catch(Exception e)
	{
		ExceptionPrinter.StackTracePrint(e);
	}


		if (DEBUG) Msg.Display("Finished initializing");
	}



	private void PartInfo()
	{
		//using the pdb file name and the Current filename of the model we get each of
		//the part names from the part result table in the pdb.
		//
		//make sure to check out the private string CUrrFile() class


		//set the var for checking if the pdb file exists.
		//this way if for some reason the pdb file does not exist
		//or it is on a network drive that we can not access we can
		//throw an erorr using the Msg.Display or you may want to put
		//the error in the code
		File pdbFile = null;

		pdbpath = Model.StringGet("pdb_file");

//		Msg.Display("Into PartInfo with the pdbpath being " + pdbpath);

		//Set the FILE to the pdbpath string
		pdbFile = new File(pdbpath);
		int indx;

		try
		{

		//if the pdb exists then we go ahead and do the query
		if(pdbFile.exists())
		{

				statement = conn.createStatement();
           		if (DEBUG) Msg.Display("Did we create the statement");

				myQuery = "Select * " +
								"From [Part Result] " +
								"Where ([Part Result].[Sheet Filename] = \"" +
								CurrFile() + "\")";

           		if (DEBUG) Msg.Display("trying select");
		        boolean foundResults = statement.execute(myQuery);



			            ResultSet set = statement.getResultSet();
			            set.last();
			            set.first();

 				if(ColumnCount(set) > 0 )
		        {


					for (indx = 0; indx < RowCount(set); ++indx)
					{
						String PartNameOut =  null;
						set.next();
						PartNameOut =set.getString("Part Name") + "," + set.getInt("Area");

	//						Msg.Display(PartNameOut);
						partName.addElement(PartNameOut);
					}

			            if(set!=null) DisplayResults(set);

		        }
		        else
		        {
		            //conn.close();
		            if (DEBUG) Msg.Display("No records found for query");
		        }


//			Msg.Display("pdbpath " + pdbpath + "Was found");
//			Msg.Display("The current file is " + CurrFile());


//			AccessDb db = AccessDb.Create();
			}
			else
			{
				if (DEBUG) Msg.Display("pdbpath " + pdbpath + "Was NOT found");

			}


			//Destroy the db in memeory
			DisconnectDB();


		//if the pdb does not exists throw some kind of error

//		Msg.Display( "size:" + partName.size() );

		if (DEBUG) Msg.Display("Finished Partinfo");
		}
 		catch (Exception err)
 		{
        	System.out.println("ERROR: " + err);
        }


	}


	private void HeaderInfo()
	{
		clfile.Read();
		String material, filename;
		double dx,dy,dz, tm;
		double density, weight;
		Calendar calendar = Calendar.getInstance();
		int day = calendar.get(java.util.Calendar.DATE);
		int month = (calendar.get(java.util.Calendar.MONTH)+1);
		int year = calendar.get(java.util.Calendar.YEAR);
		String prog =  "User";



		material = Model.StringGet("MatCfg");
		dx = Model.DoubleGet("Length");
		dy = Model.DoubleGet("Width") ;
		dz = Model.DoubleGet("Thickness");
//		weight = Model.DoubleGet("Materialweight");
		weight = 22.27;
//		Msg.Display( " weight: "  + weight);
		tm = Model.DoubleGet("CycleTime");


		output.Dump( "BD");
		output.Dump( "SET_METRIC");
		output.Dump( "C");
		output.Dump( "BEGIN_EINRICHTEPLAN_INFO");
		output.Dump( "C");
		output.Dump( "ZA,MM,24");
		output.Dump( "MM,AT,1,  10,1,1,,'Maschine'                          ,,'',T");
		output.Dump( "MM,AT,1,  20,1,1,,'Typ'                               ,,'',Z");
		output.Dump( "MM,AT,1,  30,1,1,,'Steuerung'                         ,,'',T");
		output.Dump( "MM,AT,1,  40,1,1,,'Variante'                          ,,'',Z");
		output.Dump( "MM,AT,1,  50,1,1,,'Firma'                             ,,'',T");
		output.Dump( "MM,AT,1,  60,1,1,,'Programmnummer'                    ,,'',T");
		output.Dump( "MM,AT,1,  70,1,1,,'Bearbeiter'                        ,,'',T");
		output.Dump( "MM,AT,1,  80,1,1,,'Datum'                             ,,'',T");
		output.Dump( "MM,AT,1,  90,1,1,,'Auftragsname'                      ,,'',T");
		output.Dump( "MM,AT,1, 100,1,1,,'Anzahl der Programmdurchlaeufe'    ,,'',Z");
		output.Dump( "MM,AT,1, 110,1,1,,'Tafelname'                         ,,'',T");
		output.Dump( "MM,AT,1, 120,1,1,,'Speicherbedarf'                    ,,'',Z");
		output.Dump( "MM,AT,1, 130,1,1,,'Material-ID'                       ,,'',T");
		output.Dump( "MM,AT,1, 140,1,1,,'Tafelgewicht'                      ,,'kg',Z");
		output.Dump( "MM,AT,1, 150,1,1,,'Maschinenzeit'                     ,,'min',Z");
		output.Dump( "MM,AT,1, 160,1,1,,'Bemerkung'                         ,,'',T");
		output.Dump( "MM,AT,1, 170,1,1,,'Flag Automatisiert'                ,,'Bool',Z");
		output.Dump( "MM,AT,1, 180,1,1,,'Flag ToPsxxx-Programm'             ,,'Bool',Z");
		output.Dump( "MM,AT,1, 190,1,1,,'Einrichteplanfilename'             ,,'',T");
		output.Dump( "MM,AT,1, 200,1,1,,'Lagergutbezeichnung'               ,,'',T");
		output.Dump( "MM,AT,1, 210,1,1,,'Palettierungsflag'                 ,,'Bool',Z");
		output.Dump( "MM,AT,1, 220,1,1,,'Palettierungmodus'                 ,,'',Z");
		output.Dump( "MM,AT,1, 250,1,1,,'SystemPalletType'                  ,,'',T");
		output.Dump( "MM,AT,1, 280,1,1,,'viewer name machine'               ,,'',T");

		output.Dump( "C");
		output.Dump( "ZA,DA,1");
		output.Dump( "DA,'TC6000L',51,'Sin 840D',1,'','" + CNCFile() + "','"+ prog +"','" + day + "." + month + "." + year + "','',1,");
		output.Dump( "* '" +CNCFile() + ".LST',1368,'" + MatName() +"'," + C.Uncond(weight) + "," + C.Uncond(tm) + ",'Processed row by row',0,1,'',");
		output.Dump( "* 'ST000050----0480x0240',1,1,'spM1','TruMatic 6000 (K01)'");
//		output.Dump( "* 'Cut V05.05.24 B01 0.0.0.0'");
		output.Dump( "C");
		output.Dump( "ENDE_EINRICHTEPLAN_INFO");
		output.Dump( "C");

		output.Dump( "BEGIN_PTT");
		output.Dump( "C");
		output.Dump( "ZA,MM,27");
		output.Dump( "MM,AT,1,  10,1,1,,'Tabellenidentifikator'             ,,'',T");
		output.Dump( "MM,AT,1,  20,1,1,,'GEWIRO Drehzahl'                   ,,'1/min',Z");
		output.Dump( "MM,AT,1,  30,1,1,,'GEWIRO Schmierbehaelter Nr.'       ,,'',Z");
		output.Dump( "MM,AT,1,  40,1,1,,'GEWIRO Anzahl Schmierimpulse'      ,,'',Z");
		output.Dump( "MM,AT,1,  50,1,1,,'Softpunch'                         ,,'Bool',Z");
		output.Dump( "MM,AT,1,  60,1,1,,'OT-Offset'                         ,,'mm',Z");
		output.Dump( "MM,AT,1,  70,1,1,,'UT-Offset'                         ,,'mm',Z");
		output.Dump( "MM,AT,1,  80,1,1,,'Arbeitslage'                       ,,'',Z");
		output.Dump( "MM,AT,1,  90,1,1,,'TRUMPF-Kennung'                    ,,'',Z");
		output.Dump( "MM,AT,1, 100,1,1,,'Anz.C-Achsen Drehung'              ,,'',Z");
		output.Dump( "MM,AT,1, 110,1,1,,'Tabellenart (Werkzeugtyp)'         ,,'',Z");
		output.Dump( "MM,AT,1, 120,1,1,,'Vorschub'                          ,,'m/min',Z");
		output.Dump( "MM,AT,1, 130,1,1,,'Stangendruck Abstreifer'           ,,'Bool',Z");
		output.Dump( "MM,AT,1, 140,1,1,,'Niederhalterkraft'                 ,,'N',Z");
		output.Dump( "MM,AT,1, 150,1,1,,'Freifahrweg'                       ,,'mm',Z");
		output.Dump( "MM,AT,1, 160,1,1,,'Niederhalter'                      ,,'',Z");
		output.Dump( "MM,AT,1, 170,1,1,,'Softpunch'                         ,,'',Z");
		output.Dump( "MM,AT,1, 180,1,1,,'Stanzen mit Verzoegerung'          ,,'',Z");
		output.Dump( "MM,AT,1, 190,1,1,,'Absaugung'                         ,,'',Z");
		output.Dump( "MM,AT,1, 200,1,1,,'Werkzeugschmierung'                ,,'',Z");
		output.Dump( "MM,AT,1, 210,1,1,,'Werkzeugidentnummer'               ,,'',T");
		output.Dump( "MM,AT,1, 220,1,1,,'Werkzeugbemerkung'                 ,,'',T");
		output.Dump( "MM,AT,1, 230,1,1,,'Wzg-ID. Gueltigkeit'               ,,'',Z");
		output.Dump( "MM,AT,1, 240,1,1,,'UT2_Offset'                        ,,'mm',Z");
		output.Dump( "MM,AT,1, 250,1,1,,'OT2_Offset'                        ,,'mm',Z");
		output.Dump( "MM,AT,1, 260,1,1,,'Vorschub je Hub'                   ,,'mm',Z");
		output.Dump( "MM,AT,1, 270,1,1,,'Geschwindigkeit'                   ,,'m/min',Z");

		output.Dump( "C");



		int toolno = toolInfo.size();


			if (DEBUG) Msg.Display("1");

			String ptt = null;
			int toolcount;

			if(isLaserTool )
			{
				output.Dump( "ZA,DA," + (toolno - 1));
			}
			else
			{
				output.Dump( "ZA,DA," + toolno);
			}


			for (toolcount = 0; toolcount < toolno; ++toolcount)
			{

			//Portal.Execute("*admin:ewm:echo=" + DOUBLE_QUOTE + "for (toolcount = 0; toolcount <  toolno;  " + DOUBLE_QUOTE + toolcount + ") )ftoolcount is , " + toolcount);
			//Portal.Execute("*admin:ewm:echo=for (toolcount = 0" +  toolcount + "  < " +  toolno   + DOUBLE_QUOTE + toolcount + ftoolcount "+ is , " + toolcount);
				DbTool dbTool = Model.ToolByStation( toolInfo.elementAt(toolcount) );
				int id = toolInfo.elementAt(toolcount);
				int mysize = dbTool.IntGet("Station_Size");
				int toolNo = toolInfo.elementAt(toolcount);
				Double Dia = dbTool.DoubleGet( "diameter"); ;
				Double	width = dbTool.DoubleGet("Width");
				Double	length = dbTool.DoubleGet("Length");
				toolDesc = dbTool.StringGet( "Description");
//			Portal.Execute("*admin:ewm:echo=" + DOUBLE_QUOTE + "toolcount----------------------------------< " + toolcount + " " +DOUBLE_QUOTE ) ;

				if(mysize != 11)
				{
//					Portal.Execute("*admin:ewm:echo=" + DOUBLE_QUOTE+ "station size----------------------------------" + mysize + DOUBLE_QUOTE ) ;
//					Msg.Display("String: " + GetPTT(SetDBFile,"SELECT * FROM [PTT] WHERE ([Tool No]=" + id + ")",toolDesc)) ;

					Portal.Execute("*admin:ewm:echo=" + DOUBLE_QUOTE + "Tool Id < " + id + " > " + DOUBLE_QUOTE);

					String MyPTTtable = GetPTT(SetDBFile,"SELECT * FROM [PTT] WHERE ([Tool No]=" + id + ")",toolDesc);

					output.Dump( "DA,'PTT-" + PTT.Uncond((toolcount+1)) + "'" +  MyPTTtable );
				}
			 }


//		}
//		else
//		{
//			Msg.Display("does not exist");
//		}
if (DEBUG) Msg.Display("2");
		output.Dump( "C");
		output.Dump( "ENDE_PTT");
		output.Dump( "C");
		output.Dump( "BEGIN_SHEET_TECH");
		output.Dump( "C");
		output.Dump( "ZA,MM,25");
		output.Dump( "MM,AT,1,  10,1,1,,'Tabellenidentifikator'             ,,'',T");
		output.Dump( "MM,AT,1,  20,1,1,,'Blechmass X'                       ,,'mm',Z");
		output.Dump( "MM,AT,1,  30,1,1,,'Blechmass Y'                       ,,'mm',Z");
		output.Dump( "MM,AT,1,  40,1,1,,'Blechmass Z'                       ,,'mm',Z");
		output.Dump( "MM,AT,1,  50,1,1,,'Blechtyp'                          ,,'',Z");
		output.Dump( "MM,AT,1,  60,1,1,,'Blechdickenoffset'                 ,,'mm',Z");
		output.Dump( "MM,AT,1,  70,1,1,,'kratzerarm'                        ,,'Bool',Z");
		output.Dump( "MM,AT,1,  80,1,1,,'Material-ID'                       ,,'',T");
		output.Dump( "MM,AT,1,  90,1,1,,'Anzahl Pratzen'                    ,,'',Z");
		output.Dump( "MM,AT,1, 100,1,1,,'Magazinplatz Pratze 1'             ,,'',Z");
		output.Dump( "MM,AT,1, 110,1,1,,'Magazinplatz Pratze 2'             ,,'',Z");
		output.Dump( "MM,AT,1, 120,1,1,,'Magazinplatz Pratze 3'             ,,'',Z");
		output.Dump( "MM,AT,1, 130,1,1,,'Magazinplatz Pratze 4'             ,,'',Z");
		output.Dump( "MM,AT,1, 160,1,1,,'Magazinplatz Pratze 5'             ,,'',Z");
		output.Dump( "MM,AT,1, 170,1,1,,'Magazinplatz Pratze 6'             ,,'',Z");
		output.Dump( "MM,AT,1, 180,1,1,,'1.vom Blech ueberd.Steckplatz'     ,,'',Z");
		output.Dump( "MM,AT,1, 190,1,1,,'letzter ueberdeckt.Steckplatz'     ,,'',Z");
		output.Dump( "MM,AT,1, 200,1,1,,'TRUMPF-Kennung'                    ,,'',Z");
		output.Dump( "MM,AT,1, 210,1,1,,'Bearbeitung zwischen Pratzen'      ,,'',Z");
		output.Dump( "MM,AT,1, 220,1,1,,'Blechmass X real'                  ,,'mm',Z");
		output.Dump( "MM,AT,1, 230,1,1,,'Blechmass Y real'                  ,,'mm',Z");
		output.Dump( "MM,AT,1, 240,1,1,,'Materialkennung'                   ,,'',T");
		output.Dump( "MM,AT,1, 250,1,1,,'Beschleunigungsanpassung'          ,,'Bool',Z");
		output.Dump( "MM,AT,1, 260,1,1,,'Werkstoffdichte'                   ,,'kg/dm3',Z");
		output.Dump( "MM,AT,1, 290,1,1,,'Werkstoffkennung'                  ,,'',T");

		output.Dump( "C");
		output.Dump( "ZA,DA,1");
		// length, width, thickness, clamps ....
		clamp1 = Model.IntGet("mac.clamp1");
		clamp2 = Model.IntGet("mac.clamp2");
		clamp3 = Model.IntGet("mac.clamp3");
		clamp4 = Model.IntGet("mac.clamp4");



		if (DEBUG) Msg.Display("3");
		Model.StringSet("Customer", clamp1 + "--" + clamp2 + "--" +clamp3  + "--" +clamp4);
		output.Dump( "DA,'SHT-1',"
					+ F.Uncond(dx) + "," + F.Uncond(dy) + "," + CT.Uncond(dz)
					+ ",1,0.00,1,'',4," + clamp1 + "," + clamp2 + "," + clamp3 + "," + clamp4 + ",0,0,1,21,1,-1," + F.Uncond(dx) + "," + F.Uncond(dy) + ",");
// Scratch free off					+ ",1,0.00,0,'',3," + clamp1 + "," + clamp2 + "," + clamp3 + ",0,0,0,3,12,1,-1," + F.Uncond(dx) + "," + F.Uncond(dy) + ",");

		output.Dump( "* '" + MatName() + "',0,8.00,'1.0038'");


		output.Dump( "C");
		output.Dump( "ENDE_SHEET_TECH");
		output.Dump( "C");
		output.Dump( "BEGIN_SHEET_LOAD");
		output.Dump( "C");
		output.Dump( "ZA,MM,22");
		output.Dump( "MM,AT,1,  10,1,1,,'Load Name'                         ,,'',T");
		output.Dump( "MM,AT,1,  20,1,1,,'Loading Position X'                ,,'mm',Z");
		output.Dump( "MM,AT,1,  30,1,1,,'Loading Position Y'                ,,'mm',Z");
		output.Dump( "MM,AT,1,  40,1,1,,'Feed To Loading Position'          ,,'m/min',Z");
		output.Dump( "MM,AT,1, 50,  1,1,,'CALCULATION OF MULTITOOL OFFSET'  ,,'Bool',Z" );
		output.Dump( "MM,AT,1, 60,  1,1,,'TRIGGER FOR MATERIAL LOADING UB'  ,,'',Z" );
		output.Dump( "MM,AT,1, 70,  1,1,,'TRUMPF ID'                      ,,'',Z" );
		output.Dump( "MM,AT,1, 500,  1,1,,'LOADING UNIT'                   ,,'',Z" );
		output.Dump( "MM,AT,1, 510,  1,1,,'LIFT OFFSET X LOADING STACK'    ,,'mm',Z" );
		output.Dump( "MM,AT,1, 520,  1,1,,'LIFT SUCTION CUP GROUP 1'       ,,'',Z" );
		output.Dump( "MM,AT,1, 530,  1,1,,'LIFT SUCTION CUP GROUP 2'       ,,'',Z" );
		output.Dump( "MM,AT,1, 540,  1,1,,'LIFT SUCTION CUP GROUP 3'       ,,'',Z" );
		output.Dump( "MM,AT,1, 550,  1,1,,'LIFT SUCTION CUP GROUP 4'       ,,'',Z" );
		output.Dump( "MM,AT,1, 560,  1,1,,'LIFT SUCTION CUP GROUP 5'       ,,'',Z" );
		output.Dump( "MM,AT,1, 570,  1,1,,'LIFT SWIVEL CUP'                ,,'',Z" );
		output.Dump( "MM,AT,1, 580,  1,1,,'DOUBLE SHEET DETECTOR ACTIVE'   ,,'Bool',Z" );
		output.Dump( "MM,AT,1, 590,  1,1,,'LEFT PEEL OFF'                  ,,'Bool',Z" );
		output.Dump( "MM,AT,1, 600,  1,1,,'LIFT SPEED'                    ,,'%',Z" );
		output.Dump( "MM,AT,1, 610,  1,1,,'LIFT ACCELERATION'             ,,'%',Z" );
		output.Dump( "MM,AT,1, 660,1,1,,'Kalibrierung'                          ,,'Bool',Z" );
		output.Dump( "MM,AT,1,  750,1,1,,'LIFT_SAUGERGRUPPE_6'              ,,'',Z" );
//		output.Dump( "MM,AT,1,        770,1,1,,'Belad. vorbereit. Ausrichttisch'  ,,'Bool',Z" );
		output.Dump( "MM,AT,1,  780,1,1,,'Einlegehilfe'                     ,,'Bool',Z" );
		// The digit here indicated how many lines follow
		output.Dump( "C");
		output.Dump( "ZA,DA,1");
		// Sheet load information.
		String pins = clfile.Str( "cg.pins");

				String cups = "";
//				        			Msg.Display("String: " + GetPTT(SetDBFile,"SELECT * FROM [PTT] WHERE ([Tool No]=" + id + ")",toolDesc)) ;
			Portal.Execute("*admin:ewm:echo= SetDBFile  " + DOUBLE_QUOTE + SetDBFile + DOUBLE_QUOTE );
//			Portal.Execute("*admin:ewm:echo=" + DOUBLE_QUOTE + "SetDBFile  " + DOUBLE_QUOTE + SetDBFile + ") )ftoolcount is , SELECT * FROM [SheetCups] WHERE [Xloc]=124");
			int IDno;
//			for (IDno = 0; IDno < 13; ++IDno)
//			{
				Msg.Display("Cups----Group 1----------String: " + GetCUPS(SetDBFile,"SELECT * FROM [SheetCups] WHERE ([GroupNo]=1 AND [Yloc]<" + dy +  " AND [Xloc]<" + dx + ")" ));
//			}
			vNo3 = 0;
//			for (IDno = 13; IDno < 25; ++IDno)
//			{
//				Msg.Display("Cups-----Group 2---------String: " + GetCUPS(SetDBFile,"SELECT * FROM [SheetCups] WHERE ([ID]=" + IDno + " AND [Yloc]<" + dy + ")" ));
//			}
//				Msg.Display("Cups--------------String: " + GetCUPS(SetDBFile,"SELECT * FROM [SheetCups] WHERE ([GroupNo]=2)"));
//				Msg.Display("Cups--------------String: " + GetCUPS(SetDBFile,"SELECT * FROM [SheetCups] WHERE ([Yloc]=124)"));


				String mymaterial = Model.StringGet("MatCfg");
/*
				if ( dbIsOpen )
				{
					query = AccessQuery.Create( db2 );

						sql = "SELECT * FROM [Material Inventory] WHERE ([Description]=" + mymaterial + ")";
						query.Execute( sql );
						if (DEBUG) Msg.Display("4");
						int querycount = query.Count();
						//int qindx;
						for (qindx = 0; qindx < querycount; ++qindx)
						{
							query.MoveIncr( ((qindx == 0) ? 0 : 1) );
							cups = query.StrGet("Cups");
						}

						AccessQuery.Destroy( query );
				}
*/

////////////////////////////
//		String reg_folder = Registry.REGROOT + "\\Customizations\\";
//		String cups = Registry.StringGet(reg_folder,"Cups");
		int loadpins = ((pins.compareToIgnoreCase("On") == 0) ? 2 : 1);	//2 = on  11-12-20108
//		Msg.Display("Cups " + cups + " Registry-Root: "+ Registry.REGROOT  );

		//DA,*10*'SHL-1',*20*2951.700,*30*180.000,*40*100.000,*50*28,*60*1,*70*2,*80*0,*90*1.00,1,223,513.30,2951.70,364.71,
		//* 198.27,513.30,0.00

		if (DEBUG) Msg.Display("5");
		if(loadpins == 1)
		{
			if (DEBUG) Msg.Display("6");
			double autoload = m_xLoad;
			cups = "1111111111";
			/////////////////////////////// was +430 + 81/////	was(2869.0)	 TD.Uncond(2500.5 + m_xLoad)
			output.Dump( "DA,'SHL-1',"	+ TD.Uncond(autoload) + "," + TD.Uncond(m_yLoad) + ",108.167,0,0,1,3,0.00," + cups + ",");
//																	DA,'SHL-1',0.0005,2.4410,4258.5252,0,0,1,3,0.000,7727,7467,7777,7777,
			output.Dump( "* 3,1,1,100.00,100.00,1,0,0");
			output.Dump( "C");
			output.Dump( "ENDE_SHEET_LOAD");
			output.Dump( "C");



		}
		else
		{
			if (DEBUG) Msg.Display("7");
			output.Dump( "DA,'SHL-1',"	+ TD.Uncond( m_xLoad) + "," + TD.Uncond(m_yLoad) + ",100.000,1,0,3,1,0.00,1,121,256.14,1475.34,1091.41,");
			output.Dump( "* 291.14,256.14,0.00");
			output.Dump( "C");
			output.Dump( "ENDE_SHEET_LOAD");
			output.Dump( "C");
		}



		if (DEBUG) Msg.Display("8");
		output.Dump( "BEGIN_SHEET_UNLOAD" );
		output.Dump( "C" );
		output.Dump( "ZA,MM,72" );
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
//		output.Dump( "MM,AT,1,          850,  1,1,,'Pratzensensoren ausblenden'     		  ,,'',Z" );
		output.Dump( "MM,AT,1,          860,  1,1,,'minimale Flaeche'               		  ,,'mm2',Z" );
		output.Dump( "MM,AT,1,          870,  1,1,,'maximale Flaeche'              		   ,,'mm2',Z" );
//		output.Dump( "MM,AT,1,          880,  1,1,,'Saugerrahmenverschiebung Y'    		   ,,'mm',Z" );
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
//		output.Dump( "MM,AT,1,		   1200, 1,1,,'Stapelgruppennummer'              ,,'',Z" );
//		output.Dump( "MM,AT,1,		   1210, 1,1,,'Offset x pro 2.Teil im Stapel'    ,,'mm',Z" );
//		output.Dump( "MM,AT,1,		   1220, 1,1,,'Offset y pro 2.Teil im Stapel'    ,,'mm',Z" );
//		output.Dump( "MM,AT,1,		   1350, 1,1,,'LIFT_SAUGERGRUPPE_7'              ,,'',Z" );

if (DEBUG) Msg.Display("9");
		String uload = clfile.Str( "cg.uload");

		int manul = ((uload.compareToIgnoreCase("On") == 0) ? 1 : 4);
		output.Dump( "ZA,DA,1" );
//		Msg.Display("-----" + manul);
//		output.Dump( "DA,'SHU-1',2500.0," + CT.Uncond(m_yLoad) +",108.167,0,0,1,0.0,0.0,0.0,1,0.000,0.000,108.167,0,0,0,0," );
		output.Dump( "DA,'SHU-1',2585.0,90.000,108.167,0,0,1,0.0,0.0,0.0,1,0.000,0.000,108.167,0,0,0,0," );
		output.Dump( "*  0,1,0,0,0,0,0,0,0," + manul + ",0.000,0,0.000,0.000,0.000,0,0,0,0,0,0.00,0.00,0.00," );
		output.Dump( "*  0.00,0,0,0,0,0,1,0,0.0,0.000,0,' ',' ',0,'',0,0,0,0,0,0,0,0,0,0," );
		output.Dump( "*  0,0,0.000,0.000,'',''" );

		output.Dump( "C" );
		output.Dump( "ENDE_SHEET_UNLOAD" );
		output.Dump( "C" );
		output.Dump( " BEGIN_PART_UNLOAD" );
		output.Dump( "ZA,MM,68" );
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
//		output.Dump( "MM,AT,1, 830,1,1,,'Auswahl Handentnahmeart'          ,,'',Z" );
		output.Dump( "MM,AT,1, 840,1,1,,'LIFT_SAUGERGRUPPE_6'              ,,'',Z" );
		output.Dump( "MM,AT,1, 860,1,1,,'minimale Flaeche'                 ,,'mm2',Z" );
		output.Dump( "MM,AT,1, 870,1,1,,'maximale Flaeche'                 ,,'mm2',Z" );
//		output.Dump( "MM,AT,1, 880,1,1,,'Saugerrahmenverschiebung Y'       ,,'mm',Z" );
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

if (DEBUG) Msg.Display("9");
		output.Dump( "C" );
		PAUD = 0;
		PAUindx();
		output.Dump( "ZA,DA,"+PAUD );
		Fpaud = PAUD ;
		PAUD = 1;
		PAUTable();
//		String partcups = Registry.StringGet(reg_folder,"PartCups");

//		output.Dump( "DA,'PAU-" + PAUD + "',0.0,0.0,0.0,0.000,0.000,10.000,0,0,0,0,0,0,0,0,0,0,0,1,1,0,3," );
//		output.Dump( "*  520.000,2,102.450,0.000,3.000,20," +  partcups  + ",100.00,100.00," );
//		output.Dump( "*  50.00,50.00,1,0,0,0,1,0,0,0,1,0,1.6,1.6,' ',' ',0,'',0,0,0,0,0,0,0,0,0," );
//		output.Dump( "*  0,0,0,-97.450,30.075,'',''" );

//		PAUD = 0;



		output.Dump( "C" );
		output.Dump( "ENDE_PART_UNLOAD" );




		output.Dump( "C");

		output.Dump( "BEGIN_SHEET_REPOSIT");
		output.Dump( "C");
		output.Dump( "ZA,MM,11");
		output.Dump( "MM,AT,1,  10,1,1,,'Tabellenidentifikator'            ,,'',T");
		output.Dump( "MM,AT,1,  20,1,1,,'Nachsetzweg X'                    ,,'mm',Z");
		output.Dump( "MM,AT,1,  30,1,1,,'Nachsetzweg Y'                    ,,'mm',Z");
		output.Dump( "MM,AT,1,  40,1,1,,'Nachsetzvorschub'                 ,,'m/min',Z");
		output.Dump( "MM,AT,1,  50,1,1,,'Verrechnung Multitoolversatz'     ,,'Bool',Z");
		output.Dump( "MM,AT,1,  60,1,1,,'Nachsetzart'                      ,,'',Z");
		output.Dump( "MM,AT,1,  70,1,1,,'TRUMPF-Kennung'                   ,,'',Z");
		output.Dump( "MM,AT,1, 100,1,1,,'Stanzkopflage Offset'              ,,'mm',Z");
//		output.Dump( "MM,AT,1, 850,1,1,,'Pratzensensoren ausblenden'        ,,'',Z");
		output.Dump( "MM,AT,1, 860,1,1,,'Verschiebung aktivieren'           ,,'Bool',Z");
		output.Dump( "MM,AT,1, 870,1,1,,'Klemmposition X'                   ,,'mm',Z");
		output.Dump( "MM,AT,1, 880,1,1,,'Klemmposition Y'                   ,,'mm',Z");

		output.Dump( "C");
		RPOTable();

		output.Dump( "C");
		output.Dump( "ENDE_SHEET_REPOSIT");


/*
// removed 2-27-2019 do not know if it is needed.
			if(isLaserTool )
			{
				output.Dump( "BEGIN_LTT_STAMM");
				output.Dump( "C");
				output.Dump( "ZA,MM,4");
				output.Dump( "MM,AT,1,  10,1,1,,'Tabellenidentifikator'             ,,'',T");
				output.Dump( "MM,AT,1, 890,1,1,,'ABDA Laserleistung'                ,,'W',Z");
				output.Dump( "MM,AT,1, 900,1,1,,'ABDA Tastfrequenz'                 ,,'Hz',Z");
				output.Dump( "MM,AT,1, 910,1,1,,'ABDA Geschwindigkeit'              ,,'m/min',Z");
				output.Dump( "ZA,DA,1");
				output.Dump( "DA,'" + LaserTable() +"',99,499,54");
				output.Dump( "C");
				output.Dump( "ENDE_LTT_STAMM");
				output.Dump( "C");
				output.Dump( "BEGIN_LTT_CALLS");
				output.Dump( "C");
				output.Dump( "ZA,MM,1");
				output.Dump( "MM,AT,1,  10,1,1,,'Tabellenidentifikator'             ,,'',T");
				output.Dump( "C");
				output.Dump( "ZA,DA,1");
				output.Dump( "DA,'" + LaserTable() +"'");
				output.Dump( "C");
				output.Dump( "ENDE_LTT_CALLS");
				output.Dump( "C");
			}
*/
		output.Dump( "C" );
		output.Dump( "BEGIN_LTT_CALLS" );
		output.Dump( "C" );
		output.Dump( "ZA,MM,1" );
		output.Dump( "MM,AT,1,   10,1,1,,'Tabellenidentifikator'          ,,,T" );
		output.Dump( "C" );
		output.Dump( "ZA,DA,1" );
		output.Dump( "DA,'" + LaserTable() + "'" );
		output.Dump( "C" );
		output.Dump( "ENDE_LTT_CALLS" );
		output.Dump( "C" );
		output.Dump( "BEGIN_WZG_STAMM");
		output.Dump( "C");
		output.Dump( "ZA,MM,75");
		output.Dump( "MM,AT,1,  10,1,1,,'Maschine'                          ,,'',T");
		output.Dump( "MM,AT,1,  20,1,1,,'Identnummer'                       ,,'',T");
		output.Dump( "MM,AT,1,  30,1,1,,'Duplonummer'                       ,,'',Z");
		output.Dump( "MM,AT,1,  40,1,1,,'Stempelnummer'                     ,,'',Z");
		output.Dump( "MM,AT,1,  50,1,1,,'Magazinplatz'                      ,,'',Z");
		output.Dump( "MM,AT,1,  60,1,1,,'Werkzeugort'                       ,,'',Z");
		output.Dump( "MM,AT,1,  70,1,1,,'Index'                             ,,'',Z");
		output.Dump( "MM,AT,1,  80,1,1,,'Werkzeugtyp'                       ,,'',Z");
		output.Dump( "MM,AT,1,  90,1,1,,'Whispertool'                       ,,'',Z");
		output.Dump( "MM,AT,1, 100,1,1,,'MultiTool'                         ,,'',Z");
		output.Dump( "MM,AT,1, 110,1,1,,'Sperrkennung'                      ,,'',Z");
		output.Dump( "MM,AT,1, 120,1,1,,'Prioritaet'                        ,,'',Z");
		output.Dump( "MM,AT,1, 130,1,1,,'Bemerkung'                         ,,'',T");
		output.Dump( "MM,AT,1, 140,1,1,,'GEWIRO-Umdrehung'                  ,,'1/min',Z");
		output.Dump( "MM,AT,1, 150,1,1,,'GEWIRO-rechts-links'               ,,'',Z");
		output.Dump( "MM,AT,1, 160,1,1,,'Rotation'                          ,,'',Z");
		output.Dump( "MM,AT,1, 170,1,1,,'Einbauwinkellage'                  ,,'',Z");
		output.Dump( "MM,AT,1, 180,1,1,,'Werkzeugmass 1'                    ,,'mm',Z");
		output.Dump( "MM,AT,1, 190,1,1,,'Werkzeugmass 2'                    ,,'mm',Z");
		output.Dump( "MM,AT,1, 200,1,1,,'Werkzeugmass 3'                    ,,'mm',Z");
		output.Dump( "MM,AT,1, 210,1,1,,'Werkzeugmass 4'                    ,,'mm',Z");
		output.Dump( "MM,AT,1, 220,1,1,,'Werkzeugmass 5'                    ,,'mm',Z");
		output.Dump( "MM,AT,1, 230,1,1,,'Werkzeugmass 6'                    ,,'mm',Z");
		output.Dump( "MM,AT,1, 240,1,1,,'Vorschub min'                      ,,'m/min',Z");
		output.Dump( "MM,AT,1, 250,1,1,,'Vorschub max'                      ,,'m/min',Z");
		output.Dump( "MM,AT,1, 260,1,1,,'Vorschub res'                      ,,'m/min',Z");
		output.Dump( "MM,AT,1, 270,1,1,,'Hubzahl min'                       ,,'',Z");
		output.Dump( "MM,AT,1, 280,1,1,,'Hubzahl max'                       ,,'',Z");
		output.Dump( "MM,AT,1, 290,1,1,,'Hubzahl ist'                       ,,'',Z");
		output.Dump( "MM,AT,1, 300,1,1,,'Zeichnungsname'                    ,,'',T");
		output.Dump( "MM,AT,1, 310,1,1,,'Niederhaltertyp'                   ,,'',Z");
		output.Dump( "MM,AT,1, 320,1,1,,'OT-Lage Blechdicke 0.0'            ,,'mm',Z");
		output.Dump( "MM,AT,1, 330,1,1,,'TRUMPF-Kennung'                    ,,'',Z");
		output.Dump( "MM,AT,1, 340,1,1,,'Blechdicke'                        ,,'mm',Z");
		output.Dump( "MM,AT,1, 350,1,1,,'Blechdickentoleranz'               ,,'mm',Z");
		output.Dump( "MM,AT,1, 360,1,1,,'Nachschleiflaenge'                 ,,'mm',Z");
		output.Dump( "MM,AT,1, 370,1,1,,'Langes Werkzeug'                   ,,'mm',Z");
		output.Dump( "MM,AT,1, 380,1,1,,'MT-Nullpunktversatz-X'             ,,'mm',Z");
		output.Dump( "MM,AT,1, 390,1,1,,'MT-Nullpunktversatz-Y'             ,,'mm',Z");
		output.Dump( "MM,AT,1, 430,1,1,,'Werkzeugmass 7'                    ,,'mm',Z");
		output.Dump( "MM,AT,1, 440,1,1,,'Werkzeugmass 8'                    ,,'mm',Z");
		output.Dump( "MM,AT,1, 450,1,1,,'Werkzeugmass 9'                    ,,'mm',Z");
		output.Dump( "MM,AT,1, 460,1,1,,'Werkzeugmass 10'                   ,,'mm',Z");
		output.Dump( "MM,AT,1, 490,1,1,,'Hardware Qualification'            ,,'',Z");
		output.Dump( "MM,AT,1, 510,1,1,,'Data Source'                       ,,'',Z");
		output.Dump( "MM,AT,1, 520,1,1,,'Customer Remark1'                  ,,'',T");
		output.Dump( "MM,AT,1, 590,1,1,,'Tool Group Type'                   ,,'',Z");
		output.Dump( "MM,AT,1, 600,1,1,,'Tool Contour Length'               ,,'mm',Z");
		output.Dump( "MM,AT,1, 610,1,1,,'Tool Contour Width'                ,,'mm',Z");
		output.Dump( "MM,AT,1, 620,1,1,,'Tool Diameter'                     ,,'mm',Z");
		output.Dump( "MM,AT,1, 630,1,1,,'Tool Corner Radius'                ,,'mm',Z");
		output.Dump( "MM,AT,1, 640,1,1,,'Tool Angle'                        ,,'deg',Z");
		output.Dump( "MM,AT,1, 650,1,1,,'Immersion Depth'                   ,,'mm',Z");
		output.Dump( "MM,AT,1, 660,1,1,,'Tool Web Thickness 1'              ,,'mm',Z");
		output.Dump( "MM,AT,1, 670,1,1,,'Tool Web Thickness 2'              ,,'mm',Z");
		output.Dump( "MM,AT,1, 680,1,1,,'Cutting Edge Radius 1'             ,,'mm',Z");
		output.Dump( "MM,AT,1, 690,1,1,,'Cutting Edge Radius 2'             ,,'mm',Z");
		output.Dump( "MM,AT,1, 700,1,1,,'Cutting Edge Radius 3'             ,,'mm',Z");
		output.Dump( "MM,AT,1, 710,1,1,,'Cutting Edge Radius 4'             ,,'mm',Z");
		output.Dump( "MM,AT,1, 720,1,1,,'Interspace 1'                      ,,'mm',Z");
		output.Dump( "MM,AT,1, 730,1,1,,'Interspace 2'                      ,,'mm',Z");
		output.Dump( "MM,AT,1, 740,1,1,,'Interspace 3'                      ,,'mm',Z");
		output.Dump( "MM,AT,1, 750,1,1,,'Interspace 4'                      ,,'mm',Z");
		output.Dump( "MM,AT,1, 760,1,1,,'Offset Angle'                      ,,'deg',Z");
		output.Dump( "MM,AT,1, 770,1,1,,'Forming Result Height'             ,,'mm',Z");
		output.Dump( "MM,AT,1, 780,1,1,,'Tool Level Forming'                ,,'mm',Z");
		output.Dump( "MM,AT,1, 790,1,1,,'Die Thickness'                     ,,'mm',Z");
		output.Dump( "MM,AT,1, 800,1,1,,'Tool Model'                        ,,'',Z");
		output.Dump( "MM,AT,1, 810,1,1,,'Core Hole Diameter'                ,,'mm',Z");
		output.Dump( "MM,AT,1, 820,1,1,,'Thread Lead'                       ,,'mm',Z");
		output.Dump( "MM,AT,1, 830,1,1,,'Rotating Direction'                ,,'',Z");
		output.Dump( "MM,AT,1, 840,1,1,,'Flag Crest Of Thread'              ,,'',Z");
		output.Dump( "MM,AT,1, 850,1,1,,'Transmission'                      ,,'',Z");
		output.Dump( "MM,AT,1,1010,1,1,,'ChamferHeight'                     ,,'mm',Z");
		output.Dump( "MM,AT,1,1060,1,1,,'GeometryType'                      ,,'',Z");


		output.Dump( "C");

if (DEBUG) Msg.Display("10");
		toolno = toolInfo.size() - laserMinus;

		output.Dump( "ZA,DA," + toolno);
//		tdbpath = null;
//
//		tdbpath = "V:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Database\\TruMatic6000.mdb";
//		Msg.Display("Bogus");
//		tdbFile = null;
//		tdbFile= new File( tdbpath);

//		Msg.Display( "path-----------------" + tdbpath);
//		Msg.Display( "udp-" + udp);

if (DEBUG) Msg.Display("11");
		if(tdbFile.exists())
		{
			if (DEBUG) Msg.Display("12");
			if (DEBUG) Msg.Display("tbdpath " + tdbpath + "Was found");
		//	int toolcount;
			Vector<String> wzg1 = new Vector<String>();
//			Vector<String> wzg2 = new Vector<String>();

			for (toolcount = 0; toolcount < toolno; ++toolcount)
			{
				int id = toolInfo.elementAt(toolcount);

				DbTool dbToolA = Model.ToolByStation(id);
				int mysize = dbToolA.IntGet("Station_Size");
				mstation = dbToolA.IntGet( "Secondary_Code" );
				int  muliti= dbToolA.IntGet( "Primary_Code" );
				//Msg.Display( "station size" + mysize);
				if(mstation == 0)mstation = 1;
//				AccessDb	db;
//				AccessQuery	query;
//				AccessQuery gary;
//				String		sql,garys_sql;

//				Msg.Display("multi Tool " + muliti);

//				db = AccessDb.Create();
if (DEBUG) Msg.Display("13");

				//if ( db.Open(tdbpath) )
				//GetPTT(dbName,SqlStatement, mysize, matation )
//				Msg.Display("String: " + GetPTT(SetDBFile,"SELECT * FROM [WZG2] WHERE ([ToolType]=" + mysize + ")",mstation, 1)) ;

//				if ( dbIsOpen )
//				{
//					if (DEBUG) Msg.Display("14");
//					query = AccessQuery.Create( db );
////					gary = AccessQuery.Create( db );
//					sql = "SELECT * FROM [WZG2] WHERE ([ToolType]=" + mysize + ")";
//
//					query.Execute( sql );
//
//
//					int qcount = query.Count();
////					int qindx;
//					String wzg = null;
//					int mytoolType;
//					for (qindx = 0; qindx < qcount; ++qindx)
//					{
//
//
//						query.MoveIncr( ((qindx == 0) ? 0 : 1) );
//						if(mysize == 11 )
//						{
//							wzg =  query.StrGet("30") +"," + query.StrGet("40") +"," + query.StrGet("50") + "," + query.StrGet("60") + "," + query.StrGet("70") +  ",36," + query.StrGet("90")+ "," +query.StrGet("100") + "," + query.StrGet("110") +"," + query.StrGet("120") ;
//						}
//						else
//						{
//
//							wzg =  query.StrGet("30") +"," + mstation +"," + query.StrGet("50") + "," + query.StrGet("60") + "," + query.StrGet("70") + "," + query.IntGet("ToolType")+ "," + query.StrGet("90")+ "," +muliti + "," + query.StrGet("110") +"," + query.StrGet("120") ;
//
//						}
//						wzg1.addElement(wzg);
//
//
//					}
//
//					AccessQuery.Destroy( query );
//				}
//				db.Close();
//				AccessDb.Destroy( db );

			}
//				output.Dump( "DA,'','36700000',0,1,1,0,0,36,1,1,0,0,'Large Contour',0.00,0,0,0.000,0.000,");
//				output.Dump( "* 0.000,0.000,0.000,0.000,0.000,0.000,0.000,0.000,0,0,0,'quadrat.wzg',0,0.000,");
//				output.Dump( "* 1,0.000,0.000,0.000,0,0.000,0.000,-1.000,0.000,0.000,0.000,0,0,'',1,0.000,");
//				output.Dump( "* 0.000,0.000,0.000,0.00,0.000,0.000,0.000,0.000,0.000,0.000,0.000,0.000,");
//				output.Dump( "* 0.000,0.000,0.000,0.00,0.000,0.000,0.000,0,0.000,0.000,0,0,0,0.000,-1");
			for (toolcount = 0; toolcount < toolno; ++toolcount)
			{
				if (DEBUG) Msg.Display("15");

				DbTool dbTool = Model.ToolByStation( toolInfo.elementAt(toolcount) );
				int mysize = dbTool.IntGet("Station_Size");
				int toolNo = toolInfo.elementAt(toolcount);
//				if(mysize == 11 ) toolNo = 99999999;
//				if(mysize == 11 ) countup = 1;
				if(mysize == 11 )break;
				Double Dia = dbTool.DoubleGet( "diameter"); ;
				Double	width = dbTool.DoubleGet("Width");
				Double	length = dbTool.DoubleGet("Length");
				toolDesc = dbTool.StringGet( "Description");
				if(length < 999999) Dia = length;
				if(width > 999999) width = 0.000;
				if(Dia	> 999999) Dia = 0.000;


//		output.Dump( "DA,' ','" + toolNo + "'," + wzg1.elementAt(toolcount) +",'" +toolDesc + "',0.00,0,0,0.000," + Dia + "," + width + "," + wzg2.elementAt(toolcount) );
				output.Dump( "DA,'','" + toolNo + "'," + wzg1.elementAt(toolcount) +",'" +toolDesc + "',0.00,0,0,0.000," + TD.Uncond(Dia) + "," + TD.Uncond(width) + "," );
				output.Dump( "* 0.000,0.000,0.000,0.000,0.000,0.000,0.000,0,0,0,'rechteck.wzg',0,0.000,1,");
//
				if( width > 0.0)
				{
					output.Dump( "* 0.000,0.000,0.000,0,0.000,0.000,-1.000,0.000,0.000,0.000,0,0,");
					output.Dump( "* 'TruPunch 6000',1," + TD.Uncond(Dia) + "," + TD.Uncond(width) +",0.000,0.000,0.00,0.000,0.000,0.000,0.000,");
				}
				else
				{
					output.Dump( "* 0.000,0.000,0.000,0,0.000,0.000,-1.000,0.000,0.000,0.000,0,0,");
					output.Dump( "* 'TruPunch 6000',1," + TD.Uncond(width) + "," + TD.Uncond(width) +",0.000,0.000,0.00,0.000,0.000,0.000,0.000,");
				}
				output.Dump( "* 0.000,0.000,0.000,0.000,0.000,0.000,0.000,0.00,0.000,0.000,0.000,0,0.000,");
				output.Dump( "* 0.000,0,0,0,0.000,-1");
			 }

		}
		else
		{
			Msg.Display("does not exist");
		}
		output.Dump( "C");
		output.Dump( "ENDE_WZG_STAMM");





		output.Dump( "C");
		output.Dump( "BEGIN_WZG_CALLS");
		output.Dump( "C");
		output.Dump( "ZA,MM,2");
		output.Dump( "MM,AT,1,  10,1,1,,'Werkzeugidentnummer'               ,,'',T");
		output.Dump( "MM,AT,1,  20,1,1,,'Werkzeugaufrufnummer'              ,,'',Z");
//		output.Dump( "MM,AT,1,  30,1,1,,'ToolMountName'                     ,,'',T");
		output.Dump( "C");
		toolno = toolInfo.size();
		if(isLaserTool )
		{
			output.Dump( "ZA,DA," + (toolno));
		}
		else
		{
			output.Dump( "ZA,DA," + toolno );
		}
//		if(isLaserTool)++toolno;
//		output.Dump( "ZA,DA," + toolno );
		int tindx;
		int supno = 0;
		for (tindx = 0; tindx < toolno; ++tindx)
		{
			DbTool dbTool = Model.ToolByStation( toolInfo.elementAt(tindx) );
			int mysize = dbTool.IntGet("Station_Size");
			int toolNo = toolInfo.elementAt(tindx);
//			Msg.Display("---------");
			if(mysize == 11 ) toolNo = 99999999;
//			if(isLaserTool)toolNo = 99999999;
//			if(mysize == 11 )supno = 1;
			output.Dump( "DA,'" + toolNo + "'," + (tindx + 1));
//changed 9-13-2018			if(mysize == 11 )output.Dump( "DA,'99999999'," + (tindx + 2) + ",'TMD-" + (tindx + 2) + "'");
//			if(mysize == 11 )supno = 1 ;
		}
//		if(supno == 1 )output.Dump( "DA,'99999999'," + (tindx + 1));
//		if(isLaserTool)output.Dump( "DA,'99999999'," + (tindx + 1));
		output.Dump( "C");
		output.Dump( "ENDE_WZG_CALLS");


		output.Dump( "C");
		output.Dump( "BEGIN_PARTS_IN_PROGRAM");
		output.Dump( "C");
		output.Dump( "ZA,MM,21");
		output.Dump( "MM,AT,1,  10,1,1,,'Hauptprogrammname'                 ,,'',T");
		output.Dump( "MM,AT,1,  20,1,1,,'reserviert'                        ,,'',T");
		output.Dump( "MM,AT,1,  30,1,1,,'Teil-Identnummer'                  ,,'',T");
		output.Dump( "MM,AT,1,  40,1,1,,'reserviert'                        ,,'',Z");
		output.Dump( "MM,AT,1,  50,1,1,,'Geometriefilename'                 ,,'',T");
		output.Dump( "MM,AT,1,  60,1,1,,'Anzahl'                            ,,'',Z");
		output.Dump( "MM,AT,1,  70,1,1,,'Geometriefilename (einf.Darstl)'   ,,'',T");
		output.Dump( "MM,AT,1,  80,1,1,,'Bearbeitungszeit'                  ,,'min',Z");
		output.Dump( "MM,AT,1,  90,1,1,,'Flaeche'                           ,,'mm2',Z");
		output.Dump( "MM,AT,1, 100,1,1,,'ToPs-Zeichnungskunde'              ,,'',T");
		output.Dump( "MM,AT,1, 110,1,1,,'ToPs-Teile-Nummerierung'           ,,'',T");
		output.Dump( "MM,AT,1, 120,1,1,,'ToPs-Zeichnungsname'               ,,'',T");
		output.Dump( "MM,AT,1, 130,1,1,,'Abmessung X'                       ,,'mm',Z");
		output.Dump( "MM,AT,1, 140,1,1,,'Abmessung Y'                       ,,'mm',Z");
		output.Dump( "MM,AT,1, 170,1,1,,'Verbuchungsteil'                   ,,'Bool',Z");
		output.Dump( "MM,AT,1, 180,1,1,,'Offset X (Urspr. zu Schwerpkt.)'   ,,'mm',Z");
		output.Dump( "MM,AT,1, 190,1,1,,'Offset Y (Urspr. zu Schwerpkt.)'   ,,'mm',Z");
//		output.Dump( "MM,AT,1, 220,1,1,,'Gross Area'                        ,,'mm2',Z");
//		output.Dump( "MM,AT,1, 230,1,1,,'Blechdicke_im_Stapel'              ,,'mm',Z");
		output.Dump( "MM,AT,1, 240,1,1,,'Part Type Index'                   ,,'',Z");
		output.Dump( "MM,AT,1, 250,1,1,,'AmountMirroredParts'               ,,'',Z");
		output.Dump( "MM,AT,1, 260,1,1,,'Part Angle In File'                ,,'deg',Z");
		output.Dump( "MM,AT,1, 500,1,1,,'TRUMPF-Kennung'                    ,,'',Z");
		output.Dump( "C");
		output.Dump( "ZA,DA,1");

		double area = dx * dy;


		DATable();
		//Msg.Display("howmany " + howmany + " count " + fixDA);
		if(howmany == 0)
		{
			output.Dump( "DA,'" + CNCFile()+ "','0','P2795',0,'P2795.geo',1,'P2795',0.46,743224.32,'','1',");
			output.Dump( "* ''," + TD.Uncond(dx)+ ","+ TD.Uncond(dy) + ",1," + TD.Uncond(dx/2)+ ","+ TD.Uncond(dy/2) + ",2,0,0.00,1");

		}



		drop = true;

		output.Dump( "C");
		output.Dump( "ENDE_PARTS_IN_PROGRAM");
		output.Dump( "C");
/*
		output.Dump( "BEGIN_PARTS_IN_PROGRAM_POS");
		output.Dump( "C");
		output.Dump( "ZA,MM,17");
		output.Dump( "MM,AT,1,  10,1,1,,'laufende Nummer gefertigtes Teil'  ,,'',Z");
		output.Dump( "MM,AT,1,  20,1,1,,'Hauptprogrammname'                 ,,'',T");
		output.Dump( "MM,AT,1,  30,1,1,,'Teil-Identnummer'                  ,,'',T");
		output.Dump( "MM,AT,1,  60,1,1,,'Position X-Koordinate'             ,,'mm',Z");
		output.Dump( "MM,AT,1,  70,1,1,,'Position Y-Koordinate'             ,,'mm',Z");
		output.Dump( "MM,AT,1,  80,1,1,,'Abmessung in X'                    ,,'mm',Z");
		output.Dump( "MM,AT,1,  90,1,1,,'Abmessung in Y'                    ,,'mm',Z");
		output.Dump( "MM,AT,1, 100,1,1,,'Winkellage'                        ,,'deg',Z");
		output.Dump( "MM,AT,1, 150,1,1,,'X-Koordinate Schwerpunkt'          ,,'mm',Z");
		output.Dump( "MM,AT,1, 160,1,1,,'Y-Koordinate Schwerpunkt'          ,,'mm',Z");
		output.Dump( "MM,AT,1, 170,1,1,,'Name der Entladetabelle'               ,,'',T");
		output.Dump( "MM,AT,1, 180,1,1,,'Typ der Entladetabelle'                ,,'',T");
		output.Dump( "MM,AT,1, 240,1,1,,'Klassifizierung'                   ,,'',Z");
		output.Dump( "MM,AT,1, 250,1,1,,'reserviert'                        ,,'',T");;
		output.Dump( "MM,AT,1, 320,1,1,,'Part Type Index'                   ,,'',Z");
		output.Dump( "MM,AT,1, 330,1,1,,'Mirrored At Y'                     ,,'Bool',Z");
		output.Dump( "MM,AT,1, 500,1,1,,'TRUMPF-Kennung'                    ,,'',Z");
		output.Dump( "C");
//		output.Dump( "ZA,DA,2");
		PAUindx();
		output.Dump( "ZA,DA,"+(PAUD-1) );
		Fpaud = PAUD ;
		PAUD = 1;

		PartUnload();

		PAUD = 1;
		output.Dump( "C");
		output.Dump( "ENDE_PARTS_IN_PROGRAM_POS");
		output.Dump( "C");
*/

		if (DEBUG) Msg.Display("16");
		doDrop = true;
//ZA,DA,2
//DA,1,'Rittal_test_1','@GRID_1',0.00,0.00,1219.20,609.60,0.00,609.60,304.80,1,1,
//* '','',5,'',1,'MUNL-1',1,0,1
//DA,2,'Rittal_test_1','P2795',0.00,0.00,1219.20,609.60,0.00,609.60,304.80,1,0,
//* '','',1,'1',1,'MUNL-1',2,0,1
//C
//ENDE_PARTS_IN_PROGRAM_POS


//		output.Dump( "BEGIN_CONSUMPTION_TIMES");
//		output.Dump( "C");
//		output.Dump( "ENDE_CONSUMPTION_TIMES");
//		output.Dump( "C");

		output.Dump( "C");

		output.Dump( "BEGIN_PROGRAMM");
		output.Dump( "C");
		output.Dump( "ZA,MM,7");
		output.Dump( "MM,AT,1,  10,1,1,,'Programmnummer'                    ,,'',T");
		output.Dump( "MM,AT,1,  20,1,1,,'Programmtyp'                       ,,'',T");
		output.Dump( "MM,AT,1,  30,1,1,,'Bemerkung'                         ,,'',T");
		output.Dump( "MM,AT,1,  40,1,1,,'Bearbeitungszeit'                  ,,'min',Z");
		output.Dump( "MM,AT,1,  50,1,1,,'Dateityp'                          ,,'',T");
		output.Dump( "MM,AT,1,  60,1,1,,'IncreasingRecordNumberFlag'        ,,'Bool',Z");
		output.Dump( "MM,AT,1,  70,1,1,,'PartTypeIndex'                     ,,'',Z");
		output.Dump( "C");
		output.Dump( "ZA,DA,1");
		output.Dump( "DA,'" + CNCFile() + "','HP','" + CNCFile() + "',1.10,'LST',1,0");
		output.Dump( "START_TEXT");
		CondOutput( "MSG(\"MAIN PROGRAMME NUMBER," + CNCFile() + "\")");
		CondOutput( "MSG(\"DIMENSION OF SHEET: "
					+ CT.Uncond(dz) + " X " + CT.Uncond(dx) + " X " + CT.Uncond(dy)+"\")");
		CondOutput( "MSG(\"MATERIAL ID:" + MatName() + "\")");

//		db.Close();
//		AccessDb.Destroy( db );


		clfile.Rewind();
		if (DEBUG) Msg.Display("17");

	}

	private void ClampCheck( double xe )
	{
		double clamp =0.0;
		clamp = 0-m_xLoad;

//		myrepoLocation = myrepoLocation * -1;

//Msg.Display( " RepoLocation second"  + clrepo);
//		Msg.Display( " Clamp1 position "  + clamp1);
//		Msg.Display( " Clamp2 position "  + clamp2);
//		Msg.Display( " Clamp3 position "  + clamp3);
		int myzone = 1;
		double mycl1max = -100 + (clamp1 * 130) + clrepo + clamp;
		double mycl1min = -300 + (clamp1 * 130) + clrepo + clamp;
		double mycl2max = -100 + (clamp2 * 130) + clrepo + clamp;
		double mycl2min = -300 + (clamp2 * 130) + clrepo + clamp ;
		double mycl3max = -100 + (clamp3 * 130) + clrepo + clamp;
		double mycl3min = -300 + (clamp3 * 130) + clrepo + clamp;

//Msg.Display( " clamp max "  + mycl1max);
//Msg.Display( " clamp min "  + mycl1min);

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
//Msg.Display( " MyRepo " + clrepo);

	}

	private void ClampCheckMu( double xe )
	{
//		myrepoLocation = myrepoLocation * -1;
//Msg.Display( " MyRepo " + clrepo);
		int myzone = 1;
		double clamp =0.0;
		clamp = 0- m_xLoad;
//		myrepoLocation = 0 - myrepoLocation;
//		myrepoLocation = + clamp;
		double mycl1max = -77 + (clamp1 * 130) + clrepo + clamp;
		double mycl1min = -323 + (clamp1 * 130) + clrepo + clamp;
		double mycl2max = -77 + (clamp2 * 130) + clrepo + clamp;
		double mycl2min = -323 + (clamp2 * 130) + clrepo + clamp;
		double mycl3max = -77 + (clamp3 * 130) + clrepo + clamp;
		double mycl3min = -323 + (clamp3 * 130) + clrepo + clamp;


		if(myrepoLocation != 0)
		{
			myzone = 2;
		}
		if(xe < mycl1max & xe > mycl1min)
		{
			Msg.Display( " Multi Punch under clamp - 1 - or impossible move X location:" + xe  +"----" + mycl1max);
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

	private void ClampSafe( DbEntity dbEntity )
	{
//		myrepoLocation = myrepoLocation * -1;
//Msg.Display( " MyRepo " + clrepo);
		DbCurve	dbCurve;
		dbCurve = DbCurve.DbCurve( dbEntity );
		Point LinePS = dbCurve.StartPt();
		Point LinePE = dbCurve.EndPt();
		int myzone = 1;
		double clamp = 0 - m_xLoad;
		clamp = clamp - 110;

		double xr, xl, xm, yt;
		int toolNo = dbEntity.Tool().IntGet( "NC_Code_Number");
		boolean coll1 = false;
		boolean coll2 = false;
		boolean coll3 = false;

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
		if(toolNo > 36700000 || toolNo == 5001)
		{
			xr = 92;
			xl = 180;
			xm = 92;
			yt = 72;
		}

m_clamp[1].Set(
				(clamp1 * 130) + clrepo + clamp, -10,
				((clamp1 * 130) + clrepo + clamp)-xr,
				(-10),  // - width),
				(clamp1 * 130) + clrepo + clamp+ xm,
				(yt) );  // - width) );
	 coll1 = m_clamp[1].Collision(LinePS, LinePE, 0.0);

m_clamp[1].Set(
				(clamp2 * 130) + clrepo + clamp, -10,
				((clamp2 * 130) + clrepo + clamp) -xr,
				-10,
				((clamp2 * 130) + clrepo) + clamp + xm,
				yt );
	 coll2 = m_clamp[1].Collision(LinePS, LinePE, 0.0);

m_clamp[1].Set(
				((clamp3 * 130) + clrepo + clamp), -10,
				((clamp3 * 130) + clrepo + clamp)-xr,
				(-10),
				(clamp3 * 130) + clrepo + clamp + xm,
				(yt) );
	 coll3 = m_clamp[1].Collision(LinePS, LinePE, 0.0);

//Msg.Display( " RepoLocation "  + clamp);
		if(LinePE.Y()< 72 | LinePS.Y()< 72)
		{

			if(myrepoLocation != 0)
			{
				myzone = 2;
			}
			if(coll1)
			{
//				Msg.Display( " Punch under clamp - 1 - or impossible move X location:" + LinePS.X());
//	Msg.Display( " MyNumber " + ((clamp1 * 130) + clrepo + clamp));
			}
			if(coll2)
			{
//				Msg.Display( " Punch under clamp - 2 - or impossible move X location:"+ LinePS.X());
//	Msg.Display( " MyNumber 1 " + ((clamp2 * 130) + clrepo + clamp));
//	Msg.Display( " MyNumber 2 " + (((clamp2 * 130) + clrepo + clamp)+xr));
//	Msg.Display( " MyNumber  3 " + (((clamp2 * 130) + clrepo + clamp)+xm));
//	Msg.Display( " MyNumber 4 " + clrepo + "----" + clamp);
			}
			if(coll3)
			{
//				Msg.Display( " Punch under clamp - 3 - or impossible move X location:"+ LinePS.X());
//	Msg.Display( " MyNumber " + ((clamp3 * 130) + clrepo + clamp));
			}
		}
	}

	private void Finalize()
	{
		clfile = null;
		output = null;
	}




	private void ToolInfo()
	{
		int [] toolNums;
		int NoOfTools, toolindx;
		int toolNo;
		toolNums = new int[50];
		NoOfTools = 0;

//		clfile.StatePush();
				try
				{

					while ( !clfile.AtEnd() )
					{
						clfile.Read();
						if (clfile.RecType() == Clfile.eToolChangeEnd)
						{
						    toolNo = clfile.Int("NC_Code_Number");
						    if(toolNo == 36700005)toolNo = 36700001;
						    if(toolNo == 36700004)toolNo = 36700001;
						    if(toolNo == 36700002)toolNo = 36700001;
//			if(toolNo == 36700001)break;
//			Msg.Display("we are here" + toolNo);
						    for (toolindx = 0; toolindx < NoOfTools; ++ toolindx)
						    {
						    	if (toolNums[toolindx] == toolNo)
						    		break;
						    }

						    if (toolindx >= NoOfTools)
						    {
						    	toolNums[NoOfTools] = toolNo;
						    	++NoOfTools;


								DbTool dbToolA = Model.ToolByStation(toolNo);
								int mysize = dbToolA.IntGet("Station_Size");
								if (mysize == 11) isLaserTool = true;
							    String toolWGZ = "DA," + toolNo + "," + NoOfTools;
								WZGinfo.addElement(toolWGZ);
								toolInfo.addElement(toolNo);
						    }
						}
					}

				}
				catch (Exception e)
				{
					ExceptionPrinter.StackTracePrint( e );
				}
		laserMinus = 1;
//		clfile.StatePop();
//Msg.Display("islasertool" + isLaserTool);
	}






	private String ToolDesc()
	{
		toolDesc = "";
		String sval = clfile.Str( "Description" ).toUpperCase();
		if (sval.length() > 0)
			toolDesc = sval;
		return toolDesc;
	}

	private void StartProgram()
	{
//		count = p.size();
//		Msg.Display( "pcA----" + count );
//		PartInfo();
//		output.Dump( "BEGIN_PROGRAMM");
//		output.Dump( "C");
//		output.Dump( "ZA,MM,7");
//		output.Dump( "MM,AT,1,  10,1,1,,'Program Nummer'                   ,,'',T");
//		output.Dump( "MM,AT,1,  20,1,1,,'Program Type'                      ,,'',T");
//		output.Dump( "MM,AT,1,  30,1,1,,'Comments'                        ,,'',T");
//		output.Dump( "MM,AT,1,  40,1,1,,'Machine Time'                 ,,'min',Z");
//		output.Dump( "MM,AT,1,  50,1,1,,'Dateityp'                              ,,'',T");
//		output.Dump( "MM,AT,1,  60,1,1,,'IncreasingRecordNumberFlag'            ,,'Bool',Z");
//		output.Dump( "MM,AT,1,  70,1,1,,'PartTypeIndex'                         ,,'',Z");
//		output.Dump( "C");
//		output.Dump( "ZA,DA,1");
//		output.Dump( "DA,'" + CNCFile() + "','HP','OTTENWELLER 1188668',1.10,'LST',1,0");
//		output.Dump( "START_TEXT");
		CondOutput( " MSG( \"MAIN PROGRAMME NUMBER," + CNCFile() + "\" )");
		CondOutput( " MSG( \"DIMENSION OF SHEET: "
					+ CT.Uncond(dz) + " X " + CT.Uncond(dx) + " X " + CT.Uncond(dy)
					+ " MATERIAL ID: -0.0000\" )");
		CondOutput( "TRAILON(C2,C1)");
		CondOutput( "G71F108167");
		CondOutput( "G01");
		CondOutput( "TC_SUCTION_OFF");
		CondOutput( "TC_CLAMP_CYC");
		CondOutput( "TC_TOOL_LUBE_ON(2)");
		CondOutput( "TC_SHEET_TECH(\"SHT-1\")");
		CondOutput( "TC_POS_LEVEL(20)");
		CondOutput( "TC_PREPARE_SHEET_LOAD(\"SHL-1\")");
		CondOutput( "TC_TECHNO_MODE(2)");
		CondOutput( ";GOTOF ENTRY_LASER");
//		CondOutput( "MSG(\"ZERO POINT 256.136 0\")");
		CondOutput( "MSG(\"LOAD SHEET\")");
//		CondOutput( "TC_SHEET_LOAD(\"SHL-1\")");
//		CondOutput( ";TC_TECHNO_MODE(2)");
		CondOutput( ";TC_TECHNO_MODE(1)");
		CondOutput( ";GOTOF ENTRY_PUNCH");
 //		CondOutput( " TC_PREPARE_UNLOAD(\"1\")");
		CondOutput( " TC_TOOL_POSITION(CHANGE)");
		if(m_xLoad != 0.0)
		{
			CondOutput( " TRANS(X" + FD.Uncond( m_xLoad) + ",Y0.000)");
		}


	}





	private void EndProgram()
	{
		String reg_folder = Registry.REGROOT + "\\Customizations\\";
//		DbTool dbTool = clfile.Entity().Tool();
		int type = clfile.Int( "Type_ID");
		int doff = clfile.Int("Doff");
		int toolType = m_currTool.IntGet("Type_ID");
		int TrumpfType = m_currTool.IntGet("Station_Size");
		if (DEBUG) output.Dump( "====>EndProgram()");

		CondOutput(NIBBLE.Cond(0));
		if(TrumpfType == 5)		CondOutput(TAP.Cond(0));
//		CondOutput(PUNCH.Cond(0));
		CondOutput(PUNCH.Cond(0));
//		CondOutput(BEAD.Cond(0));
		if(TrumpfType == 28)		CondOutput(BEND.Cond(0));
		if(TrumpfType == 33)		CondOutput(MARK.Cond(0));
		if(TrumpfType == 37)		CondOutput(WHEEL.Cond(0));
//		if(toolType == 26)output.Dump( WHEEL.Cond(0) );
//		Msg.Display("tooltype" + toolType);
//output.Dump( "====>EndProgram()" + MULTISHEAR.Cond(1) );

			if(TrumpfType == 11 )
			{
				CondOutput( LASER.Uncond(0) + "(2)");
			}


		if(doff == 27)
		{
			CondOutput(MULTISHEAR.Cond(0));
		}
//		CondOutput( " TC_TOOL_POSITION(TOP)");
		//CondOutput( " PRESSERFOOT_OFF");
		//CondOutput( " TC_TECHNO_MODE(1)");
//		CondOutput( " TC_SUCTION_OFF");
		if (rpo > 0)
		{
//			CondOutput( " TRANS X0.0 Y0.0");
		}
		m_time += l_time;
//		double GripX = Model.DoubleGet( "cg.GripHoldX" );
		CondOutput( " MSG(\"PREPARE LOADING WITH SHEETMASTER\")");
		CondOutput( " TC_PREPARE_SHEET_LOAD(\"SHL-1\")");
		CondOutput( " TC_LASER_OFF(2)");
		CondOutput( " TC_TECHNO_MODE(1)");
		CondOutput( ";ENTRY_PUNCH:");
		CondOutput( " TC_TOOL_POSITION(CHANGE_ALL)" );
//		CondOutput( " MSG(\"" + nextToolNo + "  " + toolDesc + "\")");
		CondOutput( " TC_TOOL_NO (\"" + FirstTool + "\")");
		CondOutput( " TC_TOOL_CHANGE" );
		CondOutput( " TC_TOOL_TECH(\"PTT-1\")");// hard coded and may cause problems
		CondOutput( " G01" );
		CondOutput( " G53 X" + Registry.DoubleGet(reg_folder,"HoldDownX") + " Y" + Registry.DoubleGet(reg_folder,"HoldDownY"));
		CondOutput( " TC_SHEET_REPOSIT(\"RPO-1\")" );
		CondOutput( " TC_SUCTION_OFF" );
		CondOutput( " TC_SOFTPUNCH_OFF" );
		CondOutput( " TC_TOOL_POSITION(TOP)" );


		//CondOutput( " GOTOB STARTUP");
		CondOutput( ";(Approach safe position because of support tables)");
		CondOutput( "Y390.0");
		CondOutput( "X2467.0");	// may need to add trans move
//		CondOutput( "TC_SHEET_TECH(\"SHT-1\")");
//		CondOutput( "TC_PREPARE_SHEET_LOAD(\"SHL-1\")");
//		CondOutput( "TC_SHEET_LOAD(\"SHL-1\")");
		CondOutput( "TC_TECHNO_MODE(1)");
		CondOutput( "TC_TOOL_POSITION(TOP)");

		CondOutput( "TC_SHEET_UNLOAD(\"SHU-1\")" );
//		CondOutput( "TC_UNLOAD(\""+ (mydrop+1) +"\")");
		CondOutput( "M30");
		output.Dump( "STOP_TEXT");
		output.Dump( "ENDE_PROGRAMM");
		output.Dump( "ED");
		Msg.Display( "Cycle time: " + CT.Uncond(m_time + 0.0)  );
		Model.DoubleSet("CycleTime", m_time - .6);
//		Model.DoubleSet("CycleTime", 0.46);

//		Msg.Diagnostic( "End Punch: " + m_time );
//		if(seqtool != seqtlno)Msg.Display( "--------------Sequence------------------");
//		if(seqtool != seqtlno)Msg.Display( "-----------Is-----------");
//		if(seqtool != seqtlno)Msg.Display( "------------Broken------------Tool Changes:" + seqtool + " Tools used:" + seqtlno );
	}

	private void ToolChange()
	{
		DbTool dbTool;
		++seqtool;
		int indx, myindx, mysize;
		int nextToolType;
		int nextToolNo, toolNo;
		int	doff= clfile.Int("Doff");
		double dz = Model.DoubleGet("Thickness");
		m_engaged = false;//3/31/2008
		dbTool = clfile.Entity().Tool();
		toolDesc = dbTool.StringGet( "Description");
		toolNo = clfile.Int("NC_Code_Number");
		m_time += TOOL_CHANGE_TIME;
		nextToolNo = dbTool.IntGet("NC_Code_Number");
		int TrumpfType = dbTool.IntGet("Station_Size");

		if(nextToolNo == 1010)
		{
			Msg.Display( " This program is using a down acting center punch" );
		}

		int req = dbTool.IntGet("Reqd_Station_Size");//type of cutting Lg, Md, Sm
		req = req/100;
//		Msg.Display( "seq tool : " + seqtool);
//		AccessDb	db;
		AccessQuery	query = null;
		String		sql;
		//String tdbpath = "V:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Database\\TruMatic6000.mdb";



		int [] toolNums;
		int count, m_count;

		DbEntity dbEntity = clfile.Entity( );
// removed below to test
		CondOutput(NIBBLE.Cond(0));
		CondOutput(TAP.Cond(0));
		CondOutput(PUNCH.Cond(0));
//		CondOutput(BEND.Cond(0));
//		CondOutput(WHEEL.Cond(0));
		CondOutput(MARK.Cond(0));
		if(l_type == 28 )
		{
			CondOutput(BEND.Uncond(0));
		}
		if(l_type == 11)
		{
			CondOutput( LASER.Uncond(0) + "(2)");
//			CondOutput( " TC_TECHNO_MODE(1)");
		}
		if(sett == 1)
		{
			CondOutput(MULTISHEAR.Cond(0));
			sett = 0;
		}
		if(FormTool == 1 )
		{
			CondOutput( "TC_TOOL_HEIGHT(CHANGE_ALL)");
		}
		if(TrumpfType == 13||TrumpfType == 28 )
		{
			FormTool = 1;
		}
		else
		{
			FormTool = 0;
		}

		boolean isPressureFoot = (dbEntity.IntGet("PressureFoot") == 1);
		X.Set(48);
		Y.Set(0);
		C.Set(600);

		l_type = TrumpfType;
		if (DEBUG) output.Dump( "====>ToolChange()");

//		Msg.Display( "type: " + TrumpfType);
		if (TrumpfType == 1||TrumpfType == 3||TrumpfType == 4||TrumpfType == 8||TrumpfType == 9 )
		{
//		CondOutput( "TC_SHEET_LOAD(\"SHL-1\")"); MME NUMBER," + CNCFile() + "\")");
			CondOutput( " TC_TECHNO_MODE(1)");
			CondOutput( ";ENTRY_PUNCH:");
			CondOutput( " TC_TOOL_POSITION(CHANGE_ALL)" );
			CondOutput( " MSG(\"" + nextToolNo + "  " + toolDesc + "\")");
			CondOutput( " TC_TOOL_NO (\"" + nextToolNo + "\")");
			CondOutput( " TC_TOOL_CHANGE" );
			CondOutput( " TC_SUCTION_ON");
			if(seqtool == 1)FirstTool = nextToolNo;
			if ( isPressureFoot == true)
			{
				CondOutput( " PRESSERFOOT_ON");

			}

			isPressureFoot = false;
			LastTool = nextToolNo;
			HeadTool = nextToolNo;
			LaserTool = 0;
		}

		if (TrumpfType == 10||TrumpfType == 13 ||TrumpfType == 33 ||TrumpfType == 5 ||TrumpfType == 24 )
		{
			CondOutput( " TC_TECHNO_MODE(1)");
			CondOutput( ";ENTRY_PUNCH: ;");
			CondOutput( " MSG(" + nextToolNo + "  " + toolDesc + ")");
			CondOutput( " TC_TOOL_POSITION(CHANGE_ALL)" );
			CondOutput( " TC_TOOL_NO (\"" + nextToolNo + "\")");
			CondOutput( " TC_TOOL_CHANGE" );
			CondOutput( " PRESSERFOOT_OFF");
			CondOutput( " TC_SUCTION_OFF");
			LaserTool = 0;
		}
		if (TrumpfType == 28 )
		{
			CondOutput( " TC_TECHNO_MODE(1)");
			CondOutput( ";ENTRY_PUNCH: ;");
			CondOutput( " MSG(" + nextToolNo + "  " + toolDesc + ")");

			CondOutput( " TC_SUCTION_OFF");
			LaserTool = 0;
		}
		if (TrumpfType == 11)
		{
			if(LaserTool ==0)CondOutput( ";ENTRY_LASER: ;");
			if(LaserTool ==0)CondOutput(PUNCH.Cond(0));
			nextToolNo = nextToolNo - req;
//			if(LaserTool ==0)CondOutput( " MSG(" + HeadTool+ "  " + toolDesc + ")");
//			if(LaserTool ==0)CondOutput( " TC_TOOL_LOAD (\"" + HeadTool + "\",\"PTT-" + HeadPTT + "\")");
			LaserTable();
			if(LaserTool ==0)CondOutput( " TC_PREPARE_LASER_ON(\"" + tbl + "\",10," + req + "00)");
			GRESET.Uncond();
			if(LaserTool ==0)CondOutput( " TC_TECHNO_MODE(2)");
			if(LaserTool ==0)CondOutput( " TC_POS_LEVEL(20)");
			CondOutput( ";ENTRY_LASER:");
//			if(LaserTool ==0)CondOutput( "TC_POS_HEAD(0.000,0.000,0)");
			LaserTool = 1;

		}


		int toolcount = toolInfo.size();
		int toolindx;

		for (toolindx = 0; toolindx < toolcount; ++toolindx)
		{
			int mytoolNo = toolInfo.elementAt(toolindx);
			if (TrumpfType == 11)break;

//				Msg.Display( "---" + nextToolNo);
			if(mytoolNo == toolNo)
			{
				CondOutput( " TC_TOOL_TECH(\"PTT-" + PTT.Uncond((toolindx+1)) + "\")");
				wheelPTT = PTT.Uncond(toolindx+1);
				if (TrumpfType == 28 )CondOutput( " TC_TOOL_HEIGHT(CHANGE_ALL)");
				if(HeadTool == nextToolNo)
				{
					HeadPTT = PTT.Uncond((toolindx+1));
				}

				break;
			}
		}

		m_currTool = dbTool;

		NewAngle = 360.0;	// cause "C1=DC()" to output when needed

		GRESET.Uncond();			// cause the next G-code to output when needed
//		Msg.Diagnostic( "Tool change Punch: " + m_time );

	}


	private String LaserTable()
	{
	//	AccessDb	db;
		AccessQuery	query = null;
		double dz = Model.DoubleGet("Thickness");
		String material = Model.StringGet("MatCfg");
		String gas = Model.StringGet("cg.gas").toUpperCase();
		String matl = Model.StringGet("cg.matltype").toUpperCase();
		String ttable = null;//MatlTable();
//		int mymtable = MatlTable();
		String	sql;
		int indx;
//			Msg.Display( "mymtable-" + mymtable);

		if (matl.equalsIgnoreCase("Mild Steel") & gas.equalsIgnoreCase("Oxygen")) ttable = "CRS-Ox";
		if (matl.equalsIgnoreCase("Mild Steel") & gas.equalsIgnoreCase("Nitrogen")) ttable = "CRS-Ni";
		if (matl.equalsIgnoreCase("Stainless Steel") & gas.equalsIgnoreCase("Nitrogen")) ttable = "SST-Ni";
		if (matl.equalsIgnoreCase("Stainless Coated") & gas.equalsIgnoreCase("Nitrogen")) ttable = "SST-NiC";
		//String tdbpath = "V:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Database\\TruMatic6000.mdb";

		query = AccessQuery.Create( db );

			//db = AccessDb.Create();
			//if ( db.Open(tdbpath) )
			if ( dbIsOpen )
			{

				sql = "SELECT * FROM ["+ ttable +"] WHERE ([Thk]=" + dz + ")";
				query.Execute( sql );
				count = query.Count();
				for (indx = 0; indx < count; ++indx)
				{
					query.MoveIncr( ((indx == 0) ? 0 : 1) );
					tbl =  query.StrGet("Table");
				}
//			Msg.Display( "dz-" + tbl);

			}
		AccessQuery.Destroy( query );
//			db.Close();
//			AccessDb.Destroy( db );
//			AccessQuery.Destroy( query );
//			Msg.Display( "path-" + tbl);
			return tbl;
	}

	private int MatlTable()
	{
//		AccessDb	db;
		AccessQuery	query = null;
		String material = Model.StringGet("MatCfg");
//		 mtable = null;
//		int mid = 0;

		String		sql;
		int indx;
//		String cmdbpath = "V:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Database\\CMDB-TruPunch6000.mdb";
//			db = AccessDb.Create();
			query = AccessQuery.Create( db );
			//if ( db.Open(tdbpath) )
			if ( dbIsOpen )
			{

				sql = "SELECT * FROM [Material Inventory] WHERE ([Description]=" + material + ")";
				query.Execute( sql );
				count = query.Count();
				for (indx = 0; indx < count; ++indx)
				{
					query.MoveIncr( ((indx == 0) ? 0 : 1) );
					mtable =  query.IntGet("Type ID");
				}
//			Msg.Display( "dz-" + tbl);

			}
//			db.Close();
//			AccessDb.Destroy( db );
			AccessQuery.Destroy( query );


		return mtable;
	}
	private String MatName()
	{
//		AccessDb	db;
		AccessQuery	query = null;
		double dz = Model.DoubleGet("Thickness");
		String material = Model.StringGet("MatCfg");
		String gas = Model.StringGet("cg.gas").toUpperCase();
		String matl = Model.StringGet("cg.matltype").toUpperCase();
		String ttable = null;//MatlTable();
//		int mymtable = MatlTable();
		String	sql;
		int indx;
//			Msg.Display( "mymtable-" + mymtable);

		if (matl.equalsIgnoreCase("Mild Steel") & gas.equalsIgnoreCase("Oxygen")) ttable = "CRS-Ox";
		if (matl.equalsIgnoreCase("Mild Steel") & gas.equalsIgnoreCase("Nitrogen")) ttable = "CRS-Ni";
		if (matl.equalsIgnoreCase("Stainless Steel") & gas.equalsIgnoreCase("Nitrogen")) ttable = "SST-Ni";
		if (matl.equalsIgnoreCase("Stainless Coated") & gas.equalsIgnoreCase("Nitrogen")) ttable = "SST-NiC";
		//String tdbpath = "V:\\Program Files (x86)\\WE-CIM\\" + ver + "\\Database\\TruMatic6000.mdb";
			query = AccessQuery.Create( db );

			//if ( db.Open(tdbpath) )
			if ( dbIsOpen )
			{
//				query = AccessQuery.Create( db );
				sql = "SELECT * FROM ["+ ttable +"] WHERE ([Thk]=" + dz + ")";
				query.Execute( sql );
				count = query.Count();
				for (indx = 0; indx < count; ++indx)
				{
					query.MoveIncr( ((indx == 0) ? 0 : 1) );
					matname =  query.StrGet("MatName");
				}
//			Msg.Display( "dz-" + tbl);
//				AccessQuery.Destroy( query );
			}
//			db.Close();
//			AccessDb.Destroy( db );
			AccessQuery.Destroy( query );
//			Msg.Display( "path-" + tbl);
			return matname;
	}
	private String Rapid( double xe, double ye, boolean force )
	{
		String block = "";
		double dx = xe - X.Curr();
		double dy = ye - Y.Curr();
		m_engaged = false;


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
		String tab = dbEntity.StringGet("tab");
		if(tab != null)Disengage();
		dbTool = clfile.Entity().Tool();
		double xs = clfile.Xs() * m_cf;
		double ys = clfile.Ys() * m_cf;
		double xe = clfile.Xe() * m_cf;
		double ye = clfile.Ye() * m_cf;
		Point LinePT = dbCurve.MidPt();
		double xm = LinePT.X();
		double ym = LinePT.Y();
		int nextToolNo = dbTool.IntGet("NC_Code_Number");
		int TrumpfType = dbTool.IntGet("Station_Size");
//		double dbTool.DblIntGet("Orient");
		Line line = clfile.Line( );
		isHole = false;
//		if ( !m_engaged )
		ClampSafe(dbEntity);
		m_time += dbCurve.Length() / 12000;


		Engage();

		if ( X.Delta( xe ) || Y.Delta( ye ) )
		{
			String block;

			if (DEBUG) output.Dump( "====>Line()");

			if ( m_incr )
				block = G01.Uncond() + X.IncrUncond( xe ) + Y.IncrUncond( ye );
			else
				block = G01.Uncond() + X.AbsUncond( xe ) + Y.AbsUncond( ye );

			if (COMP.Symbol() != G40 && clfile.Entity().IsLeadOut())
				block += (G40.Uncond() + D.Uncond(0));
			if (TrumpfType == 11)
			{
//				block = G01.Cond() + X.AbsCond( xe ) + Y.AbsCond( ye );
			}
			else
			{
				if ( AutoIndex() )	block += "C1=DC(" + C.Uncond(IndexAngle()) + ")";
			}

			CondOutput( block );
		}
//	Msg.Display("drop" + dbEntity.IntGet("_dropstop"));
	if(dbEntity.StringGet("PartCups") != null)Pickup();
	if(dbEntity.IntGet("SMU") == 1)Drop();
//	Msg.Display("---- "  +dbEntity.IntGet("SMU") );


	}

	private void Arc()
	{
		DbTool dbTool;
		DbEntity dbEntity;
		DbCurve	dbCurve;
		dbEntity = clfile.Entity();
		dbCurve = DbCurve.DbCurve( dbEntity );
		String tab = dbEntity.StringGet("tab");
		if(tab != null)Disengage();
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
		m_time += dbCurve.Length() / 12000;

		if ( !m_engaged )
			Engage();

		if (DEBUG) output.Dump( "====>Arc()");

		if ( m_incr )
		{
			CondOutput( ARC.Uncond( clfile.RecType() ) +
						X.IncrUncond( xe ) + Y.IncrUncond(ye ) +
						I.Uncond( xc - xs ) + J.Uncond( yc - ys ) );
		}
		else
		{
			CondOutput( ARC.Uncond( clfile.RecType() ) +
						X.AbsUncond( xe ) + Y.AbsUncond(ye ) +
						I.Uncond( xc - xs ) + J.Uncond( yc - ys ) );
		}
//		Drop();

//		if ( IsPunchTool( )| nextToolNo == 5000 )
//		{
//			m_hits = (arc.ArcLen() / Feedrate());
//			m_time += (m_hits * PUNCH_HIT_TIME);
//			Msg.Diagnostic( "Current time Punch: " + m_time );
//		}
	if(dbEntity.IntGet("SMU") == 1)Drop();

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
		int type = clfile.Int( "Type_ID");

		if((xe + m_xLoad) + myrepoLocation > 3050)//was2550 11-12-2018
		{
			Msg.Display( " Program needs a Reposition move: " + xe  );
		}
		if(xe < (0.0- m_xLoad))
		{
			Msg.Display( " Program can not punch holes in this position: " + xe  );
		}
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
				ToolRot = " C1=DC(" + ID.Uncond(IndexAngle()) + ")";
				NewAngle = IndexAngle();
			}

//			CondOutput( "====>Hole()" + NewAngle + " tool " + IndexAngle() );

			Point ps = new Point( X.Curr(), Y.Curr(), 0. );
			Point pe = new Point( xe, ye, 0. );

			if (DEBUG) output.Dump( "====>Hole()");

			double degrees = clfile.Dbl("orient");

			if (rpo >0)
			{
			//	this was after Xe()- repoLocation )

				block = ( G01.Cond()
							+ X.AbsCond( clfile.Xe() )
							+ Y.AbsCond( clfile.Ye()+ repoY )
							+ ToolRot);

			}
			else
			{
			block = ( G01.Cond()
						+ X.AbsCond( clfile.Xe() )
						+ Y.AbsCond( clfile.Ye())
						+ ToolRot);

			}

			CondOutput( block );
//			OutputDump( block );



		}

		double dx = xe - X.Curr();
		double dy = ye - Y.Curr();
//		Drop();
		ConditionalSlugsDump();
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

	private double EffectiveArea()
	{
		DbTool	dbTool;
		double	radius;

		dbTool = clfile.Entity().Tool();
		int type = clfile.Int( "Type_ID");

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
			CondOutput(" PUNCH_OFF");
			CondOutput(" TC_SUCTION_OFF");
			CondOutput(" G04 F3");
			CondOutput(" TC_SUCTION_ON");
			CondOutput(" PUNCH_ON");
			m_volume = 0;
			m_time += DROP_DOOR_TIME;
		}


	}


	private void Engage()
	{
	if (DEBUG) output.Dump( "====>Engage()");
		String matl = Model.StringGet("cg.matltype").toUpperCase();
		if ( !m_engaged )
		{
			String tab = null;

			C.Set(1000);///5-1-2008 added to force DC()
			String block;
			int normal;
			int pierce;
			double xs = clfile.Xs() * m_cf;
			double ys = clfile.Ys() * m_cf;


			Point ps = new Point( X.Curr(), Y.Curr(), 0. );
			Point pe = new Point( xs, ys, 0. );
			int doff = clfile.Int("Doff");
			boolean avoided = ConditionalClampsAvoid( ps, pe );

			DbTool dbTool = clfile.Entity().Tool();
			int TrumpfType = dbTool.IntGet("Station_Size");
			int req = dbTool.IntGet("Reqd_Station_Size");//type of cutting Lg, Md, Sm
			if (TrumpfType == 11)
			{
				double xe = clfile.Xe() * m_cf;
				double ye = clfile.Ye() * m_cf;
				DbEntity dbEntity;
				dbEntity = clfile.Entity( );
				tab = dbEntity.StringGet("tab");
				double mytab = 	dbEntity.DoubleGet("tab");
				double in = dbEntity.DoubleGet("in");
				int OneLead = dbEntity.IntGet("LeadIn");

				CondOutput( LASER.Uncond(0) + "(2)");


				if(tab != null)
				{

					DbCurve dbCurve = DbCurve.DbCurve( dbEntity );
					DbArc dbArc = DbArc.DbArc( dbEntity );
					Point trimE = null;
					Point mytrim = dbCurve.StartPt();

					Point cp = null;
					Point ep = null;

					double rot = 0;
					double rotc = 0;
					cp = dbCurve.MidPt();
					ep = dbCurve.StartPt();

					Line linea = new Line(ep,cp);

					rot = (linea.StartTan().Radians()*Const.RAD2DEG);
					mytrim = mytrim.Relative(rot,mytab);

					xs = mytrim.X();
					ys = mytrim.Y();
					rot = rot + 90;
					Line line = new Line(mytrim,rot,in);
					Point Ppoint = null;
					Point sp = null;
					sp = line.EndPt();

					CondOutput(G01.Uncond());
					CondOutput( "G04F0.300");
					CondOutput( ";ENTRY_LASER:");
					CondOutput( Rapid( sp.X(), sp.Y(), false ) );


					pierce = 1;
					normal = 10;
					int req2 = req +0;
					if(OneLead != 1)
					{
						CondOutput( LASER.Uncond(1) + "(" + pierce + ",\"" + tbl + "\"," + normal + "," + req2 + ")");
						CondOutput( Rapid( mytrim.X(),mytrim.Y(), false ) );
					}
					else
					{
						pierce = 5;
						normal = 0;
						CondOutput( LASER.Uncond(1) + "(" + pierce + ",\"" + tbl + "\"," + normal + "," + req + ")");
						CondOutput( Rapid( mytrim.X(),mytrim.Y(), false ) );
					}
					CondOutput( Rapid( mytrim.X(),mytrim.Y(), false ) );
	//				CondOutput( Rapid( xs, ys, false ) );
					pierce = 5;
					normal = 0;
					CondOutput( LASER.Uncond(1) + "(" + pierce + ",\"" + tbl + "\"," + normal + "," + req + ")");
					X.Set(0);
					Y.Set(0);

	//				CondOutput( Rapid( xe, ye, false ) );
				}
				else
				{

//					CondOutput(G01.Uncond());
//					CondOutput( "G04F0.300");
//					CondOutput( ";ENTRY_LASER:");
					CondOutput( Rapid( xs, ys, false ) );
	//				CondOutput(  xs, ys, false );
	//				Msg.Display("req:" + req);

					pierce = 1;
					normal = 10;
					int req2 = req +0;
					if(OneLead == 1)
					{
						pierce = 5;
						normal = 0;
						req2 = req;
					}

//					if(req == 500)Msg.Display("req----:" + req);
					if(req == 100 || req == 300)
					{

						CondOutput( LASER.Uncond(1) + "(" + pierce + ",\"" + tbl + "\"," + normal + "," + req2 + ")");
						CondOutput( Rapid( xe, ye, false ) );
					}

					pierce = 5;
					if(req == 400)pierce = 6;
					normal = 0;
					CondOutput( LASER.Uncond(1) + "(" + pierce + ",\"" + tbl + "\"," + normal + "," + req + ")");
				}
				if((xe - (330.0 - m_xLoad)) - myrepoLocation > 2475)
				{
					Msg.Display( " Program needs a Reposition move: " + xe  );
				}
				if(xe < (0.0- m_xLoad)-myrepoLocation)// changed 5-5-2023
				{
					Msg.Display( " Program can not Laser in this position: " + xe  );
				}
				if((xs - (330.0 - m_xLoad)) - myrepoLocation > 2475)// was 2475
				{
					Msg.Display( " Program needs a Reposition move-----: " + xe  );
				}


			}
			if ( TrumpfType == 1||TrumpfType == 4||TrumpfType == 3||TrumpfType == 2||TrumpfType == 13 || TrumpfType == 9 || TrumpfType == 33 ||TrumpfType == 5 || TrumpfType == 37|| TrumpfType == 8 ||TrumpfType == 24||TrumpfType == 10 )
			{
				block = Rapid( xs, ys, true );

				if(isHole)
				{
					if(TrumpfType == 5)
					{
						CondOutput( TAP.Cond(1) );
						//block += "C1=DC(" + ID.Cond(IndexAngle()) + ")";
						CondOutput( block );
						NewAngle = IndexAngle();
					}
					else
					{
						CondOutput( NIBBLE.Cond(0) );
						CondOutput( PUNCH.Cond(1) );
//						Msg.Display("index andle:" + IndexAngle());
						block += "C1=DC(" + ID.Uncond(IndexAngle()) + ")";
						CondOutput( block );
						NewAngle = IndexAngle();
					}
				}
				else
				{
//					Msg.Display("trumpf type: " +TrumpfType);
					if(TrumpfType!= 33 & TrumpfType!= 37 )
					{
						block += "C1=DC(" + ID.Cond(IndexAngle()) + ")";
						CondOutput( PUNCH.Cond(0) );
						CondOutput( block );
						CondOutput( NIBBLE.Cond(1) );
						CondOutput( " SPP=" + Feedrate() );
//						Msg.Display("trumpf type: " +TrumpfType);
					}
					else
					{
//						block += "C1=DC(" + C.Cond(IndexAngle()) + ")";
//						CondOutput( PUNCH.Cond(0) );
						CondOutput( block );
//						CondOutput( WHEEL.Cond(1)+ "(\"PTT-" + wheelPTT + "\"," + C.Cond(IndexAngle()) + ")");
						if(TrumpfType != 37)
						{
							CondOutput( MARK.Cond(1)+ "(\"PTT-" + wheelPTT + "\")");
						}
						else
						{
							CondOutput( WHEEL.Cond(1)+ "(\"PTT-" + wheelPTT + "\")");
						}
//						CondOutput( WHEEL.Cond(1)+ "(\"PTT-" + wheelPTT + "\")");
//						CondOutput( " SPP=" + Feedrate() );
					}


				}
//				if ( AutoIndex() )
//					block += "C1=DC(" + C.Cond(IndexAngle()) + ")";


			}
					if(TrumpfType == 28)
					{
						CondOutput( BEND.Cond(1)+ "(\"PTT-" + wheelPTT + "\")");
						m_engaged = true;
					}

			tab = null;
			m_engaged = true;
		}
	}

	private void Disengage()
	{
		DbTool dbTool = clfile.Entity().Tool();
		int req = dbTool.IntGet("Reqd_Station_Size");//type of cutting Lg, Md, Sm
		int TrumpfType = dbTool.IntGet("Station_Size");
		if (DEBUG) output.Dump( "====>DisEngage()");
		int doff = clfile.Int("Doff");
//		Drop();
		Line line = clfile.Line( );
//			if(TrumpfType == 11 )
//			{
//				CondOutput( LASER.Uncond(0) + "(1)");
//			}
		if ( m_engaged )
		{
			X.Set(49);
			Y.Set(-.001);
			C.Set(400);
//			G01.Cond(1);
//			CondOutput(NIBBLE.Cond(0));
//			CondOutput(TAP.Cond(0));
			CondOutput(PUNCH.Cond(0));
//			CondOutput(BEAD.Cond(0));

			if(TrumpfType == 33 )
			{
				CondOutput(MARK.Cond(0));
			}
			if(TrumpfType == 37 )
			{
				CondOutput(WHEEL.Cond(0));
			}
			if(TrumpfType == 28 )
			{
				CondOutput("----test");
				CondOutput(BEND.Uncond(0));
			}
//			CondOutput(WHEEL.Cond(0));
//			Msg.Display("req:" + TrumpfType);
			if(TrumpfType == 11 )
			{
//				CondOutput( LASER.Uncond(0) + "(1)");
			}

			if(doff == 27)
			{
				CondOutput( MULTISHEAR.Cond(0) );
				m_hits = (line.ArcLen() / Feedrate());
				if(m_hits < 2) m_hits = 24;
				m_time += (m_hits * PUNCH_HIT_TIME);
//				CondOutput( " TC_SHEET_TECH(\"SHT-1\")");
			}

			m_engaged = false;
		}


	}



	private boolean AutoIndex()
	{
		boolean autoIndex = ((clfile.Int( "auto_index" ) == 1) ? true : false);

		if ( autoIndex )
		{
			int type = clfile.Int( "Type_ID");
			autoIndex = (type != Const.ROUND );
		}

		return autoIndex;
	}


	private double IndexAngle()
	{
		final double TOL = 1.e-2;
		DbEntity dbEntity;
		DbCurve dbCurve;
		DbTool dbTool;
		boolean autoIndex;
		int type;
		double currAng  = 0.0;

		double nextAng;
		double delta;
		double MynextAng = 0.0;
		currAng = C.Curr();	// default to something
		nextAng = currAng;

		dbEntity = clfile.Entity();
		dbTool = dbEntity.Tool();
		autoIndex = (dbTool.IntGet("Auto_Index") == 1);
		int TrumpfType = dbTool.IntGet("Station_Size");
		type = dbTool.IntGet("Type_ID");
		int doff = clfile.Int("Doff");
		double ye = clfile.Ye() * m_cf;
		int theTool = dbTool.IntGet("NC_Code_Number");
		nextAng = dbEntity.DoubleGet("orient") - 180;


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
//		if(TrumpfType == 28) nextAng = dbEntity.DoubleGet("orient")-180;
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
				case Const.TAP:
					nextAng = 0.0;
					break;
				case Const.OBROUND:
//				case Const.CUSTOM:
//					nextAng = nextAng % 180.;
//					break;
				case Const.DIAMOND:
				case Const.DOUBLE_D:
					if(TrumpfType == 13) nextAng = 90 - nextAng;
					break;
				case Const.KEYHOLE:
					nextAng = nextAng % 180.;
					break;

				case Const.SQUARE:
					nextAng = nextAng % 180.;
					break;

				case Const.HEXAGON:
					nextAng = nextAng % 60.;
					break;
				case Const.FORMING:
					nextAng = nextAng % 180.;
					break;
				default:
					break;
			}
		}
//		Msg.Display("index andle:" + nextAng);
		return nextAng;
	}

public void ConnectDB(String Gary){

        try {

            Class.forName("sun.jdbc.odbc.JdbcOdbcDriver");

            String accessFileName = "C:\\1wittlockeng\\Customers\\Greg King\\BS\\Newer_BS\\cmdb.mdb";

            String connURL="jdbc:odbc:DRIVER={Microsoft Access Driver (*.mdb, *.accdb)};DBQ="+accessFileName;

            con = DriverManager.getConnection(connURL, "","");

             }
            catch (Exception err) {
                System.out.println("ERROR: " + err);
            }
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

		int repo = clfile.Int( "repo");
		repoLocation = clfile.Xe() - myrepoLocation;
//					m_xHold = 1219.0;
					m_yHold = 300.0;

		rpo++;
		if ( Trpo)
		{
			if (rpo == 2)
			{
			//								        DA,'RPO-1',314.866,1.000,10.000,0,1,1,0.00,0,0,1315.800,86.000
//			X.AbsUncond( m_xHold ) + Y.AbsUncond( m_yHold ) )
//			Msg.Display("Holdx " + clfile.Dbl( "_hold_x"));
//				output.Dump( "DA,'RPO-" + rpo + "'," + TD.Uncond(repoLocation) + ",0.000,10.000,0,1,1,0.00,0,0,1315.800,86.000");
				output.Dump( "DA,'RPO-" + rpo + "'," + TD.Uncond(repoLocation) + ",1.000,10.000,0,1,1,0.00,0,0," + clfile.Dbl( "_hold_x") + "," + clfile.Dbl( "_hold_y"));
			}
			else if (rpo == 3)
			{
				output.Dump( "DA,'RPO-" + rpo + "'," + TD.Uncond(repoLocation) + ",0.000,10.000,0,1,1,0.00,0,0," + clfile.Dbl( "_hold_x") + "," + clfile.Dbl( "_hold_y"));
			}
			else if (rpo == 4)
			{
				output.Dump( "DA,'RPO-" + rpo + "'," + (repoLocation/2) + ",0.000,400.10,0,0,1,1");
			}
		}
		myrepoLocation  = repoLocation;

	}

	private void Repo()
	{
		// NOTE: In this case, clfile.Xe() is an incremental distance
		// as extracted from the @REPO attribute 'x' parameter.
		int repo = clfile.Int( "repo");
		rpo++;
		seqtool = 0;
		myrepoLocation =  clfile.Xe();
		double repoLocation = (clfile.Xe() -reposet1);
		double delta = repoLocation - G53X.Curr();
		double yzone = clfile.Int( "_zone_right");
		int type = clfile.Int( "Type_ID");
		String pins = clfile.Str( "cg.pins");
		int typins = ((pins.compareToIgnoreCase("On") == 0) ? 1 : 0);
		if(typins == 0)
		{
			if(type == 7)Msg.Display( " No tap before REPO manual sequence required");
		}
			if (type == 25 || type == 7 || type == 29)// FORM TOOLS ADDED TAPS

				{
				CondOutput(	PUNCH.Cond(0));
				CondOutput(	NIBBLE.Cond(0));
//				CondOutput( TAP.Cond(0));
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

//					tform = true;
				clfile.StatePop();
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

//		Msg.Display("--" + rpo + "--" + repo2 + "---" +m_xLoad);
		CondOutput( " TC_SHEET_REPOSIT(\"RPO-" + rpo + "\")");
//		if (rpo == 1 || repo2 == 1 || m_xLoad == 0.0)
		if (m_xLoad == 0.0)
		{
//				reposet1 = clfile.Xe();
			CondOutput( " TRANS(" + X.AbsUncond(repoLocation) + ",Y1.0)");
		}
		else
		{
//				reposet1 = clfile.Xe();
			repoLocation = repoLocation + (0 + clrepo);
			CondOutput( " ATRANS(" + X.AbsUncond(repoLocation) + ",Y1.0)");
		}
//		CondOutput( " PRESSERFOOT_OFF");// removed 4/11

//		Msg.Display("type:" + type);
//		CondOutput( PUNCH.Cond(1) );// removed 4/11
		clrepo = myrepoLocation * -1;
		NewAngle = 500;
		NoP = 0;
		m_time += 0.133;
//		ToolChange();	// may need to add back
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
	private void MnuDrop()
	{
//		Msg.Display("we are here " );
//		++mydrop;
		Box3d box = null;
		Box3d loc = null;
		DbEntity	dbEntity;
		DbFeature  dbFeature;
		DbProfile  dbProfile;
		DbCurve   dbCurve;// = dbEntity.Owner();
		dbEntity = clfile.Entity( );

		double dx,dy,cutmin,cutmax,mxmin,mxmax,mymin,dropctx,dropcty, area;
		Point pt = null;
		double Tol = .1;
		int indx, indxa;
		int mybogus = 0;
//		Msg.Display("we are here " );
		dbFeature = DbFeature.DbFeature( dbEntity.Owner() );
		dbProfile = DbProfile.DbProfile( dbEntity.Owner() );
		DbEntity owner;
		owner = dbEntity.Owner();
		dbEntity = clfile.Entity( );
		DbEntity myowner = dbEntity.Owner();


//		if(sdrop == 1)drop = true;
//		Msg.Display("we are here " + drop);
		if(dbProfile != null)

			loc = dbProfile.Box();
			dx = loc.Dx();
			dy = loc.Dy();
			area = dx * dy;
			mxmin = loc.Xmin();
			mxmax = loc.Xmax();
			mymin = loc.Ymin();
			dropctx = (((mxmax - mxmin) / 2) + mxmin) - clfile.Xe();
			dropcty = clfile.Ye() - (mymin -2.5);
			output.Dump( "DA,'MUNL-" +mydrop +"',100,100,0.00,-25.00,0.00,15.00,1,0,0,0,1,0,0,0,0,201,0,0,");
			output.Dump( "*  0.00,0.00,0.00,0,0,0,3,'',0,1,2,0,0,0.00,0.00,''");


			X.Set(0);
			Y.Set(0);


	}
	private void PAUindx()
	{

		clfile.StatePush();
		DbEntity	dbEntity;
		while ( !clfile.AtEnd() )
		{
			clfile.Read();
				switch ( clfile.RecType() )
				{
				case Clfile.eLine:
				case Clfile.eCwArc:
				case Clfile.eCcwArc:
//Msg.Display("paud " +PAUD);
				dbEntity = clfile.Entity( );
				Boolean Drop = (dbEntity.IntGet("SMU") == 1);
				Drop = (dbEntity.StringGet("PartCups") != null);
					if(Drop)
					{
						++PAUD;
					}
				}


		}

		clfile.StatePop();

	}
	private void PartUnload()
	{

		clfile.StatePush();
		DbEntity	dbEntity;
		while ( !clfile.AtEnd() )
		{
			clfile.Read();
				switch ( clfile.RecType() )
				{
				case Clfile.eLine:
				case Clfile.eCwArc:
				case Clfile.eCcwArc:

				dbEntity = clfile.Entity( );
				double xs = clfile.Xs() * m_cf;
				double ys = clfile.Ys() * m_cf;
				Boolean Drop = (dbEntity.IntGet("SMU") == 1);
				double llx = xs+(dbEntity.IntGet("SX")/2);
				double lly = ys+(dbEntity.IntGet("SY")/2);
					if(Drop)
					{
//						Msg.Display( "we are here");
						output.Dump( "DA," +PAUD + ",'-----','-----'," + CT.Uncond(llx) + "," + CT.Uncond(lly) + "," + dbEntity.IntGet("SX")+ "," + dbEntity.IntGet("SY")+ "," );
						output.Dump( "*  0.00," + CT.Uncond(dbEntity.IntGet("SX")/2)+ "," + CT.Uncond(dbEntity.IntGet("SY")/2)+ ",'PAU-" + PAUD +"','PART_UNLOAD',1,'1',1,0,1" );
						PAUD = PAUD + 1;
					}
				}


		}

		clfile.StatePop();



	}
	private void PAUTable()
	{

		clfile.StatePush();
		DbEntity	dbEntity;
		while ( !clfile.AtEnd() )
		{
			clfile.Read();
				switch ( clfile.RecType() )
				{
				case Clfile.eLine:
				case Clfile.eCwArc:
				case Clfile.eCcwArc:

				dbEntity = clfile.Entity( );
				Boolean Drop = (dbEntity.IntGet("SMU") == 1);
				Drop = (dbEntity.StringGet("PartCups") != null);
				String partcups = dbEntity.StringGet("PartCups");
//				Msg.Display( "we are here" + dbEntity.StringGet("PartCups"));
				Boolean SheetM = (dbEntity.IntGet("SMU") == 2);
				double  slideY = Model.DoubleGet( "cg.Ydrop");
					if(Drop)
					{
//						Msg.Display( "we are here");
						output.Dump( "DA,'PAU-" + PAUD +"',0.0,0.0,0.0,0.000," + slideY +",393.701,0,0,0,1,0,0,0,0,0,0,0,1,1,0,3," );
						output.Dump( "*  20.473,1,39.890,2008.000,0.060," + partcups + ",100.00,100.00," );
						output.Dump( "*  50.00,50.00,1,0,0,0,1,0,0,0,1,0,1.6,1.6,' ',' ',0,'',0,0,0,0,0,0,0,0,0," );
						output.Dump( "*  0,0,0,-4.308,1.181,'',''" );
						PAUD = PAUD + 1;
					}
					if(SheetM)
					{
//						Msg.Display( "we are here");
						output.Dump( "DA,'PAU-" + PAUD +"',0.0,0.0,0.0,0.000,0.000,393.701,0,0,0,0,0,0,0,0,0,0,0,1,1,0,3," );
						output.Dump( "*  20.473,1,39.890,2008.000,0.060,4401,3002,4356,6577,7271,100.00,100.00," );
						output.Dump( "*  50.00,50.00,1,0,0,0,1,0,0,0,1,0,1.6,1.6,' ',' ',0,'',0,0,0,0,0,0,0,0,0," );
						output.Dump( "*  0,0,0,-4.308,1.181,'',''" );
//						PAUD = PAUD + 1;
					}
				}
//				++PAUD;

		}

		clfile.StatePop();



	}


	private void Drop()
	{
		Msg.Display("we are here----------------------------- " );


//		Msg.Display("we are here "+ Fpaud);
			CondOutput( LASER.Uncond(0) + "(2)");
			CondOutput(" TC_UNLOAD(\"" +PAUD +"\")");
			if(PAUD < (Fpaud - 1))CondOutput(" TC_PREPARE_PART_UNLOAD(\"" + (PAUD + 1) +"\")");

			X.Set(0);
			Y.Set(0);
//			PAUD = PAUD+1;

		m_time += 0.067;
	}
	private void Pickup()
	{
//		Msg.Display("we are here " );


//		Msg.Display("we are here "+ Fpaud);
			CondOutput( LASER.Uncond(0) + "(2)");
			CondOutput(" TC_PART_UNLOAD(\"PAU-" +PAUD +"\")");
			if(PAUD < (Fpaud - 1))CondOutput(" TC_PREPARE_PART_UNLOAD(\"" + (PAUD + 1) +"\")");

			X.Set(0);
			Y.Set(0);
			PAUD = PAUD+1;

		m_time += 0.067;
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
		double unloadpos = -490.0;//5-5-2023(Model.DoubleGet("Length")+m_xLoad) -1830;//1166
		clfile.StatePop();
		output.Dump( "ZA,DA," + rpo );
		output.Dump( "DA,'RPO-1'," + unloadpos + ",1.000,10.000,0,1,1,0.00,0,60.652,483.447");
		rpo = 1;
		Trpo = true;
		Holdx =  m_xHold;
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
		rpo = 1;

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

	     			case Clfile.eDropCommand:

				++mydrop;
				}


		}

		clfile.StatePop();
		mydrop = mydrop + 1;
		mydrop = 0;
		clfile.StatePush();
//		output.Dump( "ZA,DA," + mydrop );
		while ( !clfile.AtEnd() )
		{
			clfile.Read();
				switch ( clfile.RecType() )
				{

				case Clfile.eDropCommand:
//					Msg.Display("mydrop " + mydrop);
					if(mydrop == 0)Drop();
				++mydrop;
				}


		}
		if(mydrop == 1)	fixDA = true;
		clfile.StatePop();
				howmany = mydrop;
		mydrop = 0;


	}
	private void MyTable()
	{
//		Msg.Display("we are here " );
		howmany = 0;
		clfile.StatePush();
		while ( !clfile.AtEnd() )
		{
			clfile.Read();
				switch ( clfile.RecType() )
				{

	     			case Clfile.eDropCommand:

				++mydrop;
				}


		}
		clfile.StatePop();
//		mydrop = 0;
//		Msg.Display("we are here " );
		mydrop = mydrop + 1;
		clfile.StatePush();
		if(mydrop == 1)mydrop = 2;
		output.Dump( "ZA,DA," + mydrop );
		mydrop = 1;
//		Msg.Display("we are here " );
		while ( !clfile.AtEnd() )
		{
			clfile.Read();
				switch ( clfile.RecType() )
				{

				case Clfile.eDropCommand:

					Drop();
				++mydrop;
				}


		}

		clfile.StatePop();
		howmany = mydrop;
		mydrop = 0;

//		Msg.Display("we are here " );

	}
	private void Munl()
	{
//		Msg.Display("we are here " );
		howmany = 0;
		clfile.StatePush();
		while ( !clfile.AtEnd() )
		{
			clfile.Read();
				switch ( clfile.RecType() )
				{

	     			case Clfile.eDropCommand:

				++mydrop;
				}


		}
		clfile.StatePop();
//		mydrop = 0;
//		Msg.Display("we are here " );
		mydrop = mydrop + 1;
		clfile.StatePush();
		output.Dump( "ZA,DA," + mydrop );
		mydrop = 1;
//		Msg.Display("we are here " );
		while ( !clfile.AtEnd() )
		{
			clfile.Read();
				switch ( clfile.RecType() )
				{

				case Clfile.eDropCommand:

					MnuDrop();
				++mydrop;
				}


		}

		clfile.StatePop();
		howmany = mydrop;
		mydrop = 0;

//		Msg.Display("we are here " );
	}
	private void Stop()
	{
		if (DEBUG) output.Dump( "====> Stop()");

		CondOutput( M18.Cond() );  //  4/6/01

		if ( clfile.Dbl( "dx" ) > 15.0 && m_slidemovelarge == 1)
		{
			CondOutput("(SLIDE MOVE TO FOLLOW)");
			output.Dump( SeqNum() + G01.Uncond() + X.AbsCond( X.Curr() + 7.00 ) + "F400.");
		}
		Disengage();
		CondOutput( "M00");
	}

	private boolean HaveClamps()
	{
		return (m_clamp[0] != null && m_clamp[1] != null && m_clamp[2] != null && m_clamp[3] != null);
	}

	private void ClampsInit()
	{
		m_clamp = new SafeZone[4];
		m_clamp[0] = null;
		m_clamp[1] = null;
		m_clamp[2] = null;
		m_clamp[3] = null;
	}

	private void ClampInfo()
	{
		int repo = clfile.Int( "repo");
		if (repo != 1)
			return;

		int indx = clfile.Int( "num" ) - 1;
		if (indx < 0 || indx > 1)
			return;

		if (m_clamp[indx] != null)
			return;

       	double xmin = clfile.Dbl( "xmin");
		double ymin = clfile.Dbl( "ymin");
		double xmax = clfile.Dbl( "xmax");
		double ymax = clfile.Dbl( "ymax");

		double x = clfile.Xe();
		double y = clfile.Ye();

		if (DEBUG)
		{
			output.Dump( "====> ClampInfo()");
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
			m_clamp[1].Collision( ps, pe, 0. ) ||
			m_clamp[2].Collision( ps, pe, 0. ) ||
			 m_clamp[3].Collision( ps, pe, 0. ) )
		{
			String comment = " (AVOIDING CLAMP)";

			if (DEBUG) output.Dump( "====> ConditionalClampsAvoid()");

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


//		die = clfile.Str( "cg.die");

		// cg.xload|double|Load X|0.0
		// cg.yload|double|Load Y|0.0
		m_xLoad = Model.DoubleGet( "cg.xload") ;// added 430.0 - 11/12/2018 removed 11-29-2018
		m_yLoad = Model.DoubleGet( "cg.yload");
		SOME_LIMIT = Model.DoubleGet( "cg.slugs");
		String actdie = clfile.Str( "cg.actdie");
		actdieA = ((actdie.compareToIgnoreCase("On") == 0) ? 1 : 0);
		lowerD =  Model.DoubleGet( "cg.lower");
// cg.lower|dbl|Active Die Offset|1.0

		m_engaged = false;
	}


	private double Feedrate()
	{
		int type = clfile.Int( "Type_ID");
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

	private String CurrFile()
	{
		//Get the current Filename from the registry so we do not have to worry about the sheet ID
		//when doing the sql query. This way it doesn't matter what sheet we are on the query should
		//work for the part names

		String currfile;
		String REGPATH = Registry.REGROOT + "\\Fabrication\\FileOpen";

		currfile =  Registry.StringGet(REGPATH, "CurrFile");

		return currfile;
	}

	private void SymbolsInit()
	{
		// For reference:
		//     AddrFmt( addr, nzSign, nzLeadZeros, nzAbscissa, nzDecimal,
		//                nzTrailZeros, nzMantissa, zFormat)

        if (m_metric)
		{
			X = new DimAddr(  " X", 5, 1, 4, 1, 1, 3, "0.0" );
			Y = new DimAddr(  " Y", 5, 1, 4, 1, 1, 3, "0.0" );
			G53X = new DimAddr(  "G53 X", 6, 1, 3, 1, 1, 4, "0" );
			I = new MiscAddr( " I", 5, 1, 2, 1, 0, 3, "0.0" );
			J = new MiscAddr( " J", 5, 1, 2, 1, 0, 3, "0.0" );
 			L = new MiscAddr(  " Y", 6, 1, 4, 1, 1, 3, "0");
		}
		else
		{
			X = new DimAddr(  " X", 5, 1, 4, 1, 1, 3, "0.0" );
			Y = new DimAddr(  " Y", 5, 1, 4, 1, 1, 3, "0.0" );
			G53X = new DimAddr(  "G53 X", 6, 1, 3, 1, 1, 4, "0" );
			I = new MiscAddr( " I", 5, 1, 2, 1, 0, 3, "0.0" );
			J = new MiscAddr( " J", 5, 1, 2, 1, 0, 3, "0.0" );
			L = new MiscAddr(  " Y", 6, 1, 2, 1, 1, 2, "0");
		}

		N = new MiscAddr( "N", 0, 0, 4, 0, 0, 0, "0");
		C = new MiscAddr( "",  0, 1, 3, 1, 0, 2, "0.00");
		T = new MiscAddr( "T", 0, 0, 3, 0, 0, 0, "0");
		D = new MiscAddr( "D", 0, 0, 2, 0, 0, 0, "00");
		F = new MiscAddr( "", 0, 0, 5, 0, 0, 0, "0");
		F2 = new MiscAddr( "#512=", 0, 0, 5, 1, 0, 0, "0");
		CT = new MiscAddr( "", 5, 0, 5, 1, 0, 3, "0.0");
		MY = new MiscAddr(  "", 5, 1, 4, 1, 1, 3, "0.0");
		PTT= new MiscAddr(  "", 0, 2, 1, 0, 0, 0, "000");
		TD = new MiscAddr(  "", 5, 0, 5, 1, 3, 3, "0.000");
		FD = new MiscAddr(  "", 5, 0, 5, 1, 2, 2, "0.000");
		ID = new MiscAddr(  "", 5, 1, 4, 1, 1, 1, "0.0");
		// For reference:
		//     AddrFmt( addr, nzSign, nzLeadZeros, nzAbscissa, nzDecimal,
		//                nzTrailZeros, nzMantissa, zFormat)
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
		BEND  = new Group( null );
		BEAD  = new Group( null );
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

		TC_MARK_OFF = new Symbol( MARK, " TC_CARVE_OFF", 0 );
		TC_MARK_ON  = new Symbol( MARK, " TC_CARVE_ON",  1 );

		TC_WHEEL_OFF = new Symbol( WHEEL, " TC_WHEEL_OFF", 0 );
		TC_WHEEL_ON  = new Symbol( WHEEL, " TC_WHEEL_ON",  1 );

		TC_LASER_OFF = new Symbol( LASER, " TC_LASER_OFF", 0 );
		TC_LASER_ON  = new Symbol( LASER, " TC_LASER_ON",  1 );


	}

	public void OlodConnectDB(String sMyDatabase)
	{

        try {

			if (DEBUG) Msg.Display("Begining conn to < " + sMyDatabase + " >");
	        Class.forName("sun.jdbc.odbc.JdbcOdbcDriver");
	        String accessFileName = sMyDatabase;
	        String connURL = "jdbc:odbc:Driver={Microsoft Access Driver (*.mdb, *.accdb)};DBQ=" + accessFileName + ";";


	        if (DEBUG) Msg.Display("Connecting");

	        //, "", "");
	        conn = DriverManager.getConnection(connURL);
	        if (DEBUG) Msg.Display("Finished Connecting");

//  	        if (DEBUG) Msg.Display("Begining conn");
//	        Class.forName("sun.jdbc.odbc.JdbcOdbcDriver");
//	        String accessFileName = "C:\\1wittlockeng\\Customers\\Greg King\\BS\\TruMatic6000.mdb";
//	        String connURL = "jdbc:odbc:Driver={Microsoft Access Driver (*.mdb, *.accdb)};DBQ=" + accessFileName + ";PWD=";
//
//	        if (DEBUG) Msg.Display("Connecting");
//	        conn = DriverManager.getConnection(connURL, "", "");
//	        if (DEBUG) Msg.Display("Finished Connecting");


//
            //stmt.execute("select * from student"); // execute query in table student

            //ResultSet rs = stmt.getResultSet(); // get any Result that came from our query

            //if (rs != null)
             //while ( rs.next() ){

             //   System.out.println("Name: " + rs.getString("Name") + " ID: "+rs.getString("ID"));
             //   }

             //   stmt.close();
              //  con.close();
            }
            catch (Exception err) {
                System.out.println("ERROR: " + err);
            }
    }

	private void DisconnectDB()
	{
		try
		{

			db.Close();
			AccessDb.Destroy( db );

			conn.close();
			dbIsOpen=false;
		}

		catch( Exception e )
		{
			ExceptionPrinter.StackTracePrint( e );
		}


	}



	public  void buildStatement() throws SQLException
	{
        statement = conn.createStatement();
    }

    public  void SelectQuery(String myQuery) throws SQLException
    {
    		int nRowCOunt;

	        boolean foundResults = statement.execute(myQuery);
	        if(foundResults)
	        {
	            ResultSet set = statement.getResultSet();

	            if (DEBUG) Msg.Display("10");

	            if(set!=null) DisplayResults(set);
	        }
	        else
	        {
	            conn.close();
	            if (DEBUG) Msg.Display("No records found for query");
	        }

	         conn.close();
    }


//IE: ("create table student ( Name string, ID integer )"); // create a student
//IE: "( Name string, ID integer )"
    public void CreateTable(String sTableName, String sNameValuePair )
    {
    	try
    	{
    		statement.executeUpdate("create table " + sTableName +sNameValuePair); // create a student
    	}
    	catch ( Exception e )
		{
			ExceptionPrinter.StackTracePrint( e );
		}

    }


    public int ColumnCount(ResultSet myRS)
    {

    	int ni = 0;
    	int colcount = 0;

       	try
    	{

        ResultSetMetaData metaData = myRS.getMetaData();

        colcount=metaData.getColumnCount();
        String text="";

        //if (DEBUG) Msg.Display("The Column count of ni is < " + colcount + " >");

    	}

    	catch( Exception e )
		{
			ExceptionPrinter.StackTracePrint( e );
		}
		return colcount;
    }

    public int RowCount(ResultSet myRS)
    {
    	int RowCount=0;

       	try
    	{

        ResultSetMetaData metaData = myRS.getMetaData();

        int ni = 0;

        while(myRS.next())
        	{
        		ni++;
    		}

    		RowCount=ni;

    		if (DEBUG) Msg.Display("The Row count of ni is < " + ni + " >");

    	}

    	catch( Exception e )
		{
			ExceptionPrinter.StackTracePrint( e );
		}

			return RowCount;
    }



	public void UpdateFieldValue(String sTableName, String sFieldName,String sNewValue)
	{
		try
		{
			String sql = "UPDATE " + sTableName +  " SET " + sFieldName + " = " + sNewValue ;
         	statement.executeUpdate(sql);
		}

  		catch( Exception e )
		{
			ExceptionPrinter.StackTracePrint( e );
		}
	}

    public void DeleteTable(String sTableName)
    {
       	try
    	{
			String sql = "DROP TABLE REGISTRATION";
         	statement.executeUpdate(sql);
    	}

    	catch( Exception e )
		{
			ExceptionPrinter.StackTracePrint( e );
		}

    }

    public void CreateField(String sTableName,String sNameValuePair)
    {
    	//Always remember that each table MUST have a ID field which is a PRIMARY KEY
    	//IE: ID INT PRIMARY KEY

       	try
    	{
	  		//Query to alter the table
	      	String query = "ALTER TABLE " + sTableName + " ADD " + sNameValuePair;
	      	//Executing the query
	      	statement.executeUpdate(query);
    	}

    	catch( Exception e )
		{
			ExceptionPrinter.StackTracePrint( e );
		}

    }

    public void DeleteField(String sTableName, String sFieldName)
    {
       	try
    	{
 			String query = "ALTER TABLE " + sTableName + " Drop " + sFieldName;

            // Step 5: Execute the query

            // executeUpdate() returns number of rows
            // affected by the execution of the statement
            int result = statement.executeUpdate(query);

    	}

    	catch( Exception e )
		{
			ExceptionPrinter.StackTracePrint( e );
		}

    }

    public void InsertRow()
    {
    	//This is just for reference on how to do this.
    	//the user should create sql statements in the following
    	//format too create a new row and the data as welll

    	//IE:
    	//SQL = "INSERT INTO sTableName (NAME, SALARY, CREATED_DATE) VALUES ('" + name + "','" + salary + "','" + LocalDateTime.now() + "')";
    }


    public void DisplayResults(ResultSet rs) throws SQLException
	{
       //if (DEBUG) Msg.Display("9");
        ResultSetMetaData metaData = rs.getMetaData();
       //if (DEBUG) Msg.Display("10");
        int columns=metaData.getColumnCount();
        String text="";
        int ni = 0;

        for (ni = 0; ni < columns; ++ni)
		{
	        text+=""+metaData.getColumnName(ni)+":\t";
	        text+=rs.getString(ni);
	        text+="</"+metaData.getColumnName(ni)+">";
	        text+="\n";
	        if (DEBUG) Msg.Display("The text is < "+ text + " >");

        }

        while(rs.next())
        	{
        		ni++;

//	        	if (DEBUG) Msg.Display("11");
//	            for(int i=1;i<=columns;++i)
//	            	{
//		            	if (DEBUG) Msg.Display("12");
//		                text+=""+metaData.getColumnName(i)+":\t";
//		                text+=rs.getString(i);
//		                text+="</"+metaData.getColumnName(i)+">";
//		                text+="\n";
//		                if (DEBUG) Msg.Display("The text is < "+ text + " >");
//            		}
//
//        text+="\n";
    		}

    		if (DEBUG) Msg.Display("The Column count of ni is < " + columns + " >");


	}

	private void UpdateTableVal(String sEXPath, String sMDBPath, String sTableName, String sFieldName, String sFieldValue, String sWhereName, String sWhereValue  )
	{


        try
        {
        		String[] CMD_ARRAY = { sEXPath, sMDBPath, sTableName, sFieldName, sFieldValue, sWhereName, sWhereValue };

        		for (String s : CMD_ARRAY);
//				Msg.Display(s);

				Process p = Runtime.getRuntime().exec(CMD_ARRAY);

				p.waitFor();

        }
    	catch (Exception ex)
    	{
       	 System.out.println("Oops! an error has occurred.");
        }


	}

	private void QueryDestroy()
	{
		AccessQuery.Destroy( query );
	}


	public static Connection getConnection (String db_url){
	    Connection conn = null;
	    try{
	        Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
	        conn = DriverManager.getConnection(db_url);
	    }catch(Exception e){
	        e.printStackTrace();
	    }
	    return conn;
	}








public static void display(ArrayList<Object> arr)
    {
        for (int i = 0; i < arr.size(); i++) {
            Msg.Display(arr.get(i) + " ");
        }
    }

// public static List<Map<String, String, String, String, String, String>> getRecordsFromResultSet(ResultSet rs) throws SQLException
// 	{
        // list the column names in the result
//       String[] columnNames = new String[rs.getMetaData().getColumnCount()];
//        for (int i = 0; i < columnNames.length; i++)
//            columnNames[i] = rs.getMetaData().getColumnName(i + 1);
//        // create a Map from each row
//        List<Map<String, String, String, String, String, String>> records = new Vector<Map<String, String, String, String, String, String>>();
//        while (rs.next()) {
//            Map<String, String, String, String, String, String> record = new HashMap<String, String, String, String, String, String>(columnNames.length);
//            for (int i = 0; i < columnNames.length; i++) {
//                String columnName = columnNames[i];
//                String columnValue = rs.getString(columnName);
//                String columnName1 = columnNames[i];
//                String columnValue1 = rs.getString(columnName);
//                String columnName2 = columnNames[i];
//                String columnValue2 = rs.getString(columnName);
//                String columnName3 = columnNames[i];
//                String columnValue3 = rs.getString(columnName);
//                String columnName4 = columnNames[i];
//                String columnValue4 = rs.getString(columnName);
//                String columnName5 = columnNames[i];
//                String columnValue5 = rs.getString(columnName);
//
//
//               // record.put(columnName, columnValue);
//            }
//            records.add(record);
        //}
        //return records;
 //   }

private String GetCUPS(String dbName, String SqlStatement)
{

	try
	{
			String sql = "SELECT * FROM [SheetCups] WHERE ([GroupNo]=1 AND [Yloc]<" + dy +  " AND [Xloc]<" + dx + ")";

			Portal.Execute("*admin:ewm:echo="  + DOUBLE_QUOTE+ "sql = <" + sql + " >" + DOUBLE_QUOTE);

			ResultSet rs2= null;

			Statement stmt = con.createStatement();


			rs2 = stmt.executeQuery(sql);

			int val = 0;

			int count = 0;
			int ValInt = 0;

			while(rs2.next())
			{
				val = rs2.getInt("ValenceNo");
				count = count + 1;
        		ValInt = (ValInt + val);
         		Portal.Execute("*admin:ewm:echo="  + DOUBLE_QUOTE+ "Valance Number is  " + ValInt + " and the val is < " + val + " > " + DOUBLE_QUOTE);
    		}

			Portal.Execute("*admin:ewm:echo="  + DOUBLE_QUOTE+ "Table contains " + count + " rows" + DOUBLE_QUOTE);

			rs2.close();
            rs2=null;


	}

	catch(Exception e)
	{
		ExceptionPrinter.StackTracePrint(e);
	}

		return val int;

}

	private int resultSetCount(ResultSet resultSet) throws SQLException
	{
		try
			{
		        int i = 0;
		        while (resultSet.next())
		        {
		            i++;
    			}
		    return i;
		    }
		    catch (Exception e)
		    {
		       System.out.println("Error getting row count");
		       e.printStackTrace();
		    }
    return 0;
	}

private String GetPTT(String dbName, String SqlStatement, String toolDesc)
{

	try
	{
//		  Portal.Execute("*admin:ewm:echo=" + DOUBLE_QUOTE + "Database Credentials" + DOUBLE_QUOTE);
//            String MDB_Filename = dbName;
//
//
//            //String URL = "jdbc:oracle:thin:@localhost:1521:XE";
//
//            //String URL = "jdbc:odbc:DRIVER={Microsoft Access Driver (*.mdb, *.accdb)};DBQ="+MDB_Filename;
//            String URL = "jdbc:odbc:Driver={Microsoft Access Driver (*.mdb)}; DBQ=" + MDB_Filename + ";DriverID=22;READONLY=true";
//
////          Portal.Execute("*admin:ewm:echo=" + DOUBLE_QUOTE + "Creating The Connection Object" + DOUBLE_QUOTE);
//
//            con = DriverManager.getConnection(URL);
//
          Portal.Execute("*admin:ewm:echo=" + DOUBLE_QUOTE + "Creating The Statement Object" + DOUBLE_QUOTE);

            mystmt = conn2.createStatement();

            Portal.Execute("*admin:ewm:echo=" + DOUBLE_QUOTE + "Constructing The SQL Query" + DOUBLE_QUOTE);

            String sql =  SqlStatement;

          Portal.Execute("*admin:ewm:echo=" + DOUBLE_QUOTE + "Executing The Query" + DOUBLE_QUOTE);

            rs = mystmt.executeQuery(sql);

          Portal.Execute("*admin:ewm:echo=" + DOUBLE_QUOTE + "getting ResultSetMetaData object" + DOUBLE_QUOTE);

            ResultSetMetaData rsmd = rs.getMetaData();

          Portal.Execute("*admin:ewm:echo=" + DOUBLE_QUOTE + "getting number of columns in 'rs'" + DOUBLE_QUOTE);

            int colCount = rsmd.getColumnCount();

          Portal.Execute("*admin:ewm:echo=" + DOUBLE_QUOTE + "Number Of Columns : "+colCount  + DOUBLE_QUOTE);

  		Portal.Execute("*admin:ewm:echo=" + DOUBLE_QUOTE + "column Details :" + DOUBLE_QUOTE );


 // 	 ResultSetMetaData metadata = rs.getMetaData();
   //   int columnCount = metadata.getColumnCount();

        	while (rs.next())
        		{

//					if(mysize == 11 )
//						{
//							completestring =  rs.getString("30") +"," + rs.getString("40") +"," + rs.getString("50") + "," + rs.getString("60") + "," + rs.getString("70") +  ",36," + rs.getString("90")+ "," +rs.getString("100") + "," + rs.getString("110") +"," + rs.getString("120") ;
//						}
//						else
//						{
//
//							completestring =  rs.getString("30") +"," + mstation +"," + rs.getString("50") + "," + rs.getString("60") + "," + rs.getString("70") + "," + query.IntGet("ToolType")+ "," + rs.getString("90")+ "," + muliti + "," + rs.getString("110") +"," + rs.getString("120") ;
//
//						}

			        String row = "";
			        for (int i = 3; i <= colCount; i++)
			        {
	//		        	Msg.Display("count: " + colCount + "----i: " + i );

			        	if(i == 22)
			        	{
			        		row += ",'" + rs.getString(i) + "'" ;
			        		i++;;
			        	}
			        	if(i == 23)
			        	{
			        		row += ",'" + toolDesc + "'" ;
							i++;
			        	}
			            row += "," + rs.getString(i);
			        }

//			        Msg.Display("row------" + row);
					completestring = row;

//		             colValue= rs.getString("110");
//		             IDnum= rs.getInt("ID");
//
//
//		             completestring =  rs.getString("30") + " - " + rs.getString("20") + " -" + rs.getString("40") + " - " + rs.getString("50") ;

        		}


			return completestring;

	}

   catch (SQLException e)
        {
            e.printStackTrace();
        }
        finally
        {
            //Closing The DB Resources

            //Closing the ResultSet object

            try
            {
                if(rs!=null)
                {
                    rs.close();
                    rs=null;
                }
            }
            catch (SQLException e)
            {
                e.printStackTrace();
            }

            //Closing the Statement object
            try
            {
                if(mystmt!=null)
                {
                    mystmt.close();
                    mystmt=null;
                }
            }
            catch (SQLException e)
            {
                e.printStackTrace();
            }

            //Closing the Connection object

            try
            {
                if(con!=null)
                {
                    con.close();
                    con=null;
                }
            }
            catch (SQLException e)
            {
                e.printStackTrace();
            }
        }
        return completestring;
    }




	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Declarations
	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=

//	Vector<Integer> toolInfo = new Vector<Integer>();
//	Vector<String> WZGinfo = new Vector<String>();
	Vector<String> Material = new Vector<String>();
//	Vector<String> partName = new Vector<String>();// part name
//	Vector<Integer> q = null;


	Connection connection = null;
//	AccessDb	db = AccessDb.Create();
//	AccessQuery	query = null;
//	String tdbpath = null;
	//String MDB_Filename = null;
//	File tdbFile = null;
//	boolean dbIsOpen=false;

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

	String tbl = null;//laser table
	int mtable = 0;//laser table
	String	die				= null;
	String	m_torchCode		= null;
	String	prog		= null;
	String pdbpath = null;
	String matname = null;
	double Holdx = 0.0;
	double Holdy = 0.0;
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
	boolean drop		= false;
	boolean Trpo		= false;
	boolean set			= true;
	boolean isHole		= false;
	boolean isPressureFoot	= false;
	boolean Rot         = true;
	boolean	oneRepo		= false;
	boolean isLaserTool = false;
	boolean film		= false;
	boolean fixDA = false;
	boolean sheetone = false;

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
	int 	howmany			= 0;
	int		Nowedrop		= 0;
	int		clamp1			= 0;
	int		clamp2			= 0;
	int		clamp3			= 0;
	int		clamp4			= 0;
	int		rpo				= 1;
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
	int		LaserTool = 0;
	int		FormTool = 0;
	int 	CutType = 0;
	int 	PAUD = 1;
	int		Fpaud = 0;
	int		HeadTool =0;
	int		laserMinus = 0;
	int     FirstTool = 0;
	String		HeadPTT = null;
	String		wheelPTT = null;

	double lowerD = 1.0;
	double repoLocation     = 0;
	double repoY = 0.0;
	double clrepo = 0.0;


//	Vector	Count;
//	Vector t;
//	Vector s;

	static int	m_maxHits	= 100;
	double			m_hits		= 1;
	int 		NoTools		= 0;
	int			nToolCount = 0;
	int			l_type  = 0;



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
	MiscAddr PTT = null;
	MiscAddr TD = null;
	MiscAddr FD = null;
	MiscAddr ID = null;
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

	AccessDb	db = AccessDb.Create();
	AccessDb	db2 = AccessDb.Create();
	AccessQuery	query;
//	String		sql;
//	String		pn = null;
//	String		cost = null;
	int pnindx, count;//
	String material, filename;
	double dx, dy, dz, tm;
	int tlindx;
	int countup = 0;
	int mysize;
	String completestring;
	String completestring2;
	String stmt = null;
	boolean dbIsOpen = false;
//	AccessDb	db = AccessDb.Create();
	String sMDBPath = null;
    Connection conn = null;
    Connection conn2 = null;
    ResultSet rs;
    ResultSet rs2;// greg added
    Statement statement = null;
    Statement mystmt = null;
    int nRowCount = 0 ;
    int nColCOunt = 0;
    String myQuery = null;
	String DOUBLE_QUOTE = "\"";
	int mstation = 0;
	String toolDesc = null;
   	int vNo3 = 0;

	Vector<Integer> toolInfo = new Vector<Integer>();
	Vector<String> WZGinfo = new Vector<String>();
	Vector<String> partName = new Vector<String>();// part name
	Vector<Integer> q = null;

	String tdbpath = null;
	String 	CMDBSetDBFile = null;
	String SetDBFile = null;
	String sql = null;
	File tdbFile = null;
	//boolean dbIsOpen=false;


}

