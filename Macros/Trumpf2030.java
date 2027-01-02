// cg.prog|combo|Programmer|OP|BES|GKK|Other
// cg.gas|combo|Cutting Gas|Oxygen|Compressed Air|Nitrogen
// cg.matltype|combo|Material|Mild Steel|Stainless Steel|Aluminum|Stainless Coated|Galvanize
// cg.oshooth|dbl|Over Shoot Height|40.0
// cg.man|combo|Auto Load|ON|OFF|01F
// cg.paint|combo|Cut painted parts|OFF|ON|Box
// cg.unload|dbl|Head Position|3110.0
// cg.refx|dbl|Offset X|-1.5
// cg.refy|dbl|Offset Y|-4.5
// cg.refxb|dbl|Offset X Box|17.2
// cg.head|int|Head|5
// cg.sprint|combo|Sprint Line|OFF|ON

import Weng.System.*;
import Weng.Modeler.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.CodeGen.*;
import Weng.Access.*;
import java.io.*;
import java.util.*;

public class Trumpf2030 implements WengMacro
{
	private final String DBPATH = "v:\\Program Files\\WE-CIM\\20.0\\Database\\cmdb.mdb";	
	private final boolean DEBUG = false;
	private final boolean TYPE = false;
		
	private double RAPID_RATE = 28200000.;		// ipm (previously a constant)
	private final double BURN_START_TIME = .041;		
		

	boolean m_useSeqNum = true;
	int m_seqNum = 1;
	int m_seqNumInc = 2;
	
	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// BEGIN inner class defn.
	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	
	public class Params
	{
		public Params( String material_name, double thickness, 
						int pierce_method, int pierce_type, int pierce_cutting, int cut_method,
						int cut_type, int cutting )						
		{
			m_material_name = material_name;
			m_thickness = thickness;
			m_pierce_method = pierce_method;
			m_pierce_type = pierce_type;
			m_pierce_cutting = pierce_cutting;
			m_cut_method = cut_method;
			m_cut_type = cut_type;
			m_cutting = cutting;

		}
		
		public String MaterialName()	{ return m_material_name; }
		public double Thickness()		{ return m_thickness; }
		public int pierce_method()		{ return m_pierce_method; }
		public int pierce_type()		{ return m_pierce_type; }
		public int pierce_cutting()		{ return m_pierce_cutting; }
		public int cut_method()		{ return m_cut_method; }
		public int cut_type()		{ return m_cut_type; }
		public int cutting()		{ return m_cutting; }		

		

		private String	m_material_name;
		private double	m_thickness;
		private int	m_pierce_method;
		private int	m_pierce_type;
		private int	m_pierce_cutting;
		private int	m_cut_method;
		private int	m_cut_type;
		private int	m_cutting;
		
		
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
			
//			fileStatus = output.Open();
	
