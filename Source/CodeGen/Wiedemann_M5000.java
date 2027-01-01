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
// Wiedemann M-500  (Fanuc OP - Model B)
//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
//
// 3/12/2003 -- Updated by CG_V15_TO_V16
public class Wiedemann_M5000 implements WengMacro
{
	static private final boolean DEBUG = false;

	static private final int FULLCIRCLE = 0;
	static private final int BYQUADRANT = 1;
	static private final int SEMICIRCLE = 2;

	static private final double RAPID_RATE = 300.0;  // in/min

	private Clfile clfile = null;
	private OutSys output = null;

	private boolean m_useSeqNum = true;
	private int m_seqNum = 1;
	private int m_seqNumInc = 1;

	private boolean m_engaged = false;

	private double m_time = 0.0;


	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Declarations
	//
	DimAddr  X   = new DimAddr(  "X", 5, 1, 3, 1, 0, 4, "0.0" );
	DimAddr  Y   = new DimAddr(  " Y", 5, 1, 3, 1, 0, 4, "0.0" );
	MiscAddr I   = new MiscAddr( "", 5, 1, 3, 1, 0, 4, "0.0" );
	MiscAddr J   = new MiscAddr( " ", 5, 1, 3, 1, 0, 4, "0.0" );
	MiscAddr F   = new MiscAddr( " F", 5, 1, 3, 1, 0, 0, "0.0" );
	MiscAddr ANG = new MiscAddr( " ", 5, 1, 3, 1, 0, 2, "0.0" );
	MiscAddr N   = new MiscAddr( "N", 0, 0, 4, 0, 0, 0, "0000" );
	MiscAddr T   = new MiscAddr( " T", 0, 0, 4, 0, 0, 0, "0" );
	MiscAddr C   = new MiscAddr( "C", 0, 0, 3, 1, 0, 2, "0.0" );
//	MiscAddr D   = new MiscAddr( "", 0, 0, 3, 1, 0, 2, "0.0" );
	MiscAddr BOGUS = new MiscAddr( "", 5, 1, 3, 1, 0, 2, "0.0" );
	
	// Tom-foolery for repo
	DimAddr G175X = new DimAddr(  "G175X", 6, 1, 4, 1, 1, 3, "0" );  // from Whitney3700

	Group MOTION = new Group( null );
	Group HEAD   = new Group( null );
	Group COMP   = new Group( null );
	Group EXTRA   = new Group( null );
	Group LINEAR = new Group( MOTION );
	Group ARC    = new Group( MOTION );
	Symbol G00   = new Symbol( LINEAR, " ", Clfile.eRapid );
	Symbol G01   = new Symbol( LINEAR, " ", Clfile.eLine );
	Symbol G02   = new Symbol( ARC,    "CIR/", Clfile.eCwArc );
	Symbol G03   = new Symbol( ARC,    "CIR/", Clfile.eCcwArc );
	Symbol PED   = new Symbol( COMP,   "PED/",  1 );
	Symbol PDL   = new Symbol( COMP,   "PDL/", -1 );
	Symbol PDR   = new Symbol( COMP,   "PDR/",  0 );
	Symbol D     = new Symbol( EXTRA,   " ",  0 );
	SafeZone [] m_clamp = null;

