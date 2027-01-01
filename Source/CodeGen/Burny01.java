// cg.units|combo|Units|Inch|Metric|Inch to Metric|Metric to Inch
// cg.torch_intensity|combo|Torch Intensity|M17
// cg.Doff|str|Doff|5


import Weng.System.*;
import Weng.Modeler.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.CodeGen.*;
import java.io.*;
import java.util.*;
import Weng.Access.*;


//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
// MG/Burny DNC 2.8
//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
// Swenson Speader
//
// (03/27/2002) P.Engel -- Initial version.
//
// 3/12/2003 -- Updated by CG_V15_TO_V16
public class Burny01 implements WengMacro
{
	// When required, this user-defined variable declaration 
	// should be moved to the top of this code generator file.
	//    cg.coordinate_mode|combo|Movement|Absolute|Incremental
	
	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Frequently modified variable & constants.

	private final boolean DEBUG = false;
	private final boolean REC = false;

	private final double DELTA = 1. / 60.;   // 1 second
	private final double RAPID_RATE = 400.;  // ipm

	private boolean m_useSeqNum = true;
	private int m_seqNum = 1;
	private int m_seqNumInc = 1;

	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// The main processing loop.
	//
	public void main()
	{
		try
		{
			Initialize();

			int fileStatus = output.Open();

			// ToolReport();

			while ( !clfile.AtEnd() )
			{
				clfile.Read();

				// For debugging purposes ....
				if (DEBUG && REC) output.Dump( "  >> record type: " + clfile.RecType() );

				switch ( clfile.RecType() )
				{
				case Clfile.eStartProgEnd:
					StartProgram();
					break;
				case Clfile.eEndProgEnd:
					EndProgram();
					break;
				case Clfile.eRapid:
					Disengage( false );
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
				}
			}

			output.Close();
			Finalize();
		}
		catch(Exception e)
		{
			ExceptionPrinter.StackTracePrint(e);
		}
	}

	private void Initialize()
	{
		clfile = new Clfile();
		output = new OutSys();

		ClassVarsInit();
		SymbolsInit();
	}

	private void Finalize()
	{
		clfile = null;
		output = null;
	}

	private void ToolReport()
	{
		clfile.Read();
		ProgNum.LimitsSet( 1000, 9000 );

		output.Dump(" ");
		output.Dump("O" + ProgNum.NextGet());
		output.Dump( "(------ BEGIN TOOL REPORT ------)" );

		while ( !clfile.AtEnd() )
		{
			clfile.Read();
			if (clfile.RecType() == Clfile.eToolChangeEnd)
			{
			    int toolNo = clfile.Int("NC_Code_Number");
			}
		}

		output.Dump( "(------ END TOOL REPORT ------)" );

		clfile.Rewind();
	}

	private void StartProgram()
	{
		Calendar calendar = Calendar.getInstance();
		Date date = calendar.getTime();
		String time = date.toString();            
		int day   = calendar.get(java.util.Calendar.DATE);
		int month = calendar.get(java.util.Calendar.MONTH) + 1;
		int year  = calendar.get(java.util.Calendar.YEAR);
		
		if (DEBUG) output.Dump( "====> StartProgram()" );

		output.Dump( "%" );
		output.Dump( "(FILE -- " + CNCFile() + ")" );
		output.Dump( "(00:00PM -- " + month + "/" + day + "/" + year + ")" );
		output.Dump( "(CODED FOR MG/BURNY)" );
		output.Dump( "(CG VER. DATE 3/24/2002)" );
		output.Dump( "(MATERIAL: " + clfile.Str( "MatCfg" ) + ")" );
		output.Dump( "(LENGTH: " + clfile.Str( "Length" ) + ")" );
		output.Dump( "(WIDTH: " + clfile.Str( "Width" ) + ")" );
		output.Dump( "(THICKNESS: " + clfile.Str( "Thickness" ) + ")" );
		CondOutput( "P123456" );
		CondOutput( G40.Uncond() );
		CondOutput( G90.Uncond() );
		CondOutput( UNITS.Uncond( (m_metric ? 1 : 0) ) );
		CondOutput( "G97" );
	}

