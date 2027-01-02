
import Weng.System.*;
import Weng.Modeler.*;
import Weng.Math.*;
import Weng.Geometry.*;
import Weng.CodeGen.*;
import java.io.*;
import java.util.*;

//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
// DXF Post
//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
// 2008.08.14 (PE) -- Initial implementation.
public class DXFpost implements WengMacro
{
	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Frequently modified variable & constants.

	private final boolean DEBUG = false;
	private final boolean REC = false;

	private final double DELTA = 1. / 60.;   // 1 second
	private final double RAPID_RATE = 400.;  // ipm

	private boolean m_useSeqNum = false;
	private int m_seqNum = 1;
	private int m_seqNumInc = 1;

	private boolean ACDB  = false;

	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// The main processing loop.
	//
	public void main()
	{
		int fileStatus;
		
		try
		{
			Initialize();

			fileStatus = output.Open();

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
				case Clfile.eTextCommand:
					Disengage( true );
					CondOutput( X.IncrUncond( clfile.Xe() * m_cf ) + Y.IncrUncond( clfile.Ye() * m_cf ) );
					CondOutput("M00");
					break;
					
				}
			}

			output.Close();

			// if (fileStatus == OutSys.FILE)
			//	RenameFile();
			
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

		m_feedrate = Model.DoubleGet( "cg.feed1" );
	}

	private void Finalize()
	{
		clfile = null;
		output = null;
	}

	private void ToolReport()
	{
		int [] toolNos = new int[50];
		int indx, count = 0;
		
		clfile.Read();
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

					output.Dump( "(TOOL -- " + T.Uncond( toolNo ) + " " + ToolDesc() + ")" );
				}
			}
		}

		output.Dump( "(------ END TOOL REPORT ------)" );

		clfile.Rewind();
	}

	private void StartProgram()
	{
		String	exhaust;
		
		/* If necessary ....
		Calendar calendar = Calendar.getInstance();
		Date date = calendar.getTime();
		String time = date.toString();            
		int day   = calendar.get(java.util.Calendar.DATE);
		int month = calendar.get(java.util.Calendar.MONTH) + 1;
		int year  = calendar.get(java.util.Calendar.YEAR);
		*/
		output.Dump( "  0" );
		output.Dump( "SECTION" );
		
		output.Dump( "  2" );
		output.Dump( "ENTITIES" );
		
		MaterialOutput();
		
		if (DEBUG) output.Dump( "====> StartProgram()" );
	}
	
	private void MaterialOutput()
	{
		double dx = Model.DoubleGet("Length") * m_cf;
		double dy = Model.DoubleGet("Width") * m_cf;
		int workzone = Model.IntGet("WorkplaneType");
		
		//output.Dump("The workzone is >>>>" +workzone);
		
		if(workzone > 1 )
		{
			dy = dy * -1;
			
		}
		//Line( 0., 0., 0., dy );
		//Line( 0., dy, dx, dy );
		//Line( dx, dy, dx, 0. );
		//Line( dx, 0., 0., 0. );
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


	private void Line( double xs, double ys, double xe, double ye )
	{
		CondOutput( "  0" );
		CondOutput( "LINE" );
		
		if ( ACDB )
		{
			CondOutput( "100" );
			CondOutput( "AcDbLine" );
		}
		
		output.Dump( "  8" );
		output.Dump( "0");
		
		CondOutput( " 10" );
		CondOutput( X.AbsUncond( xs ) );
		
		CondOutput( " 20" );
		CondOutput( Y.AbsUncond( ys ) );
		
		CondOutput( " 30" );
		CondOutput( Z.AbsUncond( 0. ) );
		
		CondOutput( " 11" );
		CondOutput( X.AbsUncond( xe ) );
		
		CondOutput( " 21" );
		CondOutput( Y.AbsUncond( ye ) );
		
		CondOutput( " 31" );
		CondOutput( Z.AbsUncond( 0. ) );
	}
	
	private void Line()
	{
		double xs = clfile.Xs() * m_cf;
		double ys = clfile.Ys() * m_cf;
		double xe = clfile.Xe() * m_cf;
		double ye = clfile.Ye() * m_cf;

		Line line = clfile.Line( ); 
		m_time += (line.ArcLen( ) / Feedrate()); 

		if ( X.Delta( xe ) || Y.Delta( ye ) )
			Line( xs, ys, xe, ye );
	}

	private void Arc()
	{
		double dx, dy;
		
		double xs = clfile.Xs() * m_cf;
		double ys = clfile.Ys() * m_cf;
		double xe = clfile.Xe() * m_cf;
		double ye = clfile.Ye() * m_cf;
		double xc = clfile.Xc() * m_cf;
		double yc = clfile.Yc() * m_cf;

		Arc arc = clfile.Arc();
		m_time += (arc.ArcLen( ) / Feedrate()); 

		if (DEBUG) output.Dump( "====> Arc()" );
	
		double incang = arc.IncludedAngle() * Const.RAD2DEG;
		boolean circle = (Math.abs( incang - 360. ) < 1.e-2);
		
		CondOutput( "  0" );
		CondOutput( (circle ? "CIRCLE" : "ARC") );
		
		if ( ACDB )
		{
			CondOutput( "100" );
			CondOutput( (circle ? " AcDbCircle" : "AcDbArc") );
		}
		
		output.Dump( "  8" );
		output.Dump( "0");
		
		CondOutput( " 10" );
		CondOutput( X.AbsUncond( xc ) );
		
		CondOutput( " 20" );
		CondOutput( Y.AbsUncond( yc ) );
		
		CondOutput( " 30" );
		CondOutput( Z.AbsUncond( 0. ) );
		
		CondOutput( " 40" );
		CondOutput( R.Uncond( arc.Radius() ) );
		
		if (circle == false)
		{
			double [] angles = new double[2];		
			
			int dir = arc.Dir();

			arc.Angles( angles );

			double ang0 = angles[0] * Const.RAD2DEG;
			double ang1 = angles[1] * Const.RAD2DEG;
			
			CondOutput( " 50" );
			CondOutput( I.Uncond( ((dir > 0) ? ang0 : ang1) ) );
  			
			CondOutput( " 51" );
			CondOutput( J.Uncond( ((dir > 0) ? ang1 : ang0) ) );
		}
	}

	private void Hole()
	{
		double xe = clfile.Xe() * m_cf;
		double ye = clfile.Ye() * m_cf;
		
		CondOutput(" G0 " + X.AbsUncond(xe) + Y.AbsUncond(ye));
		CondOutput(" G23");
		CondOutput(" G25");
	}

	private void EndProgram()
	{
		if (DEBUG) output.Dump( "====> EndProgram()" );
		output.Dump( "  0" );
		output.Dump( "ENDSEC" );
  		output.Dump( "  0" );
		output.Dump( "EOF" );

	}

	private void ToolChange()
	{
		int nextToolNo = clfile.Int( "NC_Code_Number" );
	}

	private void Engage()
	{
		if ( !m_engaged )
		{
			double xs = clfile.Xs() * m_cf;
			double ys = clfile.Ys() * m_cf;

			if (DEBUG) output.Dump( "====> Engage()" );
						
			if (X.Delta(xs) || Y.Delta(ys))
			{
			}

			m_engaged = true;
		}
	}

	private void Disengage( boolean disableHydef )
	{
		if ( m_engaged )
		{
			if (DEBUG) output.Dump( "====> Disengage()" );
			
			m_engaged = false;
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

	private String CNCFile()
	{
		String	srcName;
		String	dstName;
		int		indx, jndx;
		
		dstName = "VIEWER";
		
		srcName = output.Path();
		if (srcName != null)
		{
			indx = srcName.lastIndexOf('\\');
			jndx = srcName.lastIndexOf('.');
			
			if (jndx < indx)
				jndx = srcName.length();
	
			if (jndx > indx)
			{
				dstName = srcName.substring( (indx+1), jndx ) + ".cod";
			}
		}
		
		return dstName;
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
			// output.Dump( block.trim() );
			output.Dump( block );
	}
	
	private void RenameFile()
	{
		File	srcFile;
		File	dstFile;
		String	folder;
		String	srcName;
		String	dstName;
		String	ext;
		int		indx, jndx;
		
		srcName = output.Path();
		
		indx = srcName.lastIndexOf('\\');
		jndx = srcName.lastIndexOf('.');
		
		if (jndx < indx)
			jndx = srcName.length();

		if (jndx > indx)
		{
			dstName = srcName.substring( 0, jndx ) + ".cod";
		
			srcFile = new File( srcName );
			dstFile = new File( dstName );
	
			if ( dstFile.exists() )
				dstFile.delete();
			
			srcFile.renameTo( dstFile );
		}
	}
                                                         
	//=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=
	// Initialization methods
	//

	private void ClassVarsInit()
	{
		// cg.coordinate_mode|combo|Movement|Absolute|Incremental
		//    String sval = clfile.Str( "cg.coordinate_mode" );
		//    m_incr = ((sval.compareToIgnoreCase("Incremental") == 0) ? 1 : 0);
		m_incr = false;

		m_engaged = false;
	}

	private double Feedrate()
	{
		return ( Model.DoubleGet("cg.feed") );
		
	}
	
	private void SymbolsInit()
	{
		// cg.units|combo|Units|Metric to Inch|Inch to Metric|Metric|Inch
		// String sval = Model.StringGet("cg.units");
		String sval = "Metric";
		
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
			X = new DimAddr(  "    ", 5, 1, 4, 1, 1, 6, "0.0" );
			Y = new DimAddr(  "    ", 5, 1, 4, 1, 1, 6, "0.0" );
			Z = new DimAddr(  "    ", 5, 1, 4, 1, 1, 6, "0.0" );
			R = new MiscAddr( "    ", 5, 1, 4, 1, 1, 6, "0.0" );
			I = new MiscAddr( "    ", 5, 1, 4, 1, 0, 6, "0.0" );
			J = new MiscAddr( "    ", 5, 1, 4, 1, 0, 6, "0.0" );
		}
		else
		{
			X = new DimAddr(  "    ", 5, 1, 6, 1, 1, 6, "0.0" );
			Y = new DimAddr(  "    ", 5, 1, 6, 1, 1, 6, "0.0" );
			Z = new DimAddr(  "    ", 5, 1, 6, 1, 1, 6, "0.0" );
			R = new MiscAddr( "    ", 5, 1, 6, 1, 1, 6, "0.0" );
			I = new MiscAddr( "    ", 5, 1, 6, 1, 0, 6, "0.0" );
			J = new MiscAddr( "    ", 5, 1, 6, 1, 0, 6, "0.0" );
		}

		N = new MiscAddr( "N", 0, 2, 4, 0, 0, 0, "0" );
		T = new MiscAddr( " T", 0, 0, 3, 0, 0, 0, "0" );
		D = new MiscAddr( " D", 0, 2, 2, 0, 0, 0, "00" );
		F = new MiscAddr( " F", 0, 0, 5, 0, 0, 0, "0" );
		CT = new MiscAddr( " ", 5, 0, 5, 1, 0, 2, "0" );

		UNITS  = new Group( null );
		ABSINC = new Group( null );
		COMP   = new Group( null );
		STOP   = new Group( null );
		LEAD   = new Group( null );
		MOTION = new Group( null );
		TORCH = new Group( null );
		LINEAR = new Group( MOTION );
		ARC    = new Group( MOTION );

		G00 = new Symbol( LINEAR, " G00", Clfile.eRapid );
		G01 = new Symbol( LINEAR, " G01", Clfile.eLine );
		G02 = new Symbol( ARC,    " G02", Clfile.eCwArc );
		G03 = new Symbol( ARC,    " G03", Clfile.eCcwArc );

		G70 = new Symbol( UNITS,  " G70",  0 );	// inch
		G71 = new Symbol( UNITS,  " G71",  1 );	// metric

		G40 = new Symbol( COMP,   " G40",  0 );	// off
		G41 = new Symbol( COMP,   " G41",  1 );	// left
		G42 = new Symbol( COMP,   " G42", -1 );	// right

		LEAD_OFF = new Symbol( LEAD,  "",  0 );	// fodder
		LEAD_ON = new Symbol( LEAD,   " G45",  1 );	// trickery

		G90 = new Symbol( ABSINC, " G90",  0 );	// absolute
		G91 = new Symbol( ABSINC, " G91",  1 );	// incremental

		G97 = new Symbol( REPEAT, " G97",  0 );	// begin
		G98 = new Symbol( REPEAT, " G98",  1 );	// end

		M00 = new Symbol( STOP,   " M00",  0 );	// hard stop
		M01 = new Symbol( STOP,   " M01",  1 );	// optional stop

		M05 = new Symbol( TORCH, " M05",  0 ); // oxy off
		M04 = new Symbol( TORCH, " M04",  1 ); // oxy on

		G25 = new Symbol( TORCH, " G25",  0 ); // plasma off
		G23 = new Symbol( TORCH, " G23",  1 ); // plasma on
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

	boolean	m_engaged	= false;
	boolean m_firstEngage = true;

	DimAddr  X = null;
	DimAddr  Y = null;
	DimAddr  Z = null;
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
	Group REPEAT = null;
	Group LEAD   = null;
	Group MOTION = null;
	Group TORCH = null;
	Group LINEAR = null;
	Group ARC    = null;

	Symbol G00 = null;
	Symbol G01 = null;
	Symbol G02 = null;
	Symbol G03 = null;

	Symbol G40 = null;
	Symbol G41 = null;
	Symbol G42 = null;

	Symbol LEAD_OFF = null;
	Symbol LEAD_ON = null;

	Symbol G70 = null;
	Symbol G71 = null;

	Symbol G90 = null;
	Symbol G91 = null;

	Symbol G97 = null;
	Symbol G98 = null;

	Symbol M00 = null;
	Symbol M01 = null;

	Symbol M04 = null;
	Symbol M05 = null;

	Symbol G23 = null;
	Symbol G25 = null;
	
	double	m_feedrate;
	boolean	m_exhaust;
}



