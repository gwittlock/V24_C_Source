// cg.units|combo|Units|Inch|Metric|Inch to Metric|Metric to Inch
// cg.homey|dbl|Home Position Y|30
// cg.repeat|bool|Repeat Program|1

import Weng.System.*;
import Weng.Modeler.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.CodeGen.*;
import java.io.*;
import java.util.*;


//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
// Wiedemann W-4560
//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
//
// 3/12/2003 -- Updated by CG_V15_TO_V16
public class Wiedemann_4560 implements WengMacro
{
	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Frequently modified variable & constants.

	private final boolean DEBUG = true;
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
		Initialize();

		int fileStatus = output.Open();

		try
		{
			// ToolReport();

			while ( !clfile.AtEnd() )
			{
				clfile.Read();

				if (DEBUG && REC) output.Dump( "RecType: " + clfile.RecType() );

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
					Disengage( m_currDbTool );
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
				case Clfile.eRepoCommand:
					Repo();
					break;
				case Clfile.eDropCommand:
					output.Dump( SeqNum() + "M180" );
					break;
				case Clfile.eStopCommand:
					break;
				}
			}

			output.Close();

			Finalize();
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}
    }
	
	private void Initialize()
	{
		clfile = new Clfile();
		output = new OutSys();
	
		ClassVarsInit();
		SymbolsInit();
	
		G175X.Set(0.);  // from Whitney3700
		PUNCH.Uncond(0);

		m_clamp = new SafeZone[2];
		m_clamp[0] = null;
		m_clamp[1] = null;
	}

    private void Finalize()
    {
        // Release system resources
        clfile = null;
        output = null;
    }
	
	private void ToolReport()
	{
		int [] toolNos = new int[50];
		int indx, count = 0;
		
		Calendar calendar = Calendar.getInstance();
		int day = calendar.get(java.util.Calendar.DATE);
		int month = (calendar.get(java.util.Calendar.MONTH)+1);
		int year = calendar.get(java.util.Calendar.YEAR);

		clfile.Read();  // This statement must be here to prevent a crash.

		output.Dump( "(------ BEGIN TOOL REPORT ------)" );

		while ( !clfile.AtEnd() )
		{
			clfile.Read();
			if (clfile.RecType() == Clfile.eToolChangeEnd)
			{
			    int toolNo = clfile.Int("NC_Code_Number");

				for (indx = 0; indx < count; ++indx)
				{
					if (toolNo == toolNos[indx])
						break;
				}
				
				if (indx >= count)
				{
					toolNos[count] = toolNo;
					++count;

					output.Dump( "(" + "TOOL -- " + T.Uncond( toolNo ) + " " + ToolDesc() + ")" );
				}
			}
		}

		output.Dump( "(------ END TOOL REPORT ------)" );

		clfile.Rewind();
		output.Dump( " " );
	}

	private void StartProgram()
	{
		Calendar calendar = Calendar.getInstance();
		int day = calendar.get(java.util.Calendar.DATE);
		int month = (calendar.get(java.util.Calendar.MONTH)+1);
		int year = calendar.get(java.util.Calendar.YEAR);

		double yHome = Model.DoubleGet("cg.homey");

		if (DEBUG) output.Dump( "====> StartProgram()" );		

		output.Dump( "(" + CNCFile() + ")" );
		output.Dump( "(00:00PM -- " + month + "/" + day + "/" + year + ")" );
		output.Dump( "(CODED FOR WIEDEMANN 4560)" );
		output.Dump( "(CG VER. DATE 6/8/2000)" );
		output.Dump( "(MATERIAL: " + clfile.Str( "MatCfg" ) + ")" );
		output.Dump( "(LENGTH: " + clfile.Str( "Length" ) + ")" );
		output.Dump( "(WIDTH: " + clfile.Str( "Width" ) + ")" );
		output.Dump( "(THICKNESS: " + clfile.Str( "Thickness" ) + ")" );
		
		CondOutput( G00.Uncond() + X.AbsUncond(72.0) + Y.AbsUncond( yHome ) + "M75" );
	}

    private void EndProgram()
    {
		Disengage( null );

		if (DEBUG) output.Dump( "====> EndProgram()" );		

		// CondOutput( "(cycle time:" + CT.Uncond( m_time ) + " min)" );

		CondOutput( PUNCH.Cond(0) );

		if (Model.IntGet("cg.repeat") == 1)
		{
			CondOutput( "GOTO1" );
		}

		CondOutput( " M02" );
    }

	private void ToolChange()
	{
		DbTool nextDbTool = clfile.Entity().Tool();

		Disengage( nextDbTool );
		
		m_currDbTool = nextDbTool;
	}

	private void Line()
	{
		double xe = clfile.Xe() * m_cf;
		double ye = clfile.Ye() * m_cf;

		Engage();

		if ( X.Delta( xe ) || Y.Delta( ye ))
		{
			Line line = clfile.Line();

			if (DEBUG) output.Dump( "====> Line()" );

			output.Dump( SeqNum()
						+ G01.Cond()
						+ X.AbsUncond( xe )
						+ Y.AbsUncond( ye )
						+ F.Cond( Feedrate() ) );

			m_time += (line.ArcLen() / Feedrate());
		}
	}

	private void Arc()
	{
		Arc arc = clfile.Arc();

		double angle = arc.Dir() * (arc.IncludedAngle() * Const.RAD2DEG);
		
		Engage();

		if (DEBUG) output.Dump( "====> Arc()" );

		output.Dump( SeqNum()
					+ ARC.Uncond( clfile.RecType() )
					+ I.Uncond( clfile.Xc() * m_cf )
					+ J.Uncond( clfile.Yc() * m_cf )
					+ ANG.Uncond( angle )
					+ F.Cond( Feedrate() ) );

		m_time += (arc.ArcLen() / Feedrate());
	}

	private void Engage()
	{
		if ( !m_engaged )
		{
			if (DEBUG) output.Dump("====> Engage()");

			double xs = clfile.Xs() * m_cf;
			double ys = clfile.Ys() * m_cf;

			double dx = X.Curr() - xs;
			double dy = Y.Curr() - ys;

			double dist = Math.sqrt( dx*dx + dy*dy );
			int cutside = clfile.Int("cutside");

			if ( IsPunchTool( m_currDbTool ) )
			{
				CondOutput( NIBBLE.Cond(1) );
			}

			m_time += (dist / RAPID_RATE);

			m_engaged = true;
		}
	}

	private void Disengage( DbTool nextDbTool )
	{
		if ( m_engaged )
		{
			if (DEBUG) output.Dump( "====> Disengage()" );

			if (nextDbTool == null)
			{
				// ie. end-of-program
				if ( IsPunchTool( m_currDbTool ) )
				{
					CondOutput( PUNCH.Cond(0) );
					CondOutput( NIBBLE.Cond(0) );
				}
			}
			else
			{
				if ( IsPunchTool( m_currDbTool ) && !IsPunchTool( nextDbTool ) )
				{
					CondOutput( PUNCH.Cond(0) );
					CondOutput( NIBBLE.Cond(0) );
				}
			}

			m_engaged = false;
		}
	}
	
	private void Hole()
	{
		double xe = clfile.Xe() * m_cf;
		double ye = clfile.Ye() * m_cf;

		if ( X.Delta( xe ) || Y.Delta( ye ) )
		{
			Point ps = new Point( X.Curr(), Y.Curr(), 0. );
			Point pe = new Point( xe, ye, 0. );

			boolean avoided = ConditionalClampsAvoid( ps, pe );

			if ( IsPunchTool( m_currDbTool ) )
			{
				double dx = pe.X() - ps.X();
				double dy = pe.Y() - ps.Y();
				double dist = Math.sqrt( dx*dx + dy*dy );

				if (DEBUG) output.Dump( "====> Hole()" );

				CondOutput( PUNCH.Cond(1) );
				
				CondOutput( G00.Cond()
							+ X.AbsCond( xe )
							+ Y.AbsCond( ye )
							+ ToolInfo( m_currDbTool ) );

				m_time += (dist / RAPID_RATE);
			}	
		}
	}

	private String ToolInfo( DbTool dbTool )
	{
		String info = "";

		int toolNo = dbTool.IntGet("NC_Code_Number");
		
		if ( T.Delta( toolNo ) )
		{
			String desc = dbTool.StringGet("Description").toUpperCase();
			info = T.Uncond( toolNo ) + " (" + desc + ")";
		}

		return info;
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
	
	private String ToolDesc()
	{
		String toolDesc = "";
		String sval = clfile.Str( "Description" ).toUpperCase();
		if (sval.length() > 0)
			toolDesc = sval;
		return toolDesc;
	}
	
	private boolean IsPunchTool( DbTool dbTool )
	{
		boolean isPunchTool = false;

		if (dbTool != null)
		{
			int type = dbTool.IntGet("Type_ID");

			isPunchTool =
					((type >= Const.ROUND && type <= Const.KEYHOLE) ||
					 (type == Const.HEXAGON));
		}

		return isPunchTool;
	}
	
	private String SeqNum()
	{
		String buf = "";

		if ( m_useSeqNum )
		{
			buf = N.Uncond( m_seqNum ) + " ";
			m_seqNum += m_seqNumInc ;
		}

		return buf;
	}

	private void CondOutput( String block )
	{
		if (block.length() > 0)
			output.Dump( SeqNum() + block );
	}

	private double Feedrate()
	{
		double feedrate = clfile.Dbl( "feed" );
		return ((feedrate <= Const.SMALL) ? 1.0 : feedrate);  // prevent div-by-zero
	}

	private void Repo()
	{
		// NOTE: In this case, clfile.Xe() is an incremental distance
		// as extracted from the @REPO attribute 'x' parameter.

		if (DEBUG) output.Dump( "====> Repo()" );

		int repo = clfile.Int( "repo" );
		double repoLocation = clfile.Xe();
		double delta = repoLocation - G175X.Curr();
		
		output.Dump("(REPOSITION TO FOLLOW)");
		output.Dump( " REP/DX22." );

		ClampUpdate( m_clamp[0], delta ); 
		ClampUpdate( m_clamp[1], delta );  	

		if (DEBUG)
		{
			output.Dump( "clamp1 xmin:" + m_clamp[0].Xmin() + " ymin:" + m_clamp[0].Ymin()
						+ " xmax:" + m_clamp[0].Xmax() + " ymax:" + m_clamp[0].Ymax() );
			output.Dump( "clamp2 xmin:" + m_clamp[1].Xmin() + " ymin:" + m_clamp[1].Ymin()
						+ " xmax:" + m_clamp[1].Xmax() + " ymax:" + m_clamp[1].Ymax() );
		}
	}

	private boolean HaveClamps()
	{
		return (m_clamp[0] != null && m_clamp[1] != null);
	}


	private void ClampInfo()
	{
		DbEntity	zone;
		String		attribName;
		double		lldx, lldy;
		double		trdx, trdy;
		double		xclamp, yclamp;
		double		width;
		int			count, indx;
		
		zone = clfile.Entity();
		count = zone.IntGet("_clamp_num");
		if (count < 1)
			return;
		
		if (DEBUG) output.Dump("CLAMP INFO");
		
		width = Model.DoubleGet("Width");
		lldx = zone.DoubleGet("_clamp_lldx");
		lldy = zone.DoubleGet("_clamp_lldy");
		trdx = zone.DoubleGet("_clamp_trdx");
		trdy = zone.DoubleGet("_clamp_trdy");
		
		for (indx = 0; indx < count; ++indx)
		{
			m_clamp[indx] = new SafeZone();
			
			attribName = "_clamp" + (indx+1) + "_x";
			xclamp = zone.DoubleGet( attribName );
			
			attribName = "_clamp" + (indx+1) + "_y";
			yclamp = zone.DoubleGet( attribName );
			
			m_clamp[indx].Set(
				xclamp, yclamp,
				(xclamp + lldx), (yclamp + lldy - width),
				(xclamp + trdx), (yclamp + trdy - width) );
		}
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
				output.Dump( SeqNum() + G00.Cond() + X.AbsCond( ps.X() ) + Y.AbsCond( m_clamp[0].Ymin() ) + comment );
				comment = "";
				avoided = true;
			}

			if (pe.Y() > m_clamp[0].Ymin())
			{
				output.Dump( SeqNum() + G00.Cond() + X.AbsCond( pe.X() ) + Y.AbsCond( m_clamp[0].Ymin() ) + comment );
				avoided = true;
			}
		} 

		return avoided;
	}

	private void ClampUpdate( SafeZone clamp, double repoAmount )
	{
		if ( HaveClamps() )
		{
			double xmin = clamp.Xmin() + repoAmount;
			double ymin = clamp.Ymin();
			double xmax = clamp.Xmax() + repoAmount;
			double ymax = clamp.Ymax();
	
			// NOTE: SafeZone.m_x & SafeZone.m_y are not really used.
			clamp.Set( 0., 0., xmin, ymin, xmax, ymax );
		}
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
			X   = new DimAddr(  "X",  5, 1, 4, 1, 0, 3, "0.0" );
			Y   = new DimAddr(  " Y", 5, 1, 4, 1, 0, 3, "0.0" );
			I   = new MiscAddr( "",   5, 1, 4, 1, 0, 3, "0.0" );
			J   = new MiscAddr( " ",  5, 1, 4, 1, 0, 3, "0.0" );
			F   = new MiscAddr( " F", 5, 1, 4, 1, 0, 0, "0.0" );
			G175X = new DimAddr(  "G175X", 6, 1, 4, 1, 1, 3, "0" );  // from Whitney3700
		}
		else
		{
			X   = new DimAddr(  " X",  5, 1, 3, 1, 0, 4, "0.0" );
			Y   = new DimAddr(  " Y", 5, 1, 3, 1, 0, 4, "0.0" );
			I   = new MiscAddr( "",   5, 1, 3, 1, 0, 4, "0.0" );
			J   = new MiscAddr( " ",  5, 1, 3, 1, 0, 4, "0.0" );
			F   = new MiscAddr( " F", 5, 1, 3, 1, 0, 0, "0.0" );
			G175X = new DimAddr(  "G175X", 6, 1, 3, 1, 1, 4, "0" );  // from Whitney3700
		}

		N   = new MiscAddr( "N",  0, 0, 4, 0, 0, 0, "0000" );
		T   = new MiscAddr( " T", 0, 0, 4, 0, 0, 0, "0" );
		C   = new MiscAddr( "C",  0, 0, 3, 1, 0, 2, "0.0" );
		ANG = new MiscAddr( " ",  5, 1, 4, 1, 0, 2, "0.0" );
		CT  = new MiscAddr( "", 5, 1, 3, 1, 0, 2, "0.0" );

		MOTION = new Group( null );
		COMP   = new Group( null );
		EXTRA  = new Group( null );
		LINEAR = new Group( MOTION );
		ARC    = new Group( MOTION );
		NIBBLE = new Group( null );
		PUNCH  = new Group( null );

		G00   = new Symbol( LINEAR, " G00 ", Clfile.eRapid );
		G01   = new Symbol( LINEAR, " G01", Clfile.eLine );
		G02   = new Symbol( ARC,    " G02", Clfile.eCwArc );
		G03   = new Symbol( ARC,    " G03", Clfile.eCcwArc );

		M15   = new Symbol( NIBBLE,	" M15", 1 );	// NIBBLE MODE ON (?)
		M16   = new Symbol( NIBBLE,	" M16", 0 );	// NIBBLE MODE OFF (?)

		M67   = new Symbol( PUNCH,	" M67", 0 );	// PUNCH MODE OFF
		M68   = new Symbol( PUNCH,	" M68", 1 );	// PUNCH MODE ON
	}

	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Declarations
	//

	Clfile clfile = null;
	OutSys output = null;

	DbTool m_currDbTool = null;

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

	static int	m_maxHits	= 100;
	int			m_hits		= 0;

	DimAddr  X = null;
	DimAddr  Y = null;
	DimAddr  G175X = null;
	MiscAddr R = null;
	MiscAddr I = null;
	MiscAddr J = null;
	MiscAddr N = null;
	MiscAddr T = null;
	MiscAddr C = null;
	MiscAddr ANG = null;
	MiscAddr F = null;
	MiscAddr CT = null;       

	Group MOTION;
	Group COMP;
	Group EXTRA;
	Group LINEAR;
	Group ARC;
	Group NIBBLE;
	Group PUNCH;

	Symbol G00;
	Symbol G01;
	Symbol G02;
	Symbol G03;

	Symbol M15;
	Symbol M16;
	Symbol M67;
	Symbol M68;

	SafeZone [] m_clamp = null;
}
