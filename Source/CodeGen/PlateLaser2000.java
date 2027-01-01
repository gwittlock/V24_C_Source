// cg.units|combo|Units|Inch|Metric|Inch to Metric|Metric to Inch
// cg.mpl|str|MPL file|---
// cg.stainless|bool|Stainless|0

import Weng.System.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.CodeGen.*;
import Weng.Modeler.*;
import java.util.*;


//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=

// 3/12/2003 -- Updated by CG_V15_TO_V16
public class PlateLaser2000 implements WengMacro
{
	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Frequently modified variable & constants.

	private final boolean DEBUG = false;
	private final boolean RECTYPE = false;

	private final int FULL_CIRCLE = 0;
	private final int BY_QUADRANT = 1;

	private boolean m_useSeqNum = true;
	private int m_seqNum = 1;
	private int m_seqNumInc = 2;

	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// The main processing loop.
	//
    public void main()
    {
        Initialize();

		int fileStatus = output.Open();
		
		try
		{
	        while ( !clfile.AtEnd() )
	        {
	            clfile.Read();

				if (RECTYPE) output.Dump( "rectype: " + clfile.RecType() );

				switch ( clfile.RecType() )
				{
				case Clfile.eStartProgEnd:
					StartProgram();
					break;
				case Clfile.eEndProgEnd:
					EndProgram();
					break;
				case Clfile.eRapid:
					Disengage(2);
					break;
				case Clfile.eLine:
					m_entity = clfile.Entity();
					Line();
					break;
				case Clfile.eCwArc:
				case Clfile.eCcwArc:
					m_entity = clfile.Entity();
					Arc();
					break;
				case Clfile.eDrillHole:
					m_entity = clfile.Entity();
					break;
				case Clfile.eToolChangeEnd:
					ToolChange();
					break;
				}
			}
		}
		catch (Exception e)
		{
			ExceptionPrinter.StackTracePrint( e );
		}

		output.Close();

        Finalize();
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
		Calendar calendar = Calendar.getInstance();
		int day = calendar.get(java.util.Calendar.DATE);
		int month = calendar.get(java.util.Calendar.MONTH);
		int year = calendar.get(java.util.Calendar.YEAR);

		String path = output.Path();
		if (path == null || path.length() < 1)
			path = "<test>";

		m_stainless = (clfile.Int("cg.stainless") == 1);

		UnitsInit();
		SymbolsInit();

		COMP.Uncond( 0 );  // init to G40

		if (DEBUG) output.Dump( "====> StartProgram()" );

		output.Dump( "; PROGRAM PRODUCED - " + month + "/" + day + "/" + year + "" );
		output.Dump( "; PROC = " + path + "");
		output.Dump( SeqNum() + " MPL(" + clfile.Str("cg.mpl").toUpperCase() + ")" );
		output.Dump( SeqNum() + " M90" );  // outline mode
		output.Dump( SeqNum() + " G90" );  // absolute coordinates
		if (m_metric)
		{
			output.Dump( SeqNum() + " G71" );
			output.Dump( SeqNum() + " G0 Z50" );  // move cutting head to plus 50in
		}
		else
		{
			output.Dump( SeqNum() + " G70" );
			output.Dump( SeqNum() + " G0 Z2" );  // move cutting head to plus 2in
		}
		output.Dump( SeqNum() + " M74" );  // block the touch tip function
		output.Dump( SeqNum() + " M76" );  // block termal compensation for focus function
		output.Dump( SeqNum() + " PRESET(0,0)" );  // set cutting head position as X0Y0
	}

    private void EndProgram()
    {
		Disengage(3);

		if (DEBUG) output.Dump( "====> EndProgram()" );

		output.Dump( SeqNum() + " G53 X0 Y0" );
		output.Dump( SeqNum() + " M30" );
    }

