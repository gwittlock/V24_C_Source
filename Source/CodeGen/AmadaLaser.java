// cg.units|combo|Units|Inch|Metric|Inch to Metric|Metric to Inch
// cg.MatType|combo|Material Type|CRS|HRS|SS|ALUM
// cg.comment1|str|Comment|
// cg.comment2|str|Comment|
// cg.comment3|str|Comment|

import Weng.System.*;
import Weng.Modeler.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.CodeGen.*;
import java.io.*;
import java.util.*;


//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
// 2002/02/05 -- Initial version
//
// 3/12/2003 -- Updated by CG_V15_TO_V16
public class AmadaLaser implements WengMacro
{
	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Frequently modified variable & constants.

	private final boolean DEBUG = false;

	static private final int FULLCIRCLE = 0;
	static private final int BYQUADRANT = 1;
	static private final int SEMICIRCLE = 2;

	static private final double RAPID_RATE = 300.0;  // in/min

	private boolean m_useSeqNum = true;
	private int m_seqNum = 1;
	private int m_seqNumInc = 1;

	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// The main processing loop.
	//
	public void main()
	{
		Msg.DiagnosticsEnable( true );
		
		try
		{
			Msg.Diagnostic( "calling Initialize()" );
			Initialize();
			VarsInit();
		
			int fileStatus = output.Open();

			while ( !clfile.AtEnd() )
			{
				clfile.Read();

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
				case Clfile.eDrillHole:
					DrillHole();
					break;
				case Clfile.eToolChangeEnd:
					ToolChange();
					break;
				case Clfile.eRepoCommand:
					output.Dump( SeqNum() + "G25" + X.AbsUncond( clfile.Xe() * m_cf ) );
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
    }

    private void Finalize()
    {
        // Release system resources
        clfile = null;
        output = null;
    }

	private void StartProgram()
	{
		String value;

		Calendar calendar = Calendar.getInstance();
		int day = calendar.get(java.util.Calendar.DATE);
		int month = (calendar.get(java.util.Calendar.MONTH)+1);
		int year = calendar.get(java.util.Calendar.YEAR);

		ProgNum.LimitsSet( 1000, 9000 );

		output.Dump( "%");

		value = CNCFile();
		if (value == null || value.length() < 1)
			value = "fictitious";

		output.Dump( SeqNum() + "O" + value );
		output.Dump( SeqNum() + "(" + day + "/" + month + "/" + year + ")" );

		value = clfile.Str( "cg.comment1" );
		if (value != null && value.length() > 0)
			output.Dump( SeqNum() + "(" + value + ")" );

		value = clfile.Str( "cg.comment2" );
		if (value != null && value.length() > 0)
			output.Dump( SeqNum() + "(" + value + ")" );

		value = clfile.Str( "cg.comment3" );
		if (value != null && value.length() > 0)
			output.Dump( SeqNum() + "(" + value + ")" );

		value = clfile.Str( "cg.MatType" ) + UTIL.Uncond( clfile.Dbl( "thickness" ) );
		output.Dump( SeqNum() + "M102(O-" + value + ")" );

		output.Dump( SeqNum() + "G90G92" + X.AbsUncond( 50. ) + Y.AbsUncond( 50. ) );
		output.Dump( SeqNum() + "E1");
	}

    private void EndProgram()
    {
		Disengage();
		output.Dump( SeqNum() + M101.Uncond() );
		output.Dump( SeqNum() + "G50" );
		output.Dump( SeqNum() + "(cycle time:" + UTIL.Uncond( m_time ) + " min)" );
		output.Dump( "%" );
    }

	private void ToolChange()
	{
		int nextToolNo = clfile.Int("NC_Code_Number");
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
						+ Y.AbsUncond( ye ));
//						+ F.Cond( Feedrate() ) );

			m_time += (line.ArcLen() / Feedrate());
		}
	}

