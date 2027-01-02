/*
var [ fodder | nop | Circular Section | 0 ]
var [ majorRad | dbl | Outer Radius | 0]
var [ totang | dbl | Sweep Angle | 0]
var [ minorRad | dbl | Inner  Radius | 0]
var [ dir | combo | Direction | 0 | #0;CW |#1;CCW ]
var [ type|combo|Reference Point Type| 0 | #0;Lower Left Corner|#1;Center]
var [ xp |dbl | Reference Point X | 0. ]
var [ yp |dbl | Reference Point Y | 0. ]
BEGIN_MACRO
*/


import Weng.System.*;
import Weng.Modeler.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.CodeGen.*;
import Weng.Access.*;
import java.io.*;
import java.util.*;


public class TL_ID implements WengMacro
{
	private final boolean DEBUG = false;
	private final boolean TYPE = false;

	private double RAPID_RATE = 25000;		// ipm (previously a constant)
	private final double TOOL_CHANGE_TIME = 6.0 / 60.;
	private final double PUNCH_HIT_TIME = 0.26 / 60;
	private final double REPO_TIME = 10.0 / 60;

	boolean m_useSeqNum = true;
	int m_seqNum = 1;
	int m_seqNumInc = 2;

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

			ToolReport();

//			if (fileStatus == OutSys.FILE)
//				RenameFile();
		}
		catch(Exception e)
		{
			ExceptionPrinter.StackTracePrint(e);
		}

		Finalize();
	}

		private void ClassVarsInit()
	{
		// cg.units|combo|Units|Metric to Inch|Inch to Metric|Metric|Inch
		String sval = Model.StringGet("cg.units");

		if ( sval.equalsIgnoreCase("Inch") )
		{
			m_metric = false;
			m_cf = 1.0;
		}
		else if ( sval.equalsIgnoreCase("Inch to Metric") )
		{
			m_metric = true;
			m_cf = 25.4;
		}
		else if ( sval.equalsIgnoreCase("Metric") )
		{
			m_metric = true;
			m_cf = 1.0;
		}
		else if ( sval.equalsIgnoreCase("Metric to Inch") )
		{
			m_metric = false;
			m_cf = 1.0 / 25.4;
		}
		die = clfile.Str( "cg.die" );



		// cg.xload|double|Load X|0.0
		// cg.yload|double|Load Y|0.0

		m_xLoad = Model.DoubleGet( "cg.xload" );

		m_yLoad = Model.DoubleGet( "cg.yload" );



		m_engaged = false;
	}



	private void Initialize()
	{
		clfile = new Clfile();
		output = new OutSys();

		ClassVarsInit();
		SymbolsInit();


		G40.Uncond();

		M41.Uncond();

		PUNCH.Uncond(0);
	}

	private void Finalize()
	{
		clfile = null;
		output = null;
	}


	private void ToolChange()
	{
		DbTool dbTool;
		int nextToolNo, toolNo, tool_ID;

		toolNo = clfile.Int("NC_Code_Number");

		dbTool = clfile.Entity().Tool();
		tool_ID = dbTool.Id();

		output.Dump("The Tool Number is < " + toolNo + " > and the ID is < " + tool_ID + " .");

	//	Msg.Display("The Tool Number is < " + toolNo + " > and the ID is < " + tool_ID + " .");
	}


	private void StartProgram()
	{
	}

	private void EndProgram()
	{
	}

	private void Disengage()
	{
	}

	private void Line()
	{
	}


	private void Arc()
	{
	}

	private void Hole()
	{
	}

	private void Repo()
	{

	}

	private void ClampInfo()
	{
	}

	private void Drop()
	{

	}

	private void Stop()
	{

	}
	private void ToolReport()
	{
		int [] toolNums;
		int count, indx;
		int toolNo;

		toolNums = new int[20];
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
		repoLocation = 0;
		output.Dump( "ZA,DA," + count );
		if(count>19)Msg.Display("We have "+ count+ " tools");
		int mycount = 1;
		for (indx = 0; indx < count; ++indx)
		{
			toolNo = toolNums[indx];
			output.Dump( "DA, '" + toolNo + "'," + mycount );
			++mycount;
		}
		seqtlcount = count;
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
		C = new MiscAddr( "",  5, 1, 3, 1, 0, 2, "0.0" );
		T = new MiscAddr( "T", 0, 0, 3, 0, 0, 0, "0" );
		D = new MiscAddr( "D", 0, 0, 2, 0, 0, 0, "00" );
		F = new MiscAddr( "", 0, 0, 5, 1, 0, 0, "0" );
		F2 = new MiscAddr( "#512=", 0, 0, 5, 1, 0, 0, "0" );
		CT = new MiscAddr( " ", 5, 0, 5, 1, 0, 3, "0" );

		UNITS  = new Group( null );
		ABSINC = new Group( null );
		COMP   = new Group( null );

		PRESS  = new Group( null );
		STOP   = new Group( null );
		PUNCH  = new Group( null );
		LASER  = new Group( null );
		TAP    = new Group( null );
		NIBBLE  = new Group( null );
		MULTISHEAR  = new Group( null );
		LASER  = new Group( null );
		MARK  = new Group( null );
		WHEEL  = new Group( null );
		BEAD  = new Group( null );
		TAP    = new Group( null );
		LOAD   = new Group( null );
		PIERCE = new Group( null );
		MOTION = new Group( null );
		LINEAR = new Group( MOTION );
		ARC    = new Group( MOTION );

		G00 = new Symbol( LINEAR, " G01", Clfile.eRapid );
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

		NIBBLE_OFF = new Symbol( NIBBLE, " NIBBLE_OFF", 0 );
		NIBBLE_ON  = new Symbol( NIBBLE, " NIBBLE_ON",  1 );

		TC_MULTISHEAR_OFF = new Symbol( MULTISHEAR, " TC_MULTISHEAR_OFF", 0 );
		TC_MULTISHEAR_ON  = new Symbol( MULTISHEAR, " TC_MULTISHEAR_ON",  1 );

		TC_BEAD_OFF = new Symbol( BEAD, " TC_BEAD_OFF", 0 );
		TC_BEAD_ON  = new Symbol( BEAD, " TC_BEAD_ON",  1 );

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


	String	m_torchCode		= null;
	String	die				= null;
	String	prog		= null;
	String whblock		= null;
	String addzero		= null;
	double	me3			= 20.0;
	double	me2			= 10.0;
	double	me4			= 30.0;
	double	me5			= 40.0;
	double	me6			= 50.0;
	boolean	ttool		=false;
	boolean	ftool		=false;
	boolean	ptool		=false;
	boolean	ltool		=false;
	boolean	doDrop		=false;
	boolean	Eqdrop		=false;
	boolean DropMAN = false;
	boolean	m_engaged		= false;
	boolean datable 	= false;
	boolean myDrop		= false;
	boolean Trpo		= false;
	boolean set			= true;
	boolean isPressureFoot	= false;
	boolean isTop	= false;
	boolean isHole		= false;
	boolean DropMAN2	=false;


	double	m_cf			= 1.0;			// Units conversion factor
	double	m_xLoad			= 0.0;
	double	m_yLoad			= 0.0;
	double	m_Amps			= 0.0;
	double	NewAngle		= 360.0;
	double cutmin			= 0.0;
	double equalx			= 1.0;
	double equaly			= 1.0;
	double	m_volume	    = 0.0;
	double oldrepolocation		=0.0;
	double mynewrepox = 0;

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
	int 	passPTT			=0;
	int 	lftool			=0;
	int		multiS = 0;
	int		msptt = 0;
	int		sett = 0;
	int 	dcount =0;
	int		seqtool = 0;
	int		seqtlcount = 0;
	double newrepox     = 0;
	double newrepoy     = 0;
	double repoLocation     = 0;
	double repoY = 0.0;
	double loca = 0.0;
	double automove = 0;


	Vector
	Count;

	static int	m_maxHits	= 100;
	double			m_hits		= 1;
	int 		NoTools		= 0;
	int		myRepo			= 0;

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

	Group UNITS  = null;
	Group TOR  = null;  //   4/6/01
	Group ABSINC = null;
	Group COMP   = null;
	Group PRESS  = null;
	Group OFFSET = null;
	Group STOP   = null;
	Group PUNCH  = null;
	Group LASER  = null;
	Group TAP    = null;
	Group NIBBLE  = null;
	Group MULTISHEAR  = null;
	Group BEAD  = null;
	Group MARK  = null;
	Group WHEEL  = null;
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

	Symbol TC_LASER_OFF = null;
	Symbol TC_LASER_ON  = null;

	Symbol NIBBLE_OFF = null;
	Symbol NIBBLE_ON  = null;

	Symbol TC_MULTISHEAR_OFF = null;
	Symbol TC_MULTISHEAR_ON  = null;

	Symbol TC_BEAD_OFF = null;
	Symbol TC_BEAD_ON  = null;

	Symbol TC_MARK_OFF = null;
	Symbol TC_MARK_ON  = null;

	Symbol TC_WHEEL_OFF = null;
	Symbol TC_WHEEL_ON  = null;

	DbEntity m_entity = null;

	//SafeZone [] m_clamp = null;

	//ToolData [] m_tool_data = null;
	int m_count = 0;

}