	private String Rapid( double xs, double ys, boolean force )
	{
		String block = "";

		m_engaged = false;

		if ( X.Delta( xs ) || Y.Delta( ys ) )
		{
			if ( m_incr )
				block = G00.Uncond() + X.IncrUncond( xs ) + Y.IncrUncond( ys );
			else
				block = G00.Uncond() + X.AbsUncond( xs ) + Y.AbsUncond( ys );
		}

		return block;
	}

	private void Line()
	{
		double xe = clfile.Xe() * m_cf;
		double ye = clfile.Ye() * m_cf;

		Line line = clfile.Line( ); 
		m_time += (line.ArcLen( ) / Feedrate()); 

		Engage();

		if ( X.Delta( xe ) || Y.Delta( ye ) )
		{
			String block;

			if (DEBUG) output.Dump( "====> Line()" );
			
			if ( m_incr )
				block = G01.Cond() + X.IncrUncond( xe ) + Y.IncrUncond( ye );
			else
				block = G01.Cond() + X.AbsUncond( xe ) + Y.AbsUncond( ye );

			block += F.Cond( Feedrate() );
			
			CondOutput( block );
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

		Arc arc = clfile.Arc();
        	m_time += (arc.ArcLen( ) / Feedrate()); 

		Engage();

		if (DEBUG) output.Dump( "====> Arc()" );

		if ( m_incr )
		{
			CondOutput( ARC.Cond( clfile.RecType() )
						+ X.IncrUncond( xe ) + Y.IncrUncond(ye )
						+ I.Uncond( xc - xs ) + J.Uncond( yc - ys )
						+ F.Cond( Feedrate() ) );
		}
		else
		{
			CondOutput( ARC.Cond( clfile.RecType() )
						+ X.AbsUncond( xe ) + Y.AbsUncond(ye )
						+ I.Uncond( xc - xs ) + J.Uncond( yc - ys )
						+ F.Cond( Feedrate() ) );
		}
	}

	private void Hole()
	{
		double xe = clfile.Xe() * m_cf;
		double ye = clfile.Ye() * m_cf;
		double z = clfile.Depth() * m_cf;


		if ( X.Delta( xe ) || Y.Delta( ye ) )
		{
		}
	}

	private void EndProgram()
	{
		if (DEBUG) output.Dump( "====> EndProgram()" );

		Disengage( true );
		
		CondOutput( "G98" );
	//	CondOutput( "(Cycle Time" + CT.Uncond(m_time * .9) + " Min.)" );
	//	CondOutput( " " );
		CondOutput( "M30" );
		output.Dump( "%" );
	}

	private void ToolChange()
	{
		Disengage( true );

		if (DEBUG) output.Dump( "====> ToolChange()" );

		// Force the feedrate to appear on the next move.
		F.Set(0);
	}

	private void Engage()
	{
		if ( !m_engaged )
		{
			double xs = clfile.Xs() * m_cf;
			double ys = clfile.Ys() * m_cf;
			int cutside = clfile.Int( "cutside" );

			if (DEBUG) output.Dump( "====> Engage()" );

			if (X.Delta(xs) || Y.Delta(ys))
			{
				CondOutput( G00.Cond() + X.AbsUncond( xs ) + Y.AbsUncond( ys ) );
			}

			ToolEnable( clfile.Int("NC_Code_Number") );
			PlasmaOn( m_currToolNo );
			CondOutput( COMP.Cond( cutside ) );

			m_engaged = true;
		}
	}

	private void Disengage( boolean disableTool )
	{
		if ( m_engaged )
		{
			if (DEBUG) output.Dump( "====> Disengage()" );

			PlasmaOff( m_currToolNo );
			CondOutput( G40.Cond() );

			if ( disableTool )
			{
				ToolDisable( m_currToolNo );
			}

			m_engaged = false;
		}
	}

	private void ToolEnable( int toolNo )
	{
		if (toolNo != m_currToolNo)
		{
			if (toolNo == 1)
			{
				CondOutput( "M10T1" );
			}
			else if (toolNo == 2)
			{
				CondOutput( "M10T2" );
				CondOutput( "M71T" + Model.IntGet("cg.doff") );
			}
			else if (toolNo == 3)
			{
				CondOutput( "M71T2" );
			}
			
			m_currToolNo = toolNo;
		}
	}

	private void ToolDisable( int toolNo )
	{
		if (toolNo == 1)
		{
			CondOutput( "M10T0" );
		}
		else if (toolNo == 2)
		{
			CondOutput( "M10T0" );
		}
		else if (toolNo == 3)
		{
			CondOutput( "M70T2" );
		}

		m_currToolNo = 0;
	}

	private void PlasmaOn( int toolNo )
	{
		CondOutput( PLASMA.Cond( toolNo ) );
	}

	private void PlasmaOff( int toolNo )
	{
		CondOutput( PLASMA.Cond( -toolNo ) );
	}

	private int Feedrate()
	{
		return clfile.Int( "feed" );
	}
	
	private String ToolDesc()
	{
		String toolDesc = "";
		String sval = clfile.Str( "Description" ).toUpperCase();
		if (sval.length() > 0)
			toolDesc = sval;
		return toolDesc;
	}

	private String CNCFile()
	{
		String CNCFileName = "VIEWER";
		String CNCFile = output.Path();
		if (CNCFile != null)
		{
			int PeriodPos = CNCFile.lastIndexOf('.');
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
                                                         
	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Initialization methods
	//

	private void ClassVarsInit()
	{
		String sval;

		// cg.coordinate_mode|combo|Movement|Absolute|Incremental
		//    sval = clfile.Str( "cg.coordinate_mode" );
		//    m_incr = ((sval.compareToIgnoreCase("Incremental") == 0) ? 1 : 0);
		m_incr = false;

		// cg.torch_intensity|combo|Torch Intensity|M17|M18|M19
		m_torchCode = clfile.Str( "cg.torch_intensity" );

		// cg.load|combo|Material Loading|Manual|Automatic
		//sval = clfile.Str( "cg.load" );
		m_load = clfile.Str( "cg.load" );       

		// cg.xload|double|Load X|0.0
		// cg.yload|double|Load Y|0.0
		m_xLoad = clfile.Dbl( "cg.xload" );
		m_yLoad = clfile.Dbl( "cg.yload" );
		m_Doff = clfile.Str( "cg.Doff" );           
		m_Amps = clfile.Dbl( "cg.Amps" );

		m_engaged = false;
	}

	private void SymbolsInit()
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
		
		// For reference:
		//     AddrFmt( addr, nzSign, nzLeadZeros, nzAbscissa, nzDecimal,
		//                nzTrailZeros, nzMantissa, zFormat) 

        if ( m_metric )
		{
			X = new DimAddr(  "X", 5, 1, 4, 1, 1, 3, "0.0" );
			Y = new DimAddr(  "Y", 5, 1, 4, 1, 1, 3, "0.0" );
			R = new MiscAddr(  "R", 5, 1, 4, 1, 1, 3, "0.0" );
			I = new MiscAddr( "I", 5, 1, 4, 1, 0, 3, "0.0" );
			J = new MiscAddr( "J", 5, 1, 4, 1, 0, 3, "0.0" );
		}
		else
		{
			X = new DimAddr(  "X", 5, 1, 3, 1, 1, 4, "0.0" );
			Y = new DimAddr(  "Y", 5, 1, 3, 1, 1, 4, "0.0" );
			R = new MiscAddr(  "R", 5, 1, 4, 1, 1, 3, "0.0" );
			I = new MiscAddr( "I", 5, 1, 3, 1, 0, 4, "0.0" );
			J = new MiscAddr( "J", 5, 1, 3, 1, 0, 4, "0.0" );
		}

		N = new MiscAddr( "N", 0, 0, 4, 0, 0, 0, "0" );
		T = new MiscAddr( "T", 0, 0, 3, 0, 0, 0, "0" );
		D = new MiscAddr( "D", 0, 0, 2, 0, 0, 0, "00" );
		F = new MiscAddr( "F", 0, 0, 5, 1, 1, 2, "0" );
		CT = new MiscAddr( " ", 5, 0, 5, 1, 0, 2, "0" );


		UNITS  = new Group( null );
		ABSINC = new Group( null );
		COMP   = new Group( null );
		STOP   = new Group( null );
		MOTION = new Group( null );
		PLASMA = new Group( null );
		LINEAR = new Group( MOTION );
		ARC    = new Group( MOTION );

		G00 = new Symbol( LINEAR, "G00", Clfile.eRapid );
		G01 = new Symbol( LINEAR, "G01", Clfile.eLine );
		G02 = new Symbol( ARC,    "G02", Clfile.eCwArc );
		G03 = new Symbol( ARC,    "G03", Clfile.eCcwArc );

		G70 = new Symbol( UNITS,  "G70",  0 );	// inch
		G71 = new Symbol( UNITS,  "G71",  1 );	// metric

		G40 = new Symbol( COMP,   "G40",  0 );	// off
		G41 = new Symbol( COMP,   "G41",  1 );	// left
		G42 = new Symbol( COMP,   "G42", -1 );	// right

		G90 = new Symbol( ABSINC, "G90",  0 );	// absolute
		G91 = new Symbol( ABSINC, "G91",  1 );	// incremental

		M00 = new Symbol( STOP,   "M00",  0 );	// hard stop
		M01 = new Symbol( STOP,   "M01",  1 );	// optional stop
		
		M3  = new Symbol( PLASMA, "M3",   1 );	// hydef plasma on
		M5  = new Symbol( PLASMA, "M5",  -1 );	// hydef plasma off
		M20 = new Symbol( PLASMA, "M21",  2 );	// HT2000 plasma on
		M21 = new Symbol( PLASMA, "M20", -2 );	// HT2000 plasma off
		M8  = new Symbol( PLASMA, "M8",   3 );	// marker on
		M9  = new Symbol( PLASMA, "M9",  -3 );	// marker off
	}

	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Declarations
	//

	Clfile clfile = null;
	OutSys output = null;

	int m_currToolNo = 0;
	double m_time = 0;
	
	boolean	m_incr		= false;
	boolean	m_metric	= false;
	double m_cf			= 1.;		// Units conversion factor

	String	m_torchCode		= null;
	String	m_load			= null;    
	boolean	m_engaged		= false;
	double	m_xLoad			= 0.0;
	double	m_yLoad			= 0.0;
	double	m_Amps			= 0.0;
	String	m_Doff			= null;

	int		m_slidemovesmall	= 0;
	int		m_slidemovelarge	= 0;
	int		m_stripper		= 0;
	//int		m_load			= 0;

	static int	m_maxHits	= 100;
	int			m_hits		= 0;

	DimAddr  X = null;
	DimAddr  Y = null;
	DimAddr G175X = null;
	MiscAddr R = null;
	MiscAddr I = null;
	MiscAddr J = null;
	MiscAddr N = null;
	MiscAddr T = null;
	MiscAddr D = null;
	MiscAddr F = null;
	MiscAddr CT = null;       


	Group UNITS  = null;
	Group ABSINC = null;
	Group COMP   = null;
	Group STOP   = null;
	Group MOTION = null;
	Group LINEAR = null;
	Group ARC    = null;
	Group PLASMA = null;

	Symbol G00 = null;
	Symbol G01 = null;
	Symbol G02 = null;
	Symbol G03 = null;

	Symbol G70 = null;
	Symbol G71 = null;

	Symbol G40 = null;
	Symbol G41 = null;
	Symbol G42 = null;

	Symbol G80 = null;
	Symbol G81 = null;

	Symbol G90 = null;
	Symbol G91 = null;

	Symbol M00 = null;
	Symbol M01 = null;

	Symbol M3  = null;
	Symbol M5  = null;
	Symbol M8  = null;
	Symbol M9  = null;
	Symbol M20 = null;
	Symbol M21 = null;
}