	public void main()
	{
		boolean getInitialClamps = true;

		Initialize();
		int fileStatus = output.Open();

		try
		{
			
			ToolReport();
			

			while ( !clfile.AtEnd() )
			{
				clfile.Read();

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
					Rapid( clfile.Xe() , clfile.Ye() );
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
        
		G175X.Set(0.);  // from Whitney3700
		m_clamp = new SafeZone[2];

		F.Set( 0 );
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

	//	output.Dump( "%");

		value = CNCFile();
		if (value == null || value.length() < 1)
			value = "filename";

//		output.Dump( SeqNum() + " !WP# ******* " + month + "/" + day + "/" + year );
//		output.Dump( "O" + ProgNum.NextGet() );
//		output.Dump( "(" + value + ")" );
//		output.Dump( " " );
//		output.Dump( "X" + Model.DoubleGet( "Length" ) + "Y" + Model.DoubleGet( "Width" ) + " M02");
//		output.Dump( SeqNum() + "OFS/X0.0 Y0.0" );
//
//		value = clfile.Str( "cg.comment1" );
//		if (value != null && value.length() > 0)
//			output.Dump( SeqNum() + "(" + value + ")" );
//
//		value = clfile.Str( "cg.comment2" );
//		if (value != null && value.length() > 0)
//			output.Dump( SeqNum() + "(" + value + ")" );
//
//		value = clfile.Str( "cg.comment3" );
//		if (value != null && value.length() > 0)
//			output.Dump( SeqNum() + "(" + value + ")" );
//
		// value = clfile.Str( "cg.MatType" ) + BOGUS.Uncond( clfile.Dbl( "thickness" ) );
		// output.Dump( SeqNum() + "M102(O-" + value + ")" );
	}
	
	private void ToolReport()

	{
		String value;

		Calendar calendar = Calendar.getInstance();
		int day = calendar.get(java.util.Calendar.DATE);
		int month = (calendar.get(java.util.Calendar.MONTH)+1);
		int year = calendar.get(java.util.Calendar.YEAR);
		value = CNCFile();
		if (value == null || value.length() < 1)
			value = "filename";

		clfile.Read();
      output.Dump ("%");
//		output.Dump(" ");
//    output.Dump (m_Prog );
//    output.Dump( "(FILE -- " + CNCFile() + ")" );
		output.Dump( SeqNum() + " !WP# ******* " + month + "/" + day + "/" + year );
		output.Dump( "O" + ProgNum.NextGet() );
		output.Dump( "(" + value + ")" );
		output.Dump( " " );

		output.Dump( "(------ BEGIN TOOL REPORT ------)" );

		while ( !clfile.AtEnd() )
		{
			clfile.Read();
			if (clfile.RecType() == clfile.eToolChangeEnd)
			{
			    int toolNo = clfile.Int("NC_Code_Number");
					
				boolean ToolNo1   = ( toolNo > 0 && toolNo < 300 );
			//	boolean ToolNo2   = ( toolNo > 200 && toolNo < 216 );
			//	boolean ToolNo3   = ( toolNo > 300 && toolNo < 316 );
				
				if ( ToolNo1 )
					output.Dump( "(" + "TOOL -- " + T.Uncond( toolNo ) + ToolDesc() + ")" );

			}

		}

		output.Dump( "(------ END TOOL REPORT ------)" );

		clfile.Rewind();
		output.Dump( " " );

	}	
	private void Hole()
	{
		String descrip = " (" + clfile.Str( "Description" ) + ")";
		int nextToolNo = clfile.Int( "NC_Code_Number" );
		double xe = clfile.Xe();
		double ye = clfile.Ye();

		if ( X.Delta( xe ) || Y.Delta( ye ) )
		{
			String block;

			Point ps = new Point( X.Curr(), Y.Curr(), 0. );
			Point pe = new Point( xe, ye, 0. );

			boolean avoided = ConditionalClampsAvoid( ps, pe );

			if ( IsPunchTool() )
			{

				block = SeqNum() + X.AbsUncond( xe ) + Y.AbsUncond( ye );
				if ( AutoIndex() )
					block += C.Cond( IndexAngle() );

				output.Dump( block );

				m_time += 0.012; //.25 = 15 seconds
			}	

			
		}
	}

    private void EndProgram()
    {
		Disengage();

		output.Dump( " " );
		output.Dump( SeqNum() + " (cycle time:" + BOGUS.Uncond( m_time ) + " min)" );
		output.Dump( SeqNum() + "OFS/ X0 Y0" );
		output.Dump( SeqNum() + " M99" );
		output.Dump( " REP/DX-22." );
		output.Dump( "M30" );
		output.Dump( "%" );
    }

	private void ToolChange()
	{
String block;
		double xe = clfile.Xe();
		double ye = clfile.Ye();
		String descrip = " (" + clfile.Str( "Description" ) + ")";
		int nextToolNo = clfile.Int( "NC_Code_Number" );
		if ( nextToolNo == 129)
			{
			output.Dump( SeqNum() + "OFS/X0.0 Y0.0" );
			output.Dump( SeqNum() + T.Cond( 29 ) + " M03" + descrip );

			}
		else
			{
				//block = SeqNum() + X.AbsUncond( xe ) + Y.AbsUncond( ye ) ;
			if ( AutoIndex() )
				{
				output.Dump( SeqNum()
						+ X.AbsUncond( xe )
						+ Y.AbsUncond( ye )
						+ C.Cond( IndexAngle() )
						+ T.Cond( nextToolNo)
						+ descrip );
				}
			else
				{
				output.Dump( SeqNum()
						+ X.AbsUncond( xe )
						+ Y.AbsUncond( ye )
						+ T.Cond( nextToolNo)
						+ descrip );
				}				
				
			}

		//output.Dump( SeqNum() + T.Uncond( nextToolNo ) + descrip );
	}

    private void Rapid( double x, double y )
    {
		Disengage();
		//output.Dump( SeqNum() + " Rapid");
    }

	private void Line()
	{
		double xe = clfile.Xe() ;
		double ye = clfile.Ye() ;
		double ze = clfile.Ze() ;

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
		double XC = Model.DoubleGet( "Length" ) -clfile.Xc() ;

		double angle = arc.Dir() * (arc.IncludedAngle() * Const.RAD2DEG);
		
		Engage();

		if (DEBUG) output.Dump( "====> Arc()" );

		output.Dump( SeqNum()
					+ ARC.Uncond( clfile.RecType() )
					+ I.Uncond( clfile.Xc() )
					+ J.Uncond( clfile.Yc() )
					+ ANG.Uncond( angle )
					+ F.Cond( Feedrate() ) );

		m_time += (arc.ArcLen() / Feedrate());
	}

	private void Engage()
	{
		String descrip = " (" + clfile.Str( "Description" ) + ")";
		int nextToolNo = clfile.Int( "NC_Code_Number" );

		if ( !m_engaged )
		{
			if (DEBUG) output.Dump("====> Engage()");

			double xs = clfile.Xs();
			double ys = clfile.Ys();

			double dx = X.Curr() - xs;
			double dy = Y.Curr() - ys;

			double dist = Math.sqrt( dx*dx + dy*dy );
			int compSide = clfile.Int("cutside");

			//if (COMP.Symbol() != PED)
			{
			//	output.Dump( SeqNum() + " DX0DY0M00" );
				output.Dump( SeqNum()
							+ G00.Uncond()
							+ PDL.Uncond()
							+ X.AbsUncond( xs )
							+ Y.AbsUncond( ys ) );
			}
			//{
			//output.Dump( SeqNum()
		//				+ G00.Uncond()
		//				+ ((compSide != 0) ? COMP.Uncond( compSide ) : "")
		//				+ X.AbsUncond( xs )
		//				+ Y.AbsUncond( ys )
		//				+ F.Cond( Feedrate() ) );
		//	}
		
			// F.Set( 0 );  // cause the next feedrate to be output

			m_time += (dist / RAPID_RATE);

			m_engaged = true;
		}
	}

	private void Disengage()
	{
			double xs = clfile.Xs();
			double ys = clfile.Ys();
		if ( m_engaged )
		{
			if (DEBUG) output.Dump( "====> Disengage()" );
			
			//if (COMP.Symbol() != PED)
			{

				output.Dump( SeqNum()
							+ G00.Uncond()
							+ PED.Uncond()
							+ X.AbsUncond( X.Curr() )
							+ Y.AbsUncond( Y.Curr() ) );
				output.Dump( SeqNum() + " DX0DY0M00" );
			}
			
			F.Set( 0 );  // cause the next feedrate to be output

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
	private String ToolDesc()
	{
		String toolDesc = "";
		String sval = clfile.Str( "Description" );
		if (sval.length() > 0)
			toolDesc = "(" + sval + ")";
		return toolDesc;
	}
	
	private double IndexAngle()
	{
		return clfile.Dbl( "orient" );
	}
      private double XE()
	{	
		// PART LENGTH
		double x = Model.DoubleGet( "Length" ) -clfile.Xe() ;
		return x;
	}
      private double XS()
	{	
		// PART LENGTH
		double x = Model.DoubleGet( "Length" ) - clfile.Xs() ;
		return x;
	}
		
	private String CNCFile()
	{
		String CNCFileName = "";
		String CNCFile = PathNoExt();
		if (CNCFile != null)
		{
			int SlashPos = CNCFile.lastIndexOf('\\') + 1;
			if (SlashPos >= 0)
				CNCFileName = CNCFile.substring( SlashPos );
		}
		return CNCFileName;
	}
	private boolean IsPunchTool()
	{
		int type = clfile.Int( "Type_ID" );
		return IsPunchTool( type );
	}
	
	private boolean IsPunchTool( int type )
	{
		return ((type >= Const.ROUND && type <= Const.KEYHOLE) || type == Const.HEXAGON);
	}
	
	private boolean IsBurner()
	{
		int type = clfile.Int( "Type_ID" );
		return IsBurner( type );
	}
	
	private boolean IsBurner( int type )
	{
		return ((type >= Const.BURNER));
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

	private double Feedrate()
	{
		double feedrate = clfile.Dbl( "feed" );
		return ((feedrate <= Const.SMALL) ? 1.0 : feedrate);  // prevent div-by-zero
	}
}