    private void ToolChange()
    {
        int nextToolNo = clfile.Int("NC_Code_Number");

        if (m_currToolNo != nextToolNo)
        {
        	String desc = clfile.Str("Description").toUpperCase();
        	
			Disengage(2);

			if (DEBUG) output.Dump( "====> ToolChange()" );

			output.Dump( SeqNum() + " " + desc );

			m_currToolNo = nextToolNo;
        }
    }

    private void Line()
    {
		double xe = clfile.Xe() * m_cf;
		double ye = clfile.Ye() * m_cf;

		Engage();

        if (X.Delta( xe ) || Y.Delta( ye ))
        {
			if (DEBUG) output.Dump( "====> Line()" );
         	
			output.Dump( SeqNum()
						+ G1.Cond()
						+ X.AbsCond( xe )
						+ Y.AbsCond( ye )  );
        }
    }

    private void Arc()
    {
		final int method = FULL_CIRCLE;

		Engage();

		if (DEBUG) output.Dump( "====> Arc()" );

		if (method == FULL_CIRCLE)
		{
			output.Dump( SeqNum()
						+ ARC.Cond( clfile.RecType() )
						+ X.AbsUncond( (clfile.Xe() * m_cf) )
						+ Y.AbsUncond( (clfile.Ye() * m_cf) )
						+ I.Uncond( ((clfile.Xc() - clfile.Xs()) * m_cf) )
						+ J.Uncond( ((clfile.Yc() - clfile.Ys()) * m_cf) ) );
		}
		else if (method == BY_QUADRANT)
		{
			Arc arc = clfile.Arc();
			QuadIter iter = new QuadIter( arc );

			while( !iter.Done() )
			{
				Point endPt = iter.NextEndPt();

				output.Dump( SeqNum() +
							 ARC.Cond( clfile.RecType() ) +
							 X.AbsUncond( (endPt.X() * m_cf) ) +
							 Y.AbsUncond( (endPt.Y() * m_cf) ) +
							 I.Uncond( ((clfile.Xc() - clfile.Xs()) * m_cf) ) +
							 J.Uncond( ((clfile.Yc() - clfile.Ys()) * m_cf) ) );
			}
		}
    }

	private void Engage()
	{
		if ( !m_engaged )
		{
			double xs = clfile.Xs() * m_cf;
			double ys = clfile.Ys() * m_cf;
			double xe = clfile.Xe() * m_cf;
			double ye = clfile.Ye() * m_cf;
			
			if (DEBUG) output.Dump( "====> Engage()" );
			
			if (X.Delta( xs ) || Y.Delta( ys ))
			{
				output.Dump( SeqNum()
							+ G0.Cond()
							+ X.AbsUncond( xs )
							+ Y.AbsUncond( ys ) );
			}

			if ( IsLasing() )
			{
				int cutside = clfile.Int("cutside");
				
				if ( !IsValidLeadin( m_entity ) )
				{
					output.Dump( "ERROR: A lead-in line is required here." );
				}

				output.Dump( SeqNum() + " PIERCE" );
				if (m_stainless)
				{
					output.Dump( SeqNum() + " LEADIN" );
				}

				output.Dump( SeqNum()
							+ G1.Cond()
							+ X.AbsUncond( xe )
							+ Y.AbsUncond( ye )
							+ COMP.Cond( cutside ) );
			}
			else
			{
				output.Dump( SeqNum()
							+ G1.Cond()
							+ X.AbsUncond( xe )
							+ Y.AbsUncond( ye ) );
			}

			m_engaged = true;
		}
	}

	private void Disengage( int beamOffCode )
	{
		if ( m_engaged )
		{
			if (DEBUG) output.Dump( "====> Disengage()" );

			if (COMP.Symbol() != G40)
			{
				DbCurve dbCurve = DbCurve.DbCurve( m_entity );
				Point pt = dbCurve.EndPt();

				output.Dump( SeqNum()
							+ G0.Uncond()
							+ X.AbsUncond( (pt.X() * m_cf) )
							+ Y.AbsUncond( (pt.Y() * m_cf) )
							+ G40.Cond() );
			}

			if ( IsLasing() )
			{
				output.Dump( SeqNum() + " BEAM_OFF(" + beamOffCode + ")" );
			}

			if ( beamOffCode != 3 )
			{
				output.Dump( SeqNum()
							+ G0.Uncond()
							+ X.AbsUncond( (clfile.Xe() * m_cf) )
							+ Y.AbsUncond( (clfile.Ye() * m_cf) )
							+ G40.Cond() );
			}
		
			m_engaged = false;
		}
	}

