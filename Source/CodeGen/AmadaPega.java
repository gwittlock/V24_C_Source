// cg.units|combo|Units|Inch|Metric|Inch to Metric|Metric to Inch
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
public class AmadaPega implements WengMacro
{
	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Frequently modified variable & constants.

	private final boolean DEBUG = false;

	private final int IUNDEFINED = (int) Const.UNDEFINED;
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
				case Clfile.eHoldCommand:
					m_xHold = clfile.Xe();
					m_yHold = clfile.Ye();
					break;
				case Clfile.eRepoCommand:
					Repo();
					break;
				case Clfile.eDropCommand:
					break;
				case Clfile.eStopCommand:
					output.Dump( SeqNum() + "/M00" );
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

		value = CNCFile();
		if (value == null || value.length() < 1)
			value = "fictitious";

		output.Dump( value );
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

		value = clfile.Str( "MatCfg" ) + "," + UTIL.Uncond( clfile.Dbl( "thickness" ) );

		output.Dump( SeqNum() + "G92X50000Y39370" );

		output.Dump( SeqNum() + "G90" );
		output.Dump( SeqNum() + "G93X0Y0" );

		X.Set( 0. );
		Y.Set( 0. );
	}

    private void EndProgram()
    {
		Disengage();
		output.Dump( SeqNum() + "(cycle time:" + UTIL.Uncond( m_time ) + " min)" );
		output.Dump( SeqNum() + "G50" );
    }

	private void ToolChange()
	{
			DbTool dbTool;
		int nextToolNo, toolNo, tool_ID;

		toolNo = clfile.Int("NC_Code_Number");

		dbTool = clfile.Entity().Tool();
		tool_ID = dbTool.Id();

		output.Dump("The Tool Number is < " + toolNo + " > and the ID is < " + tool_ID + " .");


	}

	private void Line()
	{
		Line line = clfile.Line();

		double arcLen = line.ArcLen();
		double lineAng = line.StartTan().Radians() * Const.RAD2DEG;

		double punchLen = PunchLength();
		double punchWid = PunchWidth();

		double lineLen = arcLen + punchLen;

		int toolNo = clfile.Int( "NC_Code_Number" );

		double xs = clfile.Xs() * m_cf;
		double ys = clfile.Ys() * m_cf;

		Engage();

		if (DEBUG) output.Dump( "====> Line()" );

		// NOTE: We must use the G66 cycle when the length of the line
		// representing the finished edge of the part is 1.5 * the
		// length of the punch.
		boolean useCannedCycle = (lineLen > (1.5 * punchLen));

		int nHits = 0;

		if ( useCannedCycle )
		{
			// Rapid, with no hit, to the start point.
			output.Dump( SeqNum() + G72.Uncond() + X.AbsUncond( xs ) + Y.AbsUncond( ys ) );

			// Use the shear proof.
			output.Dump( SeqNum()
						+ G66.Uncond()
						+ I.Uncond( lineLen )
						+ J.Uncond( lineAng )
						+ P.Uncond( punchLen )
						+ Q.Uncond( punchWid )
						+ T.Cond( toolNo )
						+ AutoIndexAngle() );

			// Set the XY registers to bogus values so that both will
			// be output if the next entity generates separate hits.
			X.Set( Const.UNDEFINED );
			Y.Set( Const.UNDEFINED );

			nHits = (int) (lineLen / punchLen);
		}
		else
		{
			// Output separate hits as X Y T
			output.Dump( SeqNum()
						+ X.AbsCond( xs )
						+ Y.AbsCond( ys )
						+ T.Cond( toolNo )
						+ AutoIndexAngle() );

			output.Dump( SeqNum()
						+ X.AbsCond( (clfile.Xe() * m_cf) )
						+ Y.AbsCond( (clfile.Ye() * m_cf) )
						+ T.Cond( toolNo )
						+ AutoIndexAngle() );

			nHits = 2;
		}

		m_time += ((arcLen / RAPID_RATE) + (nHits * DELTA));
		output.Dump( "time: " + ((arcLen / RAPID_RATE) + (nHits * DELTA)) );
	}

	private void Arc()
	{
		Arc arc = clfile.Arc();

		double rad = arc.Radius();
		double as  = arc.StartTan().Radians() * Const.RAD2DEG;
		double ai  = (arc.IncludedAngle() * arc.Dir()) * Const.RAD2DEG;

		double arcLen = arc.ArcLen();

		double punchLen = PunchLength();
		double punchWid = PunchWidth();

		int toolNo = clfile.Int( "NC_Code_Number" );

		double xs = clfile.Xs() * m_cf;
		double ys = clfile.Ys() * m_cf;

		Engage();

		if (DEBUG) output.Dump( "====> Arc()" );

		// Rapid, with no hit, to the start point.
		output.Dump( SeqNum() + G72.Uncond() + X.AbsUncond( xs ) + Y.AbsUncond( ys ) );

		output.Dump( SeqNum()
					+ G68.Uncond()
					+ I.Uncond( rad )
					+ J.Uncond( as )
					+ K.Uncond( ai )
					+ P.Uncond( punchLen )
					+ Q.Uncond( Feedrate() )
					+ T.Cond( toolNo )
					+ AutoIndexAngle() );

		// Set the XY registers to bogus values so that both will
		// be output if the next entity generates separate hits.
		X.Set( Const.UNDEFINED );
		Y.Set( Const.UNDEFINED );

		int nHits = (int) (arcLen / Feedrate());

		m_time += ((arcLen / RAPID_RATE) + (nHits * DELTA));
		output.Dump( "time: " + ((arcLen / RAPID_RATE) + (nHits * DELTA)) );
	}

	private void Engage()
	{
		if ( !m_engaged )
		{
			m_engaged = true;
		}
	}

	private void Disengage()
	{
		if ( m_engaged )
		{
			m_engaged = false;
		}
	}

	private void DrillHole()
	{
		double xe = clfile.Xe() * m_cf;
		double ye = clfile.Ye() * m_cf;

		double dx = (xe - X.Curr());
		double dy = (ye - Y.Curr());

		double arcLen = Math.sqrt( dx*dx + dy*dy );

		int toolNo = clfile.Int( "NC_Code_Number" );

		if (DEBUG) output.Dump( "====> DrillHole()" );

		output.Dump( SeqNum()
					+ X.AbsUncond( xe )
					+ Y.AbsUncond( ye )
					+ T.Cond( toolNo )
					+ AutoIndexAngle() );

		m_time += ((arcLen / RAPID_RATE) + DELTA);
		output.Dump( "time: " + ((arcLen / RAPID_RATE) + DELTA) );
	}

	private void Repo()
	{
		output.Dump( SeqNum() + "G70" + X.AbsUncond( m_xHold ) + Y.AbsUncond( m_yHold ) );
		output.Dump( SeqNum() + "G27" + X.AbsUncond( clfile.Xe() ) );

		// m_time += (?);
	}

	private String AutoIndexAngle()
	{
		String angle = "";

		int autoIndex = clfile.Int( "auto_index" );
		if (autoIndex > 0 && autoIndex < IUNDEFINED)
		{
			double index_angle = clfile.Dbl( "orient" );
			if (index_angle < Const.UNDEFINED)
				angle = C.Uncond( index_angle );
		}

		return angle;
	}

	private double PunchLength()
	{
		double length = Const.UNDEFINED;

		DbEntity dbEntity = clfile.Entity();
		DbTool dbTool = dbEntity.Tool();

		if (dbTool != null)
		{
			length = dbTool.DoubleGet( "length" );
			if (length >= Const.UNDEFINED)
				length = PunchWidth();
		}

		return ((length <= Const.UNDEFINED) ? length : 0);
	}

	private double PunchWidth()
	{
		double width = Const.UNDEFINED;

		DbEntity dbEntity = clfile.Entity();
		DbTool dbTool = dbEntity.Tool();

		if (dbTool != null)
		{
			width = dbTool.DoubleGet( "width" );
			if (width >= Const.UNDEFINED)
			{
				width = dbTool.DoubleGet( "diameter" );
				if (width < Const.UNDEFINED)
					width /= 2;
			}
		}

		return ((width <= Const.UNDEFINED) ? width : 0);
	}

	private double Feedrate()
	{
		return ( clfile.Dbl( "feed" ) );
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

	private void VarsInit()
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
			X   = new DimAddr(  "X", 5, 0, 4, 0, 2, 2, "0" );
			Y   = new DimAddr(  "Y", 5, 0, 4, 0, 2, 2, "0" );
			I   = new MiscAddr( "I", 5, 0, 4, 0, 2, 2, "0" );
			J   = new MiscAddr( "J", 5, 0, 4, 0, 2, 2, "0" );
			K   = new MiscAddr( "K", 5, 0, 3, 0, 2, 2, "0" );
			C   = new MiscAddr( "C", 5, 0, 3, 0, 2, 2, "0" );
			P   = new MiscAddr( "P", 5, 0, 4, 0, 2, 2, "0" );
			Q   = new MiscAddr( "Q", 5, 0, 4, 0, 2, 2, "0" );
			R   = new MiscAddr( "R", 5, 0, 3, 0, 0, 2, "0" );
		}
		else
		{
			X   = new DimAddr(  "X", 5, 0, 3, 0, 2, 3, "0" );
			Y   = new DimAddr(  "Y", 5, 0, 3, 0, 2, 3, "0" );
			I   = new MiscAddr( "I", 5, 0, 3, 0, 2, 3, "0" );
			J   = new MiscAddr( "J", 5, 0, 3, 0, 2, 3, "0" );
			K   = new MiscAddr( "K", 5, 0, 3, 0, 2, 2, "0" );
			C   = new MiscAddr( "C", 5, 0, 3, 0, 2, 2, "0" );
			P   = new MiscAddr( "P", 5, 0, 3, 0, 2, 3, "0" );
			Q   = new MiscAddr( "Q", 5, 0, 3, 0, 2, 3, "0" );
			R   = new MiscAddr( "R", 5, 0, 3, 0, 0, 2, "0" );
		}

		N   = new MiscAddr( "N", 0, 0, 5, 0, 0, 0, "0" );
		T   = new MiscAddr( "T", 0, 0, 3, 0, 0, 0, "0" );
		UTIL = new MiscAddr( "", 5, 1, 3, 1, 0, 2, "0" );
	}

	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=

	private Clfile clfile = null;
	private OutSys output = null;

	private String m_toolName = null;
	private boolean m_engaged = false;

	private double m_xHold = 0.0;
	private double m_yHold = 0.0;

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
	MiscAddr K;
	MiscAddr C;
	MiscAddr P;
	MiscAddr Q;
	MiscAddr R;
	MiscAddr N;
	MiscAddr T;
	MiscAddr UTIL;

	Group MOTION = new Group( null );
	Group COMP   = new Group( null );
	Group LINEAR = new Group( MOTION );
	Group ARC    = new Group( MOTION );
	Symbol G00   = new Symbol( LINEAR, "G00", Clfile.eRapid );
	Symbol G70   = new Symbol( LINEAR, "G70", 70 );
	Symbol G66   = new Symbol( LINEAR, "G66", 66 );
	Symbol G76   = new Symbol( LINEAR, "G76", 76 );
	Symbol G72   = new Symbol( LINEAR, "G72", 72 );
	Symbol G68   = new Symbol( ARC,    "G68", 68 );
}