	private void Arc()
	{
		Arc arc = clfile.Arc();
		int method = FULLCIRCLE;

		Engage();

		if (DEBUG) output.Dump( "====> Arc()" );

		if (method == FULLCIRCLE)
		{
			output.Dump( SeqNum()
						+ ARC.Cond( clfile.RecType() )
						+ X.AbsUncond( (clfile.Xe() * m_cf) )
						+ Y.AbsUncond( (clfile.Ye() * m_cf) )
						+ I.Uncond( (clfile.Xs() - clfile.Xc()) * m_cf )
						+ J.Uncond( (clfile.Ys() - clfile.Yc()) * m_cf ));
//						+ F.Cond( Feedrate() ) );
		}
		else if (method == BYQUADRANT)
		{
			QuadIter iter = new QuadIter( arc );

			while( !iter.Done() )
			{
				Point endPt = iter.NextEndPt();

				if ( X.Delta( endPt.X() ) || Y.Delta( endPt.Y() ) )
				{
					output.Dump( SeqNum()
								+ ARC.Cond(clfile.RecType())
								+ X.AbsUncond( (endPt.X() * m_cf) )
								+ Y.AbsUncond( (endPt.Y() * m_cf) )
								+ R.Uncond( (arc.Radius() * m_cf) ) );
				}
			}
		}
		else if (method == SEMICIRCLE)
		{
			SemiIter iter = new SemiIter( arc );

			while( !iter.Done() )
			{
				Point endPt = iter.NextEndPt();

				if ( X.Delta( endPt.X() ) || Y.Delta( endPt.Y() ) )
				{
					output.Dump( SeqNum()
								+ ARC.Cond( clfile.RecType() )
								+ X.AbsUncond( (endPt.X() * m_cf) )
								+ Y.AbsUncond( (endPt.Y() * m_cf) )
								+ R.Uncond( (arc.Radius() * m_cf) ) );
				}
			}
		}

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

			int compSide = clfile.Int("cutside");
			String compCode = ((compSide != 0) ? COMP.Uncond( compSide ) : "");

			String toolName = clfile.Str( "Description" );
			if (toolName != m_toolName)
			{
				//output.Dump( SeqNum() + "E1" );
				m_toolName = toolName;

				if (HEAD.Symbol() != M100)
					output.Dump( SeqNum() + M100.Uncond() );
			}

			output.Dump( SeqNum()
						+ G00.Uncond()
						+ compCode
						+ X.AbsUncond( xs )
						+ Y.AbsUncond( ys ) );

			output.Dump( SeqNum() + "M103" );

			F.Set( 0 );  // cause the next feedrate to be output

			m_time += (dist / RAPID_RATE);

			m_engaged = true;
		}
	}

	private void Disengage()
	{
		if ( m_engaged )
		{
			output.Dump( SeqNum() + "M104" );

			if (COMP.Symbol() != G40)
				output.Dump( SeqNum() + G00.Uncond() + G40.Uncond() );

			m_engaged = false;
		}
	}

	private void DrillHole()
	{
	}
	
	private String PathNoExt()
	{
		String path = output.Path();

		if (path != null)
		{
			int indx = path.lastIndexOf('.');
			if (indx > 0)
				path = path.substring( 0, indx );
		}

		return path;
	}
	
	private String CNCFile()
	{
		String CNCFileName = "VIEWER";
		String CNCFile = PathNoExt();
		if (CNCFile != null)
		{
			int SlashPos = CNCFile.lastIndexOf('\\') + 1;
			if (SlashPos >= 0)
				CNCFileName = CNCFile.substring( SlashPos );
		}
		return CNCFileName.toUpperCase();
	}

	private String SeqNum()
	{
		String buf = "";

		if ( m_useSeqNum )
		{
			buf = N.Uncond( m_seqNum );
			m_seqNum += m_seqNumInc;
		}

		return buf;
	}

	private double Feedrate()
	{
		double feedrate = clfile.Dbl( "feed" );
		return ((feedrate <= Const.SMALL) ? 1.0 : feedrate);  // prevent div-by-zero
	}

	private void VarsInit()
	{
		// cg.units|combo|Units|Metric to Inch|Inch to Metric|Metric|Inch
//		String sval = Model.StringGet("cg.units");
		String sval = "Inch";
		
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
			X   = new DimAddr(  "X", 5, 0, 4, 0, 2, 2, "0" );
			Y   = new DimAddr(  "Y", 5, 0, 4, 0, 2, 2, "0" );
			I   = new MiscAddr( "I", 5, 0, 4, 0, 2, 2, "0" );
			J   = new MiscAddr( "J", 5, 0, 4, 0, 2, 2, "0" );
			F   = new MiscAddr( "F", 5, 0, 3, 0, 2, 2, "0" );
			R   = new MiscAddr( "R", 5, 0, 3, 0, 0, 2, "0" );
		}
		else
		{
			X   = new DimAddr(  "X", 5, 0, 3, 0, 2, 3, "0" );
			Y   = new DimAddr(  "Y", 5, 0, 3, 0, 2, 3, "0" );
			I   = new MiscAddr( "I", 5, 0, 3, 0, 2, 3, "0" );
			J   = new MiscAddr( "J", 5, 0, 3, 0, 2, 3, "0" );
			F   = new MiscAddr( "F", 5, 0, 3, 0, 2, 2, "0" );
			R   = new MiscAddr( "R", 5, 0, 3, 0, 0, 2, "0" );
		}

		N   = new MiscAddr( "N", 0, 0, 5, 0, 0, 0, "0" );
		UTIL = new MiscAddr( "", 5, 1, 3, 1, 0, 2, "0" );

		F.Set( 0 );
	}

	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=

	private Clfile clfile = null;
	private OutSys output = null;

	private String m_toolName = null;
	private boolean m_engaged = false;

	private boolean m_metric = false;
	private double m_cf = 1.0;

	private double m_time = 0.0;

	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Address, Symbol & Group declarations
	//
	DimAddr  X;
	DimAddr  Y;
	MiscAddr I;
	MiscAddr J;
	MiscAddr F;
	MiscAddr R;
	MiscAddr N;
	MiscAddr UTIL;

	Group MOTION = new Group( null );
	Group HEAD   = new Group( null );
	Group COMP   = new Group( null );
	Group LINEAR = new Group( MOTION );
	Group ARC    = new Group( MOTION );
	Symbol G00   = new Symbol( LINEAR, "G00", Clfile.eRapid );
	Symbol G01   = new Symbol( LINEAR, "G01", Clfile.eLine );
	Symbol G02   = new Symbol( ARC,    "G02", Clfile.eCwArc );
	Symbol G03   = new Symbol( ARC,    "G03", Clfile.eCcwArc );
	Symbol G40   = new Symbol( COMP,   "G40",  0 );
	Symbol G41   = new Symbol( COMP,   "G42",  1 );
	Symbol G42   = new Symbol( COMP,   "G41", -1 );
	Symbol M100  = new Symbol( HEAD,   "M100", 0 );
	Symbol M101  = new Symbol( HEAD,   "M101", 1 );
}