			output.Open();

			
			while ( !clfile.AtEnd() )
			{
				clfile.Read();

				if (DEBUG && TYPE) output.Dump( "  >> record type: " + clfile.RecType() );

				switch ( clfile.RecType() )
				{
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
				case Clfile.eToolChangeEnd:
					ToolChange();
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
		SymbolsInit();


		G40.Uncond();

		M41.Uncond();


		LASER.Uncond(0);
	}

	private void Finalize()
	{
		clfile = null;
		output = null;
	}
	

	
	private int GetLaserCode( String material_name )
	{
		AccessDb	db;
		AccessQuery	query;
		String		sql;
		int		cost;
		// cost is used for laser code
		cost = 0;
		
		db = AccessDb.Create();
		if ( db.Open(DBPATH) )
		{
			query = AccessQuery.Create( db );
			
			sql = "SELECT * FROM [Material Inventory] "
				+ "WHERE (Description=\"" + material_name + "\")";
				
			query.Execute( sql );

			query.MoveIncr(0);
			cost = query.IntGet("Cost Per Unit");
			
			AccessQuery.Destroy( query );
		}
		db.Close();
		AccessDb.Destroy( db );			
		
		return cost;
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

		Calendar calendar = Calendar.getInstance();
		int day = calendar.get(java.util.Calendar.DATE);
		int month = (calendar.get(java.util.Calendar.MONTH)+1);
		int year = calendar.get(java.util.Calendar.YEAR);

		ProgNum.LimitsSet( 1, 9999 );
		prognum = ProgNum.NextGet();

		filename = CNCFile();
		int cost = GetLaserCode( Model.StringGet("MatCfg") );			
		String paint = Model.StringGet( "cg.paint" );
		String man = Model.StringGet( "cg.man" );			
		String mach = Model.StringGet("MachCfg");		
		material = Model.StringGet("MatCfg");
		if( paint.equalsIgnoreCase("OFF") )	
		{		
			dx = Model.DoubleGet("Length");
			dy = Model.DoubleGet("Width") ;
		}
		else
		{
			dx = 3092.0;
			dy = 1446.8;			
		}	
		dz = Model.DoubleGet("Thickness");
//		weight = Model.DoubleGet("Materialweight");
		prog = Model.StringGet( "cg.prog" );

						
		
		density =0.283 / 2.204622;// 4/29/02
		weight = ((dx/25.4) * (dy/25.4) * (dz/25.4)) * density;
//		output.Dump( "Weight: " + weight );
		ParamsGet();
		if (DEBUG) output.Dump( "====>StartProgram()" );

		output.Dump( "BD" );
		output.Dump( "SET_METRIC" );
		output.Dump( "BEGIN_EINRICHTEPLAN_INFO" );
		output.Dump( "ZA,MM,28" );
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
		output.Dump( "MM,AT,1, 200,1,1,,'Lagergutbezeichnung'					,,'',T" );
		output.Dump( "MM,AT,1, 210,1,1,,'Palettierungsflag'                     ,,'Bool',Z");
		output.Dump( "MM,AT,1, 220,1,1,,'Palettierungmodus'                     ,,'',Z");
		output.Dump( "MM,AT,1, 230,1,1,,'Palette putzen'                        ,,'Bool',Z");
		output.Dump( "MM,AT,1, 240,1,1,,'Sauger putzen'                         ,,'Bool',Z");
		output.Dump( "MM,AT,1, 250,1,1,,'SystemPalletType'                      ,,'',T");
		output.Dump( "MM,AT,1, 260,1,1,,'Bearbeitungszeit PierceLine'           ,,'min',Z");
		output.Dump( "MM,AT,1, 270,1,1,,'Schneidlänge'                          ,,'mm',Z");
		output.Dump( "MM,AT,1, 280,1,1,,'viewer name machine'                   ,,'',T");
		output.Dump( "ZA,DA,1" );
		output.Dump( "DA,'L2510',3,'Sin 840D',1,'Rittal Corporation','" + CNCFile() + "','"+ prog +"'," );
		output.Dump( "*  '" + month + "/" + day + "/" + year + "','',1," );
		output.Dump( "*  ''," + prognum + "," );
		output.Dump( "*  '" + material +"'," + CT.Uncond(weight) + ",77.82,'',0,1,'','',0,1,1,1,'',0.00,4837.438,'TruLaser 2030 (L03)'" );//********need time here********
		output.Dump( "ENDE_EINRICHTEPLAN_INFO" );		
		output.Dump( "C" );
		output.Dump( "BEGIN_SHEET_TECH" );
		output.Dump( "C" );
		output.Dump( "ZA,MM,9" );
		output.Dump( "MM,AT,1,  10,1,1,,'Tabellenidentifikator'            ,,'',T" );
		output.Dump( "MM,AT,1,  20,1,1,,'Blechmass X'                      ,,'mm',Z" );
		output.Dump( "MM,AT,1,  30,1,1,,'Blechmass Y'                      ,,'mm',Z" );
		output.Dump( "MM,AT,1,  40,1,1,,'Blechmass Z'                      ,,'mm',Z" );;
		output.Dump( "MM,AT,1, 200,1,1,,'TRUMPF-Kennung'                   ,,'',Z" );
		output.Dump( "MM,AT,1, 220,1,1,,'Blechmass X real'                 ,,'mm',Z" );
		output.Dump( "MM,AT,1, 230,1,1,,'Blechmass Y real'                 ,,'mm',Z" );
		output.Dump( "MM,AT,1, 240,1,1,,'Materialkennung'                  ,,'',T" );
		output.Dump( "MM,AT,1, 260,1,1,,'Werkstoffdichte'                   ,,'',Z" );
		output.Dump( "C" );
		output.Dump( "ZA,DA,1" );
		
		output.Dump( "DA,'SHT-1',"
					+ CT.Uncond(dx) + "," + CT.Uncond(dy) + "," + CT.Uncond(dz)
					+ ",1," + CT.Uncond(dx) + "," + CT.Uncond(dy) + "," + material + ",0.248" );
		output.Dump( "C" );
		output.Dump( "ENDE_SHEET_TECH" );
		output.Dump( "C" );
		output.Dump( "BEGIN_SHEET_LOAD" );
		output.Dump( "C" );
		output.Dump( "ZA,MM,25" );
		output.Dump( "MM,AT,1,  10,1,1,,'Tabellenidentifikator'            ,,'',T" );
		output.Dump( "MM,AT,1,  70,1,1,,'TRUMPF-Kennung'                   ,,'',Z" );
		output.Dump( "MM,AT,1, 100,1,1,,'maximale Bearbeitungsposition X'  ,,'in',Z" );
		output.Dump( "MM,AT,1, 110,1,1,,'maximale Bearbeitungsposition Y'  ,,'in',Z" );
		output.Dump( "MM,AT,1, 500,1,1,,'Beladegeraet'                     ,,'',Z" );
		output.Dump( "MM,AT,1, 520,1,1,,'LIFT_SAUGERGRUPPE_1'              ,,'',Z" );
		output.Dump( "MM,AT,1, 530,1,1,,'LIFT_SAUGERGRUPPE_2'              ,,'',Z" );
		output.Dump( "MM,AT,1, 540,1,1,,'LIFT_SAUGERGRUPPE_3'              ,,'',Z" );
		output.Dump( "MM,AT,1, 550,1,1,,'LIFT_SAUGERGRUPPE_4'              ,,'',Z" );
		output.Dump( "MM,AT,1, 580,1,1,,'Lift Doppelblechdet aktiv'        ,,'Bool',Z" );
		output.Dump( "MM,AT,1, 590,1,1,,'Lift abschaelen'                  ,,'Bool',Z" );
		output.Dump( "MM,AT,1, 620,1,1,,'Blechanschlag'                    ,,'',Z" );
		output.Dump( "MM,AT,1, 630,1,1,,'Blechlage vermessen'              ,,'',Z" );
		output.Dump( "MM,AT,1, 640,1,1,,'Messbereich X'                    ,,'mm',Z" );
		output.Dump( "MM,AT,1, 650,1,1,,'Messbereich Y'                    ,,'mm',Z" );
		output.Dump( "MM,AT,1, 660,1,1,,'Kalibrierung'                     ,,'Bool',Z" );
		output.Dump( "MM,AT,1, 690,1,1,,'Palettenwechselart'               ,,'',Z" );
		output.Dump( "MM,AT,1, 700,1,1,,'Messecke'                         ,,'',Z" );
		output.Dump( "MM,AT,1, 720,1,1,,'Spreizmagnet (Lift)'                   ,,'Bool',Z" );
		output.Dump( "MM,AT,1, 730,1,1,,'Drehzylinder  (Lift)'                  ,,'Bool',Z" );		
		output.Dump( "MM,AT,1, 810,1,1,,'Einzelsaugeranwahl'               ,,'',Z" );
		output.Dump( "MM,AT,1, 820,1,1,,'Blech beim Beladen ausrichten'         ,,'',Z");		
		output.Dump( "MM,AT,1, 830,1,1,,'Codierung Einzelsauger 1'         ,,'',Z" );
		output.Dump( "MM,AT,1, 840,1,1,,'Codierung Einzelsauger 2'         ,,'',Z" );
		output.Dump( "MM,AT,1, 850,1,1,,'Saugermodus'                           ,,'',Z");		
		output.Dump( "C" );
		
		// The digit here indicated how many lines follow
		output.Dump( "ZA,DA,1" );
		// Sheet load information.CT.Uncond(dx)
					
					if( paint.equalsIgnoreCase("OFF") )	
					{
						if( man.equalsIgnoreCase("ON") )	
						{					
							
						output.Dump( "DA,'SHL-1',1,"
									+ CT.Uncond( dx - .57) + "," + CT.Uncond(dy - .49) + ",5,0,0,0,0,1,1,3,1,50,50,1,1,3,1,1,0,0,'00000000'," );
						}
						if( man.equalsIgnoreCase("01F") )	
						{					
							
						output.Dump( "DA,'SHL-1',1,"
									+ CT.Uncond( dx - .57) + "," + CT.Uncond(dy - .49) + ",5,0,0,0,0,1,1,3,1,50,50,1,1,3,1,1,0,0,'01F'," );
						}						
						if( man.equalsIgnoreCase("OFF") )
						{
						output.Dump( "DA,'SHL-1',1,"
									+ CT.Uncond( dx - .57) + "," + CT.Uncond(dy - .49) + ",1,0,0,0,0,1,1,1,1,50,50,1,1,1,1,1,0,0,'00000000'," );
							
						}			
					}				
					// sheet load for pained parts			
					else
					{
						output.Dump( "DA,'SHL-1',1,"
								+ CT.Uncond( dx - .57) + "," + CT.Uncond(dy - .49) + ",1,0,0,0,0,1,1,3,0,50,50,0,1,1,1,1,0,0,'00000000'," );
					}
						if( man.equalsIgnoreCase("01F") )	
						{					
							output.Dump( "*  '00000000',1" );
						}
						else
						{
							output.Dump( "*  '00000000',0" );
						}	
				
		output.Dump( "ENDE_SHEET_LOAD" );
		
		output.Dump( "BEGIN_SHEET_UNLOAD");
		output.Dump( "C");
		output.Dump( "ZA,MM,2");
		output.Dump( "MM,AT,1,  10,1,1,,'Tabellenidentifikator'            ,,'',T");
		output.Dump( "MM,AT,1, 580,1,1,,'Entladegeraet'                    ,,'',Z");
		output.Dump( "C");
		output.Dump( "ZA,DA,1");
		output.Dump( "DA,'SHU-1',1");
		output.Dump( "C");
		output.Dump( "ENDE_SHEET_UNLOAD");

		output.Dump( "C" );
		output.Dump( "BEGIN_LTT_CALLS" );
		output.Dump( "C" );
		output.Dump( "ZA,MM,1" );
		output.Dump( "MM,AT,1,  10,1,1,,'Tabellenidentifikator'          ,,,T" );
		output.Dump( "C" );
		output.Dump( "ZA,DA,1" );
		int head = Model.IntGet("cg.head");			
		output.Dump( "DA,'" + TechTable() + head + "'" );
		output.Dump( "C" );
		output.Dump( "ENDE_LTT_CALLS" );
		output.Dump( "C" );
		output.Dump( "C" );
		output.Dump( "BEGIN_PROGRAMM" );
		output.Dump( "C" );
		output.Dump( "ZA,MM,5" );
		output.Dump( "MM,AT,1,  10,1,1,,'Programmnummer'                   ,,'',T" );
		output.Dump( "MM,AT,1,  20,1,1,,'Programmtyp'                      ,,'',T" );
		output.Dump( "MM,AT,1,  30,1,1,,'Bemerkung'                        ,,'',T" );
		output.Dump( "MM,AT,1,  40,1,1,,'Bearbeitungszeit'                 ,,'min',Z" );
		output.Dump( "MM,AT,1,  50,1,1,,'Dateityp'                              ,,'',T" );
		output.Dump( "C" );
		output.Dump( "ZA,DA,1" );
		output.Dump( "DA,'" + filename + "','HP','',0.17,'LST'" );
		output.Dump( "START_TEXT" );
		
		CondOutput( " MSG( \"MAIN PROGRAMME NUMBER," + filename + "\" )" );
		
		CondOutput( " MSG( \"DIMENSION OF SHEET: "
					+ CT.Uncond(dz) + " X " + CT.Uncond(dx) + " X " + CT.Uncond(dy)
					+ " MATERIAL ID: -0.0000\" )" );
					
		CondOutput( " G71" );
		CondOutput( " F180000" );
 		CondOutput( " TC_POS_LEVEL(" + overshoot + ")" );

		CondOutput( " TC_SHEET_TECH(\"SHT-1\")" );
		CondOutput( " TC_SHEET_LOAD(\"SHL-1\")" );
		if( paint.equalsIgnoreCase("ON") )
		{
			CondOutput( " TRANS X" + Model.DoubleGet( "cg.refx" ) +  "Y" + Model.DoubleGet( "cg.refy" ) );			
		}
		if( paint.equalsIgnoreCase("Box") )
		{
			CondOutput( " TRANS X" + Model.DoubleGet( "cg.refxb" ) +  "Y" + Model.DoubleGet( "cg.refy" ) );			
//			CondOutput( " TRANS X17.04 Y-5.0" );			
		}				

	}

	private void EndProgram()
	{


		if (DEBUG) output.Dump( "====>EndProgram()" );
		String paint = Model.StringGet( "cg.paint" );
		double unload = Model.DoubleGet( "cg.unload" );			
// cg.unload|dbl|Head Position|3110.0
		if( paint.equalsIgnoreCase("ON") )
		{
			m_time +=.6;			
		}
		if( paint.equalsIgnoreCase("Box") )
		{
			m_time +=.6;									
		}

		// CondOutput( " TC_TOOL_POSITION(CHANGE)" );
		
//		CondOutput( " TC_PART_UNLOAD(\"PAU-2\")" );
		CondOutput( " TC_LASER_OFF(2)" );;
		if( paint.equalsIgnoreCase("ON") )
		{	
			CondOutput( " G00 X"+ CT.Uncond(unload) + " Y100.0" );
		}
		if( paint.equalsIgnoreCase("BOX") )
		{	
			CondOutput( " G00 X"+ CT.Uncond(unload) + " Y100.0" );
		}				
		CondOutput( " M30" );
		CondOutput( " MSG(\"CYCLE TIME " + CT.Uncond(m_time) + "\")" );		
		output.Dump( "STOP_TEXT" );
		output.Dump( "ENDE_PROGRAMM" );
		output.Dump( "ED" );
		String matl = Model.StringGet("cg.matltype").toUpperCase();				
 		if (matl.equalsIgnoreCase("Stainless Coated"))
 		{		
			Msg.Display( "2030 Cycle time : " +CT.Uncond(m_time) + "\n" +
			" 2503 Cycle time : " + CT.Uncond((m_time*1.1))	);
 		}
 		else
  		{		
			Msg.Display( "2030 Cycle time : " +CT.Uncond(m_time) + "\n" +
			" 2030 SST coated Cycle time : " + CT.Uncond((m_time*1.6)) + "\n" +					
			" 2503 Cycle time : " + CT.Uncond((m_time*1.7))	);
 		}					
		
		Model.StringSet("Customer", "2705034");	
		Model.StringSet("CycleTime", CT.Uncond(m_time));			
//		Msg.Display( "Cycle time 2503: " + (m_time*1.7) );		
		
	}

	private void ToolChange()
	{
		DbTool dbTool;
		int nextToolType;
		int ToolNo;
		m_engaged = false;		
		CondOutput( LASER.Uncond(0) + "(1)" );
//		Disengage();
		int	doff= clfile.Int("Doff");		

		dbTool = clfile.Entity().Tool();

		ToolNo = dbTool.IntGet("NC_Code_Number");
		DbEntity dbEntity = clfile.Entity( );

//		X.Set(1000);
//		Y.Set(0);			
		if(lastToolNo == 0)
		{
			lastToolNo = ToolNo;
		}

		if (DEBUG) output.Dump( "====>ToolChange()");

		if ( (ToolNo -100 ) + (lastToolNo - 100 ) > 33 )
		{
										
//			CondOutput( ";GOTOF ENTRY_LASER:" );			
//			CondOutput( ";ENTRY_LASER:" );
			CondOutput( " TC_POS_LEVEL(" + overshoot + ")" );
			m_dis = true;			
		}
		else
		{
			m_dis = false;	
		}		

		lastToolNo = dbTool.IntGet("NC_Code_Number");

		GRESET.Uncond();			// cause the next G-code to output when needed
//		Msg.Diagnostic( "Tool change Punch: " + m_time );
		mylead = 0;// updated 1-9-2017
	}

	private String Rapid( double xe, double ye, boolean force )
	{
		String block = "";

		m_engaged = false;

		if ( X.Delta( xe ) || Y.Delta( ye ) )
		{
			double dx = xe - X.Curr();
			double dy = ye - Y.Curr();

			m_time += (Math.sqrt( dx*dx + dy*dy ) / RAPID_RATE);			
			block = G00.Uncond() + X.AbsUncond( xe ) + Y.AbsUncond( ye );			
		}

		return block;
	}

	private void Line()
	{
		double xe = clfile.Xe() * m_cf;
		double ye = clfile.Ye() * m_cf;
		double xs = clfile.Xs() * m_cf;
		double ys = clfile.Ys() * m_cf;			
		Params	params;	
		Line line = clfile.Line( ); 
		toolNo = clfile.Int("NC_Code_Number");		
		int doff= clfile.Int("Doff");		
		String mach = Model.StringGet("MachCfg");
		m_time += (line.ArcLen( ) / Feedrate());
		int head = Model.IntGet("cg.head");			
		
		DbEntity dbEntity;		
 		dbEntity = clfile.Entity( );
 		String cutback = dbEntity.StringGet("cutback");			
		if ( cutback != null)
		{

			CondOutput( ";ENTRY_LASER:" );			

					
			CondOutput( G00.Cond() + X.AbsCond( xs ) + Y.AbsCond( ye + 10.0 ));
			CondOutput(" TC_SHEET_THICK(\"" + TechTable() + head + "\")" );
			CondOutput( G01.Cond() + X.AbsCond( xs ) + Y.AbsCond( ye - 6.0 ));
			CondOutput( LASER.Uncond(1) + "(6,\"" + TechTable() + head +"\",0,100)" );
			CondOutput( G01.Cond() + X.AbsCond( xs ) + Y.AbsCond( ye + 10.0 ));	
			CondOutput( LASER.Uncond(1) + "(5,\"" + TechTable() + head +"\",0,100)" );
			CondOutput( G01.Cond() + X.AbsCond( xs ) + Y.AbsCond( ys - 10.0 ));	
			CondOutput( LASER.Uncond(1) + "(6,\"" + TechTable() + head +"\",0,100)" );
			CondOutput( G01.Cond() + X.AbsCond( xs ) + Y.AbsCond( ys + 6.0 ));																
//			block3 = "1 #SY=" + CT.Uncond( ye );
//			block4 = "1 #EX=" + CT.Uncond( xs );
//			block5 = "1 #EY=" + CT.Uncond( ys );															
//			CondOutput("--------------------------------------");
			m_engaged = true;
//			myblock = 1;			
		}		
 		String mycutback = dbEntity.StringGet("mycutback");					
		if ( mycutback != null)
		{

//			CondOutput( ";ENTRY_LASER:" );			

					
			CondOutput( G00.Cond() + X.AbsCond( xs ) + Y.AbsCond( ys ));
			CondOutput( LASER.Uncond(1) + "(5,\"" + TechTable() + head +"\",0,100)" );
			
//			CondOutput(" TC_SHEET_THICK(\"" + TechTable() + head + "\")" );
			CondOutput( G01.Cond() + X.AbsCond( xe ) + Y.AbsCond( ye ));
			CondOutput( LASER.Uncond(1) + "(6,\"" + TechTable() + head +"\",0,100)" );
			//CondOutput( G01.Cond() + X.AbsCond( xs ) + Y.AbsCond( ye + 10.0 ));	
			//CondOutput( LASER.Uncond(1) + "(5,\"" + TechTable() + head +"\",0,100)" );
			//CondOutput( G01.Cond() + X.AbsCond( xs ) + Y.AbsCond( ys - 10.0 ));	
			//CondOutput( LASER.Uncond(1) + "(6,\"" + TechTable() + head +"\",0,100)" );
			//CondOutput( G01.Cond() + X.AbsCond( xs ) + Y.AbsCond( ys + 6.0 ));																
//			block3 = "1 #SY=" + CT.Uncond( ye );
//			block4 = "1 #EX=" + CT.Uncond( xs );
//			block5 = "1 #EY=" + CT.Uncond( ys );															
//			CondOutput("--------------------------------------");
			m_engaged = true;
//			myblock = 1;			
		}		
				
		
		
				
				
		if ( !m_engaged )
		Engage();
 		String tab = dbEntity.StringGet("tab");	
 		double mytab = 	dbEntity.DoubleGet("tab");			
		DbCurve dbCurve = DbCurve.DbCurve( dbEntity );
		Point trimE = null;		
		trimE = dbCurve.PtOnCurve((dbCurve.Length()-(mytab))/dbCurve.Length());									
		if ( X.Delta( xe ) || Y.Delta( ye ) )
		{
			String block;

			if (DEBUG) output.Dump( "====>Line()" );

				block = G01.Cond() + X.AbsCond( xe ) + Y.AbsCond( ye );
				if ( tab != null)
				{
					xe = trimE.X();
					ye = trimE.Y();
					block = G01.Uncond() + X.AbsCond( xe ) + Y.AbsCond( ye );	
				}	
				

			if (COMP.Symbol() != G40 && clfile.Entity().IsLeadOut())
				block += (G40.Uncond() + D.Uncond(0));

			if ( cutback == null) CondOutput( block );
		}
		if(mylead == 1)
		{

			params = ParamSetFind();
			if (params == null)
			{
				output.Dump( "ERROR: NO ENTRY IN TABLE FOR CURRENT MATERIAL & THICKNESS");
			}
			else
			{
			
				ParamTableOutput( params );
				
				if (DEBUG) output.Dump( "After Table Output");
			}			
			++mylead;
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
		Params	params;	
		toolNo = clfile.Int("NC_Code_Number");		
//		int doff= clfile.Int("Doff");		
		String mach = Model.StringGet("MachCfg");

		if ( !m_engaged )
			Engage();		
					

		Arc arc = clfile.Arc();
		DbCurve dbCurve = DbCurve.DbCurve( clfile.Entity());
//		m_time += (arc.ArcLen() / Feedrate());
		m_time += (dbCurve.Length() / Feedrate());		
//		m_time += (arc.ArcLen() / 1);		
//	m_time += 10.0;
//output.Dump( "====>feed()--------------------" + arc.ArcLen() );
//output.Dump( "====>feed()--------------------" + dbCurve.Length() );

		if (DEBUG) output.Dump( "====>Arc()" );

			CondOutput( ARC.Cond( clfile.RecType() ) +
						X.AbsUncond( xe ) + Y.AbsUncond(ye ) +
						I.Uncond( xc - xs ) + J.Uncond( yc - ys ) );		
		if(mylead == 1)
		{

				params = ParamSetFind();
				if (params == null)
				{
					output.Dump( "ERROR: NO ENTRY IN TABLE FOR CURRENT MATERIAL & THICKNESS");
				}
				else
				{
				
					ParamTableOutput( params );
					
					if (DEBUG) output.Dump( "After Table Output");
				}			
			++mylead;			
		}		
	}
	
	private void Feature()
	{
	}

	private void FeatureEnd()
	{
	}	



	private void Engage()
	{
		DbCurve dbCurve;
		Params	params;
		if ( !m_engaged )
		{
//			int doff= clfile.Int("Doff");
//			int LaserCode = GetLaserCode( Model.StringGet("MatCfg") );
//			String mach = Model.StringGet("MachCfg");
//			DbEntity dbEntity = clfile.Entity( );				
			if (DEBUG) output.Dump( "====>Engage()" );

			double xs = clfile.Xs() * m_cf;
			double ys = clfile.Ys() * m_cf;
			CondOutput( ";ENTRY_LASER:" );			
			CondOutput( Rapid( xs, ys, false ) );
			
				params = ParamSetFind();
				if (params == null)
				{
					output.Dump( "ERROR: NO ENTRY IN TABLE FOR CURRENT MATERIAL & THICKNESS");
				}
				else
				{
				
					ParamTableOutput( params );
					
					if (DEBUG) output.Dump( "After Table Output");
				}

			m_time += BURN_START_TIME;

		}
		++mylead;
		m_engaged = true;
		

	}
	
	private void Disengage()
	{
		if ( m_engaged )
		{
//			if (m_dis)
//			{
				if (DEBUG) output.Dump( "====>Disengage()" );				

			if(my_sprint == 0)
			{
				CondOutput( LASER.Uncond(0) + "(1)" );	
			}
			else
			{
				CondOutput( LASER.Uncond(0) + "(3)" );
			}


//				CondOutput( LASER.Uncond(0) + "(1)" );
				GRESET.Uncond();	// cause the next G-code to output when needed
//			}
		Params	params;
				params = null;//ParamSetFind();			
			m_engaged = false;
		}
		mylead = 0;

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
	
	private void ParamsGet()
	{
		String [] raw;
		String key;
		String path;
		int indx;
		
		m_params = null;
		
		// The parameter file is located in the same folder as the CMDB.
//		key = Registry.REGROOT + "\\ConfigurationManager";
//		path = Registry.StringGet( key, "Database" );
//		if (DEBUG) output.Dump("path <" + path + ">");		
//		indx = path.lastIndexOf("\\");
//		if (indx > 0)
//		{
			
		// cg.sprint|combo|Sprint Las|OFF|ON
		sprint = clfile.Str( "cg.sprint" );
		my_sprint = ((sprint.compareToIgnoreCase("On") == 0) ? 1 : 0);		
		if(my_sprint == 0)
		{
			path = "v:\\Program Files\\WE-CIM\\20.0\\Database\\laser.params";	
		}
		else
		{
			path = "v:\\Program Files\\WE-CIM\\20.0\\Database\\laser-SL.params";
		}		
//			path = path.substring( 0, (indx+1) ) + "laser.params";
			if (DEBUG) output.Dump("path <" + path + ">");			
			
			try
			{
				raw = FileRead( path );
			
				ParamsGet( raw );
			}
			catch (Exception e)
			{
				// Something really bad happened.
			}
//		}
		
		if (m_params == null)
		{
			// This could mean a number of things:
			// 1. The file was not found.
			// 2. The file was empty.
			// 3. The file was badly formatted.
			// 4. The file did not contain the specified material.
			Msg.Display( "ERROR: Encountered problems with the file <" + path + ">" );
		}
	}

	private Params ParamsParse( String raw )
	{
		Params result;
		StringTokenizer st;
		String str;
		String material_name;
		double thickness;
		double advanced_off;
		int pierce_method ;
		int pierce_type;
		int pierce_cutting; 
		int cut_method;
		int cut_type; 
		int cutting; 
			
		int cut_code;

		result = null;
		
		// Expecting "material | thickness | cutcode"
		st = new StringTokenizer( raw, "|" );
		if (st.countTokens() == 8)
		{
			// NOTE: We eliminate case-sensitivity here.
			material_name = st.nextToken().trim().toUpperCase();

//pierce_method = Integer.parseInt( str);
			str = st.nextToken().trim();
			thickness = Double.parseDouble( str );

			str = st.nextToken().trim();
			pierce_method = Integer.parseInt( str );

			str = st.nextToken().trim();
			pierce_type = Integer.parseInt( str );

			str = st.nextToken().trim();
			pierce_cutting = Integer.parseInt( str );

			str = st.nextToken().trim();
			cut_method = Integer.parseInt( str );

			str = st.nextToken().trim();
			cut_type = Integer.parseInt( str );

			str = st.nextToken().trim();
			cutting = Integer.parseInt( str );
					


			result = new Params(material_name, thickness, 
 								pierce_method, pierce_type, pierce_cutting, cut_method,
 								cut_type, cutting );
		}
		
		return result;
	}
	
	// Loads the entire contents of the given text file into an array of strings.
	private String[] FileRead( String file ) throws IOException
	{
		BufferedReader rdr = new BufferedReader(new FileReader(file));
		Vector s = new Vector();

		while (true)
		{
			String line = rdr.readLine();
			if (line == null)
				break;
			s.addElement(line);
		}

		rdr.close();

		String[] a = new String[s.size()];
		s.copyInto(a);

		return a;
	}

	private void ParamsGet( String [] raw )
	{
		Params param_set;
		String material_name;
		String str;

		int count, indx;
		
		count = raw.length;
		for (indx = 0; indx < count; ++indx)
		{
			str = raw[indx].trim();
			
			if (str.length() < 1)
				continue;  // skip this blank line
				
			if (str.charAt(0) == '/')
				continue;  // skip this commented line
			
			param_set = ParamsParse( str );
			if (param_set != null)
			{
				if (m_params == null)
					m_params = new Vector();
				
				m_params.add( param_set );
			}
		}
	}
	private String MyMaterial()
	{
		String	name;
		String	dstName;
		int		indx, jndx;
		
		dstName = "VIEWER";
		
		name = Model.StringGet("cg.lasercode").toUpperCase();
		if (DEBUG) output.Dump( "<My name " + name + ">" );		
		if (name != null)
		{
			indx = name.indexOf(' ');
			//jndx = name.lastIndexOf('.');
			
			//if (jndx < indx)
			//	jndx = srcName.length();
	
			//if (jndx > indx)
			//{
				dstName = name.substring( 0, indx );
			//}
		}
		
		if (DEBUG) output.Dump( "<My Material " + dstName + ">" );
		
		return dstName;
	}
	private String TechTable()
	{
		double dz = Model.DoubleGet("Thickness");
		String gas = Model.StringGet("cg.gas").toUpperCase();
		String matl = Model.StringGet("cg.matltype").toUpperCase();				
		String	TableName = null;		
		int head = Model.IntGet("cg.head");				
		if (matl.equalsIgnoreCase("Mild Steel") & gas.equalsIgnoreCase("Oxygen"))
		{
			if(dz == 1.0) TableName = "ST004OC1";
			if(dz == 0.9) TableName = "ST004OC1";	
			if(dz == 1.2) TableName = "ST005OC1";
			if(dz == 1.5) TableName = "ST006OC1";			
			if(dz == 2.0) TableName = "ST008OC1";
			if(dz == 2.5) TableName = "ST010OC1";
			if(dz == 3.0) TableName = "ST012OC1";
			if(dz == 3.5) TableName = "ST014OC1";
			if(dz == 4.0) TableName = "ST016OC1";
			if(dz == 4.5) TableName = "ST018OC1";			
			if(dz == 6.4) TableName = "T2D-6334";			
			if(dz == 9.5) TableName = "ST038OC1";
			if(dz == 12.7) TableName = "ST050OC1";																					
		}
		if (matl.equalsIgnoreCase("Mild Steel") & gas.equalsIgnoreCase("Compressed Air"))
		{
			if(dz == 1.0) TableName = "ST004AC1";
			if(dz == 0.9) TableName = "ST004AC1";	
			if(dz == 1.2) TableName = "ST005AC1";
			if(dz == 1.5) TableName = "ST006AC1";			
			if(dz == 2.0) TableName = "ST008AC1";
															
		}
		if (matl.equalsIgnoreCase("Mild Steel") & gas.equalsIgnoreCase("Nitrogen"))
		{
			if(dz == 1.0) TableName = "ST004NC1";
			if(dz == 0.9) TableName = "ST004NC1";	
			if(dz == 1.2) TableName = "ST005NC1";
			if(dz == 1.5) TableName = "ST006NC1";			
			if(dz == 2.0) TableName = "ST008NC1";
			if(dz == 2.5) TableName = "ST010NC1";
			if(dz == 3.0) TableName = "ST012NC1";
																					
		}

		if (matl.equalsIgnoreCase("Galvanize") & gas.equalsIgnoreCase("Nitrogen"))
		{
			if(dz == 1.0) TableName = "SS004NC1";
			if(dz == 0.9) TableName = "SS004NC1";	
			if(dz == 1.2) TableName = "SS005NC1";
			if(dz == 1.5) TableName = "SS15MMGALV";			
			if(dz == 2.0) TableName = "SS2MMGALV";
			if(dz == 2.5) TableName = "SS010NC1";
			if(dz == 3.0) TableName = "SS012NC1";
			if(dz == 3.5) TableName = "SS014NC1";
			if(dz == 4.0) TableName = "SS016NC1";	
		}						
		if (matl.equalsIgnoreCase("Stainless Steel") & gas.equalsIgnoreCase("Nitrogen"))
		{
			if(dz == 1.0) TableName = "SS004NC1";
			if(dz == 0.9) TableName = "SS004NC1";	
			if(dz == 1.2) TableName = "SS005NC1";
			if(dz == 1.5) TableName = "SS006NC1";			
			if(dz == 2.0) TableName = "SS008NC1";
			if(dz == 2.5) TableName = "SS010NC1";
			if(dz == 3.0) TableName = "SS012NC1";
			if(dz == 3.5) TableName = "SS014NC1";
			if(dz == 4.0) TableName = "SS016NC1";	
		}
		
		if (matl.equalsIgnoreCase("Stainless Coated") & gas.equalsIgnoreCase("Nitrogen"))
		{
			if(dz == 1.0) TableName = "SS004NC1";
			if(dz == 0.9) TableName = "SS004NC1";	
			if(dz == 1.2) TableName = "SS005NC1";
			if(dz == 1.5) TableName = "SS006NC1";			
			if(dz == 2.0) TableName = "SS008NC1";
			if(dz == 2.5) TableName = "SS010NC1";
			if(dz == 3.0) TableName = "SS012NC1";
			if(dz == 3.5) TableName = "SS014NC1";
			if(dz == 4.0) TableName = "SS016NC1";	
		}		
		if (matl.equalsIgnoreCase("Stainless Steel") & gas.equalsIgnoreCase("Compressed Air"))
		{
			if(dz == 1.0) TableName = "SS004AC1";
			if(dz == 0.9) TableName = "SS004AC1";	
			if(dz == 1.2) TableName = "SS005AC1";
			if(dz == 1.5) TableName = "SS006AC1";			
			if(dz == 2.0) TableName = "SS008AC1";

		}		
		if (matl.equalsIgnoreCase("Aluminum") & gas.equalsIgnoreCase("Nitrogen"))
		{
			if(dz == 1.0) TableName = "AL004NC1";
			if(dz == 0.9) TableName = "AL004NC1";	
			if(dz == 1.2) TableName = "AL005NC1";
			if(dz == 1.5) TableName = "AL006NC1";			
			if(dz == 2.0) TableName = "AL008NC1";
			if(dz == 2.5) TableName = "AL010NC1";
			if(dz == 3.0) TableName = "AL012NC1";
			if(dz == 3.5) TableName = "AL014NC1";
		}				
		Model.StringSet("Customer", TableName + head);		
		if (DEBUG) output.Dump( "<My Material " + TableName + ">" );		
		return TableName;
	}	
	private Params ParamSetFind()
	{
		Params	param_set;
		String	key;
		String	mkey;		
		String	name;
		int toolNo;
		double	thick, delta;
		int		count, indx;
		int		amps;
		boolean	etching;
		String gas = Model.StringGet("cg.gas").toUpperCase();
		String matl = Model.StringGet("cg.matltype").toUpperCase();	
		if (DEBUG) output.Dump( "CutCode() key <" );
		
		if (m_params == null)
			return null;  // something failed upstream.
			
//		name = Model.StringGet("MatCfg").toUpperCase();
//		amps = Model.IntGet("cg.Amps1");
//		mkey = Model.StringGet("cg.lasercode");
		mkey = TechTable();		
		DbTool dbTool;	
		dbTool = clfile.Entity().Tool();
		toolNo = dbTool.IntGet("NC_Code_Number");
		if(toolNo == 101)
		{
			toolNo = 100;
		}
		if (matl.equalsIgnoreCase("Stainless Coated") & gas.equalsIgnoreCase("Nitrogen") & toolNo == 100)
		{
			toolNo = 200;
		}						
		key = mkey + "-" + toolNo;

		TechTable();
		
		thick = Model.DoubleGet("thickness");
		
		if (DEBUG) output.Dump( "CutCode() key <" + key + ">  thick <" + thick + ">" );
		
//		MyMaterial();
		
		param_set = null;  // compiler fodder
		
		count = m_params.size();
		for (indx = 0; indx < count; ++indx)
		{
			param_set = (Params) m_params.elementAt( indx );

//			if (DEBUG) output.Dump( "CutCode() name <" + param_set.MaterialName() + ">  thick <" + param_set.Thickness() + ">");
		
			// eg. is "AL AIR 45AMP"
			if ( key.equalsIgnoreCase( param_set.MaterialName() ) )
			{
				delta = Math.abs( param_set.Thickness() - thick );
				if (DEBUG) output.Dump( "CutCode() delta <" + delta + ">" );
				
				if (delta <= 5.e-3)  // arbitrary tolerance
					break;  // We found a match on material name & thickness
			}
		}
		
		return ((indx < count) ? param_set : null);
	}

	private void ParamTableOutput( Params params )
	{
		int head = Model.IntGet("cg.head");		
		if( params.pierce_cutting() == params.cutting() && mylead == 1)
		{
			mylead++;
		}
		if(mylead == 1)
		{
			CondOutput( LASER.Uncond(1) + "(" + IP.Uncond( params.cut_method() ) + ",\"" + TechTable() + head +"\"," + IP.Uncond( params.cut_type() ) + "," + IP.Uncond( params.cutting() ) + ")" );
		}
		if(mylead == 0)
		{
			CondOutput( LASER.Uncond(1) + "(" + IP.Uncond( params.pierce_method() ) + ",\"" + TechTable() + head +"\"," + IP.Uncond( params.pierce_type() ) + "," + IP.Uncond( params.pierce_cutting() ) + ")" );			
		}
		if(mylead == 3)
		{
			CondOutput( LASER.Uncond(1) + "(" + IP.Uncond( params.pierce_method() ) + ",\"" + TechTable() + head +"\"," + IP.Uncond( params.pierce_type() ) + "," + IP.Uncond( params.pierce_cutting() ) + ")" );			
		}		
		
 //        CondOutput( "Error: indx." + mylead);		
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



	private void Stop()
	{
		if (DEBUG) output.Dump( "====> Stop()" );
		
		CondOutput( "M00" );
	}

                                                
	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Initialization methods
	//

	private void ClassVarsInit()
	{

		overshoot = Model.DoubleGet( "cg.oshooth" );

		m_engaged = false;
	}
	

	private double Feedrate()
	{
		String matl = Model.StringGet("cg.matltype").toUpperCase();			
		double feed = 0.;		
		double mthk = Model.DoubleGet("Thickness");
		toolNo = clfile.Int("NC_Code_Number");	
 //        Msg.Display( "Error: indx." + toolNo);	
 		if (matl.equalsIgnoreCase("Stainless Coated"))
 		{
 			if(mthk == 0.9) feed = 4672;		
			else if(mthk == 1.0) feed = 2672;
			else if(mthk == 1.2) feed = 2372;		
			else if(mthk == 1.5) feed = 2164;
			else if(mthk == 2.0) feed = 1856;
			else if(mthk == 2.5) feed = 1494;		
			else if(mthk == 3.0) feed = 700;
 		}
 		else
 		{						
			if(mthk == 0.9) feed = 4672;		
			else if(mthk == 1.0) feed = 4672;
			else if(mthk == 1.2) feed = 4372;		
			else if(mthk == 1.5) feed = 4164;//4164
			else if(mthk == 2.0) feed = 3656;//3656
			else if(mthk == 2.5) feed = 2894;		
			else if(mthk == 3.0) feed = 1500;
			else if(mthk == 3.5) feed = 1300;	
			else if(mthk == 4.0) feed = 800;	
			else if(mthk == 6.4) feed = 600;	
		}
							
				
		return feed;
	}

	private void SymbolsInit()
	{
		// For reference:
		//     AddrFmt( addr, nzSign, nzLeadZeros, nzAbscissa, nzDecimal,
		//                nzTrailZeros, nzMantissa, zFormat) 


		X = new DimAddr(  " X", 5, 1, 4, 1, 1, 3, "0.0" );
		Y = new DimAddr(  " Y", 5, 1, 4, 1, 1, 3, "0.0" );
		G53X = new DimAddr(  "G53 X", 6, 1, 3, 1, 1, 4, "0" );
		I = new MiscAddr( " I", 5, 1, 2, 1, 0, 3, "0.0" );
		J = new MiscAddr( " J", 5, 1, 2, 1, 0, 3, "0.0" );
		L = new MiscAddr(  "Y", 6, 1, 2, 1, 1, 2, "0" ); 

		N = new MiscAddr( "N", 0, 0, 4, 0, 0, 0, "0" );
		C = new MiscAddr( "",  0, 0, 3, 1, 0, 2, "0.0" );
		T = new MiscAddr( "T", 0, 0, 3, 0, 0, 0, "0" );
		D = new MiscAddr( "D", 0, 0, 2, 0, 0, 0, "00" );
		F = new MiscAddr( "", 0, 0, 5, 1, 0, 0, "0" );
		F2 = new MiscAddr( "", 5, 1, 4, 0, 1, 0, "0" );
		CT = new MiscAddr( "", 5, 0, 5, 1, 1, 3, "0" );
		IP = new MiscAddr( "", 5, 0, 3, 0, 0, 0, "0" );
		
		UNITS  = new Group( null );
		ABSINC = new Group( null );
		COMP   = new Group( null );

		PRESS  = new Group( null );
		STOP   = new Group( null );
		LASER  = new Group( null );	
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
		

		TC_LASER_OFF = new Symbol( LASER, " TC_LASER_OFF", 0 );
		TC_LASER_ON  = new Symbol( LASER, " TC_LASER_ON",  1 );
	}

	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Declarations
	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=

	Clfile clfile = null;
	OutSys output = null;
	

	int m_currToolNo = 0;
	int m_drillToolNo = 0;
	
	DbTool m_currTool = null;

	

	String	m_torchCode		= null;
	String  mylasercut		= null;
	String	prog		= null;	
	String  Eon			= null;
	String  sprint			= null;		
	double	me3			= 20.0;	
	double	me2			= 10.0;	
	double	me4			= 30.0;	
	double	me5			= 40.0;	
	double	me6			= 50.0;					
	
	boolean	ltool		=false;	
	boolean	ramp		=false;						
	boolean	m_engaged		= false;
	boolean datable 	= false;
	boolean m_dis		= true;

			
	double	m_cf			= 1.0;			// Units conversion factor
	double	m_Amps			= 0.0;
	double	NewAngle		= 360.0;
	double cutmin			= 0.0;
	double equalx			= 1.0;
	double equaly			= 1.0;	
	double	m_volume	    = 0.0;
	double	overshoot	    = 0.8;
	double m_time = 0;			

	int		newdoff 		= 0; 
	int		m_tableVelocity	= 0;
	int		m_pierce		= 0;
	int 	lastToolNo		= 0;
	int		m_stripper		= 0;
	int		m_matl			= 0;
	int		LastTool        = 0;
	int		mylead			= 0;
	int		cutmethod		= 0;			
	int		medTool			= 0;
	int 	NoTools			= 0;	
	int		toolNo			= 0;
	int		method			= 0;
	int		my_sprint		= 0;	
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
	MiscAddr IP = null;	

	Group UNITS  = null;
	Group TOR  = null;  //   4/6/01
	Group ABSINC = null;
	Group COMP   = null;
	Group PRESS  = null;
	Group OFFSET = null;
	Group STOP   = null;
	Group LASER  = null;	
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


	Symbol TC_LASER_OFF = null;
	Symbol TC_LASER_ON  = null;
	
	DbEntity m_entity = null;
	Vector m_params = null;		

}