    private String SeqNum()
    {
        String buf = "";

        if ( m_useSeqNum )
        {
            buf = N.Uncond( m_seqNum ) + " ";
            m_seqNum += m_seqNumInc;
        }

        return buf;
    }
    
	private boolean IsValidLeadin( DbEntity dbEntity )
	{
		if ( !dbEntity.IsLeadIn() )
			return false;

		return ((dbEntity.Type() == Const.LINE) ? true : false);
	}

	private boolean IsLasing()
	{
		return (m_currToolNo == 1 || m_currToolNo == 2);
	}

	private void UnitsInit()
	{
		// cg.units|combo|Units|Metric to Inch|Inch to Metric|Metric|Inch
		String sval = clfile.Str( "cg.units" );
		
		if ( sval.equalsIgnoreCase("Metric to Inch") )
		{
			m_metric = false;
			m_cf = 1. / 25.4;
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
		else
		{
			m_metric = false;
			m_cf = 1.0;
		}
	}

	private void SymbolsInit()
	{
		if ( m_metric )
		{
		    X = new DimAddr(  " X", 5, 0, 4, 1, 0, 3, "0" );
		    Y = new DimAddr(  " Y", 5, 0, 4, 1, 0, 3, "0" );
		    I = new MiscAddr( " I", 5, 0, 4, 1, 0, 3, "0" );
		    J = new MiscAddr( " J", 5, 0, 4, 1, 0, 3, "0" );
		}
		else
		{
		    X = new DimAddr(  " X", 5, 0, 3, 1, 0, 4, "0" );
		    Y = new DimAddr(  " Y", 5, 0, 3, 1, 0, 4, "0" );
		    I = new MiscAddr( " I", 5, 0, 3, 1, 0, 4, "0" );
		    J = new MiscAddr( " J", 5, 0, 3, 1, 0, 4, "0" );
		}

	    N = new MiscAddr( "N",  0, 2, 4, 0, 0, 0, "0000" );
	    F = new MiscAddr( " F", 0, 0, 2, 0, 0, 0, "0" );
	    D = new MiscAddr( " D", 0, 0, 2, 0, 0, 0, "0" );

	    MOTION = new Group( null );
	    COMP   = new Group( null );
	    LINEAR = new Group( MOTION );
	    ARC    = new Group( MOTION );
	    G0   = new Symbol( LINEAR, " G0", Clfile.eRapid );
	    G1   = new Symbol( LINEAR, " G1", Clfile.eLine );
	    G2   = new Symbol( ARC,    " G2", Clfile.eCwArc );
	    G3   = new Symbol( ARC,    " G3", Clfile.eCcwArc );
	    G40   = new Symbol( COMP,   " G40",  0 );
	    G41   = new Symbol( COMP,   " G41",  1 );
	    G42   = new Symbol( COMP,   " G42", -1 );
	}

    //=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
    // Declarations
    //

    private Clfile clfile;
    private OutSys output;

	private boolean m_engaged = false;

	private int m_currToolNo = -1;

	private boolean m_metric = false;  // address format
	private double m_cf = 1.0;  // conversion factor

	private boolean m_stainless = false;
	
	private DbEntity m_entity = null;

    DimAddr  X;
    DimAddr  Y;
    MiscAddr I;
    MiscAddr J;
    MiscAddr N;
    MiscAddr F;
    MiscAddr D;
    Group MOTION;
    Group COMP;  
    Group LINEAR;
    Group ARC;
    Symbol G0;
    Symbol G1;
    Symbol G2;
    Symbol G3;
    Symbol G40;
    Symbol G41;
    Symbol G42;
}



